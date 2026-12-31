import shutil
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import manage_skill as m
import package_skill as p

class ReleaseToolTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.project = self.root / "project"
        self.project.mkdir()
        self.source = self.root / "source"
        shutil.copytree(m.ROOT / "jetpack-ui", self.source, ignore=shutil.ignore_patterns("__pycache__", "*.pyc"))
    def install(self, client="codex", update=False):
        return m.apply(self.project, client, self.source, update)
    def bump(self, version):
        path = self.source / "SKILL.md"
        path.write_text(path.read_text().replace("version: '3.0.0'", "version: '" + version + "'"))
    def test_plan_read_only(self):
        self.assertEqual(m.plan(self.project, "codex", self.source)["status"], "INSTALL_AVAILABLE")
        self.assertEqual(list(self.project.iterdir()), [])
    def test_both_clients(self):
        for client in m.CLIENTS:
            result = self.install(client)
            self.assertEqual(result["status"], "INSTALLED")
            self.assertTrue((Path(result["target"]) / "SKILL.md").is_file())
            self.assertEqual(self.install(client)["status"], "UNCHANGED")
    def test_unsupported_client(self):
        with self.assertRaises(ValueError):
            self.install("other")
    def test_unmanaged_refused(self):
        target = self.project / ".agents/skills/jetpack-ui"
        target.mkdir(parents=True)
        (target / "user.md").write_text("preserve")
        with self.assertRaisesRegex(ValueError, "unmanaged"):
            self.install(update=True)
        self.assertEqual((target / "user.md").read_text(), "preserve")
    def test_local_edits_refused(self):
        target = Path(self.install()["target"])
        (target / "SKILL.md").write_text("custom")
        with self.assertRaisesRegex(ValueError, "changed"):
            self.install(update=True)
    def test_added_file_refused(self):
        target = Path(self.install()["target"])
        (target / "personal.md").write_text("custom")
        with self.assertRaisesRegex(ValueError, "changed"):
            self.install(update=True)
    def test_update_backup(self):
        target = Path(self.install()["target"])
        self.bump("3.1.0")
        with self.assertRaisesRegex(ValueError, "--update"):
            self.install()
        result = self.install(update=True)
        self.assertEqual(result["status"], "UPDATED")
        self.assertIn("3.0.0", (Path(result["backup"]) / "SKILL.md").read_text())
        self.assertIn("3.1.0", (target / "SKILL.md").read_text())
    def test_downgrade_refused(self):
        self.install()
        self.bump("2.9.0")
        with self.assertRaisesRegex(ValueError, "downgrade"):
            self.install(update=True)
    def test_target_symlink(self):
        outside = self.root / "outside"
        outside.mkdir()
        try:
            (self.project / ".agents").symlink_to(outside, target_is_directory=True)
        except OSError:
            self.skipTest("symlink unavailable")
        with self.assertRaisesRegex(ValueError, "symlink"):
            self.install()
    def test_source_symlink(self):
        try:
            (self.source / "link").symlink_to(self.source / "SKILL.md")
        except OSError:
            self.skipTest("symlink unavailable")
        with self.assertRaisesRegex(ValueError, "symlink"):
            self.install()
    def test_package_reproducible(self):
        a, b = self.root / "a", self.root / "b"
        a.mkdir(); b.mkdir()
        one, two = p.package(self.source, a), p.package(self.source, b)
        self.assertEqual(one["sha256"], two["sha256"])
        with zipfile.ZipFile(one["archive"]) as z:
            self.assertIsNone(z.testzip())
            self.assertIn("jetpack-ui/SKILL.md", z.namelist())
            self.assertEqual(len(z.namelist()), one["files"])
        with self.assertRaises(ValueError):
            p.package(self.source, a)
    def test_package_reject_inside_source(self):
        with self.assertRaises(ValueError):
            p.package(self.source, self.source)

if __name__ == "__main__":
    unittest.main()
