"""Run python -B -m unittest discover -s tests from the marketplace parent."""

import json
import os
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[1]
PLUGIN = ROOT / "marketplace/plugins/jetpack-ui"
sys.path.insert(0, str(PLUGIN / "tools"))
import server
from inspect_project import inspect_project
from render import render, test_code, variants


class Inspection(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)

    def write(self, name, code):
        p = self.root / name
        p.parent.mkdir(exist_ok=True, parents=True)
        p.write_text(code, encoding="utf8")
        return p

    def scan(self, **extra):
        return inspect_project({"project_path": str(self.root), **extra})

    def test_values_and_evidence(self):
        self.write(
            "Screen.kt",
            """// Color(0xFF123456)
val note = "198.dp"
val leaf = Color(0xFF00_ABCD)
val body = TextStyle(fontSize=18.sp, lineHeight=22.sp, fontWeight=FontWeight.Bold)
val chip = RoundedCornerShape(12.dp)
@Composable fun ShopScreen() { Row(Modifier.padding(horizontal = 9.dp)) {} }
""",
        )
        result = self.scan()
        groups = result["groups"]
        self.assertEqual(
            groups["colors"]["items"],
            [
                {
                    "value": "#FF00ABCD",
                    "count": 1,
                    "examples": ["Screen.kt:3"],
                    "names": ["leaf"],
                }
            ],
        )
        for key, val in [
            ("fontSize", "18sp"),
            ("lineHeight", "22sp"),
            ("corners", "12dp"),
            ("spacing", "9dp"),
            ("screens", "ShopScreen"),
        ]:
            self.assertEqual(groups[key]["items"][0]["value"], val)
        self.assertNotIn("dimensions", groups)

    def test_wrapper_and_private(self):
        wrapper = """@Composable private fun Caption(value: String, size: Int) {
    Text(value, fontSize=size.sp)
}
"""
        self.write(
            "one.kt",
            wrapper
            + 'val red = Color(0xFFFF0000)\n@Composable fun A() { Caption("A,B",14); Caption("x", size=16) }',
        )
        self.write(
            "two.kt",
            wrapper
            + "val red = Color(0xFFAA0000)\n@Composable fun B() { Caption(f(a,b),18) }",
        )
        data = self.scan()
        self.assertEqual(
            [
                x["call_sites_by_name"]
                for x in data["composables"]["items"]
                if x["name"] == "Caption"
            ],
            [2, 1],
        )
        self.assertEqual(
            {v["value"] for v in data["groups"]["inferredFontSize"]["items"]},
            {"14sp", "16sp", "18sp"},
        )
        self.assertEqual(
            data["review_candidates"][0]["kind"], "same_name_different_colors"
        )

    def test_excludes_and_readonly(self):
        for sub in [
            "build",
            "androidTest",
            "src/test",
            "maven",
            ".gradle",
            "node_modules",
        ]:
            self.write(sub + "/Foo.kt", "val bad=Color(0xff123456)")
        self.write("src/main/A.kt", "val size=12.dp")
        before = list(self.root.rglob("*"))
        self.assertEqual(self.scan()["files"]["kotlin"], 1)
        self.assertEqual(self.scan(include_tests=True)["files"]["kotlin"], 3)
        self.assertEqual(before, list(self.root.rglob("*")))

    def test_xml_theme_and_bad_xml(self):
        self.write(
            "res/values/colors.xml",
            '<resources><color name="brand">#abc</color><dimen name="radius">8dp</dimen></resources>',
        )
        self.write("res/values/bad.xml", "<broken>")
        self.write(
            "app/Theme.kt",
            "val scheme = lightColorScheme(primary = Brand, secondary = Ink)",
        )
        result = self.scan()
        self.assertEqual(result["groups"]["colors"]["items"][0]["value"], "#FFAABBCC")
        self.assertEqual(result["groups"]["themeBindings"]["distinct"], 2)
        self.assertEqual(result["skipped"]["invalid_xml"], 1)

    def test_bounds(self):
        self.write("A.kt", "val a=8.dp; val b=16.dp")
        result = self.scan(limit_per_group=1)["groups"]["dimensions"]
        self.assertEqual((result["distinct"], len(result["items"])), (2, 1))
        for n in (False, -1, 61):
            with self.assertRaises(ValueError):
                self.scan(limit_per_group=n)


class Preview(unittest.TestCase):
    def test_viewports(self):
        self.assertEqual(variants([{}]), [(393, 852, 1.0)])
        self.assertIn("w840dp-h390dp-land", test_code("demo.View", [(840, 390, 1.3)]))
        for v in (
            [],
            [{}] * 5,
            [{"width_dp": True}],
            [{"font_scale": float("nan")}],
            [{"cmd": "run"}],
        ):
            with self.assertRaises(ValueError):
                variants(v)

    def test_invalid_entry_never_compiles(self):
        with (
            tempfile.TemporaryDirectory() as tmp,
            patch("render.compile_host") as compiler,
        ):
            source = Path(tmp) / "A.kt"
            source.write_text("package demo")
            for name in ("run()", "x; exit", "../foo", "T() {}", "a..b"):
                with self.assertRaises(ValueError):
                    render({"source_path": str(source), "composable": name})
            compiler.assert_not_called()


class CompactTools(unittest.TestCase):
    @patch.dict(os.environ)
    def test_only_explicit_all_enables_diagnostics(self):
        for mode in (None, "", "workflows", "unknown", "ALL"):
            with self.subTest(mode=mode):
                if mode is None:
                    os.environ.pop("JETPACK_UI_TOOLS", None)
                else:
                    os.environ["JETPACK_UI_TOOLS"] = mode
                tools = server._dispatch({"method": "tools/list"})["tools"]
                self.assertEqual(
                    [t["name"] for t in tools], ["prepare", "review", "recheck"]
                )
                for name in ("patterns", "jetpack_ui_find_patterns"):
                    with self.assertRaisesRegex(server.ToolError, "unknown tool"):
                        server._dispatch(
                            {"method": "tools/call", "params": {"name": name}}
                        )


@patch.dict(os.environ, {"JETPACK_UI_TOOLS": "all"})
class AllTools(unittest.TestCase):
    def test_manifest_and_server_agree(self):
        enabled = json.loads((PLUGIN / ".mcp.json").read_text(encoding="utf8"))[
            "mcpServers"
        ]["jetpack-ui-tools"]["enabled_tools"]
        actual = server._dispatch({"method": "tools/list"})["tools"]
        self.assertEqual(set(enabled), {t["name"] for t in actual})
        self.assertEqual(set(enabled), set(server.HANDLERS))
        self.assertEqual(len(enabled), 19)
        self.assertEqual(
            server._dispatch({"method": "initialize"})["serverInfo"]["version"],
            server.VERSION,
        )

    def test_call_error(self):
        for tool in ("render", "inspect"):
            value = server._dispatch(
                {
                    "method": "tools/call",
                    "params": {"name": tool, "arguments": {"invalid": 1}},
                }
            )
            self.assertTrue(value["isError"])

    def test_existing_tool(self):
        result = server._dispatch(
            {
                "method": "tools/call",
                "params": {
                    "name": "patterns",
                    "arguments": {"query": "budget", "limit": 1},
                },
            }
        )
        self.assertFalse(result["isError"])
        self.assertEqual(len(result["structuredContent"]["result"]), 1)

    def test_short_names_and_titles(self):
        tools = server._dispatch({"method": "tools/list"})["tools"]
        self.assertEqual(len(tools), 19)
        self.assertEqual(len({t["title"] for t in tools}), len(tools))
        for tool in tools:
            self.assertRegex(tool["name"], r"^[a-z]+(?:_[a-z]+)?$")
            self.assertLessEqual(len(tool["name"]), 12)
            self.assertTrue(tool["title"].strip())
        self.assertEqual(
            [t["name"] for t in tools[:3]], ["prepare", "review", "recheck"]
        )

    def test_old_clients_reach_the_same_handlers_without_duplicates(self):
        self.assertEqual(set(server.LEGACY_NAMES.values()), set(server.HANDLERS))
        self.assertEqual(len(server.LEGACY_NAMES), 19)
        for old, new in server.LEGACY_NAMES.items():
            with (
                self.subTest(name=old),
                patch.dict(
                    server.HANDLERS, {new: lambda args, key=new: {"called": key}}
                ),
            ):
                self.assertNotIn(old, server.HANDLERS)
                for name in (old, new):
                    result = server._dispatch(
                        {
                            "method": "tools/call",
                            "params": {
                                "name": name,
                                "arguments": {"inline_image": False},
                            },
                        }
                    )
                    self.assertEqual(result["structuredContent"], {"called": new})

    def test_unknown_name_is_not_an_alias(self):
        for name in (
            "jetpack_ui_render",
            "jetpack_ui_unlisted",
            "render_preview",
            [],
            None,
        ):
            with (
                self.subTest(name=name),
                self.assertRaisesRegex(server.ToolError, "unknown tool"),
            ):
                server._dispatch({"method": "tools/call", "params": {"name": name}})
