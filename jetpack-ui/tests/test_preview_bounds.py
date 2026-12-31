import importlib.util
import unittest
from pathlib import Path

spec = importlib.util.spec_from_file_location("preview_bounds", Path(__file__).resolve().parents[1] / "scripts/preview_bounds.py")
preview = importlib.util.module_from_spec(spec)
spec.loader.exec_module(preview)


def leaf(bottom=2393, left=0):
    return {"name": "BasicText", "bounds": {"left": left, "top": 2300, "right": 255, "bottom": bottom}}


def inspect(*nodes):
    return preview.text_bounds({"width": 1166, "height": 2393, "components": [{"name": "Column", "children": list(nodes)}]})


class PreviewTests(unittest.TestCase):
    def test_partial_overflow_and_duplicate_wrappers(self):
        result = inspect(leaf(2410), leaf(2410), leaf())
        self.assertEqual(result["review"], "CHECK")
        self.assertEqual(result["textRegions"], 2)
        self.assertEqual(len(result["outsideOrEmpty"]), 1)

    def test_invalid_and_negative_extents(self):
        self.assertEqual(len(inspect(leaf(2300), leaf(left=-1))["outsideOrEmpty"]), 2)

    def test_no_evidence_is_explicit(self):
        self.assertEqual(inspect({"name": "Canvas"})["review"], "NO_TEXT_BOUNDS")
        self.assertEqual(inspect(leaf())["review"], "IN_BOUNDS")
        with self.assertRaises(ValueError):
            preview.text_bounds({"width": 0, "height": 1, "components": []})
