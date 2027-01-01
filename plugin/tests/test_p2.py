"""Deterministic data and regression checks, independent of the six experiments."""

import json
import sys
import tempfile
import unittest
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
from compositions import generate_compositions, literal
from facts import budget_fixture, contract, records
from refine import check_regressions, plan_fixes
from verify_data import source_links, verify_data

BRIEF = """## Fixed fixture

- Month: June.
- Total budget: €100.00.
- Spent: €85.00. Remaining: €15.00.
- Art: €55 / €50 planned (over by €5).
- Travel: €20 / €30 planned.
- Music: €10 / €20 planned.
- Recent entries: Coffee €4.70 today.
"""


def screen():
    lines = ["Node #1 at (l=0, t=0, r=300, b=600)px"]
    values = [
        "June budget, €100.00, Spent, €85, Remaining, €15, 85%",
        "Art, €55 spent, €50 planned, €5 over",
        "Travel, €20 spent, €30 planned, €10 left",
        "Music, €10 spent, €20 planned, €10 left",
        "Coffee, Today, €4.70",
    ]
    for i, label in enumerate(values):
        lines.extend(
            [
                f" |-Node #{i + 2} at (l=4, t={i * 100}, r=295, b={i * 100 + 90})px",
                f"   Text = '[{label}]'",
            ]
        )
        if 0 < i < 4:
            lines.extend(["   Role = 'Button'", "   Actions = [OnClick]"])
    return "\n".join(lines)


class P2(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.d = Path(temp.name)
        self.f = self.write("brief.md", BRIEF)
        self.path = self.write("screen.txt", screen())
        im = Image.new("RGB", (300, 600), "white")
        for i in range(5):
            ImageDraw.Draw(im).rectangle(
                (10, 100 * i + 10, 220, 100 * i + 25), fill="black"
            )
        im.save(self.d / "a.png")
        self.snap = {
            "image_path": str(self.d / "a.png"),
            "semantics_path": self.path,
            "density_dpi": 160,
            "font_scale": 1,
        }
        self.args = {"fixture_path": self.f, "snapshot": self.snap}

    def write(self, f, s):
        path = self.d / f
        path.write_text(s, encoding="utf8")
        return str(path)

    def codes(self, **snapshot):
        result = verify_data({**self.args, "snapshot": {**self.snap, **snapshot}})
        return {i["code"] for i in result["findings"]}

    def compare(self, **delta):
        return check_regressions(
            {
                "fixture_path": self.f,
                "before": self.snap,
                "after": {**self.snap, **delta},
            }
        )

    def test_keep(self):
        self.assertFalse(self.codes())
        self.assertEqual(plan_fixes(self.args)["decision"], "keep")
        self.assertEqual(self.compare()["verdict"], "no_new_flags_in_scope")

    def test_corrupt_fixture(self):
        for a, b in [
            ("€15.00", "€16.00"),
            ("€100.00", "€200"),
            ("over by €5", "over by €10"),
        ]:
            with self.assertRaises(ValueError):
                budget_fixture(BRIEF.replace(a, b))

    def test_mutations(self):
        for original, replacement, code in [
            ("€55 spent, €50 planned", "€50 spent, €55 planned", "item_mismatch"),
            ("€85, Remaining, €15", "€15, Remaining, €85", "summary_binding"),
            ("Today", "Yesterday", "entry_mismatch"),
            ("€4.70", "€4.75", "entry_mismatch"),
            ("85%", "86%", "wrong_percentage"),
            ("€5 over", "€5 left", "item_mismatch"),
            ("€20 spent", "$20 spent", "wrong_currency"),
            ("June", "July", "wrong_context"),
            ("Travel", "Unknown", "item_action_count"),
            ("Coffee", "Cafe", "entry_count"),
            ("€4.70", "€4.70, forecast €12.00", "extra_amounts"),
        ]:
            with self.subTest(original=original):
                self.assertIn(
                    code,
                    self.codes(
                        semantics_path=self.write(
                            "changed.txt", screen().replace(original, replacement)
                        )
                    ),
                )

    def test_background_is_not_detail(self):
        detail = "Node #300 at (l=0, t=0, r=300, b=300)px\n   [IsDialog]\n   Text = '[Art June €55 €50 €5 over]'"
        tree = "1) " + screen() + "\n 2) " + detail
        self.assertNotIn(
            "possible_relation", self.codes(detail_path=self.write("d.txt", tree))
        )
        self.assertIn(
            "possible_relation",
            self.codes(
                detail_path=self.write(
                    "d.txt", tree.replace("over]", "over Coffee Today €4.70]")
                )
            ),
        )
        with self.assertRaises(ValueError):
            records(tree)

    def test_static_link_requires_join(self):
        code = 'Row("Art", Icon.Brush, 5500, 5000)\nEntry("Coffee", 470, Icon.Brush)'
        self.assertEqual(source_links(code, budget_fixture(BRIEF)), [])
        code += "\nitems.filter { it.category == row.icon }"
        self.assertIn(
            "unsupported_relation", self.codes(source_path=self.write("x.kt", code))
        )
        self.assertFalse(
            self.codes(
                source_path=self.write(
                    "x.kt", code.replace("items.filter", "// items.filter")
                )
            )
        )

    def test_explicit_allowed_link_json(self):
        obj = {
            "context": "June",
            "primary": "Art",
            "summary": ["€100.00"],
            "items": [{"name": "Art", "facts": ["€55"]}],
            "entries": [{"name": "Coffee", "facts": ["Today"], "item": "Art"}],
        }
        self.f = self.write("fixture.json", json.dumps(obj))
        self.args["fixture_path"] = self.f
        self.assertFalse(
            self.codes(
                source_path=self.write(
                    "ok.kt",
                    'Row("Art", Icon.Brush)\nEntry("Coffee", Icon.Brush)\nitems.filter { it.category == row.icon }',
                )
            )
        )
        obj["entries"][0]["item"] = "Missing"
        with self.assertRaises(ValueError):
            contract(obj)

    def test_missing_evidence(self):
        self.snap["return_path"] = self.path
        self.assertIn("selection_lost", self.codes())
        after = self.snap.copy()
        after.pop("return_path")
        r = check_regressions(
            {"before": self.snap, "after": after, "fixture_path": self.f}
        )
        self.assertEqual(r["verdict"], "incomplete")
        self.assertFalse(r["cleared"])
        self.assertTrue(r["unconfirmed"])

    def test_regression(self):
        after = self.write("other.txt", screen().replace("€4.70", "€4.71"))
        self.assertEqual(
            self.compare(semantics_path=after)["verdict"], "regression_review"
        )
        self.assertEqual(self.compare(font_scale=1.5)["verdict"], "incomparable")
        self.assertEqual(self.compare(density_dpi=320)["verdict"], "incomparable")
        with self.assertRaises(ValueError):
            plan_fixes({**self.args, "min_visible_actions": 12})

    def test_action_and_amounts_in_separate_nodes(self):
        row = "Art, €55 spent, €50 planned, €5 over"
        split = "Art, €5 over]'\n   Actions = [OnClick]\n    |-Node #10 at (l=10, t=110, r=100, b=150)px\n    | Text = '[Spent, €55]'\n    |-Node #11 at (l=110, t=110, r=205, b=150)px\n    | Text = '[Planned, €50"
        evidence = (
            screen()
            .replace(row, split)
            .replace("   Actions = [OnClick]\n |-Node #4", " |-Node #4", 1)
        )
        self.assertEqual(
            self.codes(semantics_path=self.write("split.txt", evidence)),
            {"split_action_facts"},
        )

    def test_opt_in(self):
        for value in (False, None, "true"):
            with self.assertRaises(ValueError):
                generate_compositions({**self.args, "requested": value})
        result = generate_compositions(
            {**self.args, "requested": True, "include_kotlin": True}
        )
        a, b = result["options"]
        self.assertNotEqual(a["order"], b["order"])
        self.assertNotEqual(a["kotlin"], b["kotlin"])
        self.assertIn("CompositionPreview", a["kotlin"])
        self.assertIn(r"\$", literal('a $"b"'))
