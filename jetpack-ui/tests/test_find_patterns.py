import importlib.util
import json
import shutil
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("find_patterns", ROOT / "scripts/find_patterns.py")
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

class PatternLibraryTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.catalog = module.load_catalog()

    def test_counts_and_unique_ids(self):
        self.assertEqual(len(self.catalog), 370)
        self.assertEqual(len({r["id"] for r in self.catalog}), 370)
        for category, (_, count) in module.CATEGORIES.items():
            self.assertEqual(sum(r["category"] == category for r in self.catalog), count)

    def test_exact_id(self):
        result = module.search(self.catalog, pattern_id="cmp-005")
        self.assertEqual([r["title"] for r in result], ["Loading button"])

    def test_finance_query(self):
        result = module.search(self.catalog, "finance dashboard", "screens", limit=5)
        self.assertTrue(result)
        self.assertEqual(result[0]["id"], "SCR-001")
        self.assertTrue(all(r["category"] == "screens" for r in result))

    def test_combined_tags(self):
        result = module.search(self.catalog, category="layouts", tags=("adaptive", "utility-first"))
        self.assertTrue(result)
        self.assertTrue(all({"adaptive", "utility-first"} <= set(r["tags"]) for r in result))

    def test_no_unrelated_results(self):
        self.assertEqual(module.search(self.catalog, "zzqxyzz"), [])
        self.assertEqual(module.search(self.catalog, pattern_id="SCR-999"), [])
        self.assertEqual(module.search(self.catalog, tags=("zzqxyzz",)), [])

    def test_limit_and_determinism(self):
        first = module.search(self.catalog, "data", limit=3)
        self.assertEqual(len(first), 3)
        self.assertEqual(first, module.search(self.catalog, "data", limit=3))
        for bad in (0, 31, True):
            with self.assertRaises(ValueError):
                module.search(self.catalog, limit=bad)

    def mutate(self, edit):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp) / "patterns"
            shutil.copytree(ROOT / "patterns", root)
            path = root / "screens.json"
            rows = json.loads(path.read_text())
            edit(rows)
            path.write_text(json.dumps(rows))
            with self.assertRaises(ValueError):
                module.load_catalog(root)

    def test_reject_duplicate_id(self):
        self.mutate(lambda rows: rows[1].update(id=rows[0]["id"]))

    def test_reject_missing_field(self):
        self.mutate(lambda rows: rows[0].pop("verify"))

    def test_reject_empty_recipe(self):
        self.mutate(lambda rows: rows[0].update(recipe=" "))

    def test_reject_invalid_tag(self):
        self.mutate(lambda rows: rows[0].update(tags=["bad tag"]))

    def test_reject_wrong_count(self):
        self.mutate(lambda rows: rows.pop())

    def test_reject_duplicate_title(self):
        self.mutate(lambda rows: rows[1].update(title=rows[0]["title"]))

if __name__ == "__main__":
    unittest.main()
