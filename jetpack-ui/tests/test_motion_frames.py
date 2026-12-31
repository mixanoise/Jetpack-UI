import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT/"scripts"))
from inspect_motion_frames import inspect
try:
    from PIL import Image
except ImportError:
    Image = None


@unittest.skipUnless(Image, "Optional Pillow is unavailable")
class FrameChecks(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.box = (0, 0, 3, 3)
        self.a, self.b, self.c = [self.make(i) for i in (0, 50, 100)]
        self.seq = [self.a, self.b, self.c, self.c]

    def make(self, level, pos=(1,1), size=(5,5), mode="RGB", ext="png"):
        p = self.root / ("img"+str(len(list(self.root.iterdir())))+"."+ext)
        im = Image.new(mode, size, 0)
        im.putpixel(pos, (level, level, level) if mode=="RGB" else (0,0,0,0))
        im.save(p)
        return p

    def test_local_motion_pixel_count(self):
        r=inspect(self.seq, self.box)
        self.assertEqual(r["status"], "OBSERVED")
        self.assertEqual(r["interior_distinct_from_both_ends"], [1])
        self.assertEqual(r["frames"][1]["from_start"], 1)

    def test_settled_stills_alone_do_not_prove_motion(self):
        for series in ([self.a]*4, [self.a,self.c,self.c,self.c],
                       [self.a,self.a,self.c,self.c]):
            self.assertEqual(inspect(series, self.box)["status"], "REVIEW_REQUIRED")

    def test_atomic_change_requires_two_values_and_no_hybrids(self):
        for frames in ([self.a, self.c, self.c, self.c], [self.a, self.a, self.c, self.c]):
            self.assertEqual(inspect(frames, self.box, expect="atomic")["status"], "OBSERVED")
        for frames in ([self.a]*4, self.seq, [self.a, self.c, self.a, self.c, self.c],
                       [self.a, self.a, self.a, self.c], [self.a, self.c, self.b, self.c, self.c]):
            self.assertEqual(inspect(frames, self.box, expect="atomic")["status"], "REVIEW_REQUIRED")

    def test_press_can_return_to_start(self):
        self.assertEqual(inspect([self.a,self.b,self.a,self.a], self.box)["status"], "OBSERVED")

    def test_require_settled_tail(self):
        r=inspect([self.a,self.b,self.b,self.c], self.box)
        self.assertFalse(r["stable_last_pair"])
        self.assertEqual(r["status"], "REVIEW_REQUIRED")

    def test_ignore_motion_elsewhere(self):
        outside=self.make(200,(4,4))
        series=[self.a,outside,self.a,self.a]
        self.assertEqual(inspect(series,self.box)["status"],"REVIEW_REQUIRED")
        self.assertEqual(inspect(series,self.box,"still")["status"],"OBSERVED")

    def test_multi_strip_phone_region_last_row(self):
        # Exercise both a second strip and an incomplete final strip.
        size = (636, 444)
        frames = [self.make(level, pos=(635,443), size=size) for level in (0, 43, 210, 210)]
        r = inspect(frames,(0,0,*size))
        self.assertEqual(r["status"],"OBSERVED")
        self.assertEqual(r["frames"][1]["from_end"],1)
        self.assertEqual(r["frames"][1]["from_start"],1)
        self.assertTrue(r["stable_last_pair"])

    def test_still_rejects_late_change(self):
        self.assertEqual(inspect(self.seq,self.box,"still")["status"],"REVIEW_REQUIRED")

    def test_noise_threshold(self):
        for opts in ({"tolerance":50},{"minimum":2}):
            self.assertEqual(inspect(self.seq,self.box,**opts)["status"],"REVIEW_REQUIRED")

    def test_bad_coordinates_and_thresholds(self):
        for b in ((0,0,6,6),(-1,0,1,1),(0,1,1,1),(0,True,2,2),(0,1,2)):
            with self.assertRaises(ValueError): inspect(self.seq,b)
        for opts in ({"expect":"unexpected"},{"minimum":10},{"minimum":False},{"tolerance":255}):
            with self.assertRaises(ValueError): inspect(self.seq,self.box,**opts)

    def test_reject_mismatch_short_transparency_and_lossy(self):
        for seq in ([self.a]*3,[self.a]*33,self.seq+[self.make(1,size=(6,6))],
                    self.seq+[self.make(1,mode="RGBA")],self.seq+[self.make(1,ext="jpg")]):
            with self.assertRaises(ValueError): inspect(seq,self.box)

    def test_atomic_is_available_from_the_cli(self):
        for frames, code in (([self.a, self.a, self.c, self.c], 0), (self.seq, 2)):
            result = subprocess.run([sys.executable, "-B", str(ROOT/"scripts/inspect_motion_frames.py"),
                "--expect", "atomic", "--box", "0", "0", "3", "3", *map(str, frames)],
                capture_output=True, text=True)
            self.assertEqual(result.returncode, code, result.stderr)
            self.assertEqual(json.loads(result.stdout)["expect"], "atomic")

    def test_cli_exit_and_read_only(self):
        before = {p:p.read_bytes() for p in self.root.iterdir()}
        for seq,code in ((self.seq,0),([self.a]*4,2),([self.root/"absent.png"]*4,1)):
            r = subprocess.run([sys.executable,"-B",str(ROOT/"scripts/inspect_motion_frames.py"),
                "--box","0","0","3","3",*map(str,seq)],capture_output=True,text=True)
            self.assertEqual(r.returncode,code,r.stderr)
            if code!=1: self.assertIn("status",json.loads(r.stdout))
            self.assertNotIn("Traceback",r.stderr)
        self.assertEqual({p:p.read_bytes() for p in self.root.iterdir()},before)
