"""Host lifecycle and negative controls, no JVM required."""

import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
import render
import warm_host


class HostTests(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.addCleanup(warm_host.shutdown)
        root = Path(tmp.name)
        self.log = root / "log"
        self.env = {
            "JETPACK_UI_HOST": tmp.name,
            "ANDROID_HOME": tmp.name,
            "JAVA_HOME": tmp.name,
        }
        self.jar = root / "platforms/android-35/android.jar"
        self.jar.parent.mkdir(parents=True)
        self.jar.touch()
        self.main = Path("src/main/java/main.kt")
        self.helper = Path("src/main/java/helper.kt")
        self.files = {
            self.main: b"source",
            self.helper: b"helper",
            warm_host.CAPTURE: b"capture",
        }
        self.builds = []
        mocked = patch.object(warm_host.Host, "run", return_value=True)
        self.run_host = mocked.start()
        self.addCleanup(mocked.stop)

    def build(self, root, env, gradle, log, warm):
        self.assertTrue(warm)
        self.builds.append(root)
        jar = root / "runtime_app_classes_jar/classes.jar"
        jar.parent.mkdir(exist_ok=True)
        jar.write_bytes((root / self.main).read_bytes())
        (root / "runtime.json").write_text(json.dumps([str(jar), str(self.jar)]))

    def request(self, build=None):
        return warm_host.execute(
            render.TEMPLATE,
            self.files.copy(),
            self.env,
            "gradle",
            self.log,
            2,
            "warm",
            build or self.build,
        )

    def test_same_sources_skip_build_but_not_tests(self):
        self.assertFalse(self.request()["project_reused"])
        self.assertFalse(self.request()["compiled"])
        del self.files[self.helper]
        self.files[self.main] = b"revised"
        self.assertTrue(self.request()["compiled"])
        self.assertEqual(self.run_host.call_count, 3)
        self.assertEqual(len(self.builds), 2)
        root = self.builds[0]
        self.assertEqual(root, self.builds[1])
        self.assertFalse((root / self.helper).exists())
        self.assertEqual((root / self.main).read_bytes(), b"revised")

    def test_return_to_previous_source_runs_with_the_correct_jar(self):
        self.request()
        host = warm_host._SESSION
        first = host.payload
        self.files[self.main] = b"edited"
        self.assertTrue(self.request()["compiled"])
        self.assertEqual(host.payload.read_bytes(), b"edited")
        self.files[self.main] = b"source"
        self.assertFalse(self.request()["compiled"])
        self.assertEqual(host.payload, first)
        self.assertEqual(first.read_bytes(), b"source")
        self.assertEqual(self.run_host.call_count, 3)
        self.assertEqual((host.root / self.main).read_bytes(), b"edited")
        first.write_bytes(b"broken")
        self.assertTrue(self.request()["compiled"])
        self.assertEqual(host.payload.read_bytes(), b"source")
        self.assertEqual(len(self.builds), 3)

    def test_revision_retention_is_bounded_and_geometry_sensitive(self):
        self.request()
        host = warm_host._SESSION
        first = host.payload
        for i in range(3):
            self.files[self.main] = str(i).encode()
            self.request()
        self.assertFalse(first.exists())
        self.assertEqual(len(list(first.parent.glob("*.jar"))), 3)
        self.files[warm_host.CAPTURE] = b"new dimensions"
        self.request()
        self.assertEqual(len(list(first.parent.glob("*.jar"))), 1)

    def test_size_and_sdk_changes(self):
        self.request()
        self.files[warm_host.CAPTURE] = b"other-test"
        with patch.object(warm_host._SESSION, "stop") as stop:
            self.assertTrue(self.request()["compiled"])
            stop.assert_called_once()
        self.jar.write_bytes(b"new SDK")
        self.assertFalse(self.request()["project_reused"])
        self.assertFalse(self.builds[0].exists())

    def test_build_failure_discards_partially_updated_host(self):
        self.request()
        self.files[self.main] = b"broken"

        def broken(*args, **kwargs):
            raise ValueError("broken build")

        with self.assertRaisesRegex(ValueError, "broken build"):
            self.request(broken)
        self.assertFalse(self.builds[0].exists())
        self.run_host.assert_called_once()
        self.files[self.main] = b"source"
        self.assertFalse(self.request()["project_reused"])
        self.assertEqual(self.run_host.call_count, 2)

    def test_worker_failure_never_replays_output(self):
        self.request()
        self.run_host.side_effect = ValueError("interrupted")
        with self.assertRaisesRegex(ValueError, "interrupted"):
            self.request()
        self.assertIsNone(warm_host._SESSION)
        self.assertFalse(self.builds[0].exists())
        self.run_host.side_effect = None
        self.assertTrue(self.request()["compiled"])

    def test_reject_invalid_mode_before_build(self):
        with self.assertRaisesRegex(ValueError, "host_mode"):
            render.render({"host_mode": "stale"})

    def test_prepare_does_not_spawn_gradle_executor(self):
        with patch("render.subprocess.Popen") as run:
            run.return_value.wait.return_value = 0
            render.compile_host(
                self.log.parent, self.env, "gradle", self.log, warm=True
            )
            cmd = run.call_args.args[0]
            self.assertIn("--offline", cmd)
            self.assertIn("--build-cache", cmd)
            self.assertIn("preparePreviewRuntime", cmd)
            self.assertNotIn("testDebugUnitTest", cmd)
