"""Parity controls for the tiled PNG analyzer."""

import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import numpy as np
from PIL import Image

sys.path.insert(
    0, str(Path(__file__).resolve().parents[1] / "marketplace/plugins/jetpack-ui/tools")
)
from visual import edge_map, pixels, read_file


class PixelParity(unittest.TestCase):
    def test_signed_reference_and_odd_dimensions(self):
        rng = np.random.default_rng(27)
        for h, w in ((32, 32), (649, 441), (37, 8192)):
            with self.subTest(size=(h, w)):
                # Non-contiguous view of a decoded RGBA buffer. Include changes
                # immediately below and above the inclusive threshold.
                rgb = rng.choice(
                    np.array([0, 23, 24, 231, 232, 255], dtype=np.uint8), (h, w, 4)
                )[..., :3]
                signed = rgb.astype(np.int16)
                edges = np.zeros((h, w), dtype=bool)
                edges[1:] = np.max(np.abs(np.diff(signed, axis=0)), axis=2) >= 24
                edges[:, 1:] |= np.max(np.abs(np.diff(signed, axis=1)), axis=2) >= 24
                grid = np.add.reduceat(
                    np.add.reduceat(edges, np.arange(32) * h // 32, axis=0),
                    np.arange(16) * w // 16,
                    axis=1,
                )
                mask, hist, stats = edge_map(rgb)
                np.testing.assert_array_equal(mask, edges)
                np.testing.assert_array_equal(hist, grid / grid.sum())
                self.assertEqual(stats["edge_fraction"], round(float(edges.mean()), 5))
                self.assertEqual(
                    stats["edge_share_top_middle_bottom"],
                    [
                        round(float(part.sum() / grid.sum()), 3)
                        for part in np.array_split(edges, 3)
                    ],
                )

    def test_strip_boundary_in_both_directions(self):
        rgb = np.zeros((257, 512, 3), dtype=np.uint8)
        rgb[128:256, :, 2] = 255
        mask, _, _ = edge_map(rgb)
        self.assertTrue(mask[128].all() and mask[256].all())
        self.assertEqual(int(mask.sum()), 1024)

    def test_opaque_and_transparent_modes(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "capture.png"
            for mode, color in (
                ("RGB", (1, 23, 255)),
                ("RGBA", (1, 23, 255, 255)),
                ("L", 17),
                ("LA", (17, 255)),
                ("P", 0),
            ):
                with self.subTest(mode=mode):
                    image = Image.new(mode, (64, 64), color)
                    if mode == "P":
                        image.putpalette([2, 50, 201, 255, 255, 255])
                    image.save(path)
                    np.testing.assert_array_equal(
                        pixels(str(path))[0], np.asarray(image.convert("RGB"))
                    )
                    if mode == "P":
                        image.save(path, transparency=0)
                        with self.assertRaisesRegex(ValueError, "opaque"):
                            pixels(str(path))

    def test_reader_freshness_and_size_checks(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "file.txt"
            for value in (b"abc", b"def"):
                path.write_bytes(value)
                self.assertEqual(read_file(str(path), ".txt", 3), value)
            with self.assertRaisesRegex(ValueError, "too large"):
                read_file(str(path), ".txt", 2)
            with patch("visual.os.fstat") as stat:
                stat.return_value.st_size = 2
                with self.assertRaisesRegex(ValueError, "changed"):
                    read_file(str(path), ".txt", 3)
