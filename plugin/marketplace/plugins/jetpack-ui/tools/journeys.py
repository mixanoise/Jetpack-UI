"""Declarative, bounded UI journeys. Only data crosses into the test JVM."""

import hashlib
import json
from pathlib import Path

FIELDS = {
    "scenario": {
        "type": "object",
        "required": ["steps"],
        "additionalProperties": False,
        "properties": {
            "steps": {
                "type": "array",
                "minItems": 1,
                "maxItems": 16,
                "items": {"type": "object"},
            }
        },
        "description": "Live action tap/cancel/back (button)/scroll_to + target label, or assert. Optional expect/absent string lists, selected/unselected labels, unchanged bool, same_scroll_as prior step (0 initial).",
    },
    "scenario_path": {
        "type": "string",
        "description": "Absolute JSON instead of scenario. Recheck inherits.",
    },
}
ACTIONS = ("tap", "cancel", "back", "scroll_to", "assert")
LABELS = {"target", "selected", "unselected"}
ALLOWED = LABELS | {"action", "expect", "absent", "unchanged", "same_scroll_as"}


def _label(text):
    if (
        not isinstance(text, str)
        or not text.strip()
        or len(text) > 180
        or any(ord(c) < 32 for c in text)
    ):
        raise ValueError("Expected a non-empty scenario label, up to 180 characters")
    return " ".join(text.split()).casefold()


def validate(flow):
    if not isinstance(flow, dict) or set(flow) != {"steps"}:
        raise ValueError("Expected a scenario object with only steps")
    steps = flow["steps"]
    if not isinstance(steps, list) or not 1 <= len(steps) <= 16:
        raise ValueError("Expected 1 to 16 scenario steps")
    for idx, step in enumerate(steps, 1):
        if (
            not isinstance(step, dict)
            or set(step) - ALLOWED
            or step.get("action") not in ACTIONS
        ):
            raise ValueError(f"Invalid scenario step {idx}")
        if (step["action"] != "assert") != ("target" in step):
            raise ValueError(f"Step {idx}: target is required except on assert")
        if step["action"] == "assert" and not set(step).intersection(
            {"expect", "absent", "selected", "unselected", "same_scroll_as"}
        ):
            raise ValueError(f"Step {idx}: empty assertion")
        for k in LABELS.intersection(step):
            _label(step[k])
        if (
            "selected" in step
            and "unselected" in step
            and _label(step["selected"]) == _label(step["unselected"])
        ):
            raise ValueError("Cannot require both selection states for one control")
        sets = []
        for key in ("expect", "absent"):
            values = step.get(key, [])
            if (
                not isinstance(values, list)
                or len(values) > 12
                or (key in step and not values)
            ):
                raise ValueError(f"Step {idx}: use 1 to 12 phrases for {key}")
            sets.append({_label(v) for v in values})
        if sets[0] & sets[1]:
            raise ValueError(f"Step {idx}: contradictory expectations")
        if "unchanged" in step and type(step["unchanged"]) is not bool:
            raise ValueError("unchanged must be boolean")
        if "same_scroll_as" in step:
            prev = step["same_scroll_as"]
            if type(prev) is not int or not 0 <= prev < idx:
                raise ValueError(f"Step {idx}: reference an earlier scroll state")
    if len(encode(flow)) > 65536:
        raise ValueError("Scenario exceeds 64 KiB")
    return flow


def encode(flow):
    return json.dumps(
        flow, sort_keys=True, ensure_ascii=False, separators=(",", ":")
    ).encode("utf8")


def resolve(args, previous=None):
    if "scenario" in args and "scenario_path" in args:
        raise ValueError("Supply scenario or scenario_path once")
    if "scenario_path" in args:
        name = args["scenario_path"]
        if not isinstance(name, str) or name.startswith(("\\\\", "//")):
            raise ValueError("Expected an absolute local scenario_path")
        path = Path(name)
        if (
            not path.is_absolute()
            or path.suffix.lower() != ".json"
            or not path.is_file()
        ):
            raise ValueError("Expected an absolute local JSON scenario_path")
        with path.open("rb") as stream:
            raw = stream.read(65537)
        if len(raw) > 65536:
            raise ValueError("Scenario exceeds 64 KiB")
        flow = validate(json.loads(raw.decode("utf-8-sig")))
    elif "scenario" in args:
        flow = validate(args["scenario"])
    elif previous:
        flow = previous.get("scenario")
        if flow is not None:
            validate(flow)
    else:
        flow = None
    if previous and flow != previous.get("scenario"):
        raise ValueError("Scenario differs from baseline. Start a fresh review.")
    return flow


def collect(out, key, flow, size, capture):
    raw = (out / f"{key}-scenario.json").read_bytes()
    if len(raw) > 64 * 1024:
        raise ValueError("Oversized scenario status")
    result = json.loads(raw)
    if not isinstance(result, dict) or type(result.get("passed")) is not bool:
        raise ValueError("Invalid scenario status")
    records = result.get("steps")
    if not isinstance(records, list) or not 1 <= len(records) <= len(flow["steps"]):
        raise ValueError("Incomplete step status")
    for i, row in enumerate(records, 1):
        step = flow["steps"][i - 1]
        expected_pass = i < len(records) or result["passed"]
        if (
            not isinstance(row, dict)
            or row.get("passed") is not expected_pass
            or row.get("action") != step["action"]
            or row.get("index") != i
        ):
            raise ValueError("Unexpected step status")
        if not expected_pass and not row.get("error"):
            raise ValueError("Missing scenario failure reason")
        row["capture"] = capture(out, f"{key}-step-{i}", *size)
        if step["action"] == "cancel" and (
            expected_pass or (out / f"{key}-hold-{i}.png").exists()
        ):
            row["hold"] = capture(out, f"{key}-hold-{i}", *size)
    if result["passed"] and len(records) != len(flow["steps"]):
        raise ValueError("Not all requested steps ran")
    result["contract_sha256"] = hashlib.sha256(encode(flow)).hexdigest()
    return result


def summary(result, before=None):
    passed = result["passed"]
    steps = result["steps"]
    compact = {"passed": passed, "steps": len(steps)}
    if not passed:
        last = steps[-1]
        compact.update(
            failed_step=last["index"],
            action=last["action"],
            error=last["error"],
            evidence=last["capture"]["png"],
        )
    if before is not None:
        compact["change"] = (
            "regressed"
            if before["passed"] and not passed
            else "recovered"
            if not before["passed"] and passed
            else "still_failing"
            if not passed
            else "stable"
        )
    return compact
