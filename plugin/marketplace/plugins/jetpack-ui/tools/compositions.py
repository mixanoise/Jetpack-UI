"""Opt-in structural studies, deliberately disconnected from the repair loop."""

import json
import re
from pathlib import Path
from textwrap import indent

from refine import VISUAL, observe
from verify_data import tool, validate

GENERATE = tool(
    "layouts",
    "Варианты макета",
    "Only on explicit request. Two Compose variants. include_kotlin adds sources. No edits or builds.",
    {
        "snapshot": VISUAL,
        "requested": {
            "type": "boolean",
            "description": "True only for requested alternatives.",
        },
        "include_kotlin": {"type": "boolean", "default": False},
    },
    ["snapshot", "requested"],
)

GRID = """Action(target, picked, open, false)
Totals()
peers.chunked(2).forEach { pair ->
    if (wide) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pair.forEach { Action(it, picked, open, true, Modifier.weight(1f)) }
    } else pair.forEach { Action(it, picked, open, false) }
}
ActivityList()"""
SPLIT = """if (wide) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f)) { Totals() }
        Action(target, picked, open, true, Modifier.weight(1f))
    }
} else {
    Totals()
    Action(target, picked, open, false)
}
ActivityList()
peers.forEach { Action(it, picked, open, false) }"""
LEDGER = """Totals()
peers.plus(target).sortedByDescending { it == target }.forEach {
    Action(it, picked, open, false)
}
ActivityList()"""
BODIES = {"focus_grid": GRID, "split_summary": SPLIT, "ledger": LEDGER}


def literal(value):
    return json.dumps(value, ensure_ascii=False).replace("$", r"\$")


def strings(values):
    return "listOf(" + ", ".join(map(literal, values)) + ")"


def prototype(truth, style):
    def row(k, facts):
        return f"Record({literal(k)}, {strings(facts)})"

    mapping = {
        "PACKAGE": "study." + style.replace("_", ""),
        "BODY": indent(BODIES[style], " " * 16),
        "CONTEXT": literal(truth.context),
        "TOTALS": strings(truth.summary),
        "TARGET": row(truth.primary, truth.items[truth.primary]),
        "PEERS": ",\n    ".join(
            row(k, v) for k, v in truth.items.items() if k != truth.primary
        ),
        "EVENTS": ",\n    ".join(row(k, v) for k, v in truth.entries.items()),
    }
    # One pass: fixture strings cannot expand as template syntax.
    raw = Path(__file__).with_name("Composition.kt.in").read_text(encoding="utf8")
    return re.sub(
        r"@([A-Z]+)@",
        lambda m: mapping[m[1]],
        raw,
    )


def generate_compositions(args):
    if args.get("requested") is not True:
        raise ValueError("Alternatives are opt-in. Use plan_fixes for routine work")
    if type(args.get("include_kotlin", False)) is not bool:
        raise ValueError("include_kotlin must be boolean")
    truth, checksum = validate(args, GENERATE)
    if len(truth.items) < 3:
        raise ValueError(
            "Provide at least three comparable items for this collection study"
        )
    obs = observe(truth, checksum, args["snapshot"])
    metrics = obs["metrics"]
    width = metrics["size_px"][0] * 160 / metrics["density_dpi"]
    wide = width / metrics["font_scale"] >= 360
    variants = [
        (
            "focus_grid",
            ["primary", "summary", "peer grid" if wide else "peer rows", "entries"],
            "Reach the exception immediately. Compare peers in pairs at normal width.",
            "Long values can wrap in tiles. Keep focus order row-major.",
        ),
        (
            "split_summary",
            [
                "summary beside primary" if wide else "summary then primary",
                "entries",
                "peer rows",
            ],
            "Place the overall context next to the decision. Separate unassigned entries from detail.",
            "Check that the intervening activity list does not obscure remaining actions.",
        ),
        (
            "ledger",
            ["summary", "primary and peers in one list", "entries"],
            "Keep all peers adjacent for a continuous comparison.",
            "The primary action may be less prominent.",
        ),
    ]
    out = []
    for style, order, benefit, risk in (
        variants[:2] if truth.entries or wide else [variants[0], variants[2]]
    ):
        study = {
            "id": style,
            "order": order,
            "benefit": benefit,
            "risk": risk,
            "entry_point": "CompositionPreview",
            "primary": truth.primary,
            "peer_columns": 2 if style == "focus_grid" and wide else 1,
        }
        if args.get("include_kotlin"):
            study["kotlin"] = prototype(truth, style)
        out.append(study)
    return {
        "fixture_sha256": checksum,
        "baseline_sha256": obs["png_sha256"],
        "width_dp": width,
        "baseline": metrics,
        "options": out,
        "retest": [
            "Render both studies at the same viewport and font scale.",
            "Verify fixture, primary, detail and return, including large text.",
            "Compare actual layouts with P1. A score alone must not decide the winner.",
        ],
        "scope": "Independent collection prototypes. No baseline writes. Preserve project tokens and real state when implementing. Structural difference and usability require rendered checks.",
    }
