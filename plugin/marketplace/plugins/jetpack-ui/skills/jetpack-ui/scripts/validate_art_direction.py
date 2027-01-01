#!/usr/bin/env python3
"""Validate a design-direction plan, never its visual or runtime quality."""
import argparse
import json
import sys
from pathlib import Path

# Also support a standalone file import by the audit fixtures.
if str(Path(__file__).resolve().parent) not in sys.path:
    sys.path.insert(0, str(Path(__file__).resolve().parent))
from strict_json import load as read_json

from contextlib import contextmanager
from contextvars import ContextVar
from find_patterns import load_catalog
from generate_theme import token_roles

ROOT = Path(__file__).resolve().parents[1]
DOMAINS = {"composition", "color", "type", "surface", "motion"}
IDS = {"swiss", "bauhaus", "editorial", "japanese-minimal", "neo-brutalism",
       "functionalism", "organic", "luxury", "industrial", "retro-futurism",
       "experimental", "contemporary"}

def require(condition, message):
    if not condition:
        raise ValueError(message)

def fields(value, names, label):
    require(isinstance(value, dict) and set(value) == set(names), f"{label}: wrong fields")

def nonempty(value, label):
    require(isinstance(value, str) and bool(value.strip()), f"{label}: expected nonempty text")

def texts(value, low, high, label):
    require(isinstance(value, list) and low <= len(value) <= high, f"{label}: invalid count")
    for item in value:
        nonempty(item, label)
    require(len(set(value)) == len(value), f"{label}: duplicate entries")

def load_directions():
    rows = read_json((ROOT / "art-direction/directions.json"))
    require(isinstance(rows, list) and len(rows) == 12, "expected 12 directions")
    found = set()
    for row in rows:
        fields(row, {"id", "title", "tags", "composition", "color", "type",
                     "surface", "motion", "fit", "risk"}, "direction")
        for key in set(row) - {"tags"}:
            nonempty(row[key], key)
        texts(row["tags"], 1, 8, "tags")
        require(row["id"] in IDS and row["id"] not in found, "invalid or duplicate direction")
        found.add(row["id"])
    require(found == IDS, "direction coverage")
    return found

_library = ContextVar("jetpack_ui_library", default=None)


def pattern_ids():
    active = _library.get()
    return active[1] if active is not None else frozenset(row["id"] for row in load_catalog())


@contextmanager
def library_snapshot():
    """Share validated data for one batch. Never retain project inputs between checks."""
    if _library.get() is not None:
        yield
        return
    token = _library.set((frozenset(load_directions()), pattern_ids()))
    try:
        yield
    finally:
        _library.reset(token)


def validate(plan):
    active = _library.get()
    directions = active[0] if active is not None else load_directions()
    fields(plan, {"version", "scope", "job", "assumptions", "attributes", "exclusions",
                  "primary", "supporting", "decisions", "signature", "patterns", "verification"}, "plan")
    require(plan["version"] == "1.0", "unsupported version")
    require(plan["scope"] in ("new", "redesign", "faithful"), "invalid scope")
    nonempty(plan["job"], "job")
    texts(plan["assumptions"], 0, 20, "assumptions")
    texts(plan["attributes"], 3, 3, "attributes")
    texts(plan["exclusions"], 2, 2, "exclusions")
    texts(plan["signature"], 3, 5, "signature")
    primary = plan["primary"]
    require(isinstance(primary, str) and primary in directions, "unknown primary")
    owners = dict.fromkeys(DOMAINS, primary)
    support = plan["supporting"]
    if support is not None:
        require(plan["scope"] != "faithful", "faithful references cannot introduce a blend")
        fields(support, {"id", "domains", "reason"}, "supporting")
        require(isinstance(support["id"], str) and support["id"] in directions and
                support["id"] != primary, "invalid supporting direction")
        texts(support["domains"], 1, 2, "supporting domains")
        require(set(support["domains"]) <= DOMAINS, "unknown supporting domain")
        nonempty(support["reason"], "supporting reason")
        for domain in support["domains"]:
            owners[domain] = support["id"]
    fields(plan["decisions"], DOMAINS, "decisions")
    for domain, decision in plan["decisions"].items():
        fields(decision, {"owner", "decision", "token_roles"}, domain)
        require(decision["owner"] == owners[domain], f"{domain}: conflicting owner")
        nonempty(decision["decision"], domain)
        texts(decision["token_roles"], 1, 12, "token roles")
        require(set(decision["token_roles"]) <= token_roles(), f"{domain}: unknown token role")
    catalogue = pattern_ids()
    patterns = plan["patterns"]
    require(isinstance(patterns, list) and len(patterns) <= 6, "at most six selected patterns")
    seen = set()
    for item in patterns:
        fields(item, {"id", "adaptation"}, "pattern")
        pid = item["id"]
        require(isinstance(pid, str) and pid in catalogue and pid not in seen,
                "unknown or duplicate pattern ID")
        seen.add(pid)
        nonempty(item["adaptation"], "pattern adaptation")
    verification = plan["verification"]
    fields(verification, {"status", "required_checks"}, "verification")
    require(verification["status"] == "NOT_RUN", "planning contract cannot certify completed checks")
    texts(verification["required_checks"], 1, 20, "required checks")
    return {"status": "CONTRACT_VALID", "direction_count": len(directions),
            "pattern_count": len(seen), "visual_validation": "NOT_RUN",
            "android_validation": "NOT_RUN"}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("contract", type=Path)
    args = parser.parse_args()
    print(json.dumps(validate(read_json(args.contract)), indent=2))

if __name__ == "__main__":
    try:
        main()
    except (ValueError, TypeError, KeyError, OSError) as exc:
        sys.exit(f"Error: {exc}")
