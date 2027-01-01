import copy
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import design_dna as dna

class DesignDnaTests(unittest.TestCase):
    def setUp(self):
        self.profile = dna.theme.load(ROOT / "examples/DESIGN-DNA.json")
        self.screen = dna.theme.load(ROOT / "examples/screen-identity.json")
        self.art = dna.theme.load(ROOT / "examples/art-direction-contract.json")
        self.tokens = dna.theme.load(ROOT / "examples/design-tokens.json")

    def check(self):
        return dna.validate(self.profile, self.art, self.tokens)

    def compare(self):
        return dna.compare(self.profile, self.screen, self.art, self.tokens)

    def test_profile(self):
        result = self.check()
        self.assertEqual(result["status"], "PROFILE_VALID")
        self.assertEqual(result["approval"], "draft")
        self.assertEqual(len(result["guidance"]), 8)
        self.assertEqual(len(result["fingerprint_sha256"]), 64)
        self.assertEqual(result["visual_validation"], "NOT_RUN")

    def test_axis_bands(self):
        for n, expected in ((0,"low"), (33,"low"), (34,"mid"), (66,"mid"), (67,"high"), (100,"high")):
            self.profile["traits"]["density"] = n
            self.assertEqual(self.check()["guidance"]["density"]["band"], expected)

    def test_bad_axis_values(self):
        for n in (-1, 101, True, 3.5, "70"):
            with self.subTest(n=n):
                self.profile["traits"]["density"] = n
                with self.assertRaises(ValueError):
                    self.check()

    def test_missing_axis(self):
        self.profile["traits"].pop("density")
        with self.assertRaises(ValueError):
            self.check()

    def test_art_mismatch(self):
        self.profile["direction"]["primary"] = "organic"
        with self.assertRaises(ValueError):
            self.check()

    def test_unknown_token(self):
        self.profile["locked_roles"].append("colors.unknown")
        with self.assertRaises(ValueError):
            self.check()

    def test_decision_token_role(self):
        self.art["decisions"]["type"]["token_roles"].append("typography.unknown")
        self.profile["decisions"] = copy.deepcopy(self.art["decisions"])
        with self.assertRaises(ValueError):
            self.check()

    def test_token_contrast_failure(self):
        self.tokens["colors"]["light"]["onPrimary"] = self.tokens["colors"]["light"]["primary"]
        with self.assertRaises(ValueError):
            self.check()

    def test_fingerprint_stable_and_sensitive(self):
        first = self.check()["fingerprint_sha256"]
        self.assertEqual(first, self.check()["fingerprint_sha256"])
        reordered = dict(reversed(list(self.profile.items())))
        self.assertEqual(first, dna.fingerprint(reordered, self.art, self.tokens))
        self.profile["traits"]["density"] += 1
        self.assertNotEqual(first, self.check()["fingerprint_sha256"])
        self.tokens["spacing"]["screenGap"] += 1
        self.assertNotEqual(first, self.check()["fingerprint_sha256"])

    def test_draft_needs_review(self):
        self.assertEqual(self.compare()["status"], "REVIEW_REQUIRED")

    def test_approved_match(self):
        self.profile["approval"] = "approved"
        self.assertEqual(self.compare()["status"], "MATCH")

    def test_revision_conflict(self):
        self.screen["dna_revision"] = 2
        self.assertEqual(self.compare()["status"], "CONFLICT")

    def test_locked_override(self):
        self.screen["token_overrides"]["colors.primary"] = "#ffffff"
        self.assertEqual(self.compare()["status"], "CONFLICT")

    def test_unlocked_override(self):
        self.profile["approval"] = "approved"
        self.screen["token_overrides"]["spacing.xl"] = 20
        self.assertEqual(self.compare()["status"], "REVIEW_REQUIRED")

    def test_unknown_override(self):
        self.screen["token_overrides"]["colors.fake"] = "#ffffff"
        with self.assertRaises(ValueError):
            self.compare()

    def test_undocumented_change(self):
        self.screen["decisions"]["composition"]["decision"] = "Changed hierarchy"
        self.assertEqual(self.compare()["status"], "CONFLICT")

    def test_documented_change(self):
        self.profile["approval"] = "approved"
        self.screen["decisions"]["composition"]["decision"] = "Stack at compact width"
        self.screen["exceptions"] = [{"domain":"composition", "reason":"Narrow width"}]
        self.assertEqual(self.compare()["status"], "REVIEW_REQUIRED")

    def test_changed_owner_even_with_exception(self):
        self.screen["decisions"]["composition"]["owner"] = "luxury"
        self.screen["exceptions"] = [{"domain":"composition", "reason":"Test"}]
        self.assertEqual(self.compare()["status"], "CONFLICT")

    def test_unused_exception(self):
        self.screen["exceptions"] = [{"domain":"color", "reason":"No actual change"}]
        with self.assertRaises(ValueError):
            self.compare()

    def test_fake_verified(self):
        self.screen["verification"] = "PASS"
        with self.assertRaises(ValueError):
            self.compare()

    def test_pattern_mismatch(self):
        self.screen["patterns"] = ["SCR-999"]
        with self.assertRaises(ValueError):
            self.compare()

    def test_screen_patterns_outside_profile(self):
        self.profile["approval"] = "approved"
        self.screen["patterns"] = ["SCR-001", "SCR-002"]
        result = self.compare()
        self.assertEqual(result["status"], "REVIEW_REQUIRED")
        self.assertTrue(any("outside profile" in item for item in result["review"]))

    def test_signature_conflict(self):
        self.screen["signature"][0] = "Different signature"
        self.assertEqual(self.compare()["status"], "CONFLICT")

if __name__ == "__main__":
    unittest.main()
