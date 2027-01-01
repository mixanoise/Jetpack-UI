"""Independent fixtures for parallel Compose labels and numeric role binding."""

import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
from verify_data import verify_data

BRIEF = """## Fixed fixture
- Month: August.
- Total budget: £40.
- Spent: £37. Remaining: £3.
- Film: £17 / £15 planned (over by £2).
- Books: £8 / £13 planned.
- Fees: £12 / £12 planned.
- Recent entries: Cinema £7.50 Monday; Bookshop £8 Tuesday.
"""


def capture(rows):
    lines = ["Node #1 at (l=0, t=0, r=640, b=1280)px"]
    for i, (visible, spoken, action) in enumerate(rows, 2):
        lines.append(f" |-Node #{i} at (l=0, t=0, r=640, b=120)px")
        if visible:
            lines.append(f"   Text = '[{visible}]'")
        if spoken:
            lines.append(f"   ContentDescription = '[{spoken}]'")
        if action:
            lines.append("   Actions = [OnClick]")
    return "\n".join(lines)


ROWS = [
    (
        "August budget £40, Spent £37, Remaining £3",
        "August, £37 spent, £3 left of £40",
        False,
    ),
    ("Film, £2 over, £17, £15", "Film, £17 spent, £15 planned, £2 over", True),
    ("Books, £8, £13", "Books, Spent £8, Planned £13, £5 remaining", True),
    ("Fees, £12, £12", "Fees, £12 spent, £12 planned, at plan", True),
    ("Cinema, Monday, £7.50", "Cinema, Monday, £7.5", False),
    ("Bookshop, Tuesday, £8", "Bookshop, Tuesday, £8.00", False),
]


class ParallelLabels(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)

    def verify(self, screen, fixture=BRIEF, back=None):
        f = self.root / ("fixture.md" if isinstance(fixture, str) else "fixture.json")
        f.write_text(
            fixture if isinstance(fixture, str) else json.dumps(fixture),
            encoding="utf8",
        )
        s = self.root / "semantics.txt"
        s.write_text(screen, encoding="utf8")
        snap = {"semantics_path": str(s)}
        if back is not None:
            r = self.root / "return.txt"
            r.write_text(back, encoding="utf8")
            snap["return_path"] = str(r)
        result = verify_data({"snapshot": snap, "fixture_path": str(f)})
        return {x["code"] for x in result["findings"]}

    def test_synonyms_and_direction(self):
        original = capture(ROWS)
        for label in (
            "£5 left",
            "£5 remaining",
            "Remaining £5",
            "Left £5",
            "£5 REMAINING",
        ):
            with self.subTest(label=label):
                self.assertFalse(self.verify(original.replace("£5 remaining", label)))

    def test_new_currency_and_reordered_fields(self):
        changed = capture(ROWS).replace(
            "Spent £8, Planned £13", "Planned £13, Spent £8"
        )
        self.assertFalse(
            self.verify(changed.replace("£", "$"), BRIEF.replace("£", "$"))
        )

    def test_parallel_fields_are_order_independent(self):
        import re

        screen = capture(ROWS)
        reversed_fields = re.sub(
            r"(?m)^(   Text = .+)\n(   ContentDescription = .+)", r"\2\n\1", screen
        )
        self.assertFalse(self.verify(reversed_fields))

    def test_duplicates_and_conflicts(self):
        original = capture(ROWS)
        for old, new, code in [
            ("£17, £15", "£15, £17", "item_mismatch"),
            ("Spent £8, Planned £13", "Spent £13, Planned £8", "item_mismatch"),
            ("£5 remaining", "£5 over", "item_mismatch"),
            ("£5 remaining", "£8 remaining", "item_mismatch"),
            ("£2 over, £17", "£2 remaining, £17", "item_mismatch"),
            ("Fees, £12, £12", "Fees, £12, £12, £12", "extra_amounts"),
            ("Monday, £7.5]", "Tuesday, £7.5]", "entry_mismatch"),
            ("Tuesday, £8]", "Monday, £8]", "entry_mismatch"),
            ("£7.50]", "£7.51]", "entry_mismatch"),
            ("£7.50]", "£7.50, £7.50]", "extra_amounts"),
            ("£37 spent", "£3 spent", "summary_binding"),
            ("Spent £37", "Spent £3", "summary_binding"),
        ]:
            with self.subTest(change=new):
                self.assertEqual(original.count(old), 1)
                self.assertIn(code, self.verify(original.replace(old, new)))

    def test_equal_values_without_roles_need_two_occurrences_in_one_channel(self):
        rows = ROWS.copy()
        rows[3] = ("Fees, £12", "Fees, £12", True)
        self.assertIn("item_mismatch", self.verify(capture(rows)))

    def test_different_roles_are_not_echoes(self):
        rows = ROWS.copy()
        rows[3] = ("Fees, Spent £12", "Fees, Planned £12", True)
        self.assertFalse(self.verify(capture(rows)))
        rows[3] = ("Fees, Spent £12", "Fees, £12 spent", True)
        self.assertIn("item_mismatch", self.verify(capture(rows)))

    def test_names_are_not_dates_or_statuses(self):
        screen = capture(ROWS)
        fixture = BRIEF
        for old, new in [("Film", "Left Bank"), ("Cinema", "Yesterday Records")]:
            screen = screen.replace(old, new)
            fixture = fixture.replace(old, new)
        self.assertFalse(self.verify(screen, fixture))
        wrong = screen.replace("Monday, £7.50", "Tuesday, £7.50")
        self.assertIn("entry_mismatch", self.verify(wrong, fixture))

    def test_same_value_in_different_nodes_is_not_an_echo(self):
        self.assertIn(
            "extra_amounts",
            self.verify(capture(ROWS + [("Fee adjustment £12", "", False)])),
        )

    def test_children_belong_only_to_nearest_action(self):
        original = capture(ROWS)
        split = original.replace("Film, £2 over, £17, £15", "Film, £2 over").replace(
            " |-Node #4",
            "    |-Node #99 at (l=0, t=0, r=640, b=40)px\n     Text = '[£17, £15]'\n |-Node #4",
        )
        self.assertFalse(self.verify(split))
        self.assertIn(
            "item_mismatch", self.verify(split.replace("[£17, £15]", "[£15, £17]"))
        )
        self.assertIn(
            "extra_amounts",
            self.verify(
                split.replace("     Text =", "     Actions = [OnClick]\n     Text =")
            ),
        )

    def test_return_can_change_representation_without_changing_amounts(self):
        original = capture(ROWS)
        back = capture([("", label, action) for _, label, action in ROWS]).replace(
            "   Actions =", "   Selected = 'true'\n   Actions =", 1
        )
        self.assertFalse(self.verify(original, back=back))
        self.assertIn(
            "return_amounts_changed",
            self.verify(original, back=back.replace("£13", "£14")),
        )

    def test_json_library_queue(self):
        fixture = {
            "context": "Library",
            "primary": "Loans",
            "summary": ["Checked out 4"],
            "items": [{"name": "Loans", "facts": ["Due 3", "Overdue 1"]}],
            "entries": [{"name": "Atlas", "facts": ["Friday"]}],
        }
        screen = capture(
            [
                ("Library, Checked out 4", "Library, Checked out 4", False),
                ("Loans, Due 3", "Loans, Due 3, Overdue 1", True),
                ("Atlas, Friday", "Atlas, Friday", False),
            ]
        )
        self.assertFalse(self.verify(screen, fixture))
        for old, new, code in [
            ("Due 3", "Due 2", "item_mismatch"),
            ("Friday", "Monday", "entry_mismatch"),
            ("Checked out 4", "Checked out 3", "summary_mismatch"),
        ]:
            with self.subTest(field=old):
                self.assertIn(code, self.verify(screen.replace(old, new), fixture))
