"""Read a local project and return a small, task-specific Compose brief."""

import json
import math
import re
from collections import Counter

import skill_guide
import task_guidance
from inspect_project import inspect_project

PRODUCT_JOBS = (
    "choose",
    "configure",
    "control",
    "edit",
    "monitor",
    "read",
    "review",
    "schedule",
    "triage",
)
PRODUCT_FACTS = (
    "binary",
    "canvas",
    "compare",
    "dates",
    "dense",
    "editable",
    "filter",
    "goal",
    "independent-scroll",
    "inspect",
    "inspect-in-place",
    "intervals",
    "multiple-objects",
    "paired-values",
    "photo",
    "price",
    "quantity",
    "range",
    "series",
)
MAX_QUERY = 1024
PREPARE = {
    "name": "prepare",
    "title": "Подготовка",
    "description": (
        "Project scan, patterns and inline task guidance. Include intent in query. "
        "Use this guidance directly. Skip manuals unless a detail is missing."
    ),
    "annotations": {"readOnlyHint": True, "openWorldHint": False},
    "inputSchema": {
        "type": "object",
        "required": ["project_path", "query"],
        "additionalProperties": False,
        "properties": {
            "project_path": {
                "type": "string",
                "description": "Absolute folder or .kt",
            },
            "query": {
                "type": "string",
                "description": "Action + target in 3-12 words. Example: audit checkout for clipped text.",
                "minLength": 1,
                "maxLength": MAX_QUERY,
            },
            "jobs": {
                "type": "array",
                "minItems": 1,
                "default": ["review"],
                "items": {"type": "string", "enum": list(PRODUCT_JOBS)},
            },
            "facts": {
                "type": "array",
                "items": {"type": "string", "enum": list(PRODUCT_FACTS)},
            },
            "width_dp": {"type": "integer", "minimum": 1},
            "height_dp": {"type": "integer", "minimum": 1},
            "font_scale": {"type": "number", "exclusiveMinimum": 0},
        },
    },
}


def options_for(args):
    if args.keys() - PREPARE["inputSchema"]["properties"].keys():
        raise ValueError("Unknown prepare argument")
    query = args.get("query")
    if (
        not isinstance(query, str)
        or not query.strip()
        or len(query) > MAX_QUERY
        or "\0" in query
    ):
        raise ValueError(f"Use a short task phrase up to {MAX_QUERY} characters")
    jobs = args.get("jobs", ["review"])
    facts = args.get("facts", [])
    if (
        not isinstance(jobs, list)
        or not jobs
        or any(j not in PRODUCT_JOBS for j in jobs)
    ):
        raise ValueError("Expected supported product jobs")
    if not isinstance(facts, list) or any(f not in PRODUCT_FACTS for f in facts):
        raise ValueError("Expected supported product facts")
    # read_only controls the *catalogue* of allowed interactions. Both scripts
    # only read bundled definitions, even when the screen is an editor.
    options = {
        "jobs": list(dict.fromkeys(jobs)),
        "facts": list(dict.fromkeys(facts)),
        "read_only": not (
            set(jobs) & {"control", "configure", "edit"}
            or set(facts) & {"quantity", "editable", "binary"}
        ),
    }
    for key in ("width_dp", "height_dp", "font_scale"):
        if key in args:
            v = args[key]
            if (
                not (
                    type(v) is int
                    or (key == "font_scale" and type(v) is float and math.isfinite(v))
                )
                or v <= 0
            ):
                raise ValueError(
                    "Supply positive integer dimensions and a positive finite font scale"
                )
            options[key] = v
    return options


def short(value, limit=52):
    return value if len(value) <= limit else "…" + value[1 - limit :]


def project_evidence(scan, warnings):
    groups = scan["groups"]
    if scan["scan_truncated"]:
        warnings.append("Project scan reached a file or byte limit.")
    if scan["skipped"]:
        warnings.append({"skipped": scan["skipped"]})
    material = groups.get("materialImports", {}).get("items", []) or [
        item
        for item in groups.get("dependencyMentions", {}).get("items", [])
        if ".material" in item["value"]
    ]
    if material:
        warnings.append({"material_mention": short(material[0]["examples"][0])})
    for issue in scan["review_candidates"][:2]:
        warnings.append({issue["kind"]: short(issue.get("name") or issue["value"])})
    evidence = {}
    # Sample across groups before listing more values from a single group.
    for count in range(3):
        for key in (
            "themeProviders",
            "themeBindings",
            "themeReferences",
            "colors",
            "namedStyles",
            "spacing",
            "fontSize",
            "corners",
            "dimensions",
            "xmlStyles",
            "inferredFontSize",
            "lineHeight",
            "fonts",
        ):
            items = groups.get(key, {}).get("items", [])
            if count >= len(items):
                continue
            item = items[count]
            value = short(item["value"])
            if item.get("names"):
                value = short(item["names"][0], 32) + " · " + value
            if count == 0:
                value += " @ " + short(item["examples"][0])
            if (
                len(json.dumps(evidence, ensure_ascii=False)) + len(key) + len(value)
                < 760
            ):
                evidence.setdefault(key, []).append(value)
    components = []
    for c in scan["composables"]["items"]:
        if c["visibility"] == "private" or c["name"].endswith("Theme"):
            continue
        components.append(short(c["name"], 36) + " @ " + short(c["definition"]))
        if len(components) == 3:
            break
    if not evidence and not components:
        warnings.append(
            "No style or reusable component identified in the scanned scope."
        )
    return {"files": scan["files"], "evidence": evidence, "components": components}


def words(text):
    return set(re.findall(r"\w+", text.casefold())) - {
        "a",
        "an",
        "the",
        "and",
        "or",
        "for",
        "with",
        "to",
        "in",
        "of",
        "on",
        "by",
    }


def guidance(options, rows, query, warnings):
    terms = words(query)
    decisions = []
    seen = set()
    routes = list(options["decisions"].values())
    # Include one action per job before suggesting secondary mechanics.
    for index in range(max(map(len, routes), default=0)):
        for group in routes:
            if index < len(group) and group[index]["compact"] not in seen:
                decisions.append(group[index])
                seen.add(group[index]["compact"])
    if options["unused_facts"]:
        warnings.append({"unused_facts": options["unused_facts"]})

    # A pattern proposed for several distinct task questions has stronger
    # support than a mechanic suggested once for a single generic job.
    support = Counter(key for route in decisions for key in route["candidates"])
    decisions.sort(key=lambda r: max(support[k] for k in r["candidates"]), reverse=True)

    # A match on one ambiguous word in a long query is weak evidence. Prefer
    # patterns supported by task mechanics when there is no clear lexical hit.
    shortlist = {}
    for row in rows:
        overlap = terms & words(" ".join([row["title"], row["recipe"], *row["tags"]]))
        if len(overlap) >= (1 if len(terms) == 1 else 2):
            shortlist[row["id"]] = row
            if len(shortlist) == 2:
                break
    if not shortlist:
        warnings.append("No strong keyword match. Patterns are task suggestions only.")
    for key, _ in support.most_common():
        shortlist.setdefault(key, options["patterns"][key])
    patterns = [
        {
            "id": key,
            "title": row["title"],
            "recipe": row["recipe"],
            "verify": row["verify"],
        }
        for key, row in list(shortlist.items())[:3]
    ]
    return [r["compact"] for r in decisions[:4]], patterns


def prepare(args, product_options, find_patterns):
    """Compose existing handlers without mutating arguments or saving state."""
    options = options_for(args)
    scan = inspect_project(
        {"project_path": args.get("project_path"), "limit_per_group": 16}
    )
    product = product_options(options)["result"]
    patterns = find_patterns({"query": args["query"].strip(), "limit": 8})["result"]
    warnings = []
    if "jobs" not in args:
        warnings.append("No job supplied. Using review as the default.")
    project = project_evidence(scan, warnings)
    decisions, matches = guidance(product, patterns, args["query"], warnings)
    return {
        **skill_guide.brief(),
        "guidance": task_guidance.select(args, project),
        "project": project,
        "decisions": decisions,
        "patterns": matches,
        "warnings": warnings,
        "scope": "Sampled static evidence. Check visibility and token bindings in source. No build or runtime validation.",
    }
