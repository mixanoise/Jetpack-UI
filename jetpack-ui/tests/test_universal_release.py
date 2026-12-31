import json
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

class UniversalReleaseTests(unittest.TestCase):
    def test_metadata(self):
        text = (ROOT/'SKILL.md').read_text(encoding='utf-8')
        header = text.split('---', 2)[1]
        name = re.search(r'^name: ([a-z0-9-]+)$', header, re.M).group(1)
        self.assertEqual(name, ROOT.name)
        self.assertLessEqual(len(name), 64)
        description = re.search(r'^description: (.+)$', header, re.M).group(1)
        self.assertTrue(0 < len(description) <= 1024)
        self.assertIn("version: '3.0.0'", header)
        self.assertLess(len(text.splitlines()), 500)

    def test_core_references_resolve(self):
        text = (ROOT/'SKILL.md').read_text(encoding='utf-8')
        for target in re.findall(r'\]\(([^)]+)\)', text):
            self.assertTrue((ROOT/target).is_file(), target)
        for script in re.findall(r'scripts/[\w_]+\.py', text):
            self.assertTrue((ROOT/script).is_file(), script)

    def test_local_markdown_links(self):
        for p in ROOT.rglob('*.md'):
            for target in re.findall(r'\]\(([^)]+)\)', p.read_text(encoding='utf-8')):
                if '://' in target or target.startswith('#'):
                    continue
                target = target.split('#', 1)[0]
                self.assertTrue((p.parent/target).exists(), (p, target))

    def test_json_parse(self):
        for p in ROOT.rglob('*.json'):
            with self.subTest(path=p):
                json.loads(p.read_text(encoding='utf-8'))

    def test_supported_clients(self):
        install = (ROOT/'adapters/INSTALL.md').read_text(encoding='utf-8')
        rows = re.findall(r'^\| (Claude Code|Codex) \|', install, re.M)
        self.assertEqual(set(rows), {'Claude Code', 'Codex'})
        self.assertEqual(len(rows), 2)
        self.assertIn('.claude/skills/jetpack-ui/', install)
        self.assertIn('.agents/skills/jetpack-ui/', install)
        self.assertFalse((ROOT/'adapters/UNIVERSAL-PROMPT.md').exists())

    def test_module_coverage(self):
        text = (ROOT/'SKILL.md').read_text(encoding='utf-8')
        for name in ('art-direction','advanced-art-director','design-dna-engine','living-design-system','multi-agent-architecture','tooling-automation','release-workflow','design-pattern-library','design-system-engine','component-library','ux-intelligence','visual-critic','motion-engine','reference-intelligence','compose-engineering','engineering-performance','dependency-guard'):
            self.assertIn(f'references/{name}.md', text)

    def test_release_files(self):
        for name in ('README.md','CHANGELOG.md','adapters/INSTALL.md','tests/universal-release.md'):
            self.assertTrue((ROOT/name).is_file(), name)

    def test_no_symlinks(self):
        self.assertFalse(any(p.is_symlink() for p in ROOT.rglob('*')))
