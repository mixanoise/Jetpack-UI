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
    ("tokens", "generate_theme.py", [EX+"design-tokens.json", "--check"]),
    ("ux", "validate_ux_flow.py", [EX+"ux-flow.json"]),
    ("audit_contract", "validate_visual_audit.py", [EX+"visual-audit.json"]),
    ("motion", "validate_motion.py", [EX+"motion-contract.json", "--tokens", EX+"design-tokens.json"]),
    ("reference", "validate_reference.py", [EX+"reference-contract.json"]),
    ("patterns", "find_patterns.py", ["--check"]),
    ("art_direction", "validate_art_direction.py", [EX+"art-direction-contract.json"]),
    ("dna", "design_dna.py", ["validate", EX+"DESIGN-DNA.json", "--art", EX+"art-direction-contract.json", "--tokens", EX+"design-tokens.json"]),
]
def run_check(name, script, args, incomplete_codes=()):
    cmd = [sys.executable, str(ROOT / "scripts" / script), *map(str, args)]
    try:
        p = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True, timeout=90)
        status = "PASS" if p.returncode == 0 else "INCOMPLETE" if p.returncode in incomplete_codes else "FAIL"
        return {"id": name, "status": status, "exit_code": p.returncode,
                "command": cmd, "stdout": p.stdout[-16000:], "stderr": p.stderr[-4000:]}
    except (OSError, subprocess.TimeoutExpired) as exc:
        return {"id": name, "status": "INCOMPLETE", "exit_code": None, "command": cmd, "error": str(exc)}

def run(project=None, reports=()):
    checks = [run_check(*entry) for entry in CHECKS]
    if project is not None:
        root = Path(project).resolve()
        args = [str(root)]
        for report in reports:
            args += ["--report", str(Path(report).resolve())]
        checks += [run_check("material_lexical_and_supplied_reports", "check_material_free.py", args, (2,)),
                   run_check("source_heuristics", "ui_tools.py", ["lint", str(root)], (2,))]
    else:
        checks += [{"id": "material_lexical_and_supplied_reports", "status": "NOT_RUN"},
                   {"id": "source_heuristics", "status": "NOT_RUN"}]
    states = {c["status"] for c in checks}
    status = "FAIL" if "FAIL" in states else "INCOMPLETE" if "INCOMPLETE" in states or "NOT_RUN" in states else "CHECKS_PASS"
    return {"status": status, "checks": checks, "scope": "bundled example contracts plus optional lexical project checks, not project contract validation",
            "android_build": "NOT_RUN", "render": "NOT_RUN", "device_accessibility": "NOT_RUN",
            "dependency_coverage_verified": False, "production_ready": False}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--project", type=Path)
    p.add_argument("--report", type=Path, action="append", default=[])
    a = p.parse_args()
    if a.report and a.project is None:
        p.error("--report requires --project")
    result = run(a.project, a.report)
    print(json.dumps(result, indent=2, ensure_ascii=False))
    return {"FAIL":1, "INCOMPLETE":2, "CHECKS_PASS":0}[result["status"]]

if __name__ == "__main__":
    sys.exit(main())
