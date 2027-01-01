"""Geometry checks for Compose printToString() dumps in physical pixels."""

import re
from dataclasses import dataclass, field
from itertools import combinations
from statistics import median

NODE = re.compile(
    r"^([ |+\-]*)Node #(\d+) at \(l=([-\d.]+), t=([-\d.]+), r=([-\d.]+), b=([-\d.]+)\)px"
)
LABEL = re.compile(r"(?:Text|EditableText|ContentDescription) = '(.*)'")
SCROLL = re.compile(
    r"(Vertical|Horizontal)ScrollAxisRange = .*?maxValue=([\d.]+|Infinity)"
)


@dataclass
class Node:
    id: int
    depth: int
    box: list
    parent: object = None
    name: str = ""
    click: bool = False
    plain_text: bool = False
    heading: bool = False
    role: str = ""
    children: int = 0
    scroll: dict = field(default_factory=dict)

    @property
    def kind(self):
        if self.click:
            return "action"
        if self.heading:
            return "heading"
        if self.name.strip() and not self.children:
            return "text"
        return None

    def ancestors(self):
        p = self.parent
        while p:
            yield p
            p = p.parent


def parse(raw, w, h):
    nodes = []
    stack = []
    ids = set()
    for line in raw.splitlines():
        m = NODE.match(line)
        if m:
            depth = len(m[1])
            while stack and depth <= stack[-1].depth:
                stack.pop()
            n = Node(int(m[2]), depth, [round(float(x), 2) for x in m.groups()[2:]])
            if (
                n.id in ids
                or len(nodes) >= 1500
                or len(stack) > 100
                or any(abs(x) > 1e8 for x in n.box)
            ):
                raise ValueError("Duplicate id or oversized semantics tree")
            ids.add(n.id)
            if stack:
                n.parent = stack[-1]
                n.parent.children += 1
            elif nodes:
                raise ValueError("Supply one Compose root per PNG")
            nodes.append(n)
            stack.append(n)
        elif line.lstrip(" |+-").startswith("Node #"):
            raise ValueError("Malformed Compose node")
        elif stack:
            prop = line.lstrip(" |")
            if prop.startswith("Actions ="):
                n.click = bool(re.search(r"\bOn(?:Long)?Click\b", prop))
            if "[Heading]" in prop and prop.startswith("["):
                n.heading = True
            if prop.startswith("Role = "):
                n.role = prop[7:].strip("'")[:48]
            if match := LABEL.match(prop):
                n.plain_text = (
                    prop.startswith("Text = ") and "," not in match[1] and not n.name
                )
                n.name += " " + match[1].strip(" [],")
            if (match := SCROLL.match(prop)) and float(match[2]) > 0:
                n.scroll[match[1]] = match[2]
    if not nodes or nodes[0].box != [0, 0, w, h]:
        raise ValueError("Compose root must match PNG bounds in pixels")
    for n in reversed(nodes):
        if n.name.strip() and n.parent and not n.click:
            n.parent.name = (n.parent.name + " " + n.name)[:4096]
    return nodes


def visibility(n, w, h):
    l, t, r, b = n.box
    if r <= l or b <= t:
        return "empty"
    x = l < 0 or r > w
    y = t < 0 or b > h
    if not (x or y):
        return "full"
    axes = {axis for p in n.ancestors() for axis in p.scroll}
    if (x and "Horizontal" not in axes) or (y and "Vertical" not in axes):
        return "overflow"
    return "scroll_hidden" if r <= 0 or b <= 0 or l >= w or t >= h else "scroll_partial"


def measure(nodes, w, h, dpi, primary, issues):
    visible = []
    actions = []
    exposure = {}
    features = {"heading": [], "action": [], "text": [], "primary": []}
    by_parent = {}
    for n in nodes:
        if not n.kind:
            continue
        state = visibility(n, w, h)
        exposure[n.id] = state
        if state in ("empty", "overflow"):
            issues.append({"code": state + "_bounds", "node": n.id, "box": n.box})
        if n.click:
            actions.append(n)
            if not n.name.strip():
                issues.append({"code": "missing_action_name", "node": n.id})
            if not n.role:
                issues.append({"code": "missing_action_role", "node": n.id})
        if state in ("scroll_hidden", "empty"):
            continue
        l, t, r, b = n.box
        if l >= w or t >= h or r <= 0 or b <= 0:
            continue
        visible.append(n)
        features[n.kind].append([l / w, t / h, r / w, b / h])
        by_parent.setdefault(n.parent.id if n.parent else None, []).append(n)
    for siblings in by_parent.values():
        for a, b in combinations(sorted(siblings, key=lambda x: x.box[1]), 2):
            l, t, r, bt = a.box
            x, y, u, v = b.box
            if y >= bt:
                continue
            if min(r, u) - max(l, x) > 1 and min(bt, v) - max(t, y) > 1:
                issues.append(
                    {
                        "code": "sibling_overlap",
                        "nodes": [a.id, b.id],
                        "box": [max(l, x), max(t, y), min(r, u), min(bt, v)],
                    }
                )
                if len(issues) > 200:
                    break
        rows = [n for n in siblings if n.click and n.box[2] - n.box[0] >= 0.7 * w]
        if len(rows) >= 3:
            for edge in (0, 2):
                baseline = median(n.box[edge] for n in rows)
                for n in rows:
                    if 0.01 * w < abs(n.box[edge] - baseline) < 0.1 * w:
                        issues.append(
                            {
                                "code": "row_edge_outlier",
                                "node": n.id,
                                "side": "left" if edge == 0 else "right",
                                "delta_px": n.box[edge] - baseline,
                            }
                        )
    sizes = []
    if dpi:
        for n in actions:
            l, t, r, b = n.box
            if exposure[n.id] == "empty":
                continue
            dimensions = [round(x * 160 / dpi, 2) for x in (r - l, b - t)]
            sizes.append(min(dimensions))
            if min(r - l, b - t) * 160 < 48 * dpi:
                issues.append(
                    {"code": "small_action_bounds", "node": n.id, "size_dp": dimensions}
                )
    focus = None
    if primary:
        matches = [n for n in actions if primary.casefold() in n.name.casefold()]
        if len(matches) != 1:
            issues.append({"code": "primary_not_unique", "matches": len(matches)})
        else:
            n = matches[0]
            focus = {"node": n.id, "box": n.box, "visibility": exposure[n.id]}
            if exposure[n.id] != "full":
                issues.append({"code": "primary_not_fully_visible", "node": n.id})
            else:
                features["primary"] = [
                    [x / d for x, d in zip(n.box, (w, h, w, h), strict=True)]
                ]
    stats = {
        "wide_action_rows": sum(box[2] - box[0] >= 0.7 for box in features["action"]),
        "heading_top_pct": [
            round(box[1] * 100, 1)
            for box in sorted(features["heading"], key=lambda x: x[1])[:12]
        ],
        "nodes": len(nodes),
        "headings": sum(n.heading for n in nodes),
        "actions": len(actions),
        "fully_visible_actions": sum(exposure[n.id] == "full" for n in actions),
        "scroll_partial": [n.id for n in actions if exposure[n.id] == "scroll_partial"],
        "scroll_hidden": [n.id for n in actions if exposure[n.id] == "scroll_hidden"],
        "min_action_side_dp": min(sizes, default=None),
        "primary": focus,
    }
    return stats, features, visible
