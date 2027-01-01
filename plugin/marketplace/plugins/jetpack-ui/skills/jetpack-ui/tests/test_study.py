import json
import subprocess
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


class DesignStudyTests(unittest.TestCase):
    def run_lookup(self, *args):
        return subprocess.run(
            [sys.executable, str(ROOT / "scripts/find_patterns.py"), *args],
            capture_output=True, text=True, encoding="utf-8"
        )

    def test_reads_selected_cards_in_order(self):
        result = self.run_lookup("--study", "organic", "lay-023", "DAT-008", "CMP-013")
        self.assertEqual(result.returncode, 0, result.stderr)
        study = json.loads(result.stdout)
        self.assertEqual(study["direction"]["id"], "organic")
        self.assertIn("risk", study["direction"])
        self.assertEqual([p["id"] for p in study["patterns"]], ["LAY-023", "DAT-008", "CMP-013"])
        self.assertTrue(all(p["recipe"] and p["verify"] for p in study["patterns"]))

    def test_rejects_mistakes(self):
        for args in [("missing", "LAY-001"), ("swiss",), ("swiss", "LAY-999"),
                     ("swiss", "CMP-001", "--category", "data")]:
            with self.subTest(args=args):
                result = self.run_lookup("--study", *args)
                self.assertNotEqual(result.returncode, 0)
                self.assertNotIn("Traceback", result.stderr)

    def test_playbook_ids_resolve(self):
        import re
        guide = (ROOT / "references/original-composition.md").read_text(encoding="utf-8")
        ids = sorted(set(re.findall(r"\b[A-Z]{3}-[0-9]{3}\b", guide)))
        self.assertTrue(ids)
        result = self.run_lookup("--study", "editorial", *ids)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual([p["id"] for p in json.loads(result.stdout)["patterns"]], ids)
