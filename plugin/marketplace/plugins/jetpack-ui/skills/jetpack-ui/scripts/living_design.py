#!/usr/bin/env python3
"""Project-owned design context; explicit initialization/recording, read-only review."""
import argparse
import hashlib
import json
import re
import sys
from pathlib import Path, PurePosixPath

import design_dna as dna
from generate_theme import load
from validate_art_direction import fields, nonempty, texts, require, library_snapshot

DOCS = ("DESIGN-SYSTEM.md", "COMPONENTS.md", "PATTERNS.md", "DESIGN-DECISIONS.md")
INPUTS = ("DESIGN-DNA.json", "ART-DIRECTION.json", "TOKENS.json")
HASH = re.compile(r"[0-9a-f]{64}")
REV = re.compile(r"([0-9]{8})\.json")

def directory(path):
    require(path.is_dir() and not path.is_symlink(), "expected non-symlink directory: " + str(path))
    return path

def safe_file(root, relative):
    require(isinstance(relative, str) and bool(relative) and "\\" not in relative and ":" not in relative, "invalid relative path")
    p = PurePosixPath(relative)
    require(not p.is_absolute() and p.as_posix() == relative and all(x not in (".", "..") for x in p.parts), "unsafe path: " + relative)
    path = root
    for part in p.parts:
        path = path / part
        require(not path.is_symlink(), "symlink not allowed: " + relative)
    require(path.is_file(), "missing file: " + relative)
    return path

def digest(path):
    h = hashlib.sha256()
    with path.open("rb") as file:
        for chunk in iter(lambda: file.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()

def new_json(path, data):
    with path.open("x", encoding="utf-8", newline="\n") as file:
        json.dump(data, file, indent=2, ensure_ascii=False, allow_nan=False)
        file.write("\n")

def new_text(path, content):
    with path.open("x", encoding="utf-8", newline="\n") as file:
        file.write(content)

def root_design(project):
    return directory(directory(Path(project)) / "design")

def current(root):
    docs = [load(safe_file(root, name)) for name in INPUTS]
    profile, art, tokens = docs
    validated = dna.validate(profile, art, tokens)
    require(profile["revision"] <= 99999999, "revision exceeds registry range")
    return profile, art, tokens, validated["fingerprint_sha256"]

def revision_entry(profile, art, tokens, previous, reason):
    nonempty(reason, "revision reason")
    return {"version": "1.0", "revision": profile["revision"],
            "previous_fingerprint": previous, "fingerprint": dna.fingerprint(profile, art, tokens),
            "reason": reason, "profile": profile, "art": art, "tokens": tokens}

@library_snapshot()
def history(root):
    folder = directory(root / "REVISIONS")
    entries = []
    previous = None
    for path in sorted(folder.iterdir()):
        match = REV.fullmatch(path.name)
        require(match is not None and path.is_file() and not path.is_symlink(), "invalid revision history entry")
        entry = load(path)
        fields(entry, {"version", "revision", "previous_fingerprint", "fingerprint", "reason", "profile", "art", "tokens"}, "revision")
        require(entry["version"] == "1.0" and type(entry["revision"]) is int, "invalid revision entry")
        require(entry["revision"] == int(match.group(1)) == entry["profile"]["revision"], "revision mismatch")
        nonempty(entry["reason"], "revision reason")
        actual = dna.validate(entry["profile"], entry["art"], entry["tokens"])["fingerprint_sha256"]
        require(actual == entry["fingerprint"], "revision fingerprint mismatch")
        require(entry["previous_fingerprint"] == (previous["fingerprint"] if previous else None), "broken revision chain")
        if previous is None:
            require(entry["revision"] == 1, "history must start at revision 1")
        if previous:
            require(entry["revision"] == previous["revision"] + 1, "revision gap")
            require(entry["profile"]["product_id"] == previous["profile"]["product_id"], "product ID changed")
        entries.append(entry)
        previous = entry
    require(bool(entries), "no recorded revision")
    return entries

@library_snapshot()
def initialize(project, profile, art, tokens):
    project = directory(Path(project))
    dna.validate(profile, art, tokens)
    require(profile["revision"] == 1, "initialize with revision 1")
    root = project / "design"
    # mkdir fails if any existing directory, file, or symlink occupies design/.
    root.mkdir()
    (root / "SCREENS").mkdir()
    (root / "VISUAL-BASELINES").mkdir()
    (root / "REVISIONS").mkdir()
    for name, value in zip(INPUTS, (profile, art, tokens)):
        new_json(root / name, value)
    new_json(root / "REVISIONS/00000001.json", revision_entry(profile, art, tokens, None, "Initial imported identity; approval as supplied, not authenticated."))
    new_json(root / "SCREEN-REGISTRY.json", {"version": "1.0", "product_id": profile["product_id"], "screens": []})
    new_text(root / "DESIGN-SYSTEM.md", "# Design system\n\nRecord actual theme entry points, semantic role mapping, state variants and platform constraints here. No generated implementation is implied.\n")
    new_text(root / "COMPONENTS.md", "# Components\n\nRecord existing component API, source path, states and reuse rules. Do not invent implementations.\n")
    new_text(root / "PATTERNS.md", "# Patterns\n\nRecord product-specific pattern choices, adaptations and known exceptions.\n")
    new_text(root / "DESIGN-DECISIONS.md", "# Design decisions\n\nRecord revision, decision, rationale, impact, owner approval and evidence. Initial import is not new approval.\n")
    new_text(root / "VISUAL-BASELINES/README.md", "# Visual baselines\n\nStore only actual equivalent device captures with registry metadata and hashes. No synthetic screenshot is treated as a baseline.\n")
    return {"status": "INITIALIZED", "directory": str(root), "approval": profile["approval"], "screens": 0}

def locked_values(profile, tokens):
    result = {}
    for role in profile["locked_roles"]:
        category, name = role.split(".")
        result[role] = ({mode: tokens["colors"][mode][name] for mode in ("light", "dark")}
                        if category in ("colors", "status") else tokens[category][name])
    return result

@library_snapshot()
def revision_plan(project):
    root = root_design(project)
    profile, art, tokens, fp = current(root)
    last = history(root)[-1]
    require(profile["product_id"] == last["profile"]["product_id"], "product ID changed")
    old_values = locked_values(last["profile"], last["tokens"])
    changed = []
    for role, old in old_values.items():
        category, name = role.split(".")
        now = ({mode: tokens["colors"][mode][name] for mode in ("light", "dark")}
               if category in ("colors", "status") else tokens[category][name])
        if old != now or role not in profile["locked_roles"]:
            changed.append(role)
    status = "UNCHANGED" if fp == last["fingerprint"] else "READY_TO_RECORD" if profile["revision"] == last["revision"] + 1 else "CONFLICT"
    return {"status": status, "recorded_revision": last["revision"], "current_revision": profile["revision"],
            "fingerprint": fp, "changed_or_unlocked_roles": sorted(changed),
            "approval": profile["approval"], "approval_authenticated": False}

@library_snapshot()
def record(project, reason):
    root = root_design(project)
    nonempty(reason, "decision reference and reason")
    plan = revision_plan(project)
    require(plan["status"] == "READY_TO_RECORD", "recording requires exactly next revision with valid current inputs")
    profile, art, tokens, fp = current(root)
    last = history(root)[-1]
    require(fp == plan["fingerprint"] and profile["revision"] == last["revision"] + 1, "inputs changed during review")
    entry = revision_entry(profile, art, tokens, last["fingerprint"], reason)
    new_json(root / "REVISIONS" / f"{profile['revision']:08d}.json", entry)
    return {"status": "RECORDED", "revision": profile["revision"], "fingerprint": fp,
            "approval_authenticated": False, "note": "Review and migrate screen declarations/baselines separately."}

@library_snapshot()
def check(project):
    root = root_design(project)
    profile, art, tokens, fp = current(root)
    last = history(root)[-1]
    for name in DOCS:
        require(bool(safe_file(root, name).read_text(encoding="utf-8").strip()), "empty documentation: " + name)
    directory(root / "SCREENS")
    directory(root / "VISUAL-BASELINES")
    registry = load(safe_file(root, "SCREEN-REGISTRY.json"))
    fields(registry, {"version", "product_id", "screens"}, "screen registry")
    require(registry["version"] == "1.0" and registry["product_id"] == profile["product_id"], "registry identity mismatch")
    require(isinstance(registry["screens"], list), "screens must be list")
    conflicts, review, results, seen, baseline_paths = [], [], [], set(), set()
    if fp != last["fingerprint"]:
        conflicts.append("Current identity/tokens differ from last recorded revision")
    if profile["approval"] != "approved":
        review.append("Identity is draft")
    if not registry["screens"]:
        review.append("No registered screens")
    for row in registry["screens"]:
        fields(row, {"id", "declaration", "baselines"}, "screen entry")
        sid = row["id"]
        dna.slug(sid)
        require(sid not in seen, "duplicate screen ID")
        seen.add(sid)
        require(row["declaration"] == f"SCREENS/{sid}.json", "unexpected declaration path")
        declaration = load(safe_file(root, row["declaration"]))
        require(declaration["screen_id"] == sid, "declaration screen ID mismatch")
        result = dna.compare(profile, declaration, art, tokens)
        conflicts.extend(sid + ": " + message for message in result["conflicts"])
        review.extend(sid + ": " + message for message in result["review"])
        require(isinstance(row["baselines"], list), "baselines must be list")
        if not row["baselines"]:
            review.append(sid + ": no visual baselines")
        for baseline in row["baselines"]:
            fields(baseline, {"path", "sha256", "identity_fingerprint", "capture_context"}, "baseline")
            p = baseline["path"]
            require(isinstance(p, str) and p.startswith(f"VISUAL-BASELINES/{sid}/") and p.endswith(".png") and p not in baseline_paths, "invalid or duplicate baseline path")
            baseline_paths.add(p)
            for key in ("sha256", "identity_fingerprint"):
                require(isinstance(baseline[key], str) and HASH.fullmatch(baseline[key]), "invalid baseline hash")
            texts(baseline["capture_context"], 1, 20, "capture context")
            image = safe_file(root, p)
            with image.open("rb") as f:
                require(f.read(8) == b"\x89PNG\r\n\x1a\n", "baseline lacks PNG signature")
            if digest(image) != baseline["sha256"]:
                conflicts.append(sid + ": baseline bytes changed: " + p)
            if baseline["identity_fingerprint"] != fp:
                review.append(sid + ": stale baseline identity: " + p)
        results.append({"id": sid, "declaration_status": result["status"], "baseline_count": len(row["baselines"])})
    declared = {row["declaration"] for row in registry["screens"]}
    for p in (root / "SCREENS").iterdir():
        if p.is_symlink() or not p.is_file() or p.relative_to(root).as_posix() not in declared:
            conflicts.append("Unregistered or unexpected screen file: " + p.name)
    return {"status": "CONFLICT" if conflicts else "REVIEW_REQUIRED" if review else "CONTEXT_MATCH",
            "product_id": profile["product_id"], "revision": profile["revision"],
            "fingerprint": fp, "screens": results, "conflicts": conflicts, "review": review,
            "visual_validation": "NOT_RUN", "android_validation": "NOT_RUN", "approval_authenticated": False}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    sub = p.add_subparsers(dest="command", required=True)
    for name in ("init", "check", "plan", "record"):
        c = sub.add_parser(name)
        c.add_argument("project", type=Path)
        if name == "init":
            for arg in ("profile", "art", "tokens"):
                c.add_argument("--" + arg, type=Path, required=True)
        if name == "record":
            c.add_argument("--reason", required=True)
    a = p.parse_args()
    if a.command == "init":
        result = initialize(a.project, load(a.profile), load(a.art), load(a.tokens))
    elif a.command == "check":
        result = check(a.project)
    elif a.command == "plan":
        result = revision_plan(a.project)
    else:
        result = record(a.project, a.reason)
    print(json.dumps(result, indent=2, ensure_ascii=True))
    return 1 if result["status"] == "CONFLICT" else 2 if result["status"] == "REVIEW_REQUIRED" else 0

if __name__ == "__main__":
    try:
        sys.exit(main())
    except (ValueError, OSError, TypeError, KeyError) as exc:
        sys.exit(f"Error: {exc}")
