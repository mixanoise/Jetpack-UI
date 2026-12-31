import importlib.util
import json
import tempfile
import unittest
from pathlib import Path

spec = importlib.util.spec_from_file_location("prepare", Path(__file__).with_name("prepare.py"))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

class PrepareTests(unittest.TestCase):
    def check_mode(self, mode):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp) / "pilot"
            data = module.prepare(root, "test-model", "test-client", mode, "test-env")
            self.assertEqual(data["status"], "PREPARED_NOT_RUN")
            key = json.loads((root / "plan/private/key.json").read_text())
            self.assertEqual(len(key["runs"]), 12)
            self.assertEqual(len(list((root / "runs").iterdir())), 12)
            prompts = {}
            for run in key["runs"]:
                folder = root / "runs" / run["run_id"]
                skill = run["arm"] == "skill"
                self.assertEqual((folder / "jetpack-ui").exists(), skill and mode == "native")
                self.assertEqual((folder / "ACTIVATION.md").exists(), skill and mode == "prompt")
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
                module.prepare(root, "test-model", "test-client", mode, "test-env")
    def test_native(self):
        self.check_mode("native")
    def test_prompt(self):
        self.check_mode("prompt")
    def test_checkout_rejected(self):
        with self.assertRaises(ValueError):
            module.prepare(module.ROOT / "unsafe-test", "m", "c", "native", "e")

if __name__ == "__main__":
    unittest.main()
