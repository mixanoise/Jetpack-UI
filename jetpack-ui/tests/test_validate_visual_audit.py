import copy
import json
import sys
import unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'scripts'))
from validate_visual_audit import summarize, unique_object, WEIGHTS, GATES

class VisualAuditTests(unittest.TestCase):
    def setUp(self):
        self.r=json.loads((ROOT/'examples/visual-audit.json').read_text())
    def full(self):
        for k in WEIGHTS:self.r['criteria'][k]={'status':'RATED','rating':4,'basis':'test','evidence':'Synthetic test evidence'}
        for k in GATES:self.r['gates'][k]={'status':'PASS','basis':'test','evidence':'Synthetic test evidence'}
        self.r['findings']=[]
    def test_partial(self):
        x=summarize(self.r);self.assertEqual((x['score'],x['coverage'],x['report_status']),(50,20,'INCOMPLETE'))
    def test_no_rating(self):
        self.r['criteria']['usability']=copy.deepcopy(self.r['criteria']['aesthetics']);self.assertIsNone(summarize(self.r)['score'])
    def test_full(self):
        self.full();x=summarize(self.r);self.assertEqual((x['score'],x['coverage'],x['report_status']),(100,100,'REVIEW_COMPLETE'))
    def test_critical_blocks(self):
        f=self.r['findings'][0];self.full();f['severity']='critical';self.r['findings']=[f];self.assertEqual(summarize(self.r)['report_status'],'BLOCKED')
    def test_failed_gate_blocks(self):
        self.full();self.r['gates']['build']['status']='FAIL';self.assertEqual(summarize(self.r)['report_status'],'BLOCKED')
    def test_static_build_pass_rejected(self):
        self.full();self.r['gates']['build']['basis']='static';self.assertRaises(ValueError,summarize,self.r)
    def test_material_gate_required(self):
        self.full();self.r['gates']['material_free']={'status':'NA','basis':'none','evidence':'Not checked'};self.assertRaises(ValueError,summarize,self.r)
    def test_bool_rating_rejected(self):
        self.r['criteria']['usability']['rating']=True;self.assertRaises(ValueError,summarize,self.r)
    def test_duplicate_finding(self):
        self.r['findings']*=2;self.assertRaises(ValueError,summarize,self.r)
    def test_missing_evidence(self):
        self.r['criteria']['usability']['evidence']=' ';self.assertRaises(ValueError,summarize,self.r)
    def test_design_scope(self):
        self.full();self.r['scope']='design';self.r['criteria']['engineering']={'status':'NA','rating':None,'basis':'none','evidence':'Design only'}
        for k in ('build','material_free'):self.r['gates'][k]={'status':'NA','basis':'none','evidence':'Design only'}
        x=summarize(self.r);self.assertEqual((x['applicable_weight'],x['coverage'],x['report_status']),(85,100,'REVIEW_COMPLETE'))
    def test_duplicate_json(self):
        self.assertRaises(ValueError,json.loads,'{"x":1,"x":2}',object_pairs_hook=unique_object)
    def test_unresolved_high(self):
        f=self.r['findings'][0];self.full();self.r['findings']=[f];self.assertEqual(summarize(self.r)['report_status'],'INCOMPLETE')
    def test_required_unrun(self):
        self.full();self.r['gates']['visual']={'status':'NOT_RUN','basis':'none','evidence':'No renderer'};self.assertEqual(summarize(self.r)['report_status'],'INCOMPLETE')
