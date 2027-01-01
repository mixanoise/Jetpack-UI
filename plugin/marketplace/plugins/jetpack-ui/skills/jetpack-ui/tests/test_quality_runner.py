import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import quality_runner as runner

class QualityRunnerTests(unittest.TestCase):
    def test_actual_examples(self):
        result = runner.run()
        self.assertEqual(result["status"], "INCOMPLETE")
        self.assertTrue(all(c["status"] == "PASS" for c in result["checks"][:len(runner.CHECKS)]), result)
        self.assertEqual(result["android_build"], "NOT_RUN")
        self.assertFalse(result["production_ready"])

    def test_no_report_is_incomplete(self):
        with tempfile.TemporaryDirectory() as temp:
            (Path(temp) / "Main.kt").write_text("fun demo() {}")
            r = runner.run(temp)
            self.assertEqual(r["status"], "INCOMPLETE")
            self.assertFalse(r["dependency_coverage_verified"])

    def test_failed_check(self):
        with patch.object(runner, "run_check", return_value={"status": "FAIL"}):
            self.assertEqual(runner.run()["status"], "FAIL")

    def test_missing_script(self):
        r = runner.run_check("test", "absent.py", [])
        self.assertEqual(r["status"], "FAIL")

    def test_incomplete_never_production_ready(self):
        with patch.object(runner, "run_check", return_value={"status": "PASS"}):
            r = runner.run("unused")
            self.assertFalse(r["production_ready"])
            self.assertEqual(r["render"], "NOT_RUN")

if __name__ == "__main__":
    unittest.main()
