import copy
import importlib.util
import json
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('motion',ROOT/'scripts/validate_motion.py')
motion = importlib.util.module_from_spec(spec)
spec.loader.exec_module(motion)
class MotionTests(unittest.TestCase):
    def setUp(self):
        self.data=json.loads((ROOT/'examples/motion-contract.json').read_text())
        self.tokens=json.loads((ROOT/'examples/design-tokens.json').read_text())
    def test_valid(self): self.assertEqual(motion.validate(self.data,self.tokens),[])
    def test_empty(self):
        self.data['animations']=[]; self.assertTrue(motion.validate(self.data))
    def test_duplicate(self):
        self.data['animations'].append(copy.deepcopy(self.data['animations'][0])); self.assertTrue(motion.validate(self.data))
    def test_id(self):
        self.data['animations'][0]['id']='Bad ID'; self.assertTrue(motion.validate(self.data))
    def test_reduced(self):
        self.data['animations'][0]['reducedMotion']='none'; self.assertTrue(motion.validate(self.data))
    def test_interruption(self):
        self.data['animations'][0]['interrupt']='queue'; self.assertTrue(motion.validate(self.data))
    def test_duration(self):
        self.data['animations'][0]['spec']['token']='random'; self.assertTrue(motion.validate(self.data))
    def test_curve(self):
        self.data['animations'][0]['spec']['easing']='unknown'; self.assertTrue(motion.validate(self.data))
    def test_spring(self):
        self.data['animations'][1]['spec']['dampingRatio']=float('nan'); self.assertTrue(motion.validate(self.data))
    def test_boolean(self):
        self.data['animations'][1]['spec']['stiffness']=True; self.assertTrue(motion.validate(self.data))
    def test_empty_evidence(self):
        self.data['animations'][0]['acceptance']=' '; self.assertTrue(motion.validate(self.data))
    def test_token_order(self):
        self.tokens['motion']['fast']=1000; self.assertTrue(motion.validate(self.data,self.tokens))
    def test_token_zero(self):
        self.tokens['motion']['instant']=1; self.assertTrue(motion.validate(self.data,self.tokens))
    def test_unknown_field(self):
        self.data['animations'][0]['duration']=20; self.assertTrue(motion.validate(self.data))
    def test_duplicate_json(self):
        with self.assertRaises(ValueError): motion.unique_object([('id',1),('id',2)])
