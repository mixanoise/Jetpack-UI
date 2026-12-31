#!/usr/bin/env python3
"""Flag text bounds outside the viewport in local Compose Preview component trees."""
import argparse
import json
import math
import sys
from pathlib import Path

# Also support a standalone file import by the audit fixtures.
if str(Path(__file__).resolve().parent) not in sys.path:
    sys.path.insert(0, str(Path(__file__).resolve().parent))
from strict_json import load as read_json


def text_bounds(tree):
    """Return geometry for review. Scrolling, clipping and visibility need human checks."""
    w, h, roots = tree["width"], tree["height"], tree["components"]
    if not (type(w) is int and type(h) is int and min(w, h) > 0 and isinstance(roots, list)):
        raise ValueError("expected positive width, height and a list of components")
    pending = list(reversed(roots))
    seen = set()
    issues = []
    while pending:
        node = pending.pop()
        if not isinstance(node, dict) or not isinstance(node.get("children", []), list):
            raise ValueError("malformed component hierarchy")
        pending.extend(reversed(node.get("children", [])))
        if node.get("name") not in ("BasicText", "Text"):
            continue
        box = node["bounds"]
        rect = tuple(box[k] for k in ("left", "top", "right", "bottom"))
        if any(type(x) not in (int, float) or (type(x) is float and not math.isfinite(x)) for x in rect):
            raise ValueError("expected finite numeric bounds")
        x, y, r, b = rect
        if rect in seen:
            continue
        seen.add(rect)
        if x < 0 or y < 0 or r > w or b > h or r <= x or b <= y:
            issues.append({"bounds": rect, "source": node.get("sourceLocation", {})})
    return {"viewport": [w, h], "textRegions": len(seen), "outsideOrEmpty": issues,
            "review": "NO_TEXT_BOUNDS" if not seen else ("CHECK" if issues else "IN_BOUNDS")}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("trees", nargs="+", type=Path)
    paths = parser.parse_args().trees
    for path in paths:
        try:
            tree = read_json(path)
            print(json.dumps({"file": path.name, **text_bounds(tree)}))
        except (OSError, ValueError, TypeError, KeyError, AttributeError) as error:
            sys.exit(f"Cannot inspect {path.name}: {error}")


if __name__ == "__main__":
    main()
