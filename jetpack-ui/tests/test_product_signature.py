"""Observable regression cases for product composition and review, independent of a renderer."""
import base64
import hashlib
import json
import sys
import tempfile
import unittest
from unittest.mock import patch
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))

import agent_brief
import design_dna
import product_options
import validate_agent_run as ledger
import validate_visual_audit as audit


def example(name):
    return json.loads((ROOT / "examples" / (name + ".json")).read_text(encoding="utf-8"))


def gate(name):
    return {"id": name, "status": "PASS", "evidence": ["sample.png"]}


class IdentityReviewTests(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.folder = Path(tmp.name)
        self.data = base64.b64decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk"
            "+A8AAQUBAScY42YAAAAASUVORK5CYII="
        )
        self.image = self.folder / "sample.png"
        self.image.write_bytes(self.data)
        self.required = sorted(ledger.BASE["redesign"] | {"identity"})
        assignments = {
            "orchestrator": ["scope"],
            "ui-designer": ["design"],
            "compose-engineer": ["material_free", "build", "interaction"],
            "visual-critic": ["visual", "identity"],
            "accessibility-expert": ["accessibility"],
        }
        reports = [
            dict(role=role, actor="parent" if role == "orchestrator" else "demo/" + role,
                 task_id="demo", snapshot="trial", dna_fingerprint=None, changed_files=[],
                 findings=[], gates=[gate(g) for g in gates])
            for role, gates in assignments.items()
        ]
        self.composition = {
            "intent": "open", "basis": "synthetic review", "targets": ["review:changed"],
            "observations": [dict(target="review:changed", render="sample.png",
                                  sha256=hashlib.sha256(self.data).hexdigest(),
                                  relationship="Interval linked to selected entries",
                                  benefit="Compare the filtered subtotal", tradeoff="Fewer rows")],
        }
        self.run = dict(version="1.2", scope="redesign", task_id="demo", execution_mode="native",
                        review_snapshot="trial", dna_fingerprint=None, required_gates=self.required,
                        reports=reports, final_gates=[gate(g) for g in self.required],
                        composition=self.composition, blockers=[])

    def status(self):
        return ledger.validate(self.run, renders=self.folder)["status"]

    def test_formal_record_only(self):
        self.assertEqual(self.status(), "DECLARED_PASS")
        self.assertFalse(ledger.validate(self.run, renders=self.folder)["evidence_authenticated"])

    def test_missing_gate_without_dna(self):
        self.required.remove("identity")
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_author_only_does_not_pass(self):
        self.run["reports"][1]["gates"].append(self.run["reports"][3]["gates"].pop())
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_legacy_redesign_remains_pending(self):
        self.run.pop("composition")
        self.run["version"] = "1.1"
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_local_reviewer_is_not_independent(self):
        self.run["reports"][3]["actor"] = "parent"
        self.run["execution_mode"] = "mixed"
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_evidence_requires_explicit_directory(self):
        self.assertEqual(ledger.validate(self.run)["pending_required_gates"], ["identity"])

    def test_stale_capture(self):
        self.image.write_bytes(b"changed")
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_no_capture(self):
        self.image.unlink()
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_missing_target_and_repeated_png(self):
        self.composition["targets"].append("detail:chosen")
        self.assertEqual(self.status(), "INCOMPLETE")
        self.composition["observations"].append(dict(self.composition["observations"][0], target="detail:chosen"))
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_unsafe_path(self):
        for bad in ["../sample.png", "/sample.png", "D:\\sample.png", "..\\sample.png", "page.htm"]:
            self.composition["observations"][0]["render"] = bad
            self.assertRaises(ValueError, self.status)

    def test_fixed_review_retains_fidelity(self):
        self.composition.update(intent="fixed", basis="Approved placement", targets=[], observations=[])
        self.assertEqual(self.status(), "DECLARED_PASS")
        self.composition["intent"] = "maintenance"
        self.assertRaises(ValueError, self.status)

    def test_unlinked_critic_evidence(self):
        self.run["reports"][3]["gates"][-1]["evidence"] = ["other.png"]
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_unlinked_visual_evidence(self):
        self.run["reports"][3]["gates"][0]["evidence"] = ["absent.png"]
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_project_scale_and_duplicate_across_three_or_more_states(self):
        # Exercise count and cross-link logic separately from file I/O.
        original = self.composition["observations"][0]
        targets = ["item-" + str(n) for n in range(100)]
        rows = [dict(original, target=t, render=t + ".png", sha256=hashlib.sha256(t.encode()).hexdigest())
                for t in targets]
        self.composition.update(targets=targets, observations=rows)
        for g in self.run["reports"][3]["gates"]:
            g["evidence"] = [r["render"] for r in rows]
        with patch.object(ledger, "capture_status", return_value=True):
            self.assertEqual(self.status(), "DECLARED_PASS")
            rows[2]["sha256"] = rows[0]["sha256"]
            self.assertEqual(self.status(), "INCOMPLETE")

    def test_rehashed_damaged_capture(self):
        damaged = self.data[:-13] + bytes([self.data[-13] ^ 1]) + self.data[-12:]
        self.image.write_bytes(damaged)
        self.composition["observations"][0]["sha256"] = hashlib.sha256(damaged).hexdigest()
        self.assertEqual(self.status(), "INCOMPLETE")
        self.assertFalse(ledger.png_structure(self.data + b"trailing"))
        self.assertFalse(ledger.png_structure(self.data[:30] + self.data[33:]))

    def test_legacy_build_cannot_claim_visual_identity(self):
        self.run.pop("composition")
        self.run.update(scope="build", version="1.1")
        self.assertEqual(self.status(), "INCOMPLETE")

    def test_open_templates_are_incomplete(self):
        self.assertEqual(ledger.validate(example("agent-run-open"))["status"], "INCOMPLETE")
        self.assertEqual(audit.summarize(example("visual-audit-open"))["report_status"], "INCOMPLETE")

    def test_version_two_needs_render(self):
        report = example("visual-audit")
        report["version"] = 2
        self.assertRaises(ValueError, audit.summarize, report)
        report["gates"]["identity"] = dict(status="PASS", basis="static", evidence="Template")
        self.assertRaises(ValueError, audit.summarize, report)
        report["gates"]["identity"].update(basis="render")
        self.assertEqual(audit.summarize(report)["report_status"], "INCOMPLETE")
        report["gates"]["identity"].update(status="FAIL")
        self.assertEqual(audit.summarize(report)["report_status"], "BLOCKED")

    def test_local_expression_preserves_the_rule(self):
        profile, screen, contract, tokens = map(
            example, ("DESIGN-DNA", "screen-identity", "art-direction-contract", "design-tokens"))
        profile["approval"] = "approved"
        screen.update(screen_id="receipt")
        screen["application"].update(subject="An individual transaction", interaction="Show the source interval on return")
        self.assertEqual(design_dna.compare(profile, screen, contract, tokens)["status"], "MATCH")
        screen["application"]["rule"] = "Replace the source period by the most recent month"
        self.assertRaises(ValueError, design_dna.compare, profile, screen, contract, tokens)


class WorkAreaTests(unittest.TestCase):
    def test_complex_brief_distinguishes_a_work_area_from_a_feed(self):
        facts = ["inspect", "multiple-objects", "dense", "independent-scroll"]
        wide = product_options.options(["review"], facts, True, width=1240, height=720)
        self.assertTrue({"LAY-007", "LAY-009", "LAY-019", "LAY-047", "LAY-050"} <= set(wide["patterns"]))
        self.assertIn("anchor", " ".join(p["compact"] for p in wide["decisions"]["review"]))
        compact = product_options.options(["review"], facts, True, width=393)
        self.assertTrue({"LAY-007", "LAY-009", "LAY-050"}.isdisjoint(compact["patterns"]))
        self.assertIn("independent-scroll", compact["unused_facts"])
        self.assertIn("LAY-008", product_options.options(["monitor"], facts, width=840)["patterns"])

    def test_shared_consequences_and_viewport(self):
        options = product_options.options(["configure"], ["canvas", "paired-values"], width=640, height=320, font_scale=1.5)
        self.assertTrue({"LAY-012", "LAY-033", "LAY-034", "LAY-036", "LAY-037"} <= set(options["patterns"]))
        self.assertFalse({"LAY-009", "LAY-050"} & set(options["patterns"]))
        self.assertRaises(ValueError, product_options.options, ["review"], width=-1)
        self.assertRaises(ValueError, product_options.options, ["monitor"], font_scale=float("nan"))

    def test_locked_review_does_not_force_originality(self):
        plan = agent_brief.plan("build", open_layout=False, review=True)
        roles = sum(plan["phases"], [])
        self.assertFalse(plan["identity_review"])
        self.assertNotIn("art-director", roles)
        self.assertIn("visual-critic", roles)
        self.assertIn("accessibility-expert", roles)
        self.assertIn("performance-expert", sum(agent_brief.plan("build", open_layout=False, performance=True)["phases"], []))

    def test_explicit_motion_review_survives_direct_routing(self):
        for scope in ("build", "audit"):
            roles = sum(agent_brief.plan(scope, small=True, motion=True)["phases"], [])
            self.assertEqual(roles.count("motion-designer"), 1)
            self.assertNotIn("compose-engineer", roles)
        self.assertEqual(agent_brief.plan("audit", small=True, motion=True, sequential=True)["phases"], [])

    def test_scaled_text_needs_actual_reflow_trials(self):
        result = product_options.options(["review"], ["inspect"], width=1240, font_scale=2.0)
        self.assertIn("LAY-007", result["patterns"])
        self.assertTrue(any("longest labels" in r["compact"] for r in result["decisions"]["review"]))

    def test_plan_is_not_a_spawn(self):
        plan = agent_brief.plan("redesign")
        self.assertTrue(plan["identity_review"])
        self.assertFalse(plan["spawned"])
        for role in agent_brief.ROLES:
            self.assertIn("references/product-signature.md", agent_brief.instructions(role))
