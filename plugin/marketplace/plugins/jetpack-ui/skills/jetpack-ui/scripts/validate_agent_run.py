#!/usr/bin/env python3
"""Validate a declared review ledger; never execute or authenticate agents."""
import argparse
import binascii
import hashlib
import json
import re
import sys
from pathlib import Path, PureWindowsPath

from generate_theme import load
from validate_art_direction import fields, nonempty, texts, require

ROOT = Path(__file__).resolve().parents[1]
MAX_TARGETS = 100
GATES = {"scope", "design", "build", "material_free", "visual", "accessibility", "interaction", "performance", "identity", "motion"}
BASE = {
    "design": {"scope", "design", "accessibility"},
    "build": {"scope", "build", "material_free", "visual", "accessibility", "interaction"},
    "redesign": {"scope", "design", "build", "material_free", "visual", "accessibility", "interaction"},
    "audit": {"scope", "visual", "accessibility"},
}
ROLES = {"orchestrator", "art-director", "ux-architect", "ui-designer",
         "compose-engineer", "motion-designer", "accessibility-expert",
         "visual-critic", "performance-expert"}
GATE_OWNERS = {
    "scope": {"orchestrator"}, "design": {"art-director", "ui-designer", "ux-architect"},
    "build": {"compose-engineer"}, "material_free": {"compose-engineer", "performance-expert"},
    "visual": {"visual-critic"}, "accessibility": {"accessibility-expert"},
    "interaction": {"ux-architect", "compose-engineer"}, "performance": {"performance-expert"},
    "identity": {"art-director", "ui-designer", "visual-critic"},
    "motion": {"motion-designer", "compose-engineer", "accessibility-expert"},
}

def gate_map(rows, label):
    require(isinstance(rows, list), label + ": expected list")
    result = {}
    for gate in rows:
        fields(gate, {"id", "status", "evidence"}, label)
        gid = gate["id"]
        require(isinstance(gid, str) and gid in GATES and gid not in result, label + ": invalid or duplicate gate")
        require(gate["status"] in ("PASS", "FAIL", "NOT_RUN", "N/A"), label + ": invalid status")
        texts(gate["evidence"], 0, MAX_TARGETS + 20 if gid in ("visual", "identity") else 20, label + " evidence")
        require(gate["status"] == "NOT_RUN" or bool(gate["evidence"]), label + ": evidence or rationale required")
        result[gid] = gate
    return result

def png_structure(data):
    """Verify chunk bounds and CRCs. This is not a decoder or an assessment of the picture."""
    if data[:8] != b"\x89PNG\r\n\x1a\n" or data[8:16] != b"\0\0\0\rIHDR":
        return False
    if not int.from_bytes(data[16:20],"big") or not int.from_bytes(data[20:24],"big"):
        return False
    view, offset, pixels = memoryview(data), 8, False
    while offset + 12 <= len(data):
        length = int.from_bytes(view[offset:offset+4], "big")
        tag = data[offset+4:offset+8]
        end = offset + 8 + length
        if end + 4 > len(data) or (tag == b"IHDR" and offset != 8):
            return False
        if binascii.crc32(view[offset+4:end]) != int.from_bytes(view[end:end+4], "big"):
            return False
        if tag == b"IDAT" and length:
            pixels = True
        if tag == b"IEND":
            return pixels and length == 0 and end + 4 == len(data)
        offset = end + 4
    return False


def capture_status(root, name, expected):
    """Check an explicitly allowed relative PNG and digest. No network, execution or image scoring."""
    path = Path(name)
    win = PureWindowsPath(name)
    require(not path.is_absolute() and not win.anchor and ".." not in win.parts
            and ":" not in name and path.suffix.lower() == ".png", "expected relative PNG")
    require(isinstance(expected, str) and re.fullmatch(r"[a-f0-9]{64}", expected), "invalid capture digest")
    if root is None:
        return False
    base = Path(root).resolve()
    file = (base / path).resolve()
    require(base in file.parents, "capture escapes evidence directory")
    if not file.is_file() or not 45 < file.stat().st_size <= 64 * 1024 * 1024:
        return False
    data = file.read_bytes()
    # This only binds a declaration to the submitted bytes. The critic must open and inspect them.
    return hashlib.sha256(data).hexdigest() == expected and png_structure(data)


def review_identity(run, reports, root):
    """Return explicit gaps. Old redesign records cannot attest to independent rendered review."""
    summary = run.get("composition")
    if summary is None:
        if run["scope"] == "redesign" or "identity" in run["required_gates"] or any(
            gate["id"] == "identity" and gate["status"] == "PASS" for gate in run["final_gates"]
        ):
            return ["redesign or identity review needs a 1.2 composition record"]
        return []
    fields(summary, {"intent", "basis", "targets", "observations"}, "composition")
    intent = summary["intent"]
    require(intent in ("open", "fixed", "maintenance"), "unknown composition intent")
    nonempty(summary["basis"], "brief or locked region")
    targets = summary["targets"]
    rows = summary["observations"]
    texts(targets, 0, MAX_TARGETS, "screen and state targets")
    require(isinstance(rows, list) and len(rows) <= len(targets), "invalid composition observations")
    require(intent != "maintenance" or run["scope"] != "redesign", "redesign cannot use maintenance intent")
    if intent != "open":
        require(not targets and not rows, "fixed work cannot claim original composition")
        return []
    require(bool(targets), "open work needs a named screen and state")
    critic = next((r for r in run["reports"] if r["role"] == "visual-critic"), None)
    gate = next((g for role, g in reports.get("identity", []) if role == "visual-critic"), None)
    visual = next((g for role, g in reports.get("visual", []) if role == "visual-critic"), None)
    issues = []
    if "visual" not in run["required_gates"]:
        issues.append("visual omitted from required gates")
    if "identity" not in run["required_gates"]:
        issues.append("identity omitted from required gates")
    if not critic or critic["actor"] == "parent" or not gate or gate["status"] != "PASS":
        issues.append("missing independent visual critic identity pass")
    if not any(role == "visual-critic" and g["status"] == "PASS" for role,g in reports.get("visual", [])):
        issues.append("missing visual review on the same snapshot")
    seen, renders = set(), set()
    for row in rows:
        fields(row, {"target", "render", "sha256", "relationship", "benefit", "tradeoff"}, "observation")
        for k, v in row.items():
            nonempty(v, k)
        target, name = row["target"], row["render"]
        require(target in targets and target not in seen, "unknown or duplicate reviewed state")
        seen.add(target)
        if not gate or not visual or name not in gate["evidence"] or name not in visual["evidence"]:
            issues.append("unlinked capture for " + target)
        if not capture_status(root, name, row["sha256"]):
            issues.append("missing, changed or unchecked PNG for " + target)
        renders.add(row["sha256"])
    if seen != set(targets):
        issues.append("missing reviewed states")
    if len(renders) != len(rows):
        issues.append("multiple states require distinct renders")
    return issues


def validate(run, *, renders=None, expected_gates=()):
    require(isinstance(run, dict), "expected a ledger object")
    latest = run.get("version") == "1.2"
    fields(run, {"version", "task_id", "scope", "execution_mode", "review_snapshot", "dna_fingerprint",
                 "required_gates", "reports", "final_gates", "blockers"} | ({"composition"} if latest else set()), "run")
    require(run["version"] in ("1.0","1.1","1.2"), "unsupported version")
    tracked = run["version"] != "1.0"
    nonempty(run["task_id"], "task ID")
    nonempty(run["review_snapshot"], "snapshot")
    require(isinstance(run["scope"], str) and run["scope"] in BASE, "unknown scope")
    mode = run["execution_mode"]
    require(mode in (("native", "mixed", "sequential") if tracked else ("sequential",)),
            "use 1.1 or 1.2 for native or mixed reports and declare actors")
    dna = run["dna_fingerprint"]
    require(dna is None or isinstance(dna, str) and re.fullmatch(r"[a-f0-9]{64}", dna), "invalid DNA fingerprint")
    texts(run["required_gates"], 1, len(GATES), "required gates")
    required = set(run["required_gates"])
    expected = set(expected_gates)
    require(expected <= GATES, "unknown expected gate")
    if run["scope"] == "audit" and "motion" in required | expected:
        expected.add("interaction")
    require(BASE[run["scope"]] <= required <= GATES, "missing mandatory or unknown gate")
    require(dna is None or "identity" in required, "identity gate required with DNA")
    texts(run["blockers"], 0, 50, "blockers")
    final = gate_map(run["final_gates"], "final gates")
    require(required <= set(final), "missing final gate")
    require(all(final[g]["status"] != "N/A" for g in required), "required gate cannot be N/A")
    require(isinstance(run["reports"], list) and len(run["reports"]) <= 9, "invalid reports")
    seen, reports, delegates, local = set(), {}, set(), set()
    for report in run["reports"]:
        keys = {"role", "task_id", "snapshot", "dna_fingerprint", "changed_files", "findings", "gates"}
        fields(report, keys | ({"actor"} if tracked else set()), "report")
        role = report["role"]
        require(isinstance(role, str) and role in ROLES and role not in seen, "unknown or duplicate role")
        seen.add(role)
        if tracked:
            actor = report["actor"]
            nonempty(actor, "agent or parent")
            require(actor == actor.strip(), "invalid actor")
            if actor == "parent":
                if role != "orchestrator":
                    local.add(role)
            else:
                require(role != "orchestrator", "final scope belongs to parent")
                require(actor not in delegates, "a single actor cannot claim independent roles")
                delegates.add(actor)
                require(report["gates"] or report["findings"], "empty delegate report")
        require(report["task_id"] == run["task_id"], "task mismatch")
        require(report["snapshot"] == run["review_snapshot"], "stale review snapshot")
        require(report["dna_fingerprint"] == dna, "stale DNA fingerprint")
        texts(report["changed_files"], 0, 200, "changed files")
        require(not report["changed_files"] or role == "compose-engineer" and run["scope"] in ("build", "redesign"), "unauthorized write declaration")
        texts(report["findings"], 0, 100, "findings")
        for gid, gate in gate_map(report["gates"], role).items():
            require(role in GATE_OWNERS[gid], "gate outside role ownership")
            reports.setdefault(gid, []).append((role, gate))
    if tracked:
        actual = "mixed" if delegates and local else "native" if delegates else "sequential"
        require(mode == actual, "execution mode disagrees with actor declarations")
    require(set(reports) <= set(final), "specialist gate omitted from final ledger")
    for gid, gate in final.items():
        peers = reports.get(gid, [])
        statuses = [row[1]["status"] for row in peers]
        if any(status == "FAIL" for status in statuses):
            require(gate["status"] == "FAIL", "failed specialist gate cannot be overridden")
        if gate["status"] == "PASS":
            reported = {role for role, _ in peers}
            if tracked:
                require(bool(reported), "PASS requires an eligible owner")
            else:
                require(GATE_OWNERS[gid] <= reported, "PASS lacks reports from every gate owner")
            require(all(status == "PASS" for status in statuses), "PASS masks incomplete specialist check")
    failed = sorted(g for g, row in final.items() if row["status"] == "FAIL")
    gaps = review_identity(run, reports, renders)
    missing = sorted(expected - required)
    pending = sorted({g for g in required if final[g]["status"] != "PASS"} | set(missing)
                     | ({"identity"} if gaps else set()))
    status = "BLOCKED" if failed or run["blockers"] else "INCOMPLETE" if pending else "DECLARED_PASS"
    return {"status": status, "failed_gates": failed, "pending_required_gates": pending,
            "missing_planned_gates": missing,
            "identity_gaps": gaps, "execution_mode": mode, "declared_delegates": sorted(delegates),
            "independent_review_verified": False,
            "evidence_authenticated": False, "release_approved": False}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("ledger", type=Path)
    p.add_argument("--renders", type=Path, help="Authorize checking submitted PNGs beneath this directory")
    p.add_argument("--require", choices=sorted(GATES), action="append", default=[],
                   help="Repeat for requested gates. A ledger cannot silently drop a planned check.")
    args = p.parse_args()
    result = validate(load(args.ledger), renders=args.renders, expected_gates=args.require)
    print(json.dumps(result, indent=2))
    return {"BLOCKED": 1, "INCOMPLETE": 2, "DECLARED_PASS": 0}[result["status"]]

if __name__ == "__main__":
    try:
        sys.exit(main())
    except (ValueError, TypeError, KeyError, OSError) as exc:
        sys.exit(f"Error: {exc}")
