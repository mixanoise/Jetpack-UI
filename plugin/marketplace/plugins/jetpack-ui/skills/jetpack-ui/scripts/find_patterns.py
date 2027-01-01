#!/usr/bin/env python3
"""Deterministic local lookup of native Compose pattern specifications."""
import argparse
import json
import re
import sys
from pathlib import Path

# Also support a standalone file import by the audit fixtures.
if str(Path(__file__).resolve().parent) not in sys.path:
    sys.path.insert(0, str(Path(__file__).resolve().parent))
from strict_json import load as read_json

ROOT = Path(__file__).resolve().parents[1]
CATEGORIES = {
    "screens": ("SCR", 100), "layouts": ("LAY", 50),
    "components": ("CMP", 100), "interactions": ("INT", 40),
    "motion": ("MOT", 30), "navigation": ("NAV", 20), "data": ("DAT", 30),
}
FIELDS = {"id", "title", "tags", "recipe", "avoid", "verify"}

def words(value):
    return set(re.findall(r"[\w]+", value.casefold()))

def load_catalog(root=ROOT / "patterns", *, reader=read_json):
    catalog = []
    ids = set()
    for category, (prefix, count) in CATEGORIES.items():
        path = root / (category + ".json")
        rows = reader(path)
        if not isinstance(rows, list) or len(rows) != count:
            raise ValueError(f"{category}: expected {count} records")
        titles = set()
        for i, row in enumerate(rows, 1):
            if not isinstance(row, dict) or set(row) != FIELDS:
                raise ValueError(f"{category}: invalid fields at row {i}")
            rid = f"{prefix}-{i:03d}"
            if row["id"] != rid or rid in ids:
                raise ValueError(f"{category}: invalid or duplicate ID {row['id']}")
            for field in FIELDS - {"tags"}:
                if not isinstance(row[field], str) or not row[field].strip():
                    raise ValueError(f"{rid}: empty {field}")
            title = row["title"].casefold().strip()
            if title in titles:
                raise ValueError(f"{rid}: duplicate category title")
            tags = row["tags"]
            if (not isinstance(tags, list) or not tags or
                    any(not isinstance(tag, str) or not re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", tag) for tag in tags)
                    or len(set(tags)) != len(tags)):
                raise ValueError(f"{rid}: invalid tags")
            titles.add(title)
            ids.add(rid)
            catalog.append(dict(row, category=category))
    return catalog

def search_terms(row):
    return (words(row["title"]), words(" ".join(row["tags"])),
            words(" ".join(row[k] for k in ("recipe", "avoid", "verify"))))


def search(catalog, query="", category=None, tags=(), pattern_id=None, limit=6, *, index=None):
    if category is not None and category not in CATEGORIES:
        raise ValueError("unknown category")
    if type(limit) is not int or not 1 <= limit <= 30:
        raise ValueError("limit must be 1..30")
    terms = words(query)
    requested = {tag.casefold() for tag in tags}
    matches = []
    for row in catalog:
        if category and row["category"] != category:
            continue
        if pattern_id and row["id"] != pattern_id.upper():
            continue
        if not requested.issubset(row["tags"]):
            continue
        title, tag_words, detail = index[row["id"]] if index is not None else search_terms(row)
        score = 5 * len(terms & title) + 3 * len(terms & tag_words) + len(terms & detail)
        if terms and not score:
            continue
        matches.append((score, row["id"], row))
    matches.sort(key=lambda item: (-item[0], item[1]))
    return [row for _, _, row in matches[:limit]]

def study(catalog, direction, pattern_ids):
    """Return selected records only, with no automatic style or layout choice."""
    if not pattern_ids:
        raise ValueError("--study requires a direction ID and one or more pattern IDs")
    path = ROOT / "art-direction" / "directions.json"
    directions = {item["id"]: item for item in read_json(path)}
    key = direction.casefold()
    if key not in directions:
        raise ValueError(f"unknown direction: {direction}")
    by_id = {row["id"]: row for row in catalog}
    ids = [value.upper() for value in pattern_ids]
    for item in ids:
        if item not in by_id:
            raise ValueError(f"unknown pattern: {item}")
    return {"direction": directions[key], "patterns": [by_id[item] for item in ids]}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--query", default="")
    parser.add_argument("--category", choices=tuple(CATEGORIES))
    parser.add_argument("--tag", action="append", default=[])
    parser.add_argument("--id", dest="pattern_id")
    parser.add_argument("--limit", type=int, default=6)
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--study", nargs="+", metavar="ID",
                        help="direction ID followed by one or more exact pattern IDs")
    args = parser.parse_args()
    catalog = load_catalog()
    if args.study:
        if args.check or args.query or args.category or args.tag or args.pattern_id or args.limit != 6:
            parser.error("--study is a separate lookup, use only direction and pattern IDs")
        print(json.dumps(study(catalog, args.study[0], args.study[1:]), indent=2))
    elif args.check:
        print(json.dumps({"status": "PASS", "count": len(catalog),
                          "categories": {k: v[1] for k, v in CATEGORIES.items()}}, indent=2))
    else:
        print(json.dumps(search(catalog, args.query, args.category, args.tag,
                                args.pattern_id, args.limit), indent=2, ensure_ascii=False))

if __name__ == "__main__":
    try:
        main()
    except (ValueError, OSError, KeyError, TypeError) as exc:
        sys.exit(f"Error: {exc}")
