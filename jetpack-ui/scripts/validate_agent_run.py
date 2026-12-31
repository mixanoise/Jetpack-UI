#!/usr/bin/env python3
"""Validate a declared review ledger; never execute or authenticate agents."""
import argparse
import json
import re
import sys
from pathlib import Path

from generate_theme import load
from validate_art_direction import fields, nonempty, texts, require

ROOT = Path(__file__).resolve().parents[1]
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
        texts(gate["evidence"], 0, 20, label + " evidence")
        require(gate["status"] == "NOT_RUN" or bool(gate["evidence"]), label + ": evidence or rationale required")
        result[gid] = gate
    return result

def validate(run):
    fields(run, {"version", "task_id", "scope", "execution_mode", "review_snapshot", "dna_fingerprint",
                 "required_gates", "reports", "final_gates", "blockers"}, "run")
    require(run["version"] in ("1.0","1.1"), "unsupported version")
    tracked = run["version"] == "1.1"
    nonempty(run["task_id"], "task ID")
    nonempty(run["review_snapshot"], "snapshot")
    require(isinstance(run["scope"], str) and run["scope"] in BASE, "unknown scope")
    mode = run["execution_mode"]
    require(mode in (("native", "mixed", "sequential") if tracked else ("sequential",)),
            "use 1.1 for native or mixed reports and declare actors")
    dna = run["dna_fingerprint"]
    require(dna is None or isinstance(dna, str) and re.fullmatch(r"[a-f0-9]{64}", dna), "invalid DNA fingerprint")
    texts(run["required_gates"], 1, len(GATES), "required gates")
    required = set(run["required_gates"])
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
    pending = sorted(g for g in required if final[g]["status"] != "PASS")
    status = "BLOCKED" if failed or run["blockers"] else "INCOMPLETE" if pending else "DECLARED_PASS"
    return {"status": status, "failed_gates": failed, "pending_required_gates": pending,
            "execution_mode": mode, "declared_delegates": sorted(delegates),
            "independent_review_verified": False,
            "evidence_authenticated": False, "release_approved": False}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("ledger", type=Path)
    args = p.parse_args()
    result = validate(load(args.ledger))
    print(json.dumps(result, indent=2))
    return {"BLOCKED": 1, "INCOMPLETE": 2, "DECLARED_PASS": 0}[result["status"]]

if __name__ == "__main__":
    try:
        sys.exit(main())
    except (ValueError, TypeError, KeyError, OSError) as exc:
        sys.exit(f"Error: {exc}")
