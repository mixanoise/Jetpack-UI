"""Check that non-chronological reports cannot turn a request into a silent action."""
import json
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import device_haptics as cues


def line(stamp, status="finished", n=26, package="demo.routes"):
    return (f"  {stamp} | effect | {status} | duration: 18ms | {package} (uid=21234) | "
            f"reason: performHapticFeedback(constant={n}): private")


class Signals(unittest.TestCase):
    start = "2027-01-01 10:01:10.000"
    end = "2027-01-01 10:01:11.000"

    def summary(self, lines, expected=None):
        return cues.summarize(lines, "demo.routes", self.start, self.end, expected)

    def test_history_after_recent_is_not_a_cutoff(self):
        txt = [line(f"01-01 10:01:10.{ms}") for ms in (810, 900, 931, 996)]
        txt += ["Aggregated vibration history:"] + [line("01-01 09:00:02.046")] * 120
        r = self.summary(txt, 4)
        self.assertEqual(r["status"], "OBSERVED")
        self.assertEqual(r["results"], {"finished":4})
        self.assertEqual(r["unique_records"], 4)
        for content in ["demo.routes", "uid=", "private", "10:01"]:
            self.assertNotIn(content, json.dumps(r))
        self.assertFalse(r["physical_feel_verified"])

    def test_boundaries_and_exact_app(self):
        t = "01-01 10:01:10.000"
        rows = [line(t),line("01-01 10:01:11.000"),line(t,package="demo.routes.debug"),
                line("01-01 10:01:10.500",package="other.demo.routes")]
        self.assertEqual(self.summary(rows)["unique_records"],1)

    def test_unsupported_and_policy_are_different(self):
        a = self.summary([line("01-01 10:01:10.210", "ignored_unsupported", 22)], 1)
        b = self.summary([line("01-01 10:01:10.210", "ignored_for_settings", 22)], 1)
        self.assertIn("unsupported_effect", a["issues"])
        self.assertNotIn("unsupported_effect", b["issues"])
        self.assertIn("check_platform_status", b["issues"])

    def test_silent_is_unknown_from_absence(self):
        result = self.summary([], 0)
        self.assertEqual(result["status"],"UNKNOWN")
        self.assertFalse(result["silence_verified"])
        self.assertEqual(self.summary([line("missing")])["status"],"UNKNOWN")

    def test_repeated_or_malformed_records_remain_inconclusive(self):
        l = line("01-01 10:01:10.222")
        a = self.summary([l, l, l.replace("constant=26","other")],2)
        self.assertEqual(a["unique_records"],1)
        self.assertIn("duplicate_or_ambiguous_records",a["issues"])
        self.assertIn("count_differs",a["issues"])
        self.assertEqual(a["status"],"CHECK_WINDOW")

    def test_new_year_rollover(self):
        r=cues.summarize([line("12-31 23:59:59.960"),line("01-01 00:00:00.010")], "demo.routes",
                         "2026-12-31 23:59:59.900","2027-01-01 00:00:00.300",2)
        self.assertEqual(r["unique_records"],2)
        with self.assertRaises(ValueError):
            cues.summarize([], "demo.routes", self.end, self.start)
