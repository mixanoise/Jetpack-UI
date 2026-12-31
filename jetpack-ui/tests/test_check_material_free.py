import sys
import tempfile
import unittest
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'scripts'))
from check_material_free import scan

class GuardTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.put('App.kt', 'import androidx.compose.foundation.layout.Box')
        self.report = self.put('runtime.txt', 'debugRuntimeClasspath\n+--- androidx.compose.foundation:foundation:1.0\n\\--- androidx.compose.ui:ui:1.0')
    def put(self, name, text):
        p = self.root / name
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(text, encoding='utf-8')
        return p
    def check(self, expected='clean_in_scanned_scope', reports=None):
        r = scan(self.root, [self.report] if reports is None else reports)
        self.assertEqual(r['status'], expected, r)
        return r
    def test_clean(self): self.check()
    def test_project_paths(self):
        for path in (":", ":core", "':core'", '":feature:maps-ui"', "':lib:n2' (*)"):
            with self.subTest(path=path):
                self.put('runtime.txt', '+--- project '+path)
                self.check()
    def test_damaged_project_path(self):
        for path in ("'core'", "':core", '":core\'', "':core'junk", "'::bad'", ":bad:", "':ui' FAILED"):
            with self.subTest(path=path):
                self.put('runtime.txt', '+--- project '+path)
                self.check('incomplete')
    def test_quoted_module_cannot_hide_material(self):
        self.put('runtime.txt', "+--- project ':core'\n|    \\--- androidx.compose.material3:material3:1.0")
        self.check('findings')
    def test_no_report(self): self.check('incomplete', [])
    def test_material2_import(self):
        self.put('App.kt','import androidx.compose.material.Button'); self.check('findings')
    def test_material3_qualified(self):
        self.put('App.kt','fun f() = androidx.compose.material3.Text("x")'); self.check('findings')
    def test_icons_catalog(self):
        self.put('gradle/libs.versions.toml','icon = { module = "androidx.compose.material:material-icons-core" }'); self.check('findings')
    def test_adaptive_subgroup(self):
        self.put('runtime.txt','+--- androidx.compose.material3.adaptive:adaptive:1.0'); self.check('findings')
    def test_ripple(self):
        self.put('build.gradle.kts','implementation("androidx.compose.material:material-ripple:1.0")'); self.check('findings')
    def test_classic_material(self):
        self.put('runtime.txt','+--- com.google.android.material:material:1.0'); self.check('findings')
    def test_missing_report(self): self.check('incomplete', [self.root/'missing.txt'])
    def test_empty_report(self):
        self.put('runtime.txt',''); self.check('incomplete')
    def test_unresolved(self):
        self.put('runtime.txt','+--- foo:bar:1.0 FAILED'); self.check('incomplete')
    def test_unresolvable(self):
        self.put('runtime.txt','+--- foo:bar:1.0 (n)'); self.check('incomplete')
    def test_no_dependencies(self):
        self.put('runtime.txt','No dependencies'); self.check()
    def test_skip_build(self):
        self.put('build/generated/Bad.kt','import androidx.compose.material.Text'); self.check()
    def test_skip_symlink(self):
        p = self.put('hidden.txt','import androidx.compose.material.Text')
        (self.root/'Link.kt').symlink_to(p); self.check()
    def test_multiple_reports(self):
        p = self.put('release.txt','+--- androidx.compose.material3:material3:1.0')
        r = self.check('findings', [self.report,p]); self.assertEqual(len(r['checked_reports']),2)
    def test_missing_root(self):
        self.assertEqual(scan(self.root/'missing',[self.report])['status'],'incomplete')
    def test_bad_encoding(self):
        (self.root/'Bad.kt').write_bytes(b'\xff'); self.check('incomplete')
    def test_precise_namespace(self):
        self.put('App.kt','import androidx.compose.materiality.Widget'); self.check()
    def test_findings_even_if_incomplete(self):
        self.put('App.kt','import androidx.compose.material3.*')
        result = self.check('findings', [])
        self.assertTrue(result['findings'])
        self.assertTrue(result['problems'])
        self.assertTrue(result['incomplete'])
