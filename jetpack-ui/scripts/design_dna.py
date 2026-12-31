#!/usr/bin/env python3
"""Read-only product identity contract checks, not visual scoring."""
import argparse
import hashlib
import json
import re
import sys
from pathlib import Path

import generate_theme as theme
import validate_art_direction as art
from find_patterns import load_catalog

ROOT = Path(__file__).resolve().parents[1]
AXES = ("minimalism", "expressiveness", "geometry", "density", "contrast", "dynamism", "emotion", "asymmetry")
PROFILE_FIELDS = {"version", "product_id", "revision", "approval", "traits", "direction", "signature", "decisions", "patterns", "locked_roles", "rationale"}
SCREEN_FIELDS = {"version", "product_id", "dna_revision", "screen_id", "direction", "signature", "decisions", "patterns", "token_overrides", "exceptions", "verification"}

def require(ok, message):
    if not ok:
        raise ValueError(message)

def slug(v):
    require(isinstance(v, str) and re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", v), "invalid identifier")

def integer(v, low, high):
    require(type(v) is int and low <= v <= high, "invalid integer")

def token_roles():
    result = set()
    for category, roles in (("colors", theme.COLOR_ROLES), ("status", theme.EXT_ROLES),
                            ("typography", theme.TYPE_ROLES), ("spacing", theme.SPACING),
                            ("shapes", theme.SHAPES), ("elevation", theme.ELEVATION),
                            ("motion", theme.MOTION)):
        result.update(category + "." + role for role in roles)
    return result

def fingerprint(*docs):
    canonical = json.dumps(docs, sort_keys=True, separators=(",", ":"), ensure_ascii=False, allow_nan=False)
    return hashlib.sha256(canonical.encode("utf-8")).hexdigest()

def guidance(traits):
    rows = theme.load(ROOT / "design-dna/axes.json")
    require([r["id"] for r in rows] == list(AXES), "axis catalogue mismatch")
    result = {}
    for row in rows:
        n = traits[row["id"]]
        band = "low" if n <= 33 else "mid" if n <= 66 else "high"
        result[row["id"]] = {"value": n, "band": band, "guidance": row[band]}
    return result

def check_patterns(ids, limit):
    art.texts(ids, 0, limit, "pattern IDs")
    valid = {r["id"] for r in load_catalog()}
    require(set(ids) <= valid, "unknown pattern ID")

def validate(profile, contract, tokens):
    art.validate(contract)
    theme.validate(tokens)
    art.fields(profile, PROFILE_FIELDS, "DNA")
    require(profile["version"] == "1.0", "unsupported DNA version")
    slug(profile["product_id"])
    integer(profile["revision"], 1, 2**53-1)
    require(profile["approval"] in ("draft", "approved"), "invalid approval")
    art.fields(profile["traits"], AXES, "traits")
    for n in profile["traits"].values():
        integer(n, 0, 100)
    require(profile["direction"] == {k: contract[k] for k in ("primary", "supporting")}, "art direction mismatch")
    require(profile["signature"] == contract["signature"], "signature mismatch")
    require(profile["decisions"] == contract["decisions"], "domain decisions mismatch")
    check_patterns(profile["patterns"], 6)
    require(profile["patterns"] == [p["id"] for p in contract["patterns"]], "art pattern mismatch")
    roles = token_roles()
    art.texts(profile["locked_roles"], 1, 30, "locked roles")
    require(set(profile["locked_roles"]) <= roles, "unknown locked role")
    for decision in profile["decisions"].values():
        require(set(decision["token_roles"]) <= roles, "unknown decision token role")
    art.nonempty(profile["rationale"], "rationale")
    return {"status": "PROFILE_VALID", "approval": profile["approval"],
            "fingerprint_sha256": fingerprint(profile, contract, tokens),
            "guidance": guidance(profile["traits"]), "visual_validation": "NOT_RUN",
            "android_validation": "NOT_RUN"}

def compare(profile, screen, contract, tokens):
    checked = validate(profile, contract, tokens)
    art.fields(screen, SCREEN_FIELDS, "screen")
    require(screen["version"] == "1.0", "unsupported screen version")
    slug(screen["screen_id"])
    slug(screen["product_id"])
    integer(screen["dna_revision"], 1, 2**53-1)
    require(screen["verification"] == "NOT_RUN", "declaration cannot certify rendering")
    art.fields(screen["direction"], {"primary", "supporting"}, "screen direction")
    art.texts(screen["signature"], 3, 5, "screen signature")
    art.fields(screen["decisions"], art.DOMAINS, "screen decisions")
    check_patterns(screen["patterns"], 12)
    roles = token_roles()
    conflicts, review = [], []
    if screen["product_id"] != profile["product_id"] or screen["dna_revision"] != profile["revision"]:
        conflicts.append("product or revision mismatch")
    for key in ("direction", "signature"):
        if screen[key] != profile[key]:
            conflicts.append(key + " mismatch")
    exceptions = screen["exceptions"]
    require(isinstance(exceptions, list) and len(exceptions) <= 5, "invalid exceptions")
    mapped = {}
    for item in exceptions:
        art.fields(item, {"domain", "reason"}, "exception")
        domain = item["domain"]
        require(isinstance(domain, str) and domain in art.DOMAINS and domain not in mapped, "invalid exception domain")
        art.nonempty(item["reason"], "exception reason")
        mapped[domain] = item["reason"]
    changed = set()
    for domain in sorted(art.DOMAINS):
        decision = screen["decisions"][domain]
        art.fields(decision, {"owner", "decision", "token_roles"}, domain)
        art.nonempty(decision["decision"], domain)
        art.texts(decision["token_roles"], 1, 12, "screen roles")
        require(set(decision["token_roles"]) <= roles, "unknown screen token role")
        original = profile["decisions"][domain]
        if decision != original:
            changed.add(domain)
            if decision["owner"] != original["owner"]:
                conflicts.append(domain + ": owner changed")
            elif domain not in mapped:
                conflicts.append(domain + ": undocumented deviation")
            else:
                review.append(domain + ": " + mapped[domain])
    require(set(mapped) <= changed, "exception without changed decision")
    overrides = screen["token_overrides"]
    require(isinstance(overrides, dict) and set(overrides) <= roles, "unknown override role")
    for role in sorted(overrides):
        if role in profile["locked_roles"]:
            conflicts.append("locked token override: " + role)
        else:
            review.append("declared token override: " + role)
    if profile["approval"] != "approved":
        review.append("profile is draft")
    return {"status": "CONFLICT" if conflicts else "REVIEW_REQUIRED" if review else "MATCH",
            "conflicts": conflicts, "review": review, "fingerprint_sha256": checked["fingerprint_sha256"],
            "visual_validation": "NOT_RUN", "android_validation": "NOT_RUN"}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    for name in ("validate", "compare"):
        p = commands.add_parser(name)
        p.add_argument("profile", type=Path)
        if name == "compare":
            p.add_argument("screen", type=Path)
        p.add_argument("--art", type=Path, required=True)
        p.add_argument("--tokens", type=Path, required=True)
    args = parser.parse_args()
    profile, contract, tokens = (theme.load(p) for p in (args.profile, args.art, args.tokens))
    result = (validate(profile, contract, tokens) if args.command == "validate" else
              compare(profile, theme.load(args.screen), contract, tokens))
    print(json.dumps(result, indent=2, ensure_ascii=False))
    return 1 if result["status"] == "CONFLICT" else 0

if __name__ == "__main__":
    try:
        sys.exit(main())
    except (ValueError, TypeError, KeyError, OSError) as exc:
        sys.exit(f"Error: {exc}")
