"""Small independent project fixtures for the single-call preparation workflow."""

import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import Mock

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
from prepare import PREPARE, prepare
from server import _find_patterns, _product_options


class PrepareTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.args = {"project_path": str(self.root), "query": "reading list"}

    def test_compact_summary_with_sources_and_warnings(self):
        src = self.root / "Library.kt"
        src.write_text(
            "import androidx.compose.material3.Button\n"
            "val Ink = Color(0xFF002244)\n"
            "val Title = TextStyle(fontSize = 17.sp)\n"
            "@Composable fun LibraryTheme() {}\n"
            "@Composable private fun Internal() {}\n"
            "@Composable fun BookRow() { Row(Modifier.padding(14.dp)) {} }\n"
            "@Composable fun LoansScreen() { BookRow(); BookRow(); Internal() }\n"
            + "".join(f"val C{i} = Color(0xFFFF{i:04x})\n" for i in range(100)),
            encoding="utf8",
        )
        (self.root / "Other.kt").write_text(
            "val Ink = Color(0xFF113355)", encoding="utf8"
        )
        files = {f: f.read_bytes() for f in self.root.iterdir()}
        args = {
            **self.args,
            "jobs": ["read"],
            "facts": ["dates"],
            "width_dp": 360,
            "height_dp": 790,
            "font_scale": 1.5,
        }
        product = Mock(wraps=_product_options)
        search = Mock(wraps=_find_patterns)
        result = prepare(args, product, search)
        self.assertEqual(files, {f: f.read_bytes() for f in self.root.iterdir()})
        product.assert_called_once_with(
            {
                "jobs": ["read"],
                "facts": ["dates"],
                "width_dp": 360,
                "height_dp": 790,
                "font_scale": 1.5,
                "read_only": True,
            }
        )
        search.assert_called_once_with({"query": "reading list", "limit": 8})
        project = result["project"]
        self.assertIn("Ink · #FF002244 @ Library.kt:2", project["evidence"]["colors"])
        self.assertIn("BookRow @ Library.kt:6", project["components"])
        self.assertNotIn("Internal", str(project))
        self.assertIn(
            "LibraryTheme @ Library.kt:4", project["evidence"]["themeProviders"]
        )
        self.assertIn({"same_name_different_colors": "Ink"}, result["warnings"])
        self.assertIn({"material_mention": "Library.kt:1"}, result["warnings"])
        self.assertIn({"unused_facts": ["dates"]}, result["warnings"])
        self.assertTrue(any("units" in d.lower() for d in result["decisions"]))
        self.assertLess(len(json.dumps(result, ensure_ascii=False)), 3000)

    def test_editor_and_duplicate_jobs(self):
        options = Mock(wraps=_product_options)
        result = prepare(
            {
                **self.args,
                "jobs": ["edit", "edit"],
                "facts": ["editable"],
                "query": "text field",
            },
            options,
            _find_patterns,
        )
        options.assert_called_once_with(
            {"jobs": ["edit"], "facts": ["editable"], "read_only": False}
        )
        self.assertEqual(
            len({item["id"] for item in result["patterns"]}), len(result["patterns"])
        )
        self.assertTrue(
            any(
                "text" in p["title"].lower() or "field" in p["title"].lower()
                for p in result["patterns"]
            )
        )
        self.assertTrue(result["decisions"])

    def test_ambiguous_match_and_default_job(self):
        search = Mock(
            return_value={
                "result": [
                    {
                        "id": "UNRELATED",
                        "title": "Window menu",
                        "recipe": "Use dropdown",
                        "tags": ["menu"],
                        "verify": "Dismiss",
                    }
                ]
            }
        )
        result = prepare(
            {**self.args, "query": "window replacement estimate"},
            _product_options,
            search,
        )
        self.assertNotIn("UNRELATED", str(result))
        self.assertIn("No strong keyword match", str(result["warnings"]))
        self.assertIn("Using review", str(result["warnings"]))
        self.assertIn("No style", str(result["warnings"]))
        self.assertTrue(1 <= len(result["patterns"]) <= 3)

    def test_long_query_keeps_intent_and_a_short_reply(self):
        # A full sentence pasted instead of keywords used to require an MCP retry.
        self.assertEqual(
            PREPARE["inputSchema"]["properties"]["query"]["maxLength"], 1024
        )
        for size in (512, 1024):
            suffix = " доступность"
            query = "x" * (size - len(suffix)) + suffix
            result = prepare(
                {**self.args, "query": query}, _product_options, _find_patterns
            )
            self.assertIn("adaptive-accessibility", result["guidance"])
            self.assertNotIn(query, json.dumps(result, ensure_ascii=False))

    def test_reject_invalid_before_callbacks(self):
        self.assertEqual(PREPARE["name"], "prepare")
        callback = Mock()
        for invalid in (
            {"query": "  "},
            {"query": "x" * 1025},
            {"width_dp": False},
            {"height_dp": -1},
            {"font_scale": float("inf")},
            {"font_scale": 0},
            {"jobs": []},
            {"jobs": ["unknown"]},
            {"facts": ["invalid"]},
            {"unsupported": None},
            {"project_path": "relative/path"},
        ):
            with self.subTest(invalid=invalid), self.assertRaises(ValueError):
                prepare({**self.args, **invalid}, callback, callback)
        callback.assert_not_called()
