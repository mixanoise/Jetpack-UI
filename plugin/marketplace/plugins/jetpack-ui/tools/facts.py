"""Local, non-executable truth contracts and Compose evidence readers."""

import hashlib
import json
import re
from dataclasses import dataclass, field
from decimal import Decimal
from pathlib import Path

from visual import read_file

MAX = 2 * 1024**2
CURRENCY = r"[€$£]"
AMOUNT = r"\d{1,3}(?:,\d{3})+(?:\.\d{1,2})?|\d+(?:\.\d{1,2})?"
MONEY = re.compile(rf"([+−-]?)({CURRENCY})\s*({AMOUNT})(?!\d|\.\d|,\d)")
NODE = re.compile(r"^([ |+\-]*)Node #(\d+) at \(")
PROPERTY = re.compile(
    r"^ *(?:[|] *)*(Text|EditableText|ContentDescription|StateDescription|PaneTitle|Selected) = '(.*)'"
)
MULTI = re.compile(r"(?m)^\s*\d+\) (?=Node #)")


def digest(raw):
    return hashlib.sha256(raw).hexdigest()


def has(text, value):
    return bool(
        re.search(r"(?<!\w)" + re.escape(value) + r"(?!\w)", text, re.IGNORECASE)
    )


def cents(s):
    if len(s) > 24:
        raise ValueError("Amount too large")
    return int(Decimal(s.replace(",", "")) * 100)


def amounts(text, symbol):
    return [
        cents(m[3]) * (-1 if m[1] in ("−", "-") else 1)
        for m in MONEY.finditer(text)
        if m[2] == symbol
    ]


def pretty(amount, symbol):
    return f"{symbol}{Decimal(amount) / 100:,.2f}"


def clean(value):
    if (
        not isinstance(value, str)
        or not value.strip()
        or len(value) > 180
        or any(ord(x) < 32 for x in value)
    ):
        raise ValueError("Expected short nonempty plain-text fields")
    return value.strip()


@dataclass
class Truth:
    context: str
    primary: str
    summary: list
    items: dict
    entries: dict
    links: dict
    budget: dict | None = None


def contract(obj):
    if not isinstance(obj, dict) or set(obj) - {
        "context",
        "primary",
        "summary",
        "items",
        "entries",
    }:
        raise ValueError("Invalid JSON contract fields")

    def facts(a):
        if not isinstance(a, list) or not 1 <= len(a) <= 18:
            raise ValueError("Provide 1–18 facts per record")
        return [clean(x) for x in a]

    def group(key):
        rows = obj.get(key, [])
        if not isinstance(rows, list) or len(rows) > 80:
            raise ValueError("Supply up to 80 records per group")
        result = {}
        for row in rows:
            if not isinstance(row, dict) or set(row) - (
                {"name", "facts", "item"} if key == "entries" else {"name", "facts"}
            ):
                raise ValueError("Invalid record")
            name = clean(row.get("name"))
            if name.casefold() in names:
                raise ValueError("Record names must be unique")
            names.add(name.casefold())
            result[name] = facts(row.get("facts"))
        return result

    names = set()
    items = group("items")
    entries = group("entries")
    primary = clean(obj.get("primary"))
    links = {
        clean(e["name"]): clean(e["item"])
        for e in obj.get("entries", [])
        if "item" in e
    }
    if primary not in items or any(x not in items for x in links.values()):
        raise ValueError("Unknown primary or entry relation")
    return Truth(
        clean(obj.get("context")),
        primary,
        facts(obj.get("summary")),
        items,
        entries,
        links,
    )


def budget_fixture(raw):
    """Strict adapter for English 'Fixed fixture' lists. No inferred assignments."""
    if "## Fixed fixture" not in raw:
        raise ValueError("Use the Fixed fixture format or a JSON contract")
    section = raw.split("## Fixed fixture", 1)[1].strip().split("\n\n", 1)[0]
    lines = [
        line.strip()[2:]
        for line in section.splitlines()
        if line.strip().startswith("- ")
    ]

    def field(key):
        values = [
            x[len(key) + 1 :].strip().rstrip(".")
            for x in lines
            if x.startswith(key + ":")
        ]
        if len(values) != 1:
            raise ValueError(f"Expected a single {key} field")
        return values[0]

    context = clean(field("Month"))
    total = field("Total budget")
    if not MONEY.fullmatch(total) or total[0] not in "€$£":
        raise ValueError("Expected one total budget amount")
    currency = total[0]

    def fmt(x):
        return pretty(x, currency)

    def nums(text):
        return amounts(text, currency)

    budget = nums(total)[0]
    parts = field("Spent").split("Remaining:")
    if len(parts) != 2 or any(len(nums(x)) != 1 for x in parts):
        raise ValueError("Expected spent and remaining totals")
    spent, remaining = [nums(x)[0] for x in parts]
    rows = {}
    names = set()

    def new(name):
        name = clean(name)
        if name.casefold() in names:
            raise ValueError("Duplicate data record")
        names.add(name.casefold())
        return name

    for line in lines:
        name, _, data = line.partition(":")
        if name in {"Month", "Total budget", "Spent", "Viewport", "Recent entries"}:
            continue
        values = nums(data)
        if "/" not in data or "planned" not in data or len(values) not in (2, 3):
            raise ValueError("Unexpected fixture row. Use JSON for other layouts")
        a, b = values[:2]
        if len(values) == 3 and (
            values[2] != abs(a - b) or ("over" in data and a <= b)
        ):
            raise ValueError("Category variance disagrees with the supplied amounts")
        rows[new(name)] = (a, b)
    if (
        not rows
        or len(rows) > 80
        or budget != sum(b for _, b in rows.values())
        or spent != sum(a for a, _ in rows.values())
        or remaining != budget - spent
    ):
        raise ValueError("Category sums or remaining budget disagree with the fixture")
    primary = max(rows, key=lambda k: rows[k][0] - rows[k][1])
    entries = {}
    raw_entries = {}
    for line in field("Recent entries").split(";"):
        m = MONEY.search(line)
        if not m or m[2] != currency or len(nums(line)) != 1:
            raise ValueError("Invalid recent entry")
        name = new(line[: m.start()])
        day = clean(line[m.end() :]).capitalize()
        amount = nums(line)[0]
        entries[name] = [day, fmt(amount)]
        raw_entries[name] = (amount, day)
    if not 1 <= len(entries) <= 80:
        raise ValueError("Expected 1–80 recent entries")
    items = {}
    for k, (a, b) in rows.items():
        delta = (
            fmt(abs(a - b)) + (" over" if a > b else " left") if a != b else "At limit"
        )
        items[k] = ["Spent " + fmt(a), "Planned " + fmt(b), delta]
    return Truth(
        context,
        primary,
        ["Spent " + fmt(spent), "Remaining " + fmt(remaining), "Budget " + fmt(budget)],
        items,
        entries,
        {},
        {
            "symbol": currency,
            "rows": rows,
            "entries": raw_entries,
            "totals": [spent, remaining, budget],
        },
    )


def load_truth(path):
    suffix = Path(path).suffix.lower() if isinstance(path, str) else ""
    if suffix not in (".md", ".json"):
        raise ValueError("Expected an absolute .md or .json fixture path")
    data = read_file(path, suffix, 256 * 1024)
    raw = data.decode("utf-8-sig").replace("\r\n", "\n")
    return (
        contract(json.loads(raw)) if suffix == ".json" else budget_fixture(raw)
    ), digest(data)


@dataclass
class Evidence:
    node: int
    own: str = ""
    text: str = ""
    clicked: bool = False
    selected: bool = False
    depth: int = 0
    parent: object = None
    fields: dict = field(default_factory=dict)
    descendants: list = field(default_factory=list, repr=False)

    def channels(self):
        """Preserve field boundaries. Only parallel labels can repeat a fact."""
        visible, spoken, other = [], [], []
        for key, value in self.fields.items():
            if key in ("Text", "EditableText"):
                visible.append(value)
            elif key == "ContentDescription":
                spoken.append(value)
            else:
                other.append(value)
        return " ".join(visible), " ".join(spoken), " ".join(other)


def records(raw, detail=False):
    # The background window is present in Compose onAllNodes(isRoot()).
    roots = MULTI.split(raw)
    if len(roots) > 1:
        dialogs = [r for r in roots[1:] if "[IsDialog]" in r]
        if not detail or len(dialogs) != 1:
            raise ValueError(
                "Ambiguous window. Supply a single root or a detail with one dialog"
            )
        raw = dialogs[0]
    result = []
    stack = []
    for line in raw.splitlines():
        if m := NODE.match(line):
            n = Evidence(int(m[2]), depth=len(m[1]))
            while stack and stack[-1].depth >= n.depth:
                stack.pop()
            if stack:
                n.parent = stack[-1]
            elif result:
                raise ValueError("Multiple Compose roots without a marked dialog")
            if len(stack) > 80 or len(result) >= 1500:
                raise ValueError("Oversized Compose tree")
            result.append(n)
            stack.append(n)
        elif stack:
            if m := PROPERTY.match(line):
                if m[1] == "Selected":
                    n.selected = m[2] == "true"
                else:
                    value = m[2].strip("[]")
                    n.fields[m[1]] = (n.fields.get(m[1], "") + " " + value).strip()
                    n.own = (n.own + " " + value).strip()
            if line.lstrip(" |").startswith("Actions =") and re.search(
                r"\bOnClick\b", line
            ):
                n.clicked = True
    if not result or not any(n.own for n in result):
        raise ValueError("No named Compose nodes in evidence")
    for n in result:
        n.text = n.own
        p = n.parent
        while p and not p.clicked:
            p = p.parent
        if p and not n.clicked:
            p.text = ", ".join(x for x in (p.text, n.own) if x)
            p.descendants.append(n)
    return result
