"""Launch Codex with a session-only profile of the installed Jetpack UI server."""

import argparse
import json
import subprocess
import sys

NAME = "jetpack-ui-tools"
WORKFLOWS = ["prepare", "review", "recheck"]


def session_args(*, workflows, full_guide, all_tools=False):
    status = json.loads(
        subprocess.check_output(
            ["codex", "mcp", "get", NAME, "--json"], encoding="utf8"
        )
    )
    transport = status["transport"]
    if not status["enabled"] or transport["type"] != "stdio":
        raise SystemExit("Expected the enabled local Jetpack UI stdio server")
    allowed = status.get("enabled_tools") or []
    if not set(WORKFLOWS).issubset(allowed) or status.get("disabled_tools"):
        raise SystemExit("Check the local Jetpack UI tool selection")
    # Codex's stdio environment is scoped. Pass the requested settings directly
    # to this server, retaining the registered interpreter, host and timeouts.
    env = dict(transport.get("env") or {})
    if workflows:
        env["JETPACK_UI_TOOLS"] = "workflows"
    elif all_tools:
        env["JETPACK_UI_TOOLS"] = "all"
    if full_guide:
        env["JETPACK_UI_GUIDE"] = "full"

    settings = {
        "command": transport["command"],
        "args": transport["args"],
        "enabled_tools": WORKFLOWS if workflows else allowed,
        "startup_timeout_sec": status.get("startup_timeout_sec"),
        "tool_timeout_sec": status.get("tool_timeout_sec"),
        "cwd": transport.get("cwd"),
        "env_vars": transport.get("env_vars"),
    }

    def toml(value):
        return json.dumps(value, ensure_ascii=False, allow_nan=False)

    entries = [
        f"{key}={toml(value)}" for key, value in settings.items() if value is not None
    ]
    entries.append(
        "env={" + ", ".join(f"{toml(k)}={toml(v)}" for k, v in env.items()) + "}"
    )
    return ["-c", "mcp_servers." + NAME + "={" + ", ".join(entries) + "}"]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    tools = parser.add_mutually_exclusive_group()
    tools.add_argument(
        "--workflows",
        action="store_true",
        help="Only prepare, review and recheck (default)",
    )
    tools.add_argument(
        "--all-tools",
        action="store_true",
        help="Also enable diagnostic tools for this session",
    )
    parser.add_argument(
        "--full-guide", action="store_true", help="Send the complete skill on connect"
    )
    parser.add_argument(
        "codex_args", nargs=argparse.REMAINDER, help="Optional Codex arguments after --"
    )
    args = parser.parse_args()
    if not (args.workflows or args.all_tools or args.full_guide):
        parser.error(
            "Select --workflows, --all-tools or --full-guide, or start codex directly for the default profile"
        )
    options = session_args(
        workflows=args.workflows, all_tools=args.all_tools, full_guide=args.full_guide
    )
    rest = args.codex_args
    if rest[:1] == ["--"]:
        rest = rest[1:]
    return subprocess.call(["codex", *options, *rest])


if __name__ == "__main__":
    sys.exit(main())
