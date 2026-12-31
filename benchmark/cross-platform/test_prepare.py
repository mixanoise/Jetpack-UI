import importlib.util
import json
import tempfile
import subprocess
import sys
import unittest
from pathlib import Path

spec = importlib.util.spec_from_file_location("prepare", Path(__file__).with_name("prepare.py"))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

class PrepareTests(unittest.TestCase):
    def check_client(self, client, expected_path):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp) / "pilot"
            data = module.prepare(root, "test-model", client, "test-version", "test-env")
            self.assertEqual(data["status"], "PREPARED_NOT_RUN")
            self.assertEqual(data["client"], client)
            self.assertEqual(data["client_version"], "test-version")
            self.assertEqual(data["skill_path"], expected_path)
            self.assertEqual(data["mode"], "native")
            key = json.loads((root / "plan/private/key.json").read_text())
            self.assertEqual(len(key["runs"]), 12)
            self.assertEqual(len(list((root / "runs").iterdir())), 12)
            prompts = {}
            for run in key["runs"]:
                folder = root / "runs" / run["run_id"]
                enabled = run["arm"] == "skill"
                self.assertEqual((folder / expected_path / "SKILL.md").is_file(), enabled)
                self.assertEqual((folder / expected_path / "agents/openai.yaml").is_file(), enabled)
                self.assertFalse((folder / "ACTIVATION.md").exists())
                self.assertEqual((folder / "android").exists(), run["task_id"] != "T27")
                expected = {"T15": "finance.png", "T27": "settings-defects.png"}.get(run["task_id"])
                self.assertEqual((folder / "fixtures").exists(), expected is not None)
                if expected:
                    self.assertTrue((folder / "fixtures" / expected).is_file())
                text = (folder / "TASK.md").read_text()
                self.assertNotIn("../fixtures/", text)
                self.assertEqual(prompts.setdefault(run["task_id"], text), text)
            self.assertEqual(len(data["skill_sha256_tree"]), 64)
            with self.assertRaises(FileExistsError):
                module.prepare(root, "test-model", client, "test-version", "test-env")

    def test_default_cli_target(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp) / "pilot"
            subprocess.run([sys.executable, str(Path(module.__file__)), str(root),
                            "--model", "test-model", "--client-version", "test-version",
                            "--environment", "test-env"], check=True, capture_output=True)
            metadata = json.loads((root / "plan/private/environment.json").read_text())
            self.assertEqual(metadata["client"], "codex")
            self.assertEqual(metadata["skill_path"], ".agents/skills/jetpack-ui")

    def test_codex(self):
        self.assertEqual(set(module.CLIENT_PATHS), {"codex"})
        self.check_client("codex", ".agents/skills/jetpack-ui")

    def test_unsupported_client(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp) / "pilot"
            with self.assertRaisesRegex(ValueError, "only Codex is supported"):
                module.prepare(root, "model", "unsupported", "version", "env")
            self.assertFalse(root.exists())

    def test_checkout_rejected(self):
        with self.assertRaises(ValueError):
            module.prepare(module.ROOT / "unsafe-test", "m", "codex", "v", "e")

if __name__ == "__main__":
    unittest.main()
