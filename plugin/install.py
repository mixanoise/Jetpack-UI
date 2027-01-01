"""Install from this local marketplace using the running Python interpreter."""

import argparse
import json
import os
import shutil
import subprocess
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parent
SOURCE = BASE / "marketplace"
PLUGIN = SOURCE / "plugins/jetpack-ui"
MARKET = BASE / ".local" / "marketplace"
NAME = "jetpack-ui@jetpack-ui-local"


def codex(*args):
    process = subprocess.run(
        ["codex", *args, "--json"], check=True, stdout=subprocess.PIPE, encoding="utf8"
    )
    return json.loads(process.stdout)


def install(host):
    if sys.version_info < (3, 10):  # noqa: UP036 - give older interpreters a clear error
        raise SystemExit("Python 3.10+ required")
    if not shutil.which("codex"):
        raise SystemExit("codex CLI not found on PATH")
    try:
        subprocess.run(
            [sys.executable, "-I", "-B", "-c", "import numpy, PIL.Image"], check=True
        )
    except subprocess.CalledProcessError as exc:
        raise SystemExit(
            "Install Pillow and numpy in this Python environment before installing Jetpack UI."
        ) from exc
    # Keep the tracked manifest portable. Only the local registration needs
    # the interpreter, cache and Android paths for this computer.
    obj = json.loads((PLUGIN / ".mcp.json").read_text(encoding="utf8"))
    manifest = json.loads(
        (PLUGIN / ".codex-plugin/plugin.json").read_text(encoding="utf8")
    )
    home = Path(os.getenv("CODEX_HOME", Path.home() / ".codex")).resolve()
    dest = home / "plugins/cache/jetpack-ui-local/jetpack-ui" / manifest["version"]
    server = obj["mcpServers"]["jetpack-ui-tools"]
    server["command"] = Path(sys.executable).absolute().as_posix()
    server["args"] = ["-I", "-B", "-X", "utf8", (dest / "tools/server.py").as_posix()]
    if host:
        host = Path(host).expanduser().resolve()
        if not (host / "maven").is_dir() or not (host / "sdks").is_dir():
            raise SystemExit("Android host must contain maven and sdks directories")
        server["env"] = {"JETPACK_UI_HOST": host.as_posix()}
    else:
        server.pop("env", None)
    shutil.copytree(
        SOURCE, MARKET, dirs_exist_ok=True,
        ignore=shutil.ignore_patterns("__pycache__", "*.pyc", ".ruff_cache"),
    )
    staged = MARKET / "plugins/jetpack-ui"
    config = staged / ".mcp.json"
    config.write_text(
        json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf8"
    )
    info = codex("plugin", "marketplace", "add", str(MARKET))
    if Path(info["installedRoot"]).resolve() != MARKET.resolve():
        raise SystemExit("Marketplace of the same name points to another directory")
    receipt = codex("plugin", "add", NAME)
    if Path(receipt["installedPath"]).resolve() != dest.resolve():
        raise SystemExit(
            "Unexpected local plugin directory, inspect codex plugin add output"
        )
    # Check the packaged skill and references as well as the server and manifest.
    for src in staged.rglob("*"):
        if not src.is_file() or "__pycache__" in src.parts or src.suffix == ".pyc":
            continue
        installed = dest / src.relative_to(staged)
        if not installed.is_file() or installed.read_bytes() != src.read_bytes():
            raise SystemExit(
                f"Stale installed file: {src.name}. Increment the plugin patch version and reinstall."
            )
    status = codex("mcp", "get", "jetpack-ui-tools")
    if not status["enabled"] or status["transport"]["args"] != server["args"]:
        raise SystemExit("Codex MCP registration does not match the installed plugin")
    print(
        json.dumps(
            {"installation": receipt, "server": status}, ensure_ascii=False, indent=2
        )
    )


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument(
        "--host", help="Existing Android experiment directory with maven/ and sdks/"
    )
    install(parser.parse_args().host)
