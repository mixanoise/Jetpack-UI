"""Offline MCP lookups must use the skill's validated catalogue and CLI results."""

import os
import shutil
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
import catalog
from prepare import PRODUCT_FACTS, PRODUCT_JOBS, prepare


class CatalogTests(unittest.TestCase):
    def setUp(self):
        catalog._index.cache_clear()
        self.addCleanup(catalog._index.cache_clear)

    def test_index_matches_uncached_skill_search(self):
        rows = catalog.library.load_catalog()
        for query, category, limit in [
            ("reading list", None, 6),
            ("train platform time", "screens", 8),
            ("DATa", None, 30),
            ("АБВГД", None, 1),
            ("--help", "interactions", 5),
        ]:
            with self.subTest(query=query):
                args = {"query": query, "category": category, "limit": limit}
                expected = catalog.library.search(rows, query, category, limit=limit)
                self.assertEqual(
                    catalog.find_patterns(args), {"exit_code": 0, "result": expected}
                )

    def test_options_match_the_skill_including_order_and_defaults(self):
        self.assertEqual(set(catalog.product.TASKS), set(PRODUCT_JOBS))
        self.assertEqual(set(catalog.product.FACTS), set(PRODUCT_FACTS))
        for args in [
            {"jobs": ["read"]},
            {
                "jobs": ["read", "choose"],
                "facts": ["photo", "inspect"],
                "width_dp": 1200,
                "height_dp": 560,
            },
            {
                "jobs": ["monitor", "monitor"],
                "facts": ["goal", "goal", "compare"],
                "font_scale": 1.5,
            },
            {"jobs": ["edit"], "facts": ["editable"], "read_only": False},
        ]:
            expected = catalog.product.options(
                args["jobs"],
                args.get("facts", []),
                args.get("read_only", True),
                width=args.get("width_dp"),
                height=args.get("height_dp"),
                font_scale=args.get("font_scale", 1.0),
            )
            self.assertEqual(
                catalog.product_options(args), {"exit_code": 0, "result": expected}
            )

    def test_shared_index_but_no_mutable_results_or_project_cache(self):
        with (
            tempfile.TemporaryDirectory() as folder,
            patch("subprocess.run", side_effect=AssertionError("no CLI")),
        ):
            file = Path(folder) / "Reading.kt"
            file.write_text("@Composable fun ReadingShelf() {}")
            args = {"query": "reading list", "project_path": folder, "jobs": ["read"]}
            first = prepare(args, catalog.product_options, catalog.find_patterns)
            file.write_text("@Composable fun ChapterScreen() {}")
            second = prepare(args, catalog.product_options, catalog.find_patterns)
            self.assertNotEqual(first["project"], second["project"])
            self.assertEqual(catalog._index.cache_info().misses, 1)
            self.assertEqual(catalog._index.cache_info().hits, 3)
            query = {"query": "data", "limit": 1}
            hit = catalog.find_patterns(query)["result"][0]
            hit["tags"].append("external")
            hit["recipe"] = "edited"
            fresh = catalog.find_patterns(query)["result"][0]
            self.assertNotIn("external", fresh["tags"])
            self.assertNotEqual("edited", fresh["recipe"])

    def test_same_size_and_timestamp_changes_are_revalidated(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp) / "patterns"
            shutil.copytree(catalog.PATTERNS, root)
            with patch.object(catalog, "PATTERNS", root):
                args = {"query": "loading button", "category": "components", "limit": 1}
                title = catalog.find_patterns(args)["result"][0]["title"]
                self.assertEqual(title, "Loading button")
                file = root / "components.json"
                original = file.read_bytes()
                times = file.stat()
                file.write_bytes(original.replace(b"Loading button", b"Dancing button"))
                os.utime(file, ns=(times.st_atime_ns, times.st_mtime_ns))
                self.assertEqual(file.stat().st_size, times.st_size)
                fresh = catalog.find_patterns({**args, "query": "dancing button"})
                self.assertEqual(fresh["result"][0]["title"], "Dancing button")
                self.assertEqual(catalog._index.cache_info().currsize, 1)
                for broken in [
                    b'[{"id":"1","id":"2"}]',
                    original.replace(b"CMP-001", b"CMP-002"),
                ]:
                    file.write_bytes(broken)
                    with self.assertRaises(ValueError):
                        catalog.product_options({"jobs": ["read"]})
                    with self.assertRaises(ValueError):
                        catalog.find_patterns(args)
                file.write_bytes(original)
                self.assertEqual(
                    catalog.find_patterns(args)["result"][0]["title"], title
                )
                file.unlink()
                with self.assertRaises(FileNotFoundError):
                    catalog.find_patterns(args)

    def test_reject_invalid_requests(self):
        for bad in [
            {"query": ""},
            {"query": "a\0b"},
            {"limit": True},
            {"limit": 0},
            {"limit": 31},
            {"category": "unknown"},
            {"category": []},
        ]:
            with self.subTest(bad=bad), self.assertRaises(ValueError):
                catalog.find_patterns({"query": "book", **bad})
        for bad in [
            {"jobs": []},
            {"jobs": "read"},
            {"jobs": ["edit"]},
            {"facts": ["editable"]},
            {"facts": ["unknown"]},
            {"read_only": 1},
            {"width_dp": 1.5},
            {"height_dp": False},
            {"font_scale": float("inf")},
            {"font_scale": float("nan")},
            {"font_scale": "1.5"},
        ]:
            with self.subTest(bad=bad), self.assertRaises(ValueError):
                catalog.product_options({"jobs": ["read"], **bad})
