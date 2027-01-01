import copy
import tempfile
import unittest
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import living_design as living

class LivingDesignTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.project = Path(self.temp.name)
        self.profile = living.load(ROOT / "examples/DESIGN-DNA.json")
        self.art = living.load(ROOT / "examples/art-direction-contract.json")
        self.tokens = living.load(ROOT / "examples/design-tokens.json")
        self.screen = living.load(ROOT / "examples/screen-identity.json")
        self.root = self.project / "design"

    def init(self, approved=False):
        if approved:
            self.profile["approval"] = "approved"
        return living.initialize(self.project, self.profile, self.art, self.tokens)

    def write(self, name, obj):
        import json
        (self.root / name).write_text(json.dumps(obj), encoding="utf-8")

    def register(self):
        self.write("SCREENS/finance-overview.json", self.screen)
        row = {"id": "finance-overview", "declaration": "SCREENS/finance-overview.json", "baselines": []}
        self.write("SCREEN-REGISTRY.json", {"version": "1.0", "product_id": self.profile["product_id"], "screens": [row]})
        return row

    def baseline(self):
        row = self.register()
        path = self.root / "VISUAL-BASELINES/finance-overview/fixture.png"
        path.parent.mkdir()
        # Synthetic signature-only bytes test hash plumbing, NOT a usable render.
        path.write_bytes(b"\x89PNG\r\n\x1a\nfixture")
        row["baselines"].append({"path": path.relative_to(self.root).as_posix(), "sha256": living.digest(path),
                                 "identity_fingerprint": living.current(self.root)[-1], "capture_context": ["synthetic unit test only"]})
        self.write("SCREEN-REGISTRY.json", {"version": "1.0", "product_id": self.profile["product_id"], "screens": [row]})
        return path, row

    def test_initialize(self):
        self.assertEqual(self.init()["status"], "INITIALIZED")
        self.assertTrue((self.root / "REVISIONS/00000001.json").is_file())
        self.assertEqual(living.check(self.project)["status"], "REVIEW_REQUIRED")

    def test_existing_never_overwritten(self):
        self.init()
        old = (self.root / "DESIGN-DNA.json").read_bytes()
        with self.assertRaises(FileExistsError):
            self.init(True)
        self.assertEqual((self.root / "DESIGN-DNA.json").read_bytes(), old)

    def test_invalid_input_no_directory(self):
        self.profile["traits"]["density"] = -1
        with self.assertRaises(ValueError):
            self.init()
        self.assertFalse(self.root.exists())

    def test_initial_revision(self):
        self.profile["revision"] = 2
        with self.assertRaises(ValueError):
            self.init()

    def test_register_and_missing_baseline(self):
        self.init(True)
        self.register()
        result = living.check(self.project)
        self.assertEqual(result["status"], "REVIEW_REQUIRED")
        self.assertEqual(result["screens"][0]["declaration_status"], "MATCH")
        self.assertEqual(result["visual_validation"], "NOT_RUN")

    def test_undeclared_screen(self):
        self.init()
        self.write("SCREENS/other.json", self.screen)
        self.assertEqual(living.check(self.project)["status"], "CONFLICT")

    def test_unrecorded_token_change(self):
        self.init()
        self.tokens["spacing"]["screenGap"] += 1
        self.write("TOKENS.json", self.tokens)
        self.assertEqual(living.check(self.project)["status"], "CONFLICT")
        self.assertEqual(living.revision_plan(self.project)["status"], "CONFLICT")

    def test_record_and_stale_screen(self):
        self.init(True)
        self.register()
        self.profile["revision"] = 2
        self.write("DESIGN-DNA.json", self.profile)
        self.assertEqual(living.revision_plan(self.project)["status"], "READY_TO_RECORD")
        self.assertEqual(living.record(self.project, "Test decision")["revision"], 2)
        self.assertEqual(living.check(self.project)["status"], "CONFLICT")
        self.screen["dna_revision"] = 2
        self.write("SCREENS/finance-overview.json", self.screen)
        self.assertEqual(living.check(self.project)["status"], "REVIEW_REQUIRED")

    def test_locked_role_change(self):
        self.init()
        self.profile["revision"] = 2
        self.tokens["spacing"]["touchTarget"] = 52
        self.write("DESIGN-DNA.json", self.profile)
        self.write("TOKENS.json", self.tokens)
        self.assertIn("spacing.touchTarget", living.revision_plan(self.project)["changed_or_unlocked_roles"])

    def test_unlocked_role(self):
        self.init()
        self.profile["revision"] = 2
        self.profile["locked_roles"].remove("colors.primary")
        self.write("DESIGN-DNA.json", self.profile)
        self.assertIn("colors.primary", living.revision_plan(self.project)["changed_or_unlocked_roles"])

    def test_revision_gap(self):
        self.init()
        self.profile["revision"] = 3
        self.write("DESIGN-DNA.json", self.profile)
        with self.assertRaises(ValueError):
            living.record(self.project, "skip")

    def test_history_hash_change(self):
        self.init()
        name = "REVISIONS/00000001.json"
        row = living.load(self.root / name)
        row["profile"]["traits"]["density"] += 1
        self.write(name, row)
        with self.assertRaisesRegex(ValueError, "fingerprint"):
            living.check(self.project)

    def test_baseline_declaration_only(self):
        self.init(True)
        self.baseline()
        result = living.check(self.project)
        self.assertEqual(result["status"], "CONTEXT_MATCH")
        self.assertEqual(result["visual_validation"], "NOT_RUN")
        self.assertFalse(result["approval_authenticated"])

    def test_baseline_byte_change(self):
        self.init(True)
        path, _ = self.baseline()
        path.write_bytes(path.read_bytes() + b"changed")
        self.assertEqual(living.check(self.project)["status"], "CONFLICT")

    def test_stale_baseline(self):
        self.init(True)
        self.baseline()
        self.profile["revision"] = 2
        self.screen["dna_revision"] = 2
        self.write("DESIGN-DNA.json", self.profile)
        self.write("SCREENS/finance-overview.json", self.screen)
        living.record(self.project, "Test decision")
        self.assertEqual(living.check(self.project)["status"], "REVIEW_REQUIRED")

    def test_unsafe_path(self):
        self.init()
        with self.assertRaises(ValueError):
            living.safe_file(self.root, "../outside.json")

    def test_missing_screen(self):
        self.init()
        self.register()
        (self.root / "SCREENS/finance-overview.json").unlink()
        with self.assertRaises(ValueError):
            living.check(self.project)

    def test_duplicate_screen(self):
        self.init()
        row = self.register()
        self.write("SCREEN-REGISTRY.json", {"version": "1.0", "product_id": self.profile["product_id"], "screens": [row, row]})
        with self.assertRaisesRegex(ValueError, "duplicate"):
            living.check(self.project)

    def test_symlink_baseline(self):
        self.init(True)
        path, _ = self.baseline()
        target = self.project / "outside.png"
        target.write_bytes(path.read_bytes())
        path.unlink()
        try:
            path.symlink_to(target)
        except OSError:
            self.skipTest("symlink unavailable")
        with self.assertRaisesRegex(ValueError, "symlink"):
            living.check(self.project)

    def test_record_does_not_approve(self):
        self.init()
        self.profile["revision"] = 2
        self.write("DESIGN-DNA.json", self.profile)
        result = living.record(self.project, "Draft revision")
        self.assertFalse(result["approval_authenticated"])
        self.assertEqual(living.load(self.root / "REVISIONS/00000002.json")["profile"]["approval"], "draft")

if __name__ == "__main__":
    unittest.main()
