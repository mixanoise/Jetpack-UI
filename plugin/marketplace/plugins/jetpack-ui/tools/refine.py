"""Targeted repairs and non-regression checks. A stable layout is fine."""

import re
from collections import Counter
from copy import deepcopy

from facts import MAX, digest, read_file
from verify_data import SNAP, result_for, tool, validate
from visual import audit_render

VISUAL = deepcopy(SNAP)
VISUAL["required"] += ["image_path", "density_dpi", "font_scale"]
PLAN = tool(
    "fixes",
    "План исправлений",
    "Plan minimal fixes and retests only. Set min_visible_actions only for explicit goals.",
    {
        "snapshot": VISUAL,
        "min_visible_actions": {"type": "integer", "minimum": 1, "maximum": 1000},
    },
    ["snapshot"],
)
CHECK = tool(
    "regressions",
    "Поиск регрессий",
    "Same UI, fixture and state. Flag new/prior issues, gains and lost evidence. Similarity is OK.",
    {"before": VISUAL, "after": VISUAL},
    ["before", "after"],
)


def observe(truth, checksum, snap):
    return inspect_view(truth, checksum, snap)[0]


def inspect_view(truth, checksum, snap, primary=None):
    """Share one audit and one data pass across planning and comparison."""
    if not set(VISUAL["required"]) <= snap.keys():
        raise ValueError("Supply matching PNG, semantics, density_dpi and font_scale")
    result = result_for(truth, checksum, snap) if truth else None
    args = {
        key: snap[key]
        for key in ("image_path", "density_dpi", "semantics_path", "contrast_regions")
        if key in snap
    }
    if truth or primary:
        args["primary_label"] = truth.primary if truth else primary
    audit = audit_render(args)
    raw = read_file(snap["semantics_path"], ".txt", MAX)
    hashes = result["evidence_sha256"] if result else {"semantics_path": digest(raw)}
    if (
        hashes["semantics_path"] != audit["semantics_sha256"]
        or digest(raw) != audit["semantics_sha256"]
    ):
        raise ValueError("Evidence changed during checks")
    s = audit["semantics"]
    ranges = [
        float(m)
        for m in re.findall(
            r"VerticalScrollAxisRange = .*?maxValue=([\d.]+)", raw.decode("utf-8-sig")
        )
    ]
    samples = audit["contrast_estimates"]
    if len({x["label"] for x in samples}) != len(samples):
        raise ValueError("Use unique contrast labels")
    metrics = {
        "size_px": audit["size_px"],
        "density_dpi": snap["density_dpi"],
        "font_scale": snap["font_scale"],
        "actions": s["actions"],
        "visible": s["fully_visible_actions"],
        "min_side_dp": s["min_action_side_dp"],
        "primary": s["primary"]["visibility"]
        if s["primary"]
        else ("missing" if truth or primary else "not_checked"),
        "max_scroll_dp": round(max(ranges, default=0) * 160 / snap["density_dpi"], 2),
        "contrast": {x["label"]: x.get("ratio") for x in samples},
    }
    issues = result["findings"].copy() if result else []
    for finding in audit["findings"]:
        issues.append(
            {
                "state": "overview",
                "severity": "review",
                "subject": finding.get("region", "geometry"),
                **finding,
            }
        )
    if audit["finding_count"] > len(audit["findings"]) or (
        result and result["finding_count"] > len(result["findings"])
    ):
        raise ValueError(
            "Too many findings for a safe comparison. Inspect individual audit results"
        )
    if 0 < metrics["max_scroll_dp"] <= 4:
        issues.append(
            {
                "code": "tiny_scroll_range",
                "state": "overview",
                "subject": "scroll",
                "severity": "review",
                "dp": metrics["max_scroll_dp"],
            }
        )
    unverified = (
        result["not_checked"] if result else ["data (no fixture)", "interaction"]
    )
    if not truth and not primary:
        unverified.append("primary action")
    observation = {
        "metrics": metrics,
        "issues": issues,
        "png_sha256": audit["png_sha256"],
        "hashes": hashes,
        "unverified": unverified + audit["not_verified"],
    }
    return observation, audit, result


FIXES = {
    "scenario_failed": (
        "Inspect the first failed step and its capture. Check the target, state transition and expected outcome.",
        "Repeat the same scenario on every viewport after the change.",
    ),
    "tiny_scroll_range": (
        "Check whether only bottom padding creates the small scroll range. Trim the excess inset only if content and touch bounds still fit.",
        "Verify the last item is visible, the range is zero and larger scales still scroll.",
    ),
    "relation": (
        "Remove the inferred association and its category filter. Keep the independent list on the overview. Bind details only to a key supplied by the fixture.",
        "Reopen the affected item and confirm unrelated entries are absent. Check the source mapping and the original overview.",
    ),
    "possible_relation": (
        "Inspect the detail scope and data source before editing. Keep a global list only when clearly labelled as global.",
        "Verify a real category key or remove the unsupported grouping.",
    ),
    "split_action_facts": (
        "Keep the row layout. Merge the category amounts into the actionable parent, removing nested merges that split its accessible name.",
        "Focus the row directly at this font scale. Verify item, values and state are announced once.",
    ),
    "visible_target": (
        "Reduce redundant vertical gaps or pair related values where their measured widths fit. Preserve font scaling, touch size and scrolling.",
        "Render this scale again and compare complete actions, overflow and target bounds.",
    ),
    "selection_lost": (
        "Retain the selected stable key and restore the list position on return.",
        "Open, cancel, reopen and return. Verify one selected action and the original context.",
    ),
    "contrast": (
        "Adjust only the failing foreground/background token pair. Keep hierarchy, spacing and redundant text cues.",
        "Resample the same labelled region after locating it on the new PNG.",
    ),
    "small_action_bounds": (
        "Expand the hit container to at least 48 dp without moving neighboring targets into it.",
        "Recheck action bounds and sibling intersections.",
    ),
    "geometry": (
        "Inspect the flagged node and its parent constraints. Correct the local bounds, name or visibility issue only.",
        "Re-render and check the same node and adjacent controls with P1.",
    ),
    "data": (
        "Rebind the affected label to the stated source field and derive displayed values from the same record. Keep layout and interactions fixed.",
        "Verify value, unit, status and context in the affected state, then recheck overview and return.",
    ),
}


def plan_fixes(args):
    truth, checksum = validate(args, PLAN)
    obs = observe(truth, checksum, args["snapshot"])
    return plan_observation(obs, checksum, args)


def plan_observation(obs, checksum, args, *, allow_deficit=False):
    obs = {**obs, "issues": obs["issues"].copy()}
    m = obs["metrics"]
    target = args.get("min_visible_actions")
    if "min_visible_actions" in args:
        maximum = 1000 if allow_deficit else min(1000, m["actions"])
        if type(target) is not int or not 1 <= target <= maximum:
            raise ValueError("Visibility target must be within observed action count")
        if m["visible"] < target:
            obs["issues"].append(
                {
                    "code": "visible_target",
                    "state": "overview",
                    "subject": "actions",
                    "visible": m["visible"],
                    "required": target,
                    "severity": "review",
                }
            )
    steps = []
    for i in obs["issues"]:
        code = i["code"]
        key = (
            "relation"
            if code in ("unsupported_relation", "conflicting_relation")
            else code
        )
        if "contrast" in key:
            key = "contrast"
        if key not in FIXES:
            key = "geometry" if i["subject"] == "geometry" else "data"
        change, retest = FIXES[key]
        priority = 1 if i.get("severity", "error") == "error" else 2
        steps.append(
            {"priority": priority, "evidence": i, "change": change, "retest": retest}
        )
    return {
        "fixture_sha256": checksum,
        "png_sha256": obs["png_sha256"],
        "metrics": m,
        "decision": "targeted_review" if steps else "keep",
        "steps": sorted(steps, key=lambda x: x["priority"]),
        "preserve": [
            "verified data and ordering",
            "working navigation, selection and context",
            "unaffected layout and tokens",
        ],
        "not_checked": obs["unverified"],
    }


def issue_id(i):
    # Compose regenerates node IDs. Match named facts and regions across builds.
    return (
        i["code"],
        i["state"],
        i["subject"],
        i.get("item", ""),
        tuple(i.get("items", [])),
    )


def difference(left, right):
    seen = Counter(map(issue_id, right))
    out = []
    for i in left:
        key = issue_id(i)
        if seen[key]:
            seen[key] -= 1
        else:
            out.append(i)
    return out


def check_regressions(args):
    truth, checksum = validate(args, CHECK)
    before, after = [observe(truth, checksum, args[k]) for k in ("before", "after")]
    return compare_observations(before, after, checksum)


def compare_observations(before, after, checksum):
    a, b = before["metrics"], after["metrics"]
    different = [k for k in ("size_px", "density_dpi", "font_scale") if a[k] != b[k]]
    if different:
        return {
            "verdict": "incomparable",
            "different": different,
            "before": a,
            "after": b,
        }
    missing = sorted(set(before["hashes"]) - set(after["hashes"]))
    added = sorted(set(after["hashes"]) - set(before["hashes"]))
    new = difference(after["issues"], before["issues"])
    # A few pixels of optional trailing space are reported as a tradeoff.
    new = [i for i in new if i["code"] != "tiny_scroll_range"]
    fixed = difference(before["issues"], after["issues"])
    cleared = []
    uncertain = []
    for i in fixed:
        # Automatic regions use transient node IDs. A missing flag cannot
        # establish recovery of the same foreground/background pair.
        if (
            missing
            or i["code"] == "possible_low_text_contrast"
            or (i.get("region") and b["contrast"].get(i["region"]) is None)
        ):
            uncertain.append(i)
        else:
            cleared.append(i)
    improvements = []
    tradeoffs = []

    def change(key):
        return {"metric": key, "before": a[key], "after": b[key]}

    if a["visible"] > b["visible"]:
        new.append(change("visible"))
    if a["visible"] < b["visible"]:
        improvements.append(change("visible"))
    if a["actions"] > b["actions"]:
        new.append(change("actions"))
    if a["max_scroll_dp"] < b["max_scroll_dp"]:
        tradeoffs.append(change("max_scroll_dp"))
    if a["max_scroll_dp"] > b["max_scroll_dp"]:
        improvements.append(change("max_scroll_dp"))
    if a["min_side_dp"] and b["min_side_dp"] and a["min_side_dp"] > b["min_side_dp"]:
        (new if b["min_side_dp"] < 48 else tradeoffs).append(change("min_side_dp"))
    for label, value in a["contrast"].items():
        other = b["contrast"].get(label)
        if value is not None and other is None:
            missing.append("contrast:" + label)
        elif value is not None and other < value:
            tradeoffs.append(
                {"metric": "contrast:" + label, "before": value, "after": other}
            )
    if new:
        status = "regression_review"
    elif missing or uncertain:
        status = "incomplete"
    elif tradeoffs:
        status = "tradeoff_review"
    else:
        status = "no_new_flags_in_scope"
    return {
        "verdict": status,
        "fixture_sha256": checksum,
        "before": a,
        "after": b,
        "png_sha256": [before["png_sha256"], after["png_sha256"]],
        "new_flags": new,
        "cleared": cleared,
        "unconfirmed": uncertain,
        "improvements": improvements,
        "tradeoffs": tradeoffs,
        "remaining": after["issues"],
        "lost_evidence": missing,
        "added_evidence": added,
        "not_checked": after["unverified"],
        "scope": "Check the same state and locale. Extra scroll and smaller targets above threshold are tradeoffs. Stable composition is allowed.",
    }
