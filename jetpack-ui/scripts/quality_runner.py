#!/usr/bin/env python3
"""Run fixed bundled checks and explicitly supplied dependency/source inputs."""
import argparse
import json
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
EX = "examples/"
CHECKS = [
    ("roles", "agent_brief.py", ["check"]),
    ("product_options", "product_options.py", ["monitor","--fact","series","--read-only"]),
    ("tokens", "generate_theme.py", [EX+"design-tokens.json", "--check"]),
    ("ux", "validate_ux_flow.py", [EX+"ux-flow.json"]),
    ("audit_contract", "validate_visual_audit.py", [EX+"visual-audit.json","--structure-only"]),
    ("motion", "validate_motion.py", [EX+"motion-contract.json", "--tokens", EX+"design-tokens.json"]),
    ("reference", "validate_reference.py", [EX+"reference-contract.json"]),
    ("patterns", "find_patterns.py", ["--check"]),
    ("art_direction", "validate_art_direction.py", [EX+"art-direction-contract.json"]),
    ("dna", "design_dna.py", ["validate", EX+"DESIGN-DNA.json", "--art", EX+"art-direction-contract.json", "--tokens", EX+"design-tokens.json"]),
]
def run_check(name, script, args, incomplete_codes=()):
    cmd = [sys.executable, "-B", "-X", "utf8", str(ROOT / "scripts" / script), *map(str, args)]
    try:
        p = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=90)
        status = "PASS" if p.returncode == 0 else "INCOMPLETE" if p.returncode in incomplete_codes else "FAIL"
        return {"id": name, "status": status, "exit_code": p.returncode,
                "command": cmd, "stdout": p.stdout[-16000:], "stderr": p.stderr[-4000:]}
    except (OSError, subprocess.TimeoutExpired) as exc:
        return {"id": name, "status": "INCOMPLETE", "exit_code": None, "command": cmd, "error": str(exc)}

def run(project=None, reports=(), ledger=None, renders=None, expected_gates=()):
    if (expected_gates or renders is not None) and ledger is None:
        raise ValueError("Expected gates or renders require a ledger")
    checks = [run_check(*entry) for entry in CHECKS]
    if ledger is not None:
        args = [str(Path(ledger).absolute())]
        for gate in expected_gates:
            args += ["--require", gate]
        if renders is not None:
            args += ["--renders", str(Path(renders).absolute())]
        checks.append(run_check("declared_agent_ledger", "validate_agent_run.py", args, (2,)))
    if project is not None:
        root = Path(project).absolute()
        args = [str(root)]
        for report in reports:
            args += ["--report", str(Path(report).absolute())]
        checks += [run_check("material_lexical_and_supplied_reports", "check_material_free.py", args, (2,)),
                   run_check("source_heuristics", "ui_tools.py", ["lint", str(root)], (2,))]
    else:
        checks += [{"id": "material_lexical_and_supplied_reports", "status": "NOT_RUN"},
                   {"id": "source_heuristics", "status": "NOT_RUN"}]
    states = {c["status"] for c in checks}
    status = "FAIL" if "FAIL" in states else "INCOMPLETE" if "INCOMPLETE" in states or "NOT_RUN" in states else "CHECKS_PASS"
    return {"status": status, "checks": checks, "scope": "bundled example contracts plus optional lexical project checks, not project contract validation",
            "android_build": "NOT_RUN", "render": "NOT_RUN", "device_accessibility": "NOT_RUN",
            "agent_ledger": "SUPPLIED" if ledger is not None else "NOT_SUPPLIED",
            "independent_review_verified": False, "evidence_authenticated": False,
            "dependency_coverage_verified": False, "production_ready": False}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--project", type=Path)
    p.add_argument("--report", type=Path, action="append", default=[])
    p.add_argument("--ledger",type=Path,help="Also validate the declared review snapshot and role reports")
    p.add_argument("--renders", type=Path, help="Directory containing the ledger PNGs")
    p.add_argument("--require", action="append", default=[], help="Pass a planned gate to the ledger validator")
    a = p.parse_args()
    if (a.require or a.renders is not None) and a.ledger is None:
        p.error("--require and --renders require --ledger")
    if a.report and a.project is None:
        p.error("--report requires --project")
    result = run(a.project, a.report, a.ledger, a.renders, a.require)
    print(json.dumps(result, indent=2, ensure_ascii=True))
    return {"FAIL":1, "INCOMPLETE":2, "CHECKS_PASS":0}[result["status"]]

if __name__ == "__main__":
    sys.exit(main())
