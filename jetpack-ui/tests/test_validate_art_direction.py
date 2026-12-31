import copy
import json
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import validate_art_direction as module

class ArtDirectionTests(unittest.TestCase):
    def setUp(self):
        self.plan = json.loads((ROOT / "examples/art-direction-contract.json").read_text())

    def reject(self):
        with self.assertRaises(ValueError):
            module.validate(self.plan)

    def test_directions(self):
        self.assertEqual(len(module.load_directions()), 12)

    def test_example(self):
        result = module.validate(self.plan)
        self.assertEqual(result["status"], "CONTRACT_VALID")
        self.assertEqual(result["pattern_count"], 3)
        self.assertEqual(result["visual_validation"], "NOT_RUN")

    def test_unknown_direction(self):
        self.plan["primary"] = "unknown"
        self.reject()

    def test_same_direction(self):
        self.plan["supporting"]["id"] = self.plan["primary"]
        self.reject()

    def test_too_many_domains(self):
        self.plan["supporting"]["domains"] = ["surface", "type", "motion"]
        self.reject()

    def test_wrong_domain(self):
        self.plan["supporting"]["domains"] = ["navigation"]
        self.reject()

    def test_conflicting_owner(self):
        self.plan["decisions"]["color"]["owner"] = "luxury"
        self.reject()

    def test_faithful_blend(self):
        self.plan["scope"] = "faithful"
        self.reject()

    def test_faithful_no_blend(self):
        self.plan["scope"] = "faithful"
        self.plan["supporting"] = None
        self.plan["decisions"]["surface"]["owner"] = "swiss"
        self.assertEqual(module.validate(self.plan)["status"], "CONTRACT_VALID")

    def test_missing_decision(self):
        del self.plan["decisions"]["motion"]
        self.reject()

    def test_unknown_pattern(self):
        self.plan["patterns"][0]["id"] = "SCR-999"
        self.reject()

    def test_duplicate_pattern(self):
        self.plan["patterns"].append(copy.deepcopy(self.plan["patterns"][0]))
        self.reject()

    def test_no_fake_pass(self):
        self.plan["verification"]["status"] = "PASS"
        self.reject()

    def test_blank_token(self):
        self.plan["decisions"]["type"]["token_roles"] = [" "]
        self.reject()

    def test_unknown_token_role(self):
        self.plan["decisions"]["color"]["token_roles"] = ["colors.not_a_real_role"]
        self.reject()

    def test_duplicate_attribute(self):
        self.plan["attributes"][1] = self.plan["attributes"][0]
        self.reject()

if __name__ == "__main__":
    unittest.main()
