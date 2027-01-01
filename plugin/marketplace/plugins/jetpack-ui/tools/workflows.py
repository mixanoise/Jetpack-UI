"""One MCP round trip per screen revision. Keep the verbose evidence on disk."""

import json
import os
import tempfile
from collections import Counter
from pathlib import Path

import journeys
from facts import digest, load_truth
from refine import VISUAL, compare_observations, inspect_view, plan_observation
from render import TOOL as RENDER_TOOL
from render import absolute, render, variants
from visual import read_file, short

FORMAT = "jetpack-ui-review-v1"
DEFAULT_SIZES = [{"font_scale": 1.0}, {"font_scale": 1.5}]
PATH = {"type": "string", "minLength": 1}
FIELDS = {
    **RENDER_TOOL["inputSchema"]["properties"],
    "fixture_path": {
        **PATH,
        "description": "Independent JSON or Fixed fixture .md for data checks.",
    },
    "primary_label": {
        "type": "string",
        "description": "Main action if no fixture",
    },
    "state": {
        "type": "string",
        "description": "Match state and locale.",
    },
    "snapshots": {
        "type": "array",
        "minItems": 1,
        "maxItems": 4,
        "items": VISUAL,
        "description": "One per viewport, no build.",
    },
    "min_visible_actions": {"type": "integer", "minimum": 1, "maximum": 1000},
}
FIELDS["variants"] = {
    **FIELDS["variants"],
    "description": "393x852 at 1x and 1.5x. Recheck inherits.",
}
FIELDS["inline_image"] = {
    "type": "boolean",
    "description": "PNGs up to 2 MiB total. Default on only for live.",
}


def scenario(name, title, purpose, baseline=False):
    fields = FIELDS.copy()
    if baseline:
        fields["baseline_path"] = {
            **PATH,
            "description": "Prior report_path, same fixture",
        }
    return {
        "name": name,
        "title": title,
        "description": purpose
        + " Run trusted, authorized Kotlin locally (source_path + composable) or use snapshots. Saves report.",
        "annotations": {
            "readOnlyHint": False,
            "destructiveHint": False,
            "openWorldHint": True,
        },
        "inputSchema": {
            "type": "object",
            "additionalProperties": False,
            "required": ["baseline_path"] if baseline else [],
            "properties": fields,
        },
    }


REVIEW = scenario(
    "review",
    "Проверка экрана",
    "Render, test scenarios, audit data/UI and rank fixes.",
)
RECHECK = scenario(
    "recheck",
    "Повторная проверка",
    "Review edits for regressions, gains and lost evidence.",
    True,
)


def read_baseline(filename):
    path = absolute(filename, "baseline_path")
    raw = read_file(str(path), ".json", 16 * 1024**2)
    if path.name != "review-" + digest(raw)[:24] + ".json":
        raise ValueError("Expected an unchanged review report at its original filename")
    report = json.loads(raw)
    if (
        not isinstance(report, dict)
        or report.get("format") != FORMAT
        or not report.get("views")
    ):
        raise ValueError("Incompatible review format")
    return report


def save_report(report, parent):
    raw = (
        json.dumps(report, ensure_ascii=False, allow_nan=False, indent=2) + "\n"
    ).encode("utf8")
    if len(raw) > 16 * 1024**2:
        raise ValueError("Review report too large")
    parent.mkdir(parents=True, exist_ok=True)
    # A distinct folder keeps independent runs independent even for identical data.
    out = Path(tempfile.mkdtemp(prefix="check-", dir=parent))
    f = out / ("review-" + digest(raw)[:24] + ".json")
    f.write_bytes(raw)
    return str(f)


def key(metrics):
    return (*metrics["size_px"], metrics["density_dpi"], metrics["font_scale"])


def captured(args, has_truth):
    if any(
        k in args
        for k in ("source_path", "composable", "variants", "additional_sources")
    ):
        raise ValueError("Pass snapshots OR live render settings, not both")
    shots = args["snapshots"]
    if not isinstance(shots, list) or not 1 <= len(shots) <= 4:
        raise ValueError("Pass 1–4 snapshots")
    for snap in shots:
        if (
            not isinstance(snap, dict)
            or set(snap) - VISUAL["properties"].keys()
            or not set(VISUAL["required"]) <= snap.keys()
        ):
            raise ValueError(
                "Supply image_path, semantics_path, density_dpi and font_scale for each snapshot"
            )
        dpi = snap["density_dpi"]
        scale = snap["font_scale"]
        if (
            type(dpi) is not int
            or not 40 <= dpi <= 1600
            or type(scale) not in (int, float)
            or not 0.5 <= scale <= 4
        ):
            raise ValueError("Invalid scale or density")
        if not has_truth and ("detail_path" in snap or "return_path" in snap):
            raise ValueError("Detail and return checks require fixture_path")
    return shots, None


def rendered(args, previous):
    if "source_path" not in args or "composable" not in args:
        raise ValueError("Supply source_path and composable, or snapshots")
    options = {
        k: v for k, v in args.items() if k in RENDER_TOOL["inputSchema"]["properties"]
    }
    if "variants" not in args and previous:
        saved = [v["observation"]["metrics"] for v in previous["views"]]
        if any(
            m["density_dpi"] != 320 or any(n % 2 for n in m["size_px"]) for m in saved
        ):
            raise ValueError("Baseline does not match the 320 dpi Android host")
        options["variants"] = [
            {
                "width_dp": m["size_px"][0] // 2,
                "height_dp": m["size_px"][1] // 2,
                "font_scale": m["font_scale"],
            }
            for m in saved
        ]
    sizes = variants(options.setdefault("variants", DEFAULT_SIZES))
    if len(set(sizes)) != len(sizes):
        raise ValueError("Duplicate viewport")
    if previous and {(w * 2, h * 2, 320, s) for w, h, s in sizes} != {
        key(v["observation"]["metrics"]) for v in previous["views"]
    }:
        raise ValueError("Baseline viewport mismatch")
    build = render(options)
    source = str(absolute(args["source_path"], "source_path"))
    shots = [
        {
            "image_path": s["png"],
            "semantics_path": s["semantics"],
            "source_path": source,
            "font_scale": s["font_scale"],
            "density_dpi": build["density_dpi"],
        }
        for s in build["screens"]
    ]
    return shots, build


def brief_issue(issue):
    # Do not copy raw screen text or Kotlin into the ordinary agent reply.
    return {
        k: v[:100] if isinstance(v, str) else v
        for k, v in issue.items()
        if k
        in (
            "code",
            "subject",
            "state",
            "item",
            "node",
            "source_line",
            "filter_line",
            "severity",
            "metric",
            "before",
            "after",
            "region",
            "visible",
            "required",
            "ratio",
            "contrast",
            "label",
        )
    }


def summarize(view):
    plan = view["plan"]
    m = plan["metrics"]
    issues = plan["steps"]
    summary = {
        "px": m["size_px"],
        "scale": m["font_scale"],
        "visible": m["visible"],
        "actions": m["actions"],
        "min_dp": m["min_side_dp"],
        "scroll_dp": m["max_scroll_dp"],
        "primary": m["primary"],
        "findings": len(issues),
    }
    if "scenario" in view:
        summary["scenario"] = view["scenario"]
    if m["contrast"]:
        summary["contrast"] = m["contrast"]
    if issues:
        summary["counts"] = dict(Counter(x["evidence"]["code"] for x in issues))
        summary["top"] = [brief_issue(x["evidence"]) for x in issues[:4]]
    if "regression" in view:
        delta = view["regression"]
        summary["change"] = delta["verdict"]
        for field in (
            "new_flags",
            "cleared",
            "unconfirmed",
            "improvements",
            "tradeoffs",
            "lost_evidence",
        ):
            if changes := delta.get(field):
                summary[field] = [
                    brief_issue(c) if isinstance(c, dict) else c for c in changes[:4]
                ]
                if len(changes) > 4:
                    summary[field + "_count"] = len(changes)
    return summary


class ReviewReply(dict):
    """Keep attachment integrity metadata outside the JSON payload."""

    png_hashes: list[str]


def run_review(args, *, compare=False):
    if (
        not isinstance(args, dict)
        or set(args)
        - (RECHECK if compare else REVIEW)["inputSchema"]["properties"].keys()
    ):
        raise ValueError("Unexpected workflow option")
    previous = read_baseline(args.get("baseline_path")) if compare else None
    if type(args.get("inline_image", False)) is not bool:
        raise ValueError("inline_image must be boolean")
    parent = (
        absolute(args["output_dir"], "output_dir")
        if "output_dir" in args
        else Path(os.getenv("LOCALAPPDATA", Path.home() / ".cache"))
        / "JetpackUI/reviews"
    )
    truth, checksum = (
        load_truth(args["fixture_path"]) if "fixture_path" in args else (None, None)
    )
    state = short(args.get("state", previous["state"] if previous else "overview"))
    primary = (
        short(args["primary_label"])
        if "primary_label" in args
        else (truth.primary if truth else previous["primary"] if previous else None)
    )
    if truth and primary != truth.primary:
        raise ValueError("primary_label must match fixture primary")
    target = args.get(
        "min_visible_actions", previous["min_visible_actions"] if previous else None
    )
    if target is not None and (type(target) is not int or not 1 <= target <= 1000):
        raise ValueError("Invalid visibility target")
    constraints = {
        "fixture_sha256": checksum,
        "state": state,
        "primary": primary,
        "min_visible_actions": target,
    }
    if previous:
        for k, v in constraints.items():
            if previous[k] != v:
                raise ValueError(
                    "Baseline mismatch: " + k + ". Supply the same fixture and state."
                )
    flow = journeys.resolve(args, previous)
    if flow:
        args = {**args, "scenario": flow}
        args.pop("scenario_path", None)
    if "snapshots" in args:
        if flow or "host_mode" in args:
            raise ValueError(
                "Scenarios and host_mode require live Kotlin, not snapshots"
            )
        shots, build = captured(args, truth is not None)
    else:
        shots, build = rendered(args, previous)
    old = (
        {key(v["observation"]["metrics"]): v["observation"] for v in previous["views"]}
        if previous
        else {}
    )
    prior_flows = (
        {key(v["observation"]["metrics"]): v.get("scenario") for v in previous["views"]}
        if previous and flow
        else {}
    )
    views = []
    seen = set()
    for i, snap in enumerate(shots):
        obs, audit, verification = inspect_view(truth, checksum, snap, primary)
        if build:
            screen = build["screens"][i]
            if (
                obs["png_sha256"] != screen["sha256"]
                or obs["hashes"]["semantics_path"] != screen["semantics_sha256"]
                or (
                    truth
                    and obs["hashes"]["source_path"]
                    != build["sources"][snap["source_path"]]
                )
            ):
                raise ValueError("Build inputs or output changed during review")
        k = key(obs["metrics"])
        if k in seen:
            raise ValueError("Duplicate viewport; use a separate call per state")
        seen.add(k)
        if flow:
            scenario_result = journeys.summary(screen["scenario"], prior_flows.get(k))
            scope = {
                "real hit slop, TalkBack and navigation": "real hit slop and TalkBack",
                "detail": "full fixture validation of detail",
                "return": "full fixture validation of return",
            }
            obs["unverified"] = [
                scope.get(x, x) for x in obs["unverified"] if x != "interaction"
            ] + [
                "interactions outside executed steps, system Back and separate windows"
            ]
            if not scenario_result["passed"]:
                obs["issues"].insert(
                    0,
                    {
                        "code": "scenario_failed",
                        "state": state,
                        "subject": f"step {scenario_result['failed_step']} ({scenario_result['action']})",
                        "severity": "error",
                    },
                )
        plan = plan_observation(
            obs,
            checksum,
            {} if target is None else {"min_visible_actions": target},
            allow_deficit=True,
        )
        if target is not None:
            obs["issues"] = [step["evidence"] for step in plan["steps"]]
        view = {
            "snapshot": snap,
            "observation": obs,
            "audit": audit,
            "verification": verification,
            "plan": plan,
        }
        if flow:
            view["scenario"] = scenario_result
        if previous:
            if k not in old:
                raise ValueError("Baseline viewport mismatch")
            view["regression"] = compare_observations(old[k], obs, checksum)
        views.append(view)
    if previous and set(old) != seen:
        raise ValueError("Missing baseline viewport")
    report = dict(
        format=FORMAT,
        **constraints,
        views=views,
        build=build,
        scenario=flow,
        baseline_path=args.get("baseline_path"),
    )
    path = save_report(report, parent)
    changes = [v["regression"]["verdict"] for v in views if previous]
    steps = [step for v in views for step in v["plan"]["steps"]]
    decision = next(
        (
            s
            for s in ("regression_review", "incomplete", "tradeoff_review")
            if s in changes
        ),
        "targeted_review" if steps else "keep",
    )
    reply = ReviewReply(
        {
            "decision": decision,
            "report_path": path,
            "views": [summarize(v) for v in views],
            "not_checked": sorted(
                {s for v in views for s in v["observation"]["unverified"]}
            ),
        }
    )
    reply.png_hashes = [v["observation"]["png_sha256"] for v in views]
    if steps:
        suggestions = list(
            dict.fromkeys(
                s["change"] for s in sorted(steps, key=lambda s: s["priority"])
            )
        )
        reply["fixes"] = suggestions[:3]
        if len(suggestions) > 3:
            reply["more_fixes"] = len(suggestions) - 3
    if build:
        reply["render_s"] = build["seconds"]
        if "host" in build:
            reply["host"] = build["host"]
    reply["images"] = [s["image_path"] for s in shots]
    return reply


def review(args):
    return run_review(args)


def recheck(args):
    return run_review(args, compare=True)
