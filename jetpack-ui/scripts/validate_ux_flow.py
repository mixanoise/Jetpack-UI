#!/usr/bin/env python3
"""Validate a finite UX task graph using only the Python standard library."""
import argparse
import json
import re
import sys
from pathlib import Path

# Also support a standalone file import by the audit fixtures.
if str(Path(__file__).resolve().parent) not in sys.path:
    sys.path.insert(0, str(Path(__file__).resolve().parent))
from strict_json import load as read_json

ID = re.compile(r"[a-z][a-z0-9_]*\Z")
KINDS = {"screen", "overlay", "success", "exit"}
TERMINAL = {"success", "exit"}

def valid_id(value):
    return isinstance(value, str) and ID.fullmatch(value) is not None

def nonempty(value):
    return isinstance(value, str) and bool(value.strip())

def reachable(seeds, edges):
    seen = set(seeds)
    stack = list(seen)
    while stack:
        for target in edges[stack.pop()]:
            if target not in seen:
                seen.add(target)
                stack.append(target)
    return seen

def validate(data):
    if not isinstance(data, dict) or set(data) != {"schema_version", "name", "entries", "states", "transitions"}:
        return ["Invalid top-level fields"]
    if type(data["schema_version"]) is not int or data["schema_version"] != 1 or not nonempty(data["name"]):
        return ["Invalid schema version or name"]
    entries, states, transitions = (data[k] for k in ("entries", "states", "transitions"))
    if not isinstance(entries, list) or not entries or not all(valid_id(e) for e in entries) or len(set(entries)) != len(entries):
        return ["Entries must be unique valid IDs"]
    if not isinstance(states, list) or not states or not isinstance(transitions, list):
        return ["States and transitions must be arrays; states must not be empty"]
    kinds = {}
    for s in states:
        if not isinstance(s, dict) or set(s) != {"id", "kind", "description"} or not valid_id(s["id"]) or not isinstance(s["kind"], str) or s["kind"] not in KINDS or not nonempty(s["description"]):
            return ["Invalid state definition"]
        if s["id"] in kinds:
            return [f"Duplicate state: {s['id']}"]
        kinds[s["id"]] = s["kind"]
    if any(e not in kinds for e in entries):
        return ["Unknown entry"]
    edges = {s: set() for s in kinds}
    reverse = {s: set() for s in kinds}
    events = set()
    errors = []
    for t in transitions:
        if not isinstance(t, dict) or set(t) != {"from", "event", "to"} or not all(valid_id(v) for v in t.values()):
            errors.append("Invalid transition definition")
            continue
        a, e, b = t["from"], t["event"], t["to"]
        if a not in kinds or b not in kinds:
            errors.append(f"Unknown transition endpoint: {a} -> {b}")
            continue
        if (a,e) in events:
            errors.append(f"Duplicate state/event: {a}/{e}")
        events.add((a,e))
        if kinds[a] in TERMINAL:
            errors.append(f"Terminal has outgoing transition: {a}")
        edges[a].add(b)
        reverse[b].add(a)
    if errors:
        return errors
    terminals = {s for s,k in kinds.items() if k in TERMINAL}
    successes = {s for s,k in kinds.items() if k == "success"}
    for s in sorted(set(kinds) - reachable(entries, edges)):
        errors.append(f"Unreachable state: {s}")
    for s in sorted(set(kinds) - reachable(terminals, reverse)):
        errors.append(f"No path to terminal: {s}")
    success_paths = reachable(successes, reverse)
    for e in sorted(set(entries) - success_paths):
        errors.append(f"Entry has no path to success: {e}")
    return errors

def unique_object(pairs):
    obj = {}
    for key, value in pairs:
        if key in obj:
            raise ValueError(f"Duplicate JSON field: {key}")
        obj[key] = value
    return obj

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("flow", type=Path)
    args = p.parse_args()
    try:
        data = read_json(args.flow)
        errors = validate(data)
    except (OSError, ValueError, RecursionError) as exc:
        errors = [str(exc)]
    if errors:
        for e in errors:
            print(f"FAIL: {e}", file=sys.stderr)
        return 1
    print(f"PASS: {len(data['states'])} states, {len(data['transitions'])} transitions, {len(data['entries'])} entries (structural checks only)")
    return 0

if __name__ == "__main__":
    sys.exit(main())
