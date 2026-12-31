import copy
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'scripts'))
import generate_theme as g

class ThemeTests(unittest.TestCase):
    def setUp(self): self.d=g.load(ROOT/'examples/design-tokens.json')
    def invalid(self, fn):
        fn(self.d)
        with self.assertRaises(ValueError): g.validate(self.d)
    def test_example(self):
        scores=g.validate(self.d); self.assertEqual(len(scores),48); self.assertGreaterEqual(min(scores.values()),4.5)
    def test_contrast_formula(self): self.assertAlmostEqual(g.contrast('#000000','#FFFFFF'),21)
    def test_contrast_failure(self): self.invalid(lambda d:d['colors']['dark'].update(onPrimary=d['colors']['dark']['primary']))
    def test_missing_role(self): self.invalid(lambda d:d['colors']['light'].pop('surface'))
    def test_unknown_role(self): self.invalid(lambda d:d['spacing'].update(extra=12))
    def test_alpha_not_allowed(self): self.invalid(lambda d:d['colors']['light'].update(primary='#FF000000'))
    def test_touch_target(self): self.invalid(lambda d:d['spacing'].update(touchTarget=40))
    def test_type_height(self): self.invalid(lambda d:d['typography']['bodyLarge'].update(lineHeightSp=10))
    def test_shape_order(self): self.invalid(lambda d:d['shapes'].update(small=40))
    def test_package(self): self.invalid(lambda d:d.update(package='com.class.app'))
    def test_boolean(self): self.invalid(lambda d:d['motion'].update(fast=True))
    def test_duplicate(self):
        with self.assertRaises(ValueError): json.loads('{"a":1,"a":2}',object_pairs_hook=g.no_duplicates)
    def test_determinism(self):
        text=g.generate(self.d); self.assertEqual(text,g.generate(copy.deepcopy(self.d))); self.assertEqual(text,(ROOT/'examples/AppTheme.kt').read_text()); self.assertIn('staticCompositionLocalOf<AppStatusColors>',text)
    def test_cli_no_overwrite(self):
        with tempfile.TemporaryDirectory() as tmp:
            out=Path(tmp)/'AppTheme.kt'; out.write_text('keep')
            args=[sys.executable,str(ROOT/'scripts/generate_theme.py'),str(ROOT/'examples/design-tokens.json'),'--out',str(out)]
            self.assertNotEqual(subprocess.run(args,capture_output=True).returncode,0); self.assertEqual(out.read_text(),'keep')
            self.assertEqual(subprocess.run(args+['--force'],capture_output=True).returncode,0); self.assertEqual(out.read_text(),g.generate(self.d))
if __name__=='__main__': unittest.main()
