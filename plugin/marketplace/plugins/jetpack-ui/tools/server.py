#!/usr/bin/env python3
"""Local Jetpack UI MCP server for Android inspection, rendering and review."""

import base64
import hashlib
import json
import os
import re
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import journeys
import skill_guide
from catalog import find_patterns as _find_patterns
from catalog import product_options as _product_options
from compositions import GENERATE, generate_compositions
from inspect_project import TOOL as INSPECT_TOOL
from inspect_project import inspect_project
from prepare import PREPARE, PRODUCT_FACTS, PRODUCT_JOBS, prepare
from refine import CHECK, PLAN, check_regressions, plan_fixes
from render import TOOL as RENDER_TOOL
from render import render
from verify_data import VERIFY, verify_data
from visual import AUDIT_TOOL, COMPARE_TOOL, audit_render, compare_layouts
from workflows import RECHECK, REVIEW, recheck, review

PLUGIN_ROOT = Path(__file__).resolve().parents[1]
SKILL_ROOT = skill_guide.SKILL_ROOT
SCRIPTS = SKILL_ROOT / "scripts"
VERSION = json.loads(
    (PLUGIN_ROOT / ".codex-plugin/plugin.json").read_text(encoding="utf8")
)["version"]
MAX_TIMEOUT = 45

PATTERN_CATEGORIES = (
    "screens",
    "layouts",
    "components",
    "interactions",
    "motion",
    "navigation",
    "data",
)
CONTRACTS = {
    "ux-flow": "validate_ux_flow.py",
    "visual-audit": "validate_visual_audit.py",
    "motion": "validate_motion.py",
    "reference": "validate_reference.py",
    "art-direction": "validate_art_direction.py",
    "agent-run": "validate_agent_run.py",
}


class ToolError(Exception):
    pass


def _bool(value, name):
    if type(value) is not bool:
        raise ToolError(name + " must be a boolean")
    return value


def _path(value, name, directory=False):
    if (
        not isinstance(value, str)
        or not value.strip()
        or "\n" in value
        or "\r" in value
    ):
        raise ToolError(name + " must be a path string")
    path = Path(value).expanduser()
    if directory and not path.is_dir():
        raise ToolError(name + " must name an existing directory")
    if not directory and not path.is_file():
        raise ToolError(name + " must name an existing file")
    return str(path.resolve())


def _run(script, args, timeout=MAX_TIMEOUT):
    target = SCRIPTS / script
    if not target.is_file():
        raise ToolError("Bundled script is missing: " + script)
    try:
        result = subprocess.run(
            [sys.executable, "-B", "-X", "utf8", str(target)]
            + [str(item) for item in args],
            cwd=str(SKILL_ROOT),
            capture_output=True,
            text=True,
            timeout=timeout,
            check=False,
            encoding="utf-8",
            errors="replace",
        )
    except subprocess.TimeoutExpired:
        raise ToolError(script + " exceeded the time limit")
    output = result.stdout.strip()
    if result.returncode:
        message = result.stderr.strip() or output or "command failed"
        raise ToolError(
            script + " exited " + str(result.returncode) + ": " + message[:3000]
        )
    try:
        value = json.loads(output)
    except (ValueError, TypeError):
        value = output
    return {"exit_code": result.returncode, "result": value}


def _plan_review(args):
    scope = args.get("scope")
    if scope not in ("design", "build", "redesign", "audit"):
        raise ToolError("scope must be design, build, redesign, or audit")
    argv = ["plan", scope]
    for key, flag in (
        ("fixed", "--fixed"),
        ("small", "--small"),
        ("sequential", "--sequential"),
        ("motion", "--motion"),
        ("static", "--static"),
        ("performance", "--performance"),
        ("review", "--review"),
        ("device", "--device"),
    ):
        if key in args and _bool(args[key], key):
            argv.append(flag)
    if args.get("motion") and args.get("static"):
        raise ToolError("motion and static cannot both be true")
    return _run("agent_brief.py", argv)


def _scaffold_component(args):
    kind = args.get("kind")
    if kind not in ("button", "field", "toggle"):
        raise ToolError("kind must be button, field, or toggle")
    package = args.get("package")
    theme_package = args.get("theme_package")
    name = args.get("name")
    if not isinstance(package, str) or not isinstance(theme_package, str):
        raise ToolError("package and theme_package are required strings")
    if not isinstance(name, str) or not re.fullmatch(r"[A-Za-z_][A-Za-z0-9_]*", name):
        raise ToolError("name must be a Kotlin identifier")
    argv = [
        "component",
        "--kind",
        kind,
        "--package",
        package,
        "--theme-package",
        theme_package,
        "--name",
        name,
    ]
    if args.get("preview", False):
        if not _bool(args["preview"], "preview"):
            raise ToolError("preview must be a boolean")
        argv.append("--preview")
    return _run("ui_tools.py", argv)


def _check_material_free(args):
    root = _path(args.get("project_path"), "project_path", directory=True)
    reports = args.get("reports", [])
    if not isinstance(reports, list):
        raise ToolError("reports must be a list of report paths")
    argv = [root]
    for report in reports:
        argv += ["--report", _path(report, "report")]
    return _run("check_material_free.py", argv)


def _validate_contract(args):
    kind = args.get("kind")
    if kind not in CONTRACTS:
        raise ToolError("unsupported contract kind")
    path = _path(args.get("path"), "path")
    argv = [path]
    if kind == "motion" and args.get("tokens_path"):
        argv += ["--tokens", _path(args["tokens_path"], "tokens_path")]
    if kind == "agent-run":
        gates = args.get("required_gates", [])
        allowed = (
            "accessibility",
            "build",
            "design",
            "identity",
            "interaction",
            "material_free",
            "motion",
            "performance",
            "scope",
            "visual",
        )
        if not isinstance(gates, list) or any(gate not in allowed for gate in gates):
            raise ToolError("required_gates contains an unsupported gate")
        for gate in gates:
            argv += ["--require", gate]
        if args.get("renders_path"):
            argv += [
                "--renders",
                _path(args["renders_path"], "renders_path", directory=True),
            ]
    return _run(CONTRACTS[kind], argv)


def _compare_screenshots(args):
    reference = _path(args.get("reference"), "reference")
    candidate = _path(args.get("candidate"), "candidate")
    tolerance = args.get("tolerance", 0)
    if type(tolerance) is not int or not 0 <= tolerance <= 255:
        raise ToolError("tolerance must be an integer from 0 to 255")
    return _run(
        "compare_reference_images.py",
        [reference, candidate, "--tolerance", str(tolerance)],
    )


def _inspect_motion(args):
    frames = args.get("frames")
    if not isinstance(frames, list) or not 4 <= len(frames) <= 32:
        raise ToolError("frames must contain 4 to 32 ordered image paths")
    paths = [_path(item, "frame") for item in frames]
    box = args.get("box")
    if (
        not isinstance(box, list)
        or len(box) != 4
        or any(type(item) is not int for item in box)
    ):
        raise ToolError("box must contain four integer pixel coordinates")
    if box[0] < 0 or box[1] < 0 or box[2] <= box[0] or box[3] <= box[1]:
        raise ToolError("box must be a positive left, top, right, bottom rectangle")
    expect = args.get("expect", "motion")
    if expect not in ("motion", "still", "atomic"):
        raise ToolError("expect must be motion, still, or atomic")
    return _run(
        "inspect_motion_frames.py",
        ["--box"] + [str(item) for item in box] + ["--expect", expect] + paths,
    )


TOOLS = [
    PREPARE,
    REVIEW,
    RECHECK,
    INSPECT_TOOL,
    RENDER_TOOL,
    AUDIT_TOOL,
    COMPARE_TOOL,
    VERIFY,
    PLAN,
    CHECK,
    GENERATE,
    {
        "name": "patterns",
        "title": "Поиск паттернов",
        "description": "Look up local Compose patterns, pitfalls and checks.",
        "inputSchema": {
            "type": "object",
            "properties": {
                "query": {"type": "string"},
                "category": {"type": "string", "enum": list(PATTERN_CATEGORIES)},
                "limit": {"type": "integer", "minimum": 1, "maximum": 30},
            },
            "required": ["query"],
            "additionalProperties": False,
        },
    },
    {
        "name": "options",
        "title": "Подбор решений",
        "description": "Suggest layouts from actual facts and dimensions. Read-only default.",
        "inputSchema": {
            "type": "object",
            "properties": {
                "jobs": {
                    "type": "array",
                    "items": {"type": "string", "enum": list(PRODUCT_JOBS)},
                    "minItems": 1,
                },
                "facts": {
                    "type": "array",
                    "items": {"type": "string", "enum": list(PRODUCT_FACTS)},
                },
                "width_dp": {"type": "number", "exclusiveMinimum": 0},
                "height_dp": {"type": "number", "exclusiveMinimum": 0},
                "font_scale": {"type": "number", "exclusiveMinimum": 0},
                "read_only": {"type": "boolean", "default": True},
            },
            "required": ["jobs"],
            "additionalProperties": False,
        },
    },
    {
        "name": "review_plan",
        "title": "План проверки",
        "description": "Plan roles and checks. No agent launch or device access.",
        "inputSchema": {
            "type": "object",
            "properties": {
                "scope": {
                    "type": "string",
                    "enum": ["design", "build", "redesign", "audit"],
                },
                "fixed": {"type": "boolean"},
                "small": {"type": "boolean"},
                "sequential": {"type": "boolean"},
                "motion": {"type": "boolean"},
                "static": {"type": "boolean"},
                "performance": {"type": "boolean"},
                "review": {"type": "boolean"},
                "device": {"type": "boolean"},
            },
            "required": ["scope"],
            "additionalProperties": False,
        },
    },
    {
        "name": "component",
        "title": "Заготовка компонента",
        "description": "Kotlin Foundation starter. No writes or build.",
        "inputSchema": {
            "type": "object",
            "properties": {
                "kind": {"type": "string", "enum": ["button", "field", "toggle"]},
                "package": {"type": "string"},
                "theme_package": {"type": "string"},
                "name": {"type": "string"},
                "preview": {"type": "boolean", "default": False},
            },
            "required": ["kind", "package", "theme_package", "name"],
            "additionalProperties": False,
        },
    },
    {
        "name": "no_material",
        "title": "Проверка Material",
        "description": "Scan code and Gradle reports for Material. No builds or installs.",
        "inputSchema": {
            "type": "object",
            "properties": {
                "project_path": {"type": "string"},
                "reports": {"type": "array", "items": {"type": "string"}},
            },
            "required": ["project_path"],
            "additionalProperties": False,
        },
    },
    {
        "name": "validate",
        "title": "Проверка контракта",
        "description": "Read-only validation of declared contract data.",
        "inputSchema": {
            "type": "object",
            "properties": {
                "kind": {"type": "string", "enum": list(CONTRACTS)},
                "path": {"type": "string"},
                "tokens_path": {"type": "string"},
                "required_gates": {"type": "array", "items": {"type": "string"}},
                "renders_path": {"type": "string"},
            },
            "required": ["kind", "path"],
            "additionalProperties": False,
        },
    },
    {
        "name": "image_diff",
        "title": "Сравнение снимков",
        "description": "Read-only pixel diff without cropping or scaling. May need Pillow.",
        "inputSchema": {
            "type": "object",
            "properties": {
                "reference": {"type": "string"},
                "candidate": {"type": "string"},
                "tolerance": {
                    "type": "integer",
                    "minimum": 0,
                    "maximum": 255,
                    "default": 0,
                },
            },
            "required": ["reference", "candidate"],
            "additionalProperties": False,
        },
    },
    {
        "name": "motion",
        "title": "Анализ движения",
        "description": "Check motion in a pixel box across ordered frames. No device or quality verdict.",
        "inputSchema": {
            "type": "object",
            "properties": {
                "frames": {
                    "type": "array",
                    "items": {"type": "string"},
                    "minItems": 4,
                    "maxItems": 32,
                },
                "box": {
                    "type": "array",
                    "items": {"type": "integer"},
                    "minItems": 4,
                    "maxItems": 4,
                },
                "expect": {
                    "type": "string",
                    "enum": ["motion", "still", "atomic"],
                    "default": "motion",
                },
            },
            "required": ["frames", "box"],
            "additionalProperties": False,
        },
    },
]

HANDLERS = {
    PREPARE["name"]: lambda args: prepare(args, _product_options, _find_patterns),
    REVIEW["name"]: review,
    RECHECK["name"]: recheck,
    INSPECT_TOOL["name"]: inspect_project,
    RENDER_TOOL["name"]: render,
    AUDIT_TOOL["name"]: audit_render,
    COMPARE_TOOL["name"]: compare_layouts,
    VERIFY["name"]: verify_data,
    PLAN["name"]: plan_fixes,
    CHECK["name"]: check_regressions,
    GENERATE["name"]: generate_compositions,
    "patterns": _find_patterns,
    "options": _product_options,
    "review_plan": _plan_review,
    "component": _scaffold_component,
    "no_material": _check_material_free,
    "validate": _validate_contract,
    "image_diff": _compare_screenshots,
    "motion": _inspect_motion,
}


# Old stdio clients can finish existing work. Only short names are advertised.
LEGACY_NAMES = {
    "jetpack_ui_prepare": "prepare",
    "jetpack_ui_review": "review",
    "jetpack_ui_recheck": "recheck",
    "jetpack_ui_inspect_project": "inspect",
    "jetpack_ui_render_preview": "render",
    "jetpack_ui_audit_render": "audit",
    "jetpack_ui_compare_layouts": "layout_diff",
    "jetpack_ui_verify_data": "check_data",
    "jetpack_ui_plan_fixes": "fixes",
    "jetpack_ui_check_regressions": "regressions",
    "jetpack_ui_generate_compositions": "layouts",
    "jetpack_ui_find_patterns": "patterns",
    "jetpack_ui_product_options": "options",
    "jetpack_ui_plan_review": "review_plan",
    "jetpack_ui_scaffold_component": "component",
    "jetpack_ui_check_material_free": "no_material",
    "jetpack_ui_validate_contract": "validate",
    "jetpack_ui_compare_screenshots": "image_diff",
    "jetpack_ui_inspect_motion_frames": "motion",
}


_WORKFLOWS = [PREPARE, REVIEW, RECHECK]
_WORKFLOW_NAMES = frozenset(tool["name"] for tool in _WORKFLOWS)


def workflows_only():
    return os.environ.get("JETPACK_UI_TOOLS") == "workflows"


def _reply(message_id, result=None, error=None):
    response = {"jsonrpc": "2.0", "id": message_id}
    if error is not None:
        response["error"] = {"code": -32602, "message": str(error)}
    else:
        response["result"] = result
    sys.stdout.write(
        json.dumps(response, ensure_ascii=False, separators=(",", ":")) + "\n"
    )
    sys.stdout.flush()


def _dispatch(request):
    method = request.get("method")
    params = request.get("params") or {}
    if method == "initialize":
        requested = params.get("protocolVersion")
        supported = ("2025-11-25", "2025-06-18", "2024-11-05")
        protocol = requested if requested in supported else "2024-11-05"
        return {
            "protocolVersion": protocol,
            "capabilities": {
                "tools": {"listChanged": False},
                "resources": {"subscribe": False, "listChanged": False},
            },
            "instructions": skill_guide.instructions(),
            "serverInfo": {"name": "jetpack-ui-tools", "version": VERSION},
        }
    if method == "ping":
        return {}
    if method == "resources/list":
        return {"resources": skill_guide.RESOURCES}
    if method == "resources/templates/list":
        return {"resourceTemplates": skill_guide.TEMPLATES}
    if method == "resources/read":
        try:
            return {"contents": [skill_guide.read(params.get("uri"))]}
        except (ValueError, OSError) as exc:
            raise ToolError("Unknown or unavailable Jetpack UI resource") from exc
    if method == "tools/list":
        return {"tools": _WORKFLOWS if workflows_only() else TOOLS}
    if method == "tools/call":
        name = params.get("name")
        if not isinstance(name, str):
            raise ToolError("unknown tool")
        name = LEGACY_NAMES.get(name, name)
        if name not in HANDLERS or (workflows_only() and name not in _WORKFLOW_NAMES):
            raise ToolError("unknown tool")
        try:
            args = params.get("arguments", {})
            if not isinstance(args, dict):
                raise ToolError("arguments must be an object")
            data = HANDLERS[name](args)
            if name == RENDER_TOOL["name"] and (
                "scenario" in args or "scenario_path" in args
            ):
                # Step files remain available through render.json without sending
                # the complete trace through the model context on every request.
                data["report_path"] = str(
                    Path(data["build_log"]).with_name("render.json")
                )
                for screen in data["screens"]:
                    screen["scenario"] = journeys.summary(screen["scenario"])
            text = json.dumps(data, ensure_ascii=False, separators=(",", ":"))
            content = [{"type": "text", "text": text}]
            paths = []
            if name == RENDER_TOOL["name"] and args.get("inline_image", True):
                paths = [(s["png"], s["sha256"]) for s in data["screens"]]
            if name in (REVIEW["name"], RECHECK["name"]) and args.get(
                "inline_image", "snapshots" not in args
            ):
                paths = list(zip(data["images"], data.png_hashes, strict=True))
            if paths:
                remaining = 2 * 1024 * 1024
                for image, expected in paths:
                    with Path(image).open("rb") as stream:
                        raw = stream.read(remaining + 1)
                    if len(raw) <= remaining:
                        if hashlib.sha256(raw).hexdigest() != expected:
                            raise ToolError("PNG changed before attachment")
                        remaining -= len(raw)
                        content.append(
                            {
                                "type": "image",
                                "mimeType": "image/png",
                                "data": base64.b64encode(raw).decode("ascii"),
                            }
                        )
            return {"content": content, "structuredContent": data, "isError": False}
        except (
            ToolError,
            OSError,
            ValueError,
            TypeError,
            subprocess.SubprocessError,
        ) as exc:
            return {"content": [{"type": "text", "text": str(exc)}], "isError": True}
    if method in (
        "notifications/initialized",
        "notifications/cancelled",
        "notifications/progress",
    ):
        return None
    raise ToolError("unsupported MCP method: " + str(method))


def main():
    for line in sys.stdin:
        try:
            request = json.loads(line)
            if not isinstance(request, dict):
                continue
            message_id = request.get("id")
            try:
                result = _dispatch(request)
                if message_id is not None:
                    _reply(message_id, result=result)
            except ToolError as exc:
                if message_id is not None:
                    _reply(message_id, error=exc)
            except Exception as exc:  # noqa: BLE001 - keep the MCP transport alive after a failed request
                if message_id is not None:
                    _reply(message_id, error="internal error: " + str(exc))
        except (ValueError, TypeError):
            continue


if __name__ == "__main__":
    main()
