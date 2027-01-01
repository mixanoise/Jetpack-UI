"""Validate facts in rendered Compose semantics and scoped Kotlin link evidence."""

import re
from collections import Counter
from decimal import ROUND_HALF_UP, Decimal

from facts import MAX, MONEY, amounts, digest, has, load_truth, records
from visual import read_file

PATH = {"type": "string", "minLength": 1}
SNAP = {
    "type": "object",
    "properties": {
        "semantics_path": {
            **PATH,
            "description": "Absolute Compose tree .txt",
        },
        "image_path": {**PATH, "description": "Matching PNG"},
        "source_path": {
            **PATH,
            "description": "Static .kt only",
        },
        "detail_path": {
            **PATH,
            "description": "Primary detail tree .txt",
        },
        "return_path": {
            **PATH,
            "description": "Return tree .txt",
        },
        "density_dpi": {"type": "integer", "minimum": 40, "maximum": 1600},
        "font_scale": {"type": "number", "minimum": 0.5, "maximum": 4},
    },
    "required": ["semantics_path"],
    "additionalProperties": False,
}
SNAP["properties"]["contrast_regions"] = {
    "type": "array",
    "items": {
        "type": "object",
        "properties": {
            "label": PATH,
            "box": {
                "type": "array",
                "items": {"type": "integer"},
                "minItems": 4,
                "maxItems": 4,
            },
            "kind": {"type": "string", "enum": ["text", "large_text", "ui"]},
        },
        "required": ["label", "box"],
        "additionalProperties": False,
    },
    "maxItems": 20,
}
FIXTURE = {
    **PATH,
    "description": "Absolute trusted JSON or Fixed fixture budget .md independent of UI.",
}


def tool(name, title, description, fields, required):
    return {
        "name": name,
        "title": title,
        "description": description,
        "annotations": {"readOnlyHint": True, "openWorldHint": False},
        "inputSchema": {
            "type": "object",
            "properties": {"fixture_path": FIXTURE, **fields},
            "required": ["fixture_path", *required],
            "additionalProperties": False,
        },
    }


VERIFY = tool(
    "check_data",
    "Сверка данных",
    "Check local Compose semantics for facts, totals, row links, dates and selection. Flag unverified relations.",
    {"snapshot": SNAP},
    ["snapshot"],
)


def validate(args, spec):
    schema = spec["inputSchema"]
    if (
        set(args) - schema["properties"].keys()
        or not set(schema["required"]) <= args.keys()
    ):
        raise ValueError("Missing or unrecognized tool arguments")
    for k in ("snapshot", "before", "after"):
        if k not in args:
            continue
        s = args[k]
        if (
            not isinstance(s, dict)
            or set(s) - SNAP["properties"].keys()
            or "semantics_path" not in s
        ):
            raise ValueError("Invalid snapshot")
        scale = s.get("font_scale", 1)
        if type(scale) not in (int, float) or not 0.5 <= scale <= 4:
            raise ValueError("Invalid font_scale")
        dpi = s.get("density_dpi", 160)
        if type(dpi) is not int or not 40 <= dpi <= 1600:
            raise ValueError("Invalid density_dpi")
    return load_truth(args["fixture_path"])


def source_links(code, truth):
    # Require an actual category filter and matching typed keys, never icon names alone.
    code = re.sub(r"(?s)/\*.*?\*/|//[^\n]*", lambda m: "\n" * m[0].count("\n"), code)
    filt = re.search(
        r"\.filter\s*\{\s*it\.(?:category|categoryId|item|itemId)\s*==\s*\w+\.(?:icon|id|category|key)\s*}",
        code,
    )
    if not filt:
        return []
    keys = {}
    rows = []
    for m in re.finditer(r'\b\w+\s*\(\s*"([^"\n]+)"\s*,([^()\n]*)\)', code):
        ids = re.findall(r"\b\w+\.\w+\b", m[2])
        if len(ids) != 1:
            continue
        if m[1] in truth.items:
            keys.setdefault(ids[0], set()).add(m[1])
        if m[1] in truth.entries:
            rows.append((m[1], ids[0], code.count("\n", 0, m.start()) + 1))
    return [
        (key, next(iter(keys[tag])), line, code.count("\n", 0, filt.start()) + 1)
        for key, tag, line in rows
        if len(keys.get(tag, ())) == 1
    ]


def ratio_ok(token, a, b):
    if not b:
        return False
    value = Decimal(token)
    return value == (Decimal(100) * a / b).quantize(
        Decimal(1).scaleb(value.as_tuple().exponent), rounding=ROUND_HALF_UP
    )


def percentages(text):
    return re.findall(
        r"(?<![\d.])(\d{1,8}(?:\.\d{1,4})?)\s*(?:%|percent\b)", text, re.IGNORECASE
    )


def representations(nodes):
    """Group a button with its non-action descendants, never sibling buttons."""
    visible, spoken, other = (
        ", ".join(x for x in group if x)
        for group in zip(*(n.channels() for n in nodes), strict=True)
    )
    if MONEY.search(visible) and MONEY.search(spoken):
        return visible, spoken, other
    return (", ".join(n.own for n in nodes),)


def record_amounts(nodes, symbol):
    views = representations(nodes)
    if len(views) == 1:
        return amounts(views[0], symbol)
    visible, spoken, other = views
    # Union preserves multiplicity within each channel, including equal
    # planned and spent amounts. Disagreeing values remain observable.
    parallel = Counter(amounts(visible, symbol)) | Counter(amounts(spoken, symbol))
    # Two explicitly different roles are distinct facts even if their numbers
    # are equal, e.g. "Spent £12" on screen and "Planned £12" in speech.
    roles = {
        (value, "left" if role == "remaining" else role)
        for label in (visible, spoken)
        for value, role in labelled_amounts(label, symbol)
        if role
    }
    parallel |= Counter(value for value, _ in roles)
    return list(parallel.elements()) + amounts(other, symbol)


def values_in(nodes, symbol):
    nested = {id(child) for n in nodes for child in n.descendants}
    return [
        v
        for n in nodes
        if id(n) not in nested
        for v in record_amounts([n, *n.descendants], symbol)
    ]


def without_name(text, name):
    return re.sub(
        r"(?<!\w)" + re.escape(name) + r"(?!\w)", " ", text, flags=re.IGNORECASE
    )


def entry_valid(node, name, amount, day, currency, entries):
    days = {d for _, d in entries.values()} | {"Today", "Yesterday", "Tomorrow"}
    label = without_name(node.own, name)
    return (
        record_amounts([node], currency) == [amount]
        and has(label, day)
        and not any(has(label, other) for other in days if not has(day, other))
    )


def row_valid(nodes, name, spent, plan, currency):
    text = without_name(", ".join(n.own for n in nodes), name)
    expected = [spent, plan]
    if spent != plan:
        expected.append(abs(spent - plan))
    # Require distinct occurrences even when planned equals spent.
    if Counter(record_amounts(nodes, currency)) != Counter(expected):
        return False
    if spent > plan and (
        not has(text, "over") or has(text, "left") or has(text, "remaining")
    ):
        return False
    if spent <= plan and has(text, "over"):
        return False
    if spent != plan and re.search(
        r"\bat (?:limit|plan|budget)\b", text, re.IGNORECASE
    ):
        return False
    # Check each representation independently. A correct spoken label cannot
    # hide swapped spent/planned in Text, or vice versa.
    return all(
        row_bindings(value, spent, plan, currency)
        for value in representations(nodes)
        if value
    )


ROW_ROLE = r"(spent|planned|over|left|remaining)"
PREFIX = re.compile(rf"\b{ROW_ROLE}[\s,:]*$", re.IGNORECASE)
SUFFIX = re.compile(rf"^\s+{ROW_ROLE}\b", re.IGNORECASE)


def labelled_amounts(text, currency):
    values = amounts(text, currency)
    parts = [m for m in MONEY.finditer(text) if m[2] == currency]
    previous_end = 0
    for i, (m, value) in enumerate(zip(parts, values, strict=True)):
        next_start = parts[i + 1].start() if i + 1 < len(parts) else len(text)
        before = text[previous_end : m.start()]
        after = text[m.end() : next_start]
        # Consume each label once. "Spent €20, planned €30, remaining €10"
        # and "€20 spent, €30 planned, €10 remaining" are equivalent.
        prefix = PREFIX.search(before)
        suffix = SUFFIX.match(after)
        previous_end = m.end()
        role = None
        if suffix:
            role = suffix[1].lower()
            previous_end += suffix.end()
        elif prefix:
            role = prefix[1].lower()
        yield value, role


def row_bindings(text, spent, plan, currency):
    """Use explicit labels first. Unlabelled columns are spent, then plan."""
    delta = abs(spent - plan)
    targets = {
        "spent": spent,
        "planned": plan,
        "over": delta,
        "left": delta,
        "remaining": delta,
    }
    columns = []
    labelled = set()
    for value, role in labelled_amounts(text, currency):
        if role:
            if value != targets[role] or role in labelled:
                return False
            labelled.add(role)
        if role is None or role in ("spent", "planned"):
            columns.append(value)
    if spent != plan and len(columns) >= 2 and not {"spent", "planned"} <= labelled:
        return columns[:2] == [spent, plan]
    return True


def result_for(truth, checksum, snap):
    issues = []
    missing = []
    hashes = {}

    def read(field, suffix=".txt"):
        data = read_file(snap[field], suffix, MAX)
        hashes[field] = digest(data)
        return data.decode("utf-8-sig")

    def flag(code, where, subject, **extra):
        issues.append({"code": code, "state": where, "subject": subject, **extra})

    overview = records(read("semantics_path"))
    body = " | ".join(n.own for n in overview)
    actions = [n for n in overview if n.clicked]
    primary = truth.primary
    budget = truth.budget
    if not has(body, truth.context):
        flag("wrong_context", "overview", truth.context)

    def outside_action(n):
        while n:
            if n.clicked:
                return False
            n = n.parent
        return True

    summary_nodes = [
        n
        for n in overview
        if outside_action(n)
        and not any(has(n.own, k) for k in (*truth.items, *truth.entries))
    ]
    summary = " | ".join(n.own for n in summary_nodes)
    if budget:
        currency = budget["symbol"]
        totals = budget["totals"]
        seen_values = values_in(overview, currency)
        if any(m[2] != currency for m in MONEY.finditer(body)):
            flag("wrong_currency", "overview", currency)
        summary_values = values_in(summary_nodes, currency)
        if not Counter(totals) <= Counter(summary_values):
            flag(
                "summary_mismatch",
                "overview",
                "totals",
                expected_minor=totals,
                actual_minor=summary_values[:15],
            )
        for token in percentages(summary):
            if not ratio_ok(token, totals[0], totals[2]):
                flag("wrong_percentage", "overview", "spent", observed=token)
        expected_values = totals.copy()
        for a, b in budget["rows"].values():
            expected_values.extend([a, b])
            if a != b:
                expected_values.append(abs(a - b))
        expected_values.extend(k[0] for k in budget["entries"].values())
        extra = Counter(seen_values) - Counter(expected_values)
        if extra:
            flag(
                "extra_amounts",
                "overview",
                "unmatched",
                amounts_minor=list(extra.elements())[:12],
            )
        # Labels can precede or follow an amount. Only assert explicit pairs.
        for n in summary_nodes:
            # A suffix in one field must not label a number in another.
            text = " | ".join(n.fields.values())
            for m in MONEY.finditer(text):
                value = amounts(m[0], currency)
                if not value:
                    continue
                left = text[: m.start()].rstrip(" ,:").lower()
                right = text[m.end() :].lstrip(" ,:").lower()
                role = None
                if re.match(r"^\s*(remaining|left)\b", text[m.end() :], re.IGNORECASE):
                    role = 1
                elif re.search(r"\bspent(?: · \d+(?:\.\d+)?%)?$", left):
                    role = 0
                elif re.search(r"\b(remaining|left)$", left):
                    role = 1
                elif re.search(r"\b(planned|budget)$", left) and not has(
                    left, truth.context
                ):
                    role = 2
                elif re.match(r"^(remaining|left)\b", right):
                    role = 1
                elif re.match(r"^\s*spent\b", text[m.end() :], re.IGNORECASE):
                    role = 0
                if role is not None and value[0] != totals[role]:
                    flag(
                        "summary_binding",
                        "overview",
                        ["spent", "remaining", "budget"][role],
                        node=n.node,
                    )
    else:
        for fact in truth.summary:
            if not has(summary, fact):
                flag("summary_mismatch", "overview", fact)
    grouped = []
    for name, facts in truth.items.items():
        matches = [n for n in actions if has(n.text, name)]
        if len(matches) != 1:
            flag("item_action_count", "overview", name, count=len(matches))
            continue
        n = matches[0]

        def valid(nodes, key=name, facts=facts):
            if budget:
                return row_valid(nodes, key, *budget["rows"][key], currency)
            value = ", ".join(x.own for x in nodes)
            return all(has(value, x) for x in facts)

        if not valid([n, *n.descendants]):
            flag(
                "item_mismatch",
                "overview",
                name,
                node=n.node,
                expected=facts,
                observed=n.text[:240],
            )
        elif n.descendants and not valid([n]):
            grouped.append(name)
    if grouped:
        flag(
            "split_action_facts",
            "overview",
            "actions",
            items=grouped,
            severity="review",
        )
    for name, facts in truth.entries.items():
        matches = [n for n in overview if has(n.own, name)]
        if len(matches) != 1:
            flag("entry_count", "overview", name, count=len(matches))
            continue
        n = matches[0]
        if budget:
            amount, day = budget["entries"][name]
            valid_entry = entry_valid(n, name, amount, day, currency, budget["entries"])
        else:
            valid_entry = all(has(n.own, x) for x in facts)
        if not valid_entry:
            flag(
                "entry_mismatch",
                "overview",
                name,
                node=n.node,
                expected=facts,
                observed=n.own[:200],
            )
    links = {}
    if "source_path" in snap:
        for name, item, line, where in source_links(read("source_path", ".kt"), truth):
            links[(name, item)] = {"source_line": line, "filter_line": where}
    else:
        missing.append("Kotlin relation scan")
    if "detail_path" in snap:
        detail = records(read("detail_path"), detail=True)
        content = " | ".join(n.own for n in detail)
        if not has(content, primary) or not has(content, truth.context):
            flag("detail_context", "detail", primary)
        if budget:
            a, b = budget["rows"][primary]
            values = values_in(detail, currency)
            allowed = {
                a,
                b,
                abs(a - b),
                b - a,
                *totals,
                totals[1] - (b - a),
                *(v[0] for v in budget["entries"].values()),
            }
            if (
                any(m[2] != currency for m in MONEY.finditer(content))
                or set(values) - allowed
            ):
                flag(
                    "extra_amounts",
                    "detail",
                    primary,
                    amounts_minor=sorted(set(values) - allowed)[:12],
                )
            required = [a, b] + ([abs(a - b)] if a != b else [])
            if not Counter(required) <= Counter(values) or (
                a > b and not has(content, "over")
            ):
                flag(
                    "detail_mismatch",
                    "detail",
                    primary,
                    expected_minor=required,
                    actual_minor=values[:20],
                )
            valid = [(a, b), (a, totals[0]), (b, totals[2])]
            for token in percentages(content):
                if not any(ratio_ok(token, x, y) for x, y in valid):
                    flag("wrong_percentage", "detail", primary, observed=token)
        elif not all(has(content, x) for x in truth.items[primary]):
            flag("detail_mismatch", "detail", primary)
        for name in truth.entries:
            match = next((n for n in detail if has(n.own, name)), None)
            if match and has(content, primary):
                links.setdefault((name, primary), {})["detail_node"] = match.node
                if budget:
                    amount, day = budget["entries"][name]
                    if amount not in amounts(match.own, currency) or not has(
                        match.own, day
                    ):
                        flag("entry_mismatch", "detail", name, node=match.node)
                elif not all(has(match.own, fact) for fact in truth.entries[name]):
                    flag("entry_mismatch", "detail", name, node=match.node)
    else:
        missing.append("detail")
    for (name, item), evidence in links.items():
        expected = truth.links.get(name)
        if expected == item:
            continue
        confirmed = "source_line" in evidence
        flag(
            "conflicting_relation"
            if expected and confirmed
            else "unsupported_relation"
            if confirmed
            else "possible_relation",
            "detail" if "detail_node" in evidence else "source",
            name,
            item=item,
            severity="error" if confirmed else "review",
            **evidence,
        )
    if "return_path" in snap:
        back = records(read("return_path"))
        picked = [n for n in back if n.selected and n.clicked]
        if len(picked) != 1 or not has(picked[0].text, primary):
            flag("selection_lost", "return", primary)
        if not any(has(n.own, truth.context) for n in back):
            flag("wrong_context", "return", truth.context)
        if budget and Counter(values_in(back, currency)) != Counter(seen_values):
            flag("return_amounts_changed", "return", "values")
    else:
        missing.append("return")
    return {
        "fixture_sha256": checksum,
        "evidence_sha256": hashes,
        "verdict": verdict(issues),
        "expected": {
            "items": len(truth.items),
            "entries": len(truth.entries),
            "primary": primary,
        },
        "finding_count": len(issues),
        "findings": issues[:60],
        "not_checked": missing,
        "scope": "Semantics, not OCR. Kotlin scan recognizes named constructor keys joined by a category filter. Detail co-occurrence alone requires review. Unrecognized code paths and other detail screens are unverified.",
    }


def verdict(issues):
    return (
        "mismatch"
        if any(i.get("severity", "error") == "error" for i in issues)
        else "review"
        if issues
        else "no_flags_in_scope"
    )


def verify_data(args):
    truth, checksum = validate(args, VERIFY)
    return result_for(truth, checksum, args["snapshot"])
