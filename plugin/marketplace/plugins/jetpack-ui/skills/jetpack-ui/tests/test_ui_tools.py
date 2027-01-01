import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import ui_tools as ui

try:
    from PIL import Image
except ImportError:
    Image = None

class UiToolsTests(unittest.TestCase):
    def test_contrast(self):
        self.assertAlmostEqual(ui.contrast_pair("#000000", "#ffffff")["ratio"], 21)
        self.assertEqual(ui.contrast_pair("#777777", "#ffffff")["status"], "FAIL")

    def test_contrast_threshold(self):
        self.assertEqual(ui.contrast_pair("#777777", "#ffffff", 3)["status"], "PASS")
        self.assertEqual(ui.contrast_pair("#777777", "#ffffff", 7)["status"], "FAIL")

    def test_bad_color(self):
        for color in ("#FFF", "#FF000080", "blue"):
            with self.assertRaises(ValueError):
                ui.contrast_pair(color, "#ffffff")

    def test_invalid_threshold(self):
        with self.assertRaises(ValueError):
            ui.contrast_pair("#000000", "#FFFFFF", 5)

    @unittest.skipIf(Image is None, "optional Pillow not installed")
    def test_palette(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "fixture.png"
            im = Image.new("RGB", (4, 1))
            im.putdata([(255, 0, 0)] * 3 + [(0, 0, 255)])
            im.save(path)
            r = ui.palette(path, 2)
            self.assertEqual(r["palette"][0]["hex"], "#FF0000")
            self.assertEqual(r["palette"][0]["fraction"], .75)
            self.assertEqual(r["pixel_count"], 4)

    @unittest.skipIf(Image is None, "optional Pillow not installed")
    def test_palette_alpha_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "fixture.png"
            Image.new("RGBA", (2, 2), (0, 0, 0, 100)).save(path)
            with self.assertRaises(ValueError):
                ui.palette(path)

    def test_palette_limit(self):
        with self.assertRaises(ValueError):
            ui.palette("unused.png", 0)

    def test_inventory_and_skips(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "build").mkdir()
            (root / "build/Ignore.kt").write_text("ignored")
            (root / "Main.kt").write_text("fun demo() {}")
            (root / "build.gradle.kts").write_text("plugins {}")
            (root / "AndroidManifest.xml").write_text("<manifest/>")
            r = ui.analyze(root)
            self.assertEqual(r["kotlin_files"], ["Main.kt"])
            self.assertEqual(r["gradle_files"], ["build.gradle.kts"])
            self.assertEqual(r["manifests"], ["AndroidManifest.xml"])

    def test_empty_root(self):
        with tempfile.TemporaryDirectory() as temp:
            self.assertEqual(ui.analyze(temp)["status"], "INCOMPLETE")
            self.assertEqual(ui.lint(temp)["status"], "INCOMPLETE")

    def test_invalid_root(self):
        with tempfile.TemporaryDirectory() as temp:
            with self.assertRaises(ValueError):
                ui.analyze(Path(temp) / "absent")

    def test_lint_forbidden_import(self):
        with tempfile.TemporaryDirectory() as temp:
            (Path(temp) / "Bad.kt").write_text("import androidx.compose.material3.Button\n")
            result = ui.lint(temp)
            self.assertEqual(result["status"], "FAIL")
            self.assertEqual(result["findings"][0]["rule"], "FORBIDDEN_IMPORT")

    def test_lint_heuristic(self):
        with tempfile.TemporaryDirectory() as temp:
            (Path(temp) / "Check.kt").write_text("LaunchedEffect(Unit) {}")
            self.assertEqual(ui.lint(temp)["status"], "REVIEW_REQUIRED")

    def test_lint_clean_is_not_certification(self):
        with tempfile.TemporaryDirectory() as temp:
            (Path(temp) / "Good.kt").write_text("fun demo() {}")
            self.assertEqual(ui.lint(temp)["status"], "NO_MATCHES")

    def test_scaffolds(self):
        for kind, name, primitive in (("button", "SubmitButton", "AppButton"),
                                     ("field", "SearchField", "AppField"),
                                     ("toggle", "PreferenceToggle", "AppToggleRow")):
            text = ui.scaffold("app.demo.ui", name, "app.demo.theme", kind, True)
            self.assertIn("fun " + name + "(", text)
            self.assertIn("import app.demo.theme." + primitive, text)
            self.assertEqual(text.count("@Preview("), 2)
            self.assertIn("AppTheme(darkTheme = true)", text)
            self.assertNotIn("androidx.compose.material", text)

    def test_no_preview(self):
        self.assertNotIn("@Preview", ui.scaffold("app.demo.ui", "SubmitButton", "app.demo.ui", "button"))

    def test_invalid_identifiers(self):
        for package, name in (("app.class", "Valid"), ("app.demo", "A;break"), ("app.demo", "AppButton")):
            with self.assertRaises(ValueError):
                ui.scaffold(package, name, "app.demo.theme", "button")

    def test_no_overwrite(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "New.kt"
            ui.write_new(path, "first")
            with self.assertRaises(FileExistsError):
                ui.write_new(path, "second")
            self.assertEqual(path.read_text(), "first")

if __name__ == "__main__":
    unittest.main()
