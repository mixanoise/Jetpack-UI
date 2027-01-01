"""Session overrides for the installed stdio server, without starting Codex."""

import io
import json
import sys
import unittest
from pathlib import Path
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))
import session


class SessionTests(unittest.TestCase):
    def launch(self, *flags):
        manifest = ROOT / "marketplace/plugins/jetpack-ui/.mcp.json"
        server = json.loads(manifest.read_text(encoding="utf8"))["mcpServers"][
            session.NAME
        ]
        allowed = server.pop("enabled_tools")
        status = {
            "enabled": True,
            "enabled_tools": allowed,
            "tool_timeout_sec": server.pop("tool_timeout_sec"),
            "startup_timeout_sec": server.pop("startup_timeout_sec"),
            "transport": {
                **server,
                "type": "stdio",
                "env": {"JETPACK_UI_HOST": "D:/android"},
            },
        }
        with (
            patch.object(sys, "argv", ["session.py", *flags, "--", "--no-alt-screen"]),
            patch.object(
                session.subprocess, "check_output", return_value=json.dumps(status)
            ),
            patch.object(session.subprocess, "call", return_value=0) as run,
        ):
            self.assertEqual(session.main(), 0)
        command, option, config, forwarded = run.call_args.args[0]
        self.assertEqual(
            (command, option, forwarded), ("codex", "-c", "--no-alt-screen")
        )
        self.assertIn('"JETPACK_UI_HOST"="D:/android"', config)
        self.assertIn(f"tool_timeout_sec={status['tool_timeout_sec']}", config)
        expected = session.WORKFLOWS if "--workflows" in flags else allowed
        self.assertIn("enabled_tools=" + json.dumps(expected), config)
        return config

    def test_all_tools_is_independent_of_full_guide(self):
        config = self.launch("--all-tools")
        self.assertIn('"JETPACK_UI_TOOLS"="all"', config)
        self.assertNotIn("JETPACK_UI_GUIDE", config)

        config = self.launch("--full-guide")
        self.assertNotIn("JETPACK_UI_TOOLS", config)
        self.assertIn('"JETPACK_UI_GUIDE"="full"', config)

        config = self.launch("--all-tools", "--full-guide")
        self.assertIn('"JETPACK_UI_TOOLS"="all"', config)
        self.assertIn('"JETPACK_UI_GUIDE"="full"', config)

    def test_workflows_flag_still_restricts_tool_selection(self):
        config = self.launch("--workflows")
        self.assertIn('"JETPACK_UI_TOOLS"="workflows"', config)
        self.assertNotIn("JETPACK_UI_GUIDE", config)

    def test_conflicting_tool_flags_are_rejected(self):
        with (
            patch.object(sys, "argv", ["session.py", "--workflows", "--all-tools"]),
            patch.object(sys, "stderr", io.StringIO()),
            patch.object(session, "session_args") as configure,
            self.assertRaises(SystemExit) as error,
        ):
            session.main()
        self.assertEqual(error.exception.code, 2)
        configure.assert_not_called()
