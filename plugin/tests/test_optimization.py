"""Regression tests for content-keyed caches. No Android build is needed."""

import io
import os
import sys
import tempfile
import unittest
from collections import OrderedDict
from contextlib import ExitStack
from copy import deepcopy
from pathlib import Path
from unittest.mock import patch

from PIL import Image, ImageDraw

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
import inspect_project as project
import visual


class CachedInputs(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.patches = ExitStack()
        self.addCleanup(self.patches.close)

    def replace_preserving_metadata(self, path, data):
        stat = path.stat()
        self.assertNotEqual(path.read_bytes(), data)
        path.write_bytes(data)
        os.utime(path, ns=(stat.st_atime_ns, stat.st_mtime_ns))
        self.assertEqual(path.stat().st_size, stat.st_size)
        self.assertEqual(path.stat().st_mtime_ns, stat.st_mtime_ns)


class AuditCache(CachedInputs):
    @staticmethod
    def png(ink):
        im = Image.new("RGB", (112, 112), "white")
        ImageDraw.Draw(im).rectangle((32, 32, 65, 65), fill=ink)
        raw = io.BytesIO()
        # Uncompressed rows make size independent of pixel values.
        im.save(raw, format="PNG", compress_level=0)
        return raw.getvalue()

    def setUp(self):
        super().setUp()
        self.png_path = self.root / "frame.png"
        self.png_path.write_bytes(self.png("black"))
        self.tree = self.root / "frame.txt"
        self.tree.write_bytes(
            b"Node #1 at (l=0, t=0, r=112, b=112)px\n"
            b" |-Node #2 at (l=12, t=12, r=92, b=92)px\n"
            b"   Text = '[Save]'\n   Role = 'Button'\n   Actions = [OnClick]"
        )
        self.args = {
            "image_path": str(self.png_path),
            "semantics_path": str(self.tree),
            "density_dpi": 160,
            "primary_label": "Save",
        }
        self.patches.enter_context(patch.object(visual, "_AUDITS", OrderedDict()))
        self.decode = self.patches.enter_context(
            patch.object(visual, "decode_png", wraps=visual.decode_png)
        )

    def audit(self, **kwargs):
        return visual.audit_render({**self.args, **kwargs})

    def test_each_input_is_read_again_on_a_hit(self):
        first = self.audit()
        self.assertEqual(self.audit(), first)
        self.assertEqual(self.decode.call_count, 1)
        self.replace_preserving_metadata(self.png_path, self.png("white"))
        blank = self.audit()
        self.assertNotEqual(blank["png_sha256"], first["png_sha256"])
        self.assertEqual(blank["pixels"]["edge_fraction"], 0)
        self.replace_preserving_metadata(
            self.tree, self.tree.read_bytes().replace(b"Save", b"Edit")
        )
        changed = self.audit()
        self.assertNotEqual(changed["semantics_sha256"], blank["semantics_sha256"])
        self.assertIsNone(changed["semantics"]["primary"])
        self.assertEqual(self.decode.call_count, 3)
        self.tree.unlink()
        with self.assertRaises(ValueError):
            self.audit()

    def test_hits_are_independent_of_the_caller_and_path(self):
        first = self.audit()
        expected = deepcopy(first)
        first["semantics"]["primary"].clear()
        first["findings"].append({"code": "fake"})
        copy = self.root / "copy.png"
        copy.write_bytes(self.png_path.read_bytes())
        second = self.audit(image_path=str(copy))
        self.assertEqual(second, expected)
        second["pixels"].clear()
        self.assertEqual(self.audit(), expected)
        self.assertEqual(self.decode.call_count, 1)

    def test_density_label_and_region_settings_are_part_of_the_key(self):
        self.assertEqual(self.audit()["semantics"]["min_action_side_dp"], 80)
        self.assertEqual(
            self.audit(density_dpi=320)["semantics"]["min_action_side_dp"], 40
        )
        self.assertIsNone(self.audit(primary_label="Edit")["semantics"]["primary"])
        region = {"label": "ink", "box": [20, 20, 82, 82]}
        sample = self.audit(contrast_regions=[region])
        self.assertEqual(sample["contrast_estimates"][0]["ratio"], 21)
        region["box"][:] = [0, 0, 10, 10]
        blank = self.audit(contrast_regions=[region])
        self.assertEqual(blank["contrast_estimates"][0]["status"], "inconclusive")
        with self.assertRaises(ValueError):
            self.audit(density_dpi=160.0)


class ProjectCache(CachedInputs):
    def setUp(self):
        super().setUp()
        self.source = self.root / "Shelf.kt"
        self.source.write_bytes(
            b"val Ink = Color(0xFF123456)\nval Paper = Color.White\n@Composable fun ShelfScreen() {}"
        )
        self.patches.enter_context(patch.object(project, "_KOTLIN", OrderedDict()))
        self.patches.enter_context(patch.object(project, "_cached_cost", 0))
        self.parse = self.patches.enter_context(
            patch.object(project, "parse_kotlin", wraps=project.parse_kotlin)
        )

    def scan(self, **kwargs):
        return project.inspect_project({"project_path": str(self.root), **kwargs})

    def test_edits_with_identical_metadata_and_renames(self):
        first = self.scan()
        self.assertEqual(self.scan(), first)
        self.assertEqual(self.parse.call_count, 1)
        self.replace_preserving_metadata(
            self.source, self.source.read_bytes().replace(b"FF123456", b"FF112233")
        )
        changed = self.scan()
        self.assertEqual(changed["groups"]["colors"]["items"][0]["value"], "#FF112233")
        self.assertEqual(self.parse.call_count, 2)
        self.source.rename(self.root / "Other.kt")
        moved = self.scan()
        self.assertEqual(
            moved["groups"]["colors"]["items"][0]["examples"], ["Other.kt:1"]
        )
        self.assertEqual(moved["composables"]["items"][0]["definition"], "Other.kt:3")
        self.assertEqual(self.parse.call_count, 2)

    def test_parameters_and_project_counts_are_recomputed(self):
        first = self.scan(limit_per_group=1)
        self.assertEqual(len(first["groups"]["colors"]["items"]), 1)
        testdir = self.root / "src/test"
        testdir.mkdir(parents=True)
        (testdir / "Sample.kt").write_bytes(self.source.read_bytes())
        both = self.scan(include_tests=True)
        self.assertEqual(both["files"]["kotlin"], 2)
        colors = both["groups"]["colors"]["items"]
        self.assertEqual(len(colors), 2)
        self.assertEqual(colors[0]["count"], 2)
        self.assertEqual(self.scan(limit_per_group=1), first)
        self.assertEqual(self.parse.call_count, 1)

    def test_caller_cannot_mutate_cached_facts(self):
        result = self.scan()
        expected = deepcopy(result)
        result["composables"]["items"][0].clear()
        result["groups"]["colors"]["items"][0]["names"].append("bad")
        self.assertEqual(self.scan(), expected)
        self.assertEqual(self.parse.call_count, 1)
