import copy
import importlib.util
import json
import sys
import tempfile
import unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'scripts'))
from validate_reference import validate, unique
from compare_reference_images import compare

class ContractTests(unittest.TestCase):
    def setUp(self): self.d=json.loads((ROOT/'examples/reference-contract.json').read_text())
    def test_example(self): self.assertEqual(validate(self.d),[])
    def test_unknown_density(self):
        self.d['source']['densityDpi']=None; self.d['source']['exportScale']=None
        self.assertEqual(validate(self.d),[])
    def test_invalid_scale(self):
        self.d['source']['densityDpi']=True; self.assertTrue(validate(self.d))
    def test_invalid_bounds(self):
        self.d['elements'][1]['bounds']=[0,0,2000,100]; self.assertTrue(validate(self.d))
    def test_unknown_bounds(self):
        self.d['elements'][1]['confidence']='unknown'; self.assertTrue(validate(self.d))
        self.d['elements'][1]['bounds']=None; self.assertEqual(validate(self.d),[])
    def test_missing_parent(self):
        self.d['elements'][1]['parent']='missing'; self.assertTrue(validate(self.d))
    def test_cycle(self):
        self.d['elements'][1]['parent']='avatar'; self.d['elements'][2]['parent']='header'; self.assertTrue(validate(self.d))
    def test_duplicate(self):
        self.d['elements'].append(copy.deepcopy(self.d['elements'][1])); self.assertTrue(validate(self.d))
    def test_root_bounds(self):
        self.d['elements'][0]['bounds']=[0,72,100,100]; self.assertTrue(validate(self.d))
    def test_color(self):
        self.d['colors'][0]['hex']='#1234'; self.assertTrue(validate(self.d))
    def test_duplicate_json(self):
        with self.assertRaises(ValueError): json.loads('{"x":1,"x":2}',object_pairs_hook=unique)
    def test_malformed_parent(self):
        self.d['elements'][1]['parent']=[]; self.assertTrue(validate(self.d))

@unittest.skipUnless(importlib.util.find_spec('PIL'),'Optional Pillow not installed')
class PixelTests(unittest.TestCase):
    def setUp(self):
        from PIL import Image
        self.Image=Image; self.tmp=tempfile.TemporaryDirectory(); self.addCleanup(self.tmp.cleanup)
        self.a=Path(self.tmp.name)/'a.png'; self.b=Path(self.tmp.name)/'b.png'
        Image.new('RGB',(2,2),(20,20,20)).save(self.a)
    def test_identical(self):
        self.b.write_bytes(self.a.read_bytes()); r=compare(self.a,self.b); self.assertEqual(r['changedPixels'],0); self.assertEqual(r['meanAbsoluteChannelError'],0)
    def test_difference(self):
        im=self.Image.new('RGB',(2,2),(20,20,20)); im.putpixel((1,1),(32,20,20)); im.save(self.b)
        r=compare(self.a,self.b,8); self.assertEqual(r['changedPixels'],1); self.assertEqual(r['changedPixelFraction'],.25); self.assertEqual(r['meanAbsoluteChannelError'],1); self.assertEqual(r['maxChannelError'],12)
        self.assertEqual(compare(self.a,self.b,12)['changedPixels'],0)
    def test_size(self):
        self.Image.new('RGB',(3,2)).save(self.b)
        with self.assertRaises(ValueError): compare(self.a,self.b)
    def test_alpha(self):
        self.Image.new('RGBA',(2,2),(20,20,20,100)).save(self.b)
        with self.assertRaises(ValueError): compare(self.a,self.b)
    def test_opaque_rgba(self):
        self.Image.new('RGBA',(2,2),(20,20,20,255)).save(self.b); self.assertEqual(compare(self.a,self.b)['changedPixels'],0)
    def test_tolerance(self):
        with self.assertRaises(ValueError): compare(self.a,self.b,256)
    def test_icc(self):
        self.Image.new('RGB',(2,2)).save(self.b,icc_profile=b'profile')
        with self.assertRaises(ValueError): compare(self.a,self.b)
