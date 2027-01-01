"""P1 contract and sensitivity tests using synthetic, deterministic fixtures."""

import os
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "marketplace/plugins/jetpack-ui/tools"))
import server
from visual import audit_render, compare_layouts


class VisualTools(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)
        self.a = self.fixture("a")

    def fixture(self, key, background="white", ink="black", offset=0):
        image = Image.new("RGB", (256, 512), background)
        draw = ImageDraw.Draw(image)
        for y in (20, 92, 164):
            draw.rectangle((15, y + offset, 225, y + offset + 52), outline=ink, width=3)
            draw.rectangle((30, y + offset + 10, 100, y + offset + 28), fill=ink)
        path = self.root / (key + ".png")
        image.save(path)
        return str(path)

    def tree(self, boxes, scroll=False, label="Pay"):
        lines = ["Node #1 at (l=0, t=0, r=256, b=512)px"]
        if scroll:
            lines.append(
                "  VerticalScrollAxisRange = 'ScrollAxisRange(value=0.0, maxValue=200.0, reverseScrolling=false)'"
            )
        for i, (l, t, r, b) in enumerate(boxes, 2):
            lines.extend(
                [
                    f" |-Node #{i} at (l={l}, t={t}, r={r}, b={b})px",
                    f"   Text = '[{label}]'",
                    "   Role = 'Button'",
                    "   Actions = [OnClick]",
                ]
            )
        p = self.root / "s.txt"
        p.write_text("\n".join(lines), encoding="utf8")
        return str(p)

    def audit(self, **args):
        return audit_render({"image_path": self.a, **args})

    def compare(self, path, **extra):
        return compare_layouts(
            {
                "screens": [
                    {"label": "A", "image_path": self.a},
                    {"label": "B", "image_path": path, **extra},
                ]
            }
        )["pairs"][0]

    def test_scope(self):
        p = self.audit()
        self.assertIsNone(p["semantics"])
        self.assertIn("48 dp target bounds", p["not_verified"])
        s = self.tree([(10, 20, 230, 73)])
        self.assertIsNone(
            self.audit(semantics_path=s)["semantics"]["min_action_side_dp"]
        )
        with self.assertRaises(ValueError):
            self.audit(density_dpi=0)
        with self.assertRaises(ValueError):
            self.audit(primary_label="Pay")

    def test_negative_controls(self):
        s = self.tree(
            [(15, 20, 224, 73), (15, 50, 224, 108), (25, 483, 224, 570)], label=""
        )
        result = self.audit(semantics_path=s, density_dpi=320, primary_label="Pay")
        codes = {f["code"] for f in result["findings"]}
        self.assertTrue(
            {
                "missing_action_name",
                "sibling_overlap",
                "overflow_bounds",
                "small_action_bounds",
                "primary_not_unique",
                "row_edge_outlier",
            }
            <= codes
        )
        self.assertEqual(result["verdict"], "review")

    def test_scroll_and_primary(self):
        s = self.tree([(15, 488, 220, 550)], scroll=True)
        result = self.audit(semantics_path=s, density_dpi=160, primary_label="Pay")
        self.assertEqual(result["semantics"]["scroll_partial"], [2])
        self.assertEqual(
            [i["code"] for i in result["findings"]], ["primary_not_fully_visible"]
        )
        self.assertEqual(result["semantics"]["min_action_side_dp"], 62)

    def test_horizontal_clip_in_vertical_scroller(self):
        s = self.tree([(-5, 10, 225, 64)], scroll=True)
        self.assertIn(
            "overflow_bounds",
            [f["code"] for f in self.audit(semantics_path=s)["findings"]],
        )

    def test_pixel_contrast(self):
        region = [{"label": "single", "box": [25, 22, 145, 68]}]
        self.assertEqual(
            self.audit(contrast_regions=region)["contrast_estimates"][0]["ratio"], 21
        )
        self.a = self.fixture("low", ink="#AAAAAA")
        low = self.audit(contrast_regions=region)
        self.assertEqual(low["contrast_estimates"][0]["status"], "below")
        self.assertEqual(low["verdict"], "review")
        region[0]["box"] = [12, 255, 23, 344]
        self.assertEqual(
            self.audit(contrast_regions=region)["contrast_estimates"][0]["status"],
            "inconclusive",
        )
        region[0]["box"] = [10, 20, 500, 500]
        with self.assertRaises(ValueError):
            self.audit(contrast_regions=region)

    def test_auto_text_and_missing_ink(self):
        self.a = self.fixture("faint", ink="#BBBBBB")
        p = self.root / "text.txt"
        p.write_text(
            "Node #1 at (l=0, t=0, r=256, b=512)px\n |-Node #2 at (l=25, t=22, r=145, b=68)px\n   Text = '[Faint]'\n |-Node #3 at (l=5, t=412, r=95, b=488)px\n   Text = '[Missing]'",
            encoding="utf8",
        )
        r = self.audit(semantics_path=str(p))
        self.assertEqual(
            [s["status"] for s in r["auto_text_estimates"]], ["below", "inconclusive"]
        )
        self.assertEqual(
            [f["code"] for f in r["findings"]],
            ["possible_low_text_contrast", "no_strong_edges_in_named_node"],
        )

    def test_blank_and_transparent(self):
        blank = self.fixture("blank", ink="white")
        self.assertIsNone(self.compare(blank)["score"])
        self.assertEqual(audit_render({"image_path": blank})["verdict"], "review")
        Image.new("RGBA", (64, 64)).save(blank)
        with self.assertRaises(ValueError):
            self.compare(blank)

    def test_palette_and_shift(self):
        identical = self.compare(self.a)
        self.assertTrue(identical["same_png"])
        self.assertEqual(identical["score"], 1)
        changed = self.compare(self.fixture("inverted", "black", "white"))
        self.assertFalse(changed["same_png"])
        self.assertEqual(changed["signal"], "near_repeat")
        shifted = self.compare(self.fixture("shift", offset=260))
        self.assertEqual(shifted["signal"], "different")
        self.assertLess(shifted["score"], 0.2)

    @patch.dict(os.environ, {"JETPACK_UI_TOOLS": "all"})
    def test_mismatched_tree_and_transport(self):
        bad = self.root / "wrong.txt"
        bad.write_text("Node #1 at (l=0, t=0, r=700, b=400)px", encoding="utf8")
        result = server._dispatch(
            {
                "method": "tools/call",
                "params": {
                    "name": "audit",
                    "arguments": {"image_path": self.a, "semantics_path": str(bad)},
                },
            }
        )
        self.assertTrue(result["isError"])
        self.assertIn("root", result["content"][0]["text"])
        with self.assertRaises(ValueError):
            self.audit(image_path="relative.png")
        with self.assertRaises(ValueError):
            compare_layouts({"screens": []})
