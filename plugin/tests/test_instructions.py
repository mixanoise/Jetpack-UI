"""The plugin owns the instructions, references and short preparation hint."""

import json
import os
import re
import sys
import unittest
from pathlib import Path
from unittest.mock import patch

PLUGIN = Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui"
sys.path.insert(0, str(PLUGIN / "tools"))
import server
import skill_guide

SKILL = PLUGIN / "skills/jetpack-ui"


def rpc(method, **params):
    return server._dispatch({"method": method, "params": params})


def resource(uri):
    return rpc("resources/read", uri=uri)["contents"][0]


class GuideTests(unittest.TestCase):
    @patch.dict(os.environ, {"JETPACK_UI_GUIDE": "compact", "JETPACK_UI_TOOLS": ""})
    def test_initialize_contains_the_bundled_core_once(self):
        body = (
            (SKILL / "SKILL.md")
            .read_text(encoding="utf8")
            .split("\n---\n", 1)[1]
            .strip()
        )
        for protocol in ("2024-11-05", "2025-06-18", "2025-11-25"):
            with self.subTest(protocol=protocol):
                reply = rpc("initialize", protocolVersion=protocol)
                self.assertIn("resources", reply["capabilities"])
                core = body.split("\n## Three MCP scenarios")[0].rstrip()
                self.assertEqual(reply["instructions"].count(core), 1)
                self.assertIn(skill_guide.GUIDE, reply["instructions"])
                self.assertLess(len(reply["instructions"]), 1500)
                self.assertNotIn("## Three MCP scenarios", reply["instructions"])
                for token in (
                    "PASS",
                    "FAIL",
                    "NOT_RUN",
                    "N/A",
                    "393×852",
                    "trusted",
                    "Material",
                ):
                    self.assertIn(token, reply["instructions"])
                self.assertNotIn("metadata:", reply["instructions"])
                self.assertNotIn(str(Path.home()), reply["instructions"])
                for name in ("prepare", "review", "recheck"):
                    self.assertIn(f"\x60{name}\x60", reply["instructions"])
        self.assertEqual(len(rpc("tools/list")["tools"]), 3)

    @patch.dict(os.environ, {"JETPACK_UI_GUIDE": "full"})
    def test_full_mode_contains_the_complete_bundled_guide_once(self):
        guide = resource(skill_guide.GUIDE)["text"].split("\n---\n", 1)[1].strip()
        full = rpc("initialize")["instructions"]
        self.assertEqual(full.count(guide), 1)
        self.assertEqual(full.count(resource(skill_guide.DETAILS)["text"].strip()), 1)

    def test_resources_include_only_packaged_guidance(self):
        entries = rpc("resources/list")["resources"]
        self.assertEqual(
            {e["uri"] for e in entries},
            {
                skill_guide.GUIDE,
                skill_guide.DETAILS,
                skill_guide.BASE + "agents/roles.json",
                skill_guide.BASE + "adapters/INSTALL.md",
            },
        )
        template = rpc("resources/templates/list")["resourceTemplates"][0][
            "uriTemplate"
        ]
        for path in (SKILL / "references").glob("*.md"):
            uri = template.replace("{topic}", path.stem)
            response = resource(uri)
            self.assertEqual(response["mimeType"], "text/markdown")
            self.assertEqual(response["text"], path.read_text(encoding="utf8"))
        roles = resource(skill_guide.BASE + "agents/roles.json")
        self.assertEqual(roles["mimeType"], "application/json")
        self.assertTrue(json.loads(roles["text"]))

    def test_guide_links_and_fragments_resolve(self):
        guide = resource(skill_guide.GUIDE)["text"]
        self.assertEqual(guide, (SKILL / "SKILL.md").read_text(encoding="utf8"))
        details = resource(skill_guide.DETAILS)["text"]
        self.assertEqual(details, (SKILL / "GUIDE.md").read_text(encoding="utf8"))
        guide += "\n" + details
        for link in re.findall(r"\]\(([^)]+)\)", guide):
            path, _, anchor = link.partition("#")
            text = resource(skill_guide.BASE + path)["text"]
            self.assertTrue(text)
            if anchor:
                self.assertIn("## " + anchor.replace("-", " "), text.lower())

    def test_reject_invalid_resource_requests(self):
        for uri in (
            "file:///etc/passwd",
            None,
            {},
            skill_guide.BASE + "scripts/agent_brief.py",
            skill_guide.BASE + "../../.mcp.json",
            skill_guide.BASE + "references/../SKILL.md",
            skill_guide.BASE + "references/%2e%2e%2ftools/server.py",
            skill_guide.BASE + "references/fake.md",
        ):
            with self.subTest(uri=uri), self.assertRaises(server.ToolError):
                resource(uri)
        self.assertEqual(rpc("ping"), {})

    def test_prepare_contains_the_core_link_and_guidance(self):
        result = rpc(
            "tools/call",
            name="prepare",
            arguments={
                "project_path": str(SKILL / "examples"),
                "query": "reading list",
                "jobs": ["read"],
            },
        )["structuredContent"]
        self.assertEqual(result["guide"], skill_guide.GUIDE)
        self.assertIn("Exclude Material", result["instructions"])
        self.assertIn(result["instructions"], resource(result["guide"])["text"])
        self.assertLess(len(result["instructions"]), 750)
        self.assertIn("product-ui", result["guidance"])

    @patch.dict(os.environ, {"JETPACK_UI_TOOLS": "workflows"})
    def test_explicit_workflows_only_mode(self):
        tools = rpc("tools/list")["tools"]
        self.assertEqual([t["name"] for t in tools], ["prepare", "review", "recheck"])
        with patch.dict(
            server.HANDLERS, {"audit": lambda args: self.fail("unexpected diagnostic")}
        ):
            for name in ("audit", "jetpack_ui_audit_render"):
                with self.assertRaisesRegex(server.ToolError, "unknown tool"):
                    rpc("tools/call", name=name, arguments={})
        self.test_prepare_contains_the_core_link_and_guidance()
        self.assertIn("## Three MCP scenarios", resource(skill_guide.DETAILS)["text"])

    @patch.dict(os.environ, {"JETPACK_UI_TOOLS": "all"})
    def test_diagnostics_do_not_repeat_the_guide(self):
        for name in ("review", "recheck", "audit"):
            with patch.dict(server.HANDLERS, {name: lambda args: {"ok": True}}):
                reply = rpc("tools/call", name=name, arguments={"inline_image": False})
                self.assertEqual(reply["structuredContent"], {"ok": True})
                self.assertEqual(len(reply["content"]), 1)
