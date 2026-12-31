import importlib.util
from pathlib import Path
import unittest

spec=importlib.util.spec_from_file_location("visual_brief",Path(__file__).resolve().parents[1]/"scripts/visual_brief.py")
visual=importlib.util.module_from_spec(spec)
spec.loader.exec_module(visual)

class VisualBriefTests(unittest.TestCase):
    def test_repeatable(self):
        self.assertEqual(visual.cards("Лёд"),visual.cards("Лёд"))
        self.assertNotEqual(visual.cards("Лёд")["studies"],visual.cards("Лёд",3)["studies"])

    def test_varied(self):
        c=visual.cards("paper",0,["boat"])
        self.assertEqual(c["exclude_unless_locked"],["boat"])
        for axis in ("view","palette","value","type"):
            self.assertEqual(len({s[axis] for s in c["studies"]}),3)

    def test_bad_input(self):
        with self.assertRaises(ValueError): visual.cards("   ")
        with self.assertRaises(ValueError): visual.cards("x",-1)
