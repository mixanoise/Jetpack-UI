"""Share one verified, content-keyed skill catalogue between in-process MCP lookups."""

import math
import sys
from functools import lru_cache
from pathlib import Path

SKILL = Path(__file__).resolve().parents[1] / "skills" / "jetpack-ui"
PATTERNS = SKILL / "patterns"

# The same scripts are also standalone CLIs. Import only the packaged modules,
# and never add the caller's project to the module search path.
sys.path.insert(0, str(SKILL / "scripts"))
try:
    import find_patterns as library
    import product_options as product
    from strict_json import loads
finally:
    sys.path.pop(0)


@lru_cache(maxsize=1)
def _index(files):
    raw = dict(files)

    def read(path):
        return loads(raw[path.name].decode("utf-8-sig"))

    rows = library.load_catalog(reader=read)
    by_id = {row["id"]: row for row in rows}
    tokens = {key: library.search_terms(row) for key, row in by_id.items()}
    return by_id, tokens


def _catalog():
    # Seven small files. Cache the exact bytes validated below, so an in-place
    # edit with preserved size and timestamps cannot silently reuse stale data.
    return _index(
        tuple(
            (name + ".json", (PATTERNS / (name + ".json")).read_bytes())
            for name in library.CATEGORIES
        )
    )


def find_patterns(args):
    query = args.get("query")
    category = args.get("category")
    limit = args.get("limit", 6)
    if not isinstance(query, str) or not query.strip() or "\0" in query:
        raise ValueError("query must be a non-empty string")
    if type(limit) is not int or not 1 <= limit <= 30:
        raise ValueError("limit must be from 1 to 30")
    if category is not None and (
        not isinstance(category, str) or category not in library.CATEGORIES
    ):
        raise ValueError("unknown pattern category")
    by_id, tokens = _catalog()
    matches = library.search(by_id.values(), query, category, limit=limit, index=tokens)
    # Results can be mutated by callers. Tags are the only nested mutable field.
    return {
        "exit_code": 0,
        "result": [{**row, "tags": list(row["tags"])} for row in matches],
    }


def product_options(args):
    jobs = args.get("jobs")
    facts = args.get("facts", [])
    read_only = args.get("read_only", True)
    if (
        not isinstance(jobs, list)
        or not jobs
        or any(not isinstance(j, str) or j not in product.TASKS for j in jobs)
    ):
        raise ValueError("jobs must contain one or more supported product jobs")
    if not isinstance(facts, list) or any(
        not isinstance(f, str) or f not in product.FACTS for f in facts
    ):
        raise ValueError("facts contains an unsupported product fact")
    if type(read_only) is not bool:
        raise ValueError("read_only must be a boolean")
    scale = args.get("font_scale", 1.0)
    if scale is None:
        scale = 1.0
    try:
        if type(scale) not in (int, float) or not math.isfinite(scale) or scale <= 0:
            raise ValueError("font_scale must be a positive number")
    except OverflowError:
        raise ValueError("font_scale must be a positive number") from None
    by_id, _ = _catalog()
    result = product.options(
        jobs,
        facts,
        read_only,
        width=args.get("width_dp"),
        height=args.get("height_dp"),
        font_scale=float(scale),
        by_id=by_id,
    )
    return {"exit_code": 0, "result": result}
