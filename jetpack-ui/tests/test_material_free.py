import re
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
class MaterialFreeTests(unittest.TestCase):
    def test_kotlin_examples_have_no_material_imports(self):
        for path in (ROOT/'examples').rglob('*.kt'):
            self.assertNotRegex(path.read_text(), r'(?m)^\s*import\s+androidx\.compose\.material(?:3)?(?:\.|$)', str(path))
    def test_custom_theme_api(self):
        text=(ROOT/'examples/AppTheme.kt').read_text()
        for name in ('AppColors','AppTypography','AppShapes','CompositionLocalProvider','AppTokens'):
            self.assertIn(name,text)
        self.assertNotIn('MaterialTheme(',text)
    def test_component_examples(self):
        text=(ROOT/'examples/AppComponents.kt').read_text()
        for name in ('AppText','AppButton','AppChoice','AppCard','AppToggleRow','AppField','AppEmptyState'):
            self.assertRegex(text,rf'fun {name}\(')
