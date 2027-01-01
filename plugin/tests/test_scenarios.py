"""Fast checks of scenario contracts and receipts, without Gradle or a device."""

import hashlib
import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import Mock, patch

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
import journeys
import workflows


def flow(*steps):
    return {"steps": list(steps)}


TAP = {"action": "tap", "target": "Книга", "expect": ["Автор"]}
CANCEL = {"action": "cancel", "target": "Книга", "unchanged": True}
BACK = {"action": "back", "target": "Назад", "selected": "Книга", "same_scroll_as": 0}
PLAN = flow(CANCEL, TAP, BACK)


class Contracts(unittest.TestCase):
    def test_actions_and_boundary_indices(self):
        steps = [
            {"action": "scroll_to", "target": "Книга"},
            CANCEL,
            TAP,
            {**BACK, "same_scroll_as": 1},
            {"action": "assert", "unselected": "Газета", "absent": ["Автор"]},
        ]
        plan = flow(*steps, *[TAP] * 11)
        self.assertEqual(journeys.validate(plan), plan)
        self.assertEqual(journeys.resolve({"scenario": plan}), plan)
        self.assertIsNone(journeys.resolve({}))

    def test_reject_bad_contract_shape_and_limits(self):
        huge = {**TAP, "expect": ["本" * 180] * 12}
        for invalid in (
            None,
            [],
            {},
            {"steps": "tap"},
            flow(),
            flow(None),
            {**PLAN, "script": "ignored"},
            flow(*[TAP] * 17),
            flow(*[huge] * 16),
        ):
            with self.subTest(value=str(invalid)[:50]), self.assertRaises(ValueError):
                journeys.validate(invalid)

    def test_reject_ambiguous_or_invalid_step(self):
        for step in (
            {"action": "unknown", "target": "Книга"},
            {"action": "tap"},
            {"action": "assert", "unchanged": True},
            {**TAP, "action": "assert"},
            {**TAP, "script": "ignored"},
            {**TAP, "target": 5},
            {**TAP, "target": " "},
            {**TAP, "target": "Новая\nстрока"},
            {**TAP, "target": "a" * 181},
            {**TAP, "expect": "Автор"},
            {**TAP, "expect": []},
            {**TAP, "absent": ["a"] * 13},
            {**TAP, "absent": [" АВТОР "]},
            {**TAP, "selected": "Том 1", "unselected": " том   1 "},
            {**CANCEL, "unchanged": 1},
            {**BACK, "same_scroll_as": False},
            {**BACK, "same_scroll_as": -1},
            {**BACK, "same_scroll_as": 1},
        ):
            with self.subTest(step=step), self.assertRaises(ValueError):
                journeys.validate(flow(step))

    def test_path_and_inheritance(self):
        previous = {"scenario": PLAN}
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp).resolve() / "plan.json"
            path.write_text(json.dumps(PLAN, ensure_ascii=False), encoding="utf-8-sig")
            args = {"scenario_path": str(path)}
            self.assertEqual(journeys.resolve(args), PLAN)
            self.assertEqual(journeys.resolve(args, previous), PLAN)
            with self.assertRaises(ValueError):
                journeys.resolve({**args, "scenario": PLAN})
            path.write_text(json.dumps(flow(TAP)), encoding="utf8")
            with self.assertRaisesRegex(ValueError, "baseline"):
                journeys.resolve(args, previous)
            path.unlink()
            self.assertEqual(journeys.resolve({}, previous), PLAN)
            with self.assertRaises(ValueError):
                journeys.resolve(args)
            for invalid in ("plan.json", "//remote/share/plan.json", None):
                with self.subTest(path=invalid), self.assertRaises(ValueError):
                    journeys.resolve({"scenario_path": invalid})
            path.write_bytes(b" " * 65536 + journeys.encode(PLAN))
            with self.assertRaises(ValueError):
                journeys.resolve(args)
        with self.assertRaises(ValueError):
            journeys.resolve({}, {"scenario": flow()})
        with self.assertRaises(ValueError):
            journeys.resolve({"scenario": PLAN}, {"views": [{}]})


class Receipts(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.out = Path(tmp.name)
        self.status = self.out / "preview-0-scenario.json"
        self.capture = Mock(side_effect=lambda d, key, w, h: {"png": key + ".png"})
        self.steps = [
            {"index": i, "action": step["action"], "passed": True}
            for i, step in enumerate(PLAN["steps"], 1)
        ]

    def collect(self, status):
        self.status.write_text(json.dumps(status), encoding="utf8")
        return journeys.collect(self.out, "preview-0", PLAN, (720, 1280), self.capture)

    def test_complete_receipt_and_compact_summary(self):
        result = self.collect({"passed": True, "steps": self.steps})
        self.assertEqual(
            [call.args for call in self.capture.call_args_list],
            [
                (self.out, "preview-0-" + name, 720, 1280)
                for name in ("step-1", "hold-1", "step-2", "step-3")
            ],
        )
        self.assertEqual(result["steps"][0]["hold"]["png"], "preview-0-hold-1.png")
        self.assertEqual(
            result["contract_sha256"], hashlib.sha256(journeys.encode(PLAN)).hexdigest()
        )
        self.assertEqual(journeys.summary(result), {"passed": True, "steps": 3})
        self.assertEqual(journeys.summary(result, {"passed": True})["change"], "stable")
        self.assertEqual(
            journeys.summary(result, {"passed": False})["change"], "recovered"
        )

    def test_first_failure_stops_receipt_and_points_to_evidence(self):
        self.steps[1].update(passed=False, error="missing author")
        result = self.collect({"passed": False, "steps": self.steps[:2]})
        self.assertEqual(
            journeys.summary(result, {"passed": True}),
            {
                "passed": False,
                "steps": 2,
                "failed_step": 2,
                "action": "tap",
                "error": "missing author",
                "evidence": "preview-0-step-2.png",
                "change": "regressed",
            },
        )
        self.assertEqual(journeys.summary(result, result)["change"], "still_failing")

    def test_failed_cancel_only_uses_hold_if_captured(self):
        failed = {**self.steps[0], "passed": False, "error": "missing target"}
        status = {"passed": False, "steps": [failed]}
        self.assertNotIn("hold", self.collect(status)["steps"][0])
        (self.out / "preview-0-hold-1.png").touch()
        self.assertIn("hold", self.collect(status)["steps"][0])

    def test_reject_corrupt_and_incomplete_receipts(self):
        first = self.steps[0]
        for status in (
            [],
            {"passed": 1, "steps": self.steps},
            {"passed": True, "steps": []},
            {"passed": True, "steps": self.steps[:2]},
            {"passed": True, "steps": [*self.steps, first]},
            {"passed": True, "steps": [self.steps[1], first, self.steps[2]]},
            {"passed": False, "steps": [first]},
            {"passed": False, "steps": [{**first, "passed": False}]},
            {
                "passed": False,
                "steps": [{**first, "passed": False, "error": "x"}, self.steps[1]],
            },
            {"passed": True, "steps": [{**first, "action": "back"}, *self.steps[1:]]},
            {"passed": True, "steps": self.steps, "note": "x" * 65536},
        ):
            with self.subTest(status=str(status)[:110]), self.assertRaises(ValueError):
                self.collect(status)


class WorkflowGuards(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        root = Path(tmp.name)
        self.args = {"output_dir": str(root)}
        self.baseline = workflows.save_report(
            {
                "format": workflows.FORMAT,
                "state": "overview",
                "primary": None,
                "min_visible_actions": None,
                "fixture_sha256": None,
                "scenario": PLAN,
                "views": [
                    {
                        "observation": {
                            "metrics": {
                                "size_px": [720, 1280],
                                "density_dpi": 320,
                                "font_scale": 1,
                            }
                        }
                    }
                ],
            },
            root,
        )
        self.snap = {
            "image_path": str(root / "a.png"),
            "semantics_path": str(root / "a.txt"),
            "density_dpi": 320,
            "font_scale": 1,
        }

    def test_recheck_cannot_change_contract_before_render(self):
        args = {
            **self.args,
            "source_path": str(Path(self.baseline).with_name("Shelf.kt")),
            "composable": "Shelf",
            "baseline_path": self.baseline,
            "scenario": flow(TAP),
        }
        with patch.object(workflows, "render") as render:
            with self.assertRaisesRegex(ValueError, "(?i)scenario.*baseline"):
                workflows.recheck(args)
            render.assert_not_called()

    def test_snapshots_cannot_replay_explicit_or_inherited_steps(self):
        path = Path(self.args["output_dir"]) / "plan.json"
        path.write_bytes(journeys.encode(PLAN))
        for fn, extra in (
            (workflows.review, {"scenario": PLAN}),
            (workflows.review, {"scenario_path": str(path)}),
            (workflows.recheck, {"baseline_path": self.baseline}),
            (workflows.recheck, {"baseline_path": self.baseline, "scenario": PLAN}),
        ):
            with (
                self.subTest(function=fn.__name__, fields=list(extra)),
                patch.object(workflows, "render") as render,
                patch.object(workflows, "inspect_view") as inspect,
            ):
                with self.assertRaisesRegex(ValueError, "(?i)scenario|live"):
                    fn({**self.args, **extra, "snapshots": [self.snap]})
                render.assert_not_called()
                inspect.assert_not_called()


if __name__ == "__main__":
    unittest.main()
