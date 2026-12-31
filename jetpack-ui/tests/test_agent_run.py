import copy
import sys
try:
    import tomllib
except ImportError:
    tomllib = None
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import validate_agent_run as agent

class AgentRunTests(unittest.TestCase):
    def setUp(self):
        self.run = agent.load(ROOT / "examples/agent-run.json")

    def reject(self):
        with self.assertRaises(ValueError):
            agent.validate(self.run)

    def test_example(self):
        result = agent.validate(self.run)
        self.assertEqual(result["status"], "INCOMPLETE")
        self.assertFalse(result["release_approved"])
        self.assertFalse(result["evidence_authenticated"])

    def test_roles_and_native_templates(self):
        roles = agent.load(ROOT / "agents/roles.json")
        self.assertEqual(len(roles), 9)
        self.assertEqual({r["id"] for r in roles}, agent.ROLES)
        self.assertEqual([r["id"] for r in roles if r["access"] == "writer"], ["compose-engineer"])
        templates = ROOT / "adapters/codex/agents"
        self.assertEqual({p.name for p in templates.iterdir()},
                         {"jetpack-ui-" + role + ".toml" for role in agent.ROLES})
        for r in roles:
            name = "jetpack-ui-" + r["id"]
            for ref in r["references"]:
                self.assertTrue((ROOT / "references" / (ref + ".md")).is_file())
            raw = (templates / (name + ".toml")).read_text(encoding="utf-8")
            if tomllib is None:
                self.assertIn("name = " + agent.json.dumps(name), raw)
                continue
            co = tomllib.loads(raw)
            self.assertEqual(co["name"], name)
            self.assertTrue(co["description"])
            self.assertTrue(co["developer_instructions"])
            if r["access"] == "readonly":
                self.assertIn("Read-only role", co["developer_instructions"])
            self.assertNotIn("sandbox_mode", co)
            self.assertNotIn("approval_policy", co)

    def test_stale_snapshot(self):
        self.run["reports"][0]["snapshot"] = "older"
        self.reject()

    def test_stale_dna(self):
        self.run["reports"][0]["dna_fingerprint"] = "a" * 64
        self.reject()

    def test_missing_identity_gate(self):
        self.run["dna_fingerprint"] = "a" * 64
        self.reject()

    def test_role_write_forbidden(self):
        self.run["reports"][0]["changed_files"] = ["MainActivity.kt"]
        self.reject()

    def test_duplicate_report(self):
        self.run["reports"].append(copy.deepcopy(self.run["reports"][0]))
        self.reject()

    def test_invalid_scope_gate(self):
        self.run["scope"] = "build"
        self.reject()

    def test_missing_evidence(self):
        self.run["final_gates"][0]["status"] = "PASS"
        self.reject()

    def test_required_na(self):
        self.run["final_gates"][0].update(status="N/A", evidence=["not applicable"])
        self.reject()

    def test_unowned_gate(self):
        self.run["reports"][0]["gates"][0]["id"] = "build"
        self.reject()

    def test_pass_without_report(self):
        self.run["final_gates"][1].update(status="PASS", evidence=["claimed render"])
        self.reject()

    def test_failed_peer_cannot_be_overridden(self):
        self.run["reports"][0]["gates"][0].update(status="FAIL", evidence=["example defect"])
        self.reject()

    def test_failed_gate_blocks(self):
        self.run["reports"][0]["gates"][0].update(status="FAIL", evidence=["example defect"])
        self.run["final_gates"][1].update(status="FAIL", evidence=["example defect"])
        self.assertEqual(agent.validate(self.run)["status"], "BLOCKED")

    def test_peer_gate_cannot_be_omitted(self):
        self.run['reports'][2]['gates'].append({'id':'performance','status':'FAIL','evidence':['example defect']})
        self.reject()

    def test_blocker_blocks(self):
        self.run["blockers"] = ["unresolved dependency"]
        self.assertEqual(agent.validate(self.run)["status"], "BLOCKED")

    def complete_reports(self):
        for gate in self.run["final_gates"]:
            gate.update(status="PASS", evidence=["synthetic test evidence"])
        for report in self.run["reports"]:
            for gate in report["gates"]:
                gate.update(status="PASS", evidence=["synthetic test evidence"])
        self.run["reports"].extend([
            {
                "role": "orchestrator",
                "task_id": self.run["task_id"],
                "snapshot": self.run["review_snapshot"],
                "dna_fingerprint": self.run["dna_fingerprint"],
                "changed_files": [],
                "findings": [],
                "gates": [{"id": "scope", "status": "PASS", "evidence": ["synthetic test evidence"]}],
            },
            {
                "role": "compose-engineer",
                "task_id": self.run["task_id"],
                "snapshot": self.run["review_snapshot"],
                "dna_fingerprint": self.run["dna_fingerprint"],
                "changed_files": [],
                "findings": [],
                "gates": [{"id": "material_free", "status": "PASS", "evidence": ["synthetic test evidence"]}],
            },
        ])

    def test_declared_pass_not_approval(self):
        self.complete_reports()
        result = agent.validate(self.run)
        self.assertEqual(result["status"], "DECLARED_PASS")
        self.assertFalse(result["release_approved"])
        self.assertFalse(result["independent_review_verified"])

    def test_scope_pass_requires_orchestrator(self):
        self.run["required_gates"] = ["scope", "visual", "accessibility"]
        self.run["final_gates"] = [
            {"id": "scope", "status": "PASS", "evidence": ["self declared"]},
            {"id": "visual", "status": "NOT_RUN", "evidence": []},
            {"id": "accessibility", "status": "NOT_RUN", "evidence": []},
        ]
        self.run["reports"] = []
        self.reject()

    def test_partial_owner_pass_rejected(self):
        self.complete_reports()
        self.run["reports"] = [report for report in self.run["reports"] if report["role"] != "compose-engineer"]
        self.reject()

if __name__ == "__main__":
    unittest.main()
