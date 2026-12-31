#!/usr/bin/env python3
"""Install or update a reviewed local Jetpack-UI checkout. No network or client execution."""
import argparse
import hashlib
import json
import os
import re
import shutil
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CLIENTS = {"codex": (".agents", "skills")}
MARKER = ".jetpack-ui-install.json"
REQUIRED = ("SKILL.md", "references", "assets", "schemas", "examples", "scripts", "tests", "patterns", "adapters", "agents", "art-direction", "design-dna")
IGNORE = {"__pycache__", ".pytest_cache", ".DS_Store"}

def require(ok, msg):
    if not ok:
        raise ValueError(msg)

def checked_dir(path):
    path = Path(os.path.abspath(path))
    for p in reversed([path, *path.parents]):
        require(not p.is_symlink(), "symlink directory refused: " + str(p))
    require(path.is_dir(), "expected existing directory: " + str(path))
    return path

def inventory(root, installed=False):
    root = checked_dir(root)
    result = {}
    for p in sorted(root.rglob("*")):
        rel = p.relative_to(root)
        require(not p.is_symlink(), "symlink refused: " + str(rel))
        if installed and rel.as_posix() == MARKER:
            require(p.is_file(), "invalid install marker")
            continue
        if any(part in IGNORE for part in rel.parts) or p.suffix == ".pyc":
            continue
        if p.is_dir():
            continue
        require(p.is_file(), "unsupported file: " + str(rel))
        require(installed or rel.as_posix() != MARKER, "source contains install marker")
        result[rel.as_posix()] = hashlib.sha256(p.read_bytes()).hexdigest()
    return result

def source_info(source):
    source = checked_dir(source)
    require((source / "SKILL.md").is_file(), "missing SKILL.md")
    for item in REQUIRED[1:]:
        require((source / item).is_dir(), "missing skill resource directory: " + item)
    header = (source / "SKILL.md").read_text(encoding="utf-8").split("---", 2)
    require(len(header) == 3 and re.search(r"^name: jetpack-ui$", header[1], re.M), "invalid skill name")
    version = re.search(r"^  version: '([0-9]+\.[0-9]+\.[0-9]+)'$", header[1], re.M)
    require(version is not None, "invalid skill version")
    files = inventory(source)
    adapters = {p.name for p in (source / "adapters").iterdir() if p.is_dir() and p.name not in IGNORE}
    require(adapters == {"codex"}, "expected only the Codex adapter")
    require("agents/openai.yaml" in files, "missing Codex metadata")
    require(any(p.startswith("adapters/codex/agents/") and p.endswith(".toml") for p in files),
            "missing Codex agent templates")
    return {"version": version.group(1), "files": files}

def target_path(project, client):
    require(client in CLIENTS, "only Codex is supported")
    project = checked_dir(project)
    target = project.joinpath(*CLIENTS[client], "jetpack-ui")
    for p in (target, target.parent, target.parent.parent, project / ".jetpack-ui-backups"):
        require(not p.is_symlink(), "symlink refused: " + str(p))
        require(not p.exists() or p.is_dir(), "non-directory path: " + str(p))
    return project, target

def installed_info(target):
    marker = target / MARKER
    require(marker.is_file() and not marker.is_symlink(), "unmanaged installation; back up and migrate manually")
    data = json.loads(marker.read_text(encoding="utf-8"))
    require(isinstance(data, dict) and set(data) == {"version", "files"}, "invalid install marker")
    require(isinstance(data["version"], str) and re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", data["version"]), "invalid installed version")
    require(data["files"] == inventory(target, installed=True), "installed files were changed; preserve and review manually")
    return data

def plan(project, client, source=ROOT / "jetpack-ui"):
    project, target = target_path(project, client)
    source = checked_dir(source)
    require(source != target and source not in target.parents and target not in source.parents, "source and target overlap")
    incoming = source_info(source)
    old = installed_info(target) if target.exists() else None
    if old is not None:
        require(tuple(map(int, incoming["version"].split("."))) >= tuple(map(int, old["version"].split("."))), "downgrade refused")
    status = "UNCHANGED" if old == incoming else "UPDATE_AVAILABLE" if old else "INSTALL_AVAILABLE"
    return {"status": status, "target": str(target), "version": incoming["version"],
            "installed_version": old["version"] if old else None, "file_count": len(incoming["files"]),
            "client": client}

def apply(project, client, source=ROOT / "jetpack-ui", update=False):
    result = plan(project, client, source)
    if result["status"] == "UNCHANGED":
        return result
    require(result["status"] != "UPDATE_AVAILABLE" or update, "existing install requires --update")
    project, target = target_path(project, client)
    source = checked_dir(source)
    incoming = source_info(source)
    old = installed_info(target) if target.exists() else None
    require((old is not None) == (result["status"] == "UPDATE_AVAILABLE"), "target changed during plan")
    require(incoming["version"] == result["version"], "source version changed during plan")
    if old is not None:
        require(tuple(map(int, incoming["version"].split("."))) >= tuple(map(int, old["version"].split("."))), "downgrade refused")
    target.parent.mkdir(parents=True, exist_ok=True)
    stage = Path(tempfile.mkdtemp(prefix=".jetpack-ui-stage-", dir=target.parent))
    backup = None
    try:
        for relative in incoming["files"]:
            out = stage / relative
            out.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(source / relative, out)
        require(inventory(stage) == incoming["files"], "source changed during copy")
        (stage / MARKER).write_text(json.dumps(incoming, indent=2, sort_keys=True) + "\n", encoding="utf-8")
        if old is not None:
            require(installed_info(target) == old, "target changed during copy")
            backups = project / ".jetpack-ui-backups"
            backups.mkdir(exist_ok=True)
            checked_dir(backups)
            backup = Path(tempfile.mkdtemp(prefix=client + "-", dir=backups)) / "jetpack-ui"
            target.rename(backup)
        try:
            require(not target.exists() and not target.is_symlink(), "target occupied during installation")
            stage.rename(target)
        except (OSError, ValueError):
            if backup and not target.exists() and not target.is_symlink():
                backup.rename(target)
            raise
    finally:
        if stage.exists():
            shutil.rmtree(stage)
    return dict(result, status="UPDATED" if old else "INSTALLED", backup=str(backup) if backup else None)

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("command", choices=("plan", "install"))
    p.add_argument("project", type=Path)
    p.add_argument("--client", default="codex", choices=tuple(CLIENTS))
    p.add_argument("--source", type=Path, default=ROOT / "jetpack-ui")
    p.add_argument("--update", action="store_true")
    a = p.parse_args()
    result = plan(a.project, a.client, a.source) if a.command == "plan" else apply(a.project, a.client, a.source, a.update)
    print(json.dumps(result, indent=2))

if __name__ == "__main__":
    try:
        main()
    except (ValueError, OSError, TypeError, KeyError) as exc:
        sys.exit("Error: " + str(exc))
