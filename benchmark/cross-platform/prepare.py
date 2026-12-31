#!/usr/bin/env python3
"""Prepare isolated operator bundles for the paired six-task pilot."""
import argparse
import hashlib
import json
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BENCH = ROOT / "benchmark"
PILOT = ("T01", "T06", "T11", "T15", "T22", "T27")
IGNORED = shutil.ignore_patterns("__pycache__", "*.pyc", ".git", ".gradle", "build", "local.properties", ".idea", ".venv")

def tree_hash(root):
    h = hashlib.sha256()
    for path in sorted(root.rglob("*")):
        rel = path.relative_to(root)
        if any(part in {".git", "__pycache__", ".gradle", "build", ".idea", ".venv"} for part in rel.parts) or path.name == "local.properties" or path.suffix == ".pyc":
            continue
        if path.is_symlink():
            raise ValueError("symlinks not allowed: " + str(rel))
        if path.is_file():
            h.update(rel.as_posix().encode() + b"\0" + hashlib.sha256(path.read_bytes()).digest())
    return h.hexdigest()

def prepare(destination, model, client, mode, environment, seed=2026):
    destination = destination.resolve()
    if destination == ROOT or ROOT in destination.parents:
        raise ValueError("choose an output directory outside the repository")
    if mode not in {"native", "prompt"}:
        raise ValueError("unknown activation mode")
    if not all(isinstance(v, str) and v.strip() for v in (model, client, environment)):
        raise ValueError("model, client and environment are required")
    destination.mkdir(parents=True, exist_ok=False)
    skill = ROOT / "jetpack-ui"
    starter = BENCH / "starter"
    fallback = skill / "adapters" / "UNIVERSAL-PROMPT.md"
    metadata = {
        "model": model, "client": client, "mode": mode, "environment": environment,
        "starter_sha256_tree": tree_hash(starter),
        "skill_sha256_tree": tree_hash(skill),
        "fallback_sha256": hashlib.sha256(fallback.read_bytes()).hexdigest(),
        "fixtures_sha256_tree": tree_hash(BENCH / "fixtures"),
        "tasks_sha256_tree": tree_hash(BENCH / "tasks"),
        "manifest_sha256": hashlib.sha256((BENCH / "tasks.json").read_bytes()).hexdigest(),
        "status": "PREPARED_NOT_RUN",
    }
    result = subprocess.run(["git", "-C", str(ROOT), "rev-parse", "HEAD"], capture_output=True, text=True)
    metadata["source_commit"] = result.stdout.strip() if result.returncode == 0 else None
    result = subprocess.run(["git", "-C", str(ROOT), "status", "--porcelain"], capture_output=True, text=True)
    metadata["source_clean"] = not bool(result.stdout.strip()) if result.returncode == 0 else None
    plan = destination / "plan"
    subprocess.run([sys.executable, str(BENCH / "scripts" / "benchmark.py"), "init", str(plan),
                    "--model", model, "--environment", json.dumps(metadata, sort_keys=True),
                    "--seed", str(seed), "--tasks", *PILOT], check=True)
    key = json.loads((plan / "private" / "key.json").read_text(encoding="utf-8"))
    (plan / "private" / "environment.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
    for run in key["runs"]:
        rid, tid = run["run_id"], run["task_id"]
        folder = destination / "runs" / rid
        folder.mkdir(parents=True)
        source = (BENCH / "tasks" / (tid + ".md")).read_text(encoding="utf-8")
        prompt = (plan / "prompts" / (tid + ".md")).read_text(encoding="utf-8")
        for name in sorted(set(re.findall(r"\.\./fixtures/([A-Za-z0-9_-]+\.png)", source))):
            (folder / "fixtures").mkdir(exist_ok=True)
            shutil.copy2(BENCH / "fixtures" / name, folder / "fixtures" / name)
            prompt = prompt.replace("../fixtures/" + name, "fixtures/" + name)
        (folder / "TASK.md").write_text(prompt, encoding="utf-8")
        if tid != "T27":
            shutil.copytree(starter, folder / "android", ignore=IGNORED)
        if run["arm"] == "skill":
            if mode == "native":
                shutil.copytree(skill, folder / "jetpack-ui", ignore=IGNORED)
            else:
                shutil.copy2(fallback, folder / "ACTIVATION.md")
    return metadata

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("destination", type=Path)
    parser.add_argument("--model", required=True)
    parser.add_argument("--client", required=True)
    parser.add_argument("--mode", choices=("native", "prompt"), required=True)
    parser.add_argument("--environment", required=True)
    parser.add_argument("--seed", type=int, default=2026)
    args = parser.parse_args()
    print(json.dumps(prepare(**vars(args)), indent=2))

if __name__ == "__main__":
    main()
