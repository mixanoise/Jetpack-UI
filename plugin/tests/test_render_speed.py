"""Keep the Gradle build fast without reusing a previous screenshot or tree."""

import hashlib
import struct
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

TOOLS = Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools"
sys.path.insert(0, str(TOOLS))
import render


class FreshCaptures(unittest.TestCase):
    def test_caches_build_but_never_test_task(self):
        with (
            tempfile.TemporaryDirectory() as tmp,
            patch("render.subprocess.Popen") as run,
        ):
            run.return_value.wait.return_value = 0
            work = Path(tmp)
            render.compile_host(work, {}, "gradle", work / "gradle.log")
            cmd = run.call_args.args[0]
            self.assertIn("--build-cache", cmd)
            self.assertIn("--offline", cmd)
            self.assertIn("testDebugUnitTest", cmd)
        script = (render.TEMPLATE / "build.gradle").read_text(encoding="utf8")
        self.assertIn("outputs.doNotCacheIf(", script)
        self.assertIn("outputs.upToDateWhen { false }", script)

    @patch("render.environment", return_value=("gradle", {}))
    def test_warm_scales_identical_test_code_and_detect_changed_plan(self, _env):
        compiled = []
        plans = []

        def change_plan(template, files, env, *args):
            plan = Path(env["JETPACK_UI_OUT"]) / "variants.txt"
            plans.append(plan.read_text("ascii"))
            compiled.append(files[render.warm_host.CAPTURE])
            plan.write_text("0 2.0\n", "ascii")

        with (
            tempfile.TemporaryDirectory() as tmp,
            patch("warm_host.execute", side_effect=change_plan),
        ):
            source = Path(tmp) / "Screen.kt"
            source.write_text("// KT")
            args = {
                "source_path": str(source),
                "composable": "Screen",
                "output_dir": tmp,
            }
            for scales in ((1, 1.5), (1.5,), (1.5, 1)):
                with self.assertRaisesRegex(ValueError, "Viewport settings changed"):
                    render.render(
                        {**args, "variants": [{"font_scale": v} for v in scales]}
                    )
            self.assertEqual(len(set(compiled)), 1)
            self.assertEqual(len(set(plans)), 3)

    @patch("render.environment", return_value=("gradle", {}))
    def test_repeated_and_changed_inputs_get_fresh_receipts(self, _environment):
        calls = []

        def capture(work, env, gradle, log):
            calls.append((work / "src/main/java/input0/Screen.kt").read_bytes())
            out = Path(env["JETPACK_UI_OUT"])
            # Same pixels on every call, but new semantics even for identical code.
            png = b"\x89PNG\r\n\x1a\n" + bytes(8) + struct.pack(">II", 786, 1704)
            (out / "preview-0.png").write_bytes(png + bytes(9))
            (out / "preview-0.txt").write_bytes(str(len(calls)).encode())

        with (
            tempfile.TemporaryDirectory() as tmp,
            patch("render.compile_host", capture),
        ):
            source = Path(tmp) / "Screen.kt"
            sources = [b"// v1", b"// v1", b"// v2"]
            shots = []
            for code in sources:
                source.write_bytes(code)
                data = render.render(
                    {
                        "source_path": str(source),
                        "host_mode": "cold",
                        "composable": "Screen",
                        "output_dir": tmp,
                    }
                )
                self.assertEqual(
                    data["sources"][str(source.resolve())],
                    hashlib.sha256(code).hexdigest(),
                )
                shots.append(data["screens"][0])
            self.assertEqual(calls, sources)
            self.assertEqual(len({s["png"] for s in shots}), 3)
            self.assertEqual(len({s["semantics_sha256"] for s in shots}), 3)
            for shot in shots:
                tree = Path(shot["semantics"]).read_bytes()
                self.assertEqual(
                    shot["semantics_sha256"], hashlib.sha256(tree).hexdigest()
                )
