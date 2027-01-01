"""Exercise 0.5 orchestration without Gradle, model access or archived captures."""

import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from PIL import Image, ImageDraw

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
import refine
import server
from facts import digest
from workflows import recheck, review


class Workflow(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.d = Path(tmp.name)
        self.text = self.d / "overview.txt"
        self.text.write_text(
            """Node #1 at (l=0.0, t=0.0, r=480.0, b=800.0)px
 |-Node #2 at (l=0.0, t=0.0, r=480.0, b=100.0)px
   Text = '[Library, 1 reservation]'
 |-Node #3 at (l=0.0, t=100.0, r=480.0, b=240.0)px
   Role = 'Button'
   Text = '[Atlas, Desk 1, Tuesday]'
   Actions = [OnClick]
""",
            encoding="utf8",
        )
        self.image = self.d / "screen.png"
        im = Image.new("RGB", (480, 800), "white")
        ImageDraw.Draw(im).rectangle((5, 15, 330, 64), fill="black")
        ImageDraw.Draw(im).rectangle((5, 115, 330, 164), fill="black")
        im.save(self.image)
        self.fixture = self.d / "library.json"
        self.fixture.write_text(
            json.dumps(
                {
                    "context": "Library",
                    "summary": ["1 reservation"],
                    "primary": "Atlas",
                    "items": [{"name": "Atlas", "facts": ["Desk 1", "Tuesday"]}],
                }
            )
        )
        self.snap = {
            "semantics_path": str(self.text),
            "image_path": str(self.image),
            "density_dpi": 320,
            "font_scale": 1,
        }
        self.large = {**self.snap, "font_scale": 1.5}
        self.opts = {
            "fixture_path": str(self.fixture),
            "output_dir": str(self.d),
            "snapshots": [self.snap],
        }

    def call(self, tool, args):
        return server._dispatch(
            {
                "method": "tools/call",
                "params": {"name": tool, "arguments": args},
            }
        )

    def read(self, reply):
        return json.loads(Path(reply["report_path"]).read_text(encoding="utf8"))

    def test_once_per_scale_and_immutable_baseline(self):
        with (
            patch("refine.audit_render", wraps=refine.audit_render) as audit,
            patch("refine.result_for", wraps=refine.result_for) as data,
        ):
            a = review({**self.opts, "snapshots": [self.snap, self.large]})
            self.assertEqual(a["decision"], "keep")
            # Overwrite the same working file as in an edit in place.
            self.text.write_text(self.text.read_text().replace("Tuesday", "Monday"))
            b = recheck(
                {
                    **self.opts,
                    "baseline_path": a["report_path"],
                    "snapshots": [self.large, self.snap],
                }
            )
            self.assertEqual((audit.call_count, data.call_count), (4, 4))
        self.assertEqual(b["decision"], "regression_review")
        self.assertEqual(b["views"][0]["new_flags"][0]["code"], "item_mismatch")
        self.assertNotIn("Monday", json.dumps(b))
        self.assertIn("Monday", json.dumps(self.read(b)))
        self.assertEqual(self.read(a)["views"][0]["verification"]["finding_count"], 0)
        c = recheck(
            {
                **self.opts,
                "baseline_path": b["report_path"],
                "snapshots": [self.snap, self.large],
            }
        )
        self.assertEqual(c["decision"], "targeted_review")
        self.text.write_text(self.text.read_text().replace("Monday", "Tuesday"))
        d = recheck(
            {
                **self.opts,
                "baseline_path": c["report_path"],
                "snapshots": [self.snap, self.large],
            }
        )
        self.assertEqual(d["decision"], "keep")
        self.assertEqual(d["views"][0]["cleared"][0]["code"], "item_mismatch")

    def test_missing_evidence_does_not_become_success(self):
        detail = self.d / "detail.txt"
        detail.write_bytes(self.text.read_bytes())
        a = review(
            {**self.opts, "snapshots": [{**self.snap, "detail_path": str(detail)}]}
        )
        b = recheck({**self.opts, "baseline_path": a["report_path"]})
        self.assertEqual(b["decision"], "incomplete")
        self.assertIn("detail_path", b["views"][0]["lost_evidence"])

    def test_action_loss_does_not_cancel_goal(self):
        a = review({**self.opts, "min_visible_actions": 1})
        self.text.write_text(self.text.read_text().replace("Actions = [OnClick]", ""))
        b = recheck({**self.opts, "baseline_path": a["report_path"]})
        self.assertEqual(b["decision"], "regression_review")
        self.assertIn("visible_target", b["views"][0]["counts"])

    def test_changed_attachment_rejected(self):
        result = review(self.opts)
        self.image.write_bytes(b"different image")
        with patch.dict(server.HANDLERS, {"review": lambda _: result}):
            error = self.call("review", {**self.opts, "inline_image": True})
        self.assertTrue(error["isError"])
        self.assertIn("PNG changed", error["content"][0]["text"])

    def test_disappearing_auto_sample_is_unconfirmed(self):
        a = self.read(review(self.opts))["views"][0]["observation"]
        flag = {
            "code": "possible_low_text_contrast",
            "subject": "geometry",
            "state": "overview",
            "node": 3,
        }
        delta = refine.compare_observations({**a, "issues": [flag]}, a, None)
        self.assertEqual(delta["unconfirmed"], [flag])
        self.assertFalse(delta["cleared"])
        self.assertEqual(delta["verdict"], "incomplete")

    def test_guarded_comparison(self):
        first = review(self.opts)
        args = {**self.opts, "baseline_path": first["report_path"]}
        for bad in (
            {"state": "other"},
            {"min_visible_actions": 2},
            {"snapshots": [self.large]},
            {"snapshots": [self.snap, self.snap]},
            {"snapshots": [self.snap, self.large]},
        ):
            with self.subTest(bad=bad), self.assertRaises(ValueError):
                recheck({**args, **bad})
        self.fixture.write_text(self.fixture.read_text() + " ")
        with self.assertRaisesRegex(ValueError, "fixture"):
            recheck(args)
        Path(first["report_path"]).write_text("{}")
        with self.assertRaisesRegex(ValueError, "unchanged"):
            recheck(args)

    def test_no_fixture_and_inline_opt_in(self):
        args = {"snapshots": [self.snap], "output_dir": str(self.d)}
        a = self.call("review", args)
        self.assertFalse(a["isError"], a)
        self.assertEqual(len(a["content"]), 1)
        reply = a["structuredContent"]
        self.assertIn("data (no fixture)", reply["not_checked"])
        self.assertEqual(reply["views"][0]["primary"], "not_checked")
        b = self.call(
            "recheck",
            {**args, "baseline_path": reply["report_path"], "inline_image": True},
        )
        self.assertEqual(b["content"][1]["type"], "image")

    def test_duplicate_and_ambiguous_inputs_rejected_before_build(self):
        with patch("workflows.render") as render:
            for bad in (
                {"unknown": 1},
                {"snapshots": []},
                {"snapshots": [{}]},
                {"snapshots": [{**self.snap, "font_scale": False}]},
                {"source_path": "a.kt", "composable": "App"},
                {"primary_label": "Not Atlas"},
                {"inline_image": "yes"},
            ):
                with self.subTest(bad=bad):
                    self.assertTrue(
                        self.call("review", {**self.opts, **bad})["isError"]
                    )
            for opts in ({"variants": [{}, {}]}, {"source_path": "incomplete.kt"}):
                self.assertTrue(self.call("review", opts)["isError"])
            render.assert_not_called()

    def test_one_build_per_revision_default_two_sizes(self):
        file = self.d / "Example.kt"
        file.write_text("package sample")

        def build(options):
            shots = []
            for v in options["variants"]:
                shots.append(
                    {
                        "png": str(self.image),
                        "semantics": str(self.text),
                        "font_scale": v["font_scale"],
                        "sha256": digest(self.image.read_bytes()),
                        "semantics_sha256": digest(self.text.read_bytes()),
                    }
                )
            return {
                "sources": {str(file): digest(file.read_bytes())},
                "screens": shots,
                "seconds": 0.01,
                "density_dpi": 320,
            }

        opts = {
            "source_path": str(file),
            "composable": "Screen",
            "fixture_path": str(self.fixture),
            "output_dir": str(self.d),
        }
        with patch("workflows.render", side_effect=build) as renderer:
            a = self.call("review", opts)
            self.assertFalse(a["isError"], a["content"][0])
            self.assertEqual(
                [v["scale"] for v in a["structuredContent"]["views"]], [1, 1.5]
            )
            self.assertEqual(len(a["content"]), 3)
            b = recheck(
                {**opts, "baseline_path": a["structuredContent"]["report_path"]}
            )
            self.assertEqual(len(b["views"]), 2)
            self.assertEqual(renderer.call_count, 2)
