import sys, unittest, copy
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'scripts'))
import benchmark as b
class Tests(unittest.TestCase):
 def setUp(self):
  self.task=b.tasks()[0]; self.key,self.public=b.init_plan(1,1,['T01']); self.row=b.blank(self.public[0],self.task); self.row['reviewer_id']='judge'
 def complete(self,row,n=4):
  for v in row['scores'].values(): v.update(value=n,evidence='observed')
  for v in [*row['gates'].values(),*row['acceptance']]: v.update(status='PASS',evidence='log')
  return row
 def test_catalog(self):
  from collections import Counter
  self.assertEqual(Counter(t['category'] for t in b.tasks()),{'screen':5,'component':5,'design_system':4,'reference':4,'redesign':3,'motion':3,'adaptive':2,'audit':2,'complex':2})
  for t in b.tasks():
   self.assertTrue((b.ROOT/'tasks'/f"{t['id']}.md").exists())
   for f in t['fixtures']: self.assertTrue((b.ROOT/'fixtures'/f).exists())
 def test_plan(self):
  a,c=b.init_plan(9,3,[t['id'] for t in b.tasks()]); self.assertEqual(len(a),180); self.assertEqual(len({x['run_id'] for x in a}),180); self.assertEqual((a,c),b.init_plan(9,3,[t['id'] for t in b.tasks()])); self.assertTrue(all('arm' not in x for x in c))
 def test_duplicate_task(self):
  with self.assertRaises(ValueError): b.init_plan(1,1,['T01','T01'])
 def test_unknown_task(self):
  with self.assertRaises(ValueError): b.init_plan(1,1,['T99'])
 def test_repeats(self):
  with self.assertRaises(ValueError): b.init_plan(1,0,['T01'])
 def test_full(self): self.assertEqual(b.score(self.complete(self.row),self.task)['score'],100)
 def test_weighted(self): self.assertEqual(b.score(self.complete(self.row,3),self.task)['score'],75)
 def test_missing(self): self.assertIsNone(b.score(self.row,self.task)['score']); self.assertEqual(b.score(self.row,self.task)['status'],'INCOMPLETE')
 def test_gate_failure(self):
  self.complete(self.row); self.row['gates']['compile']['status']='FAIL'; r=b.score(self.row,self.task); self.assertEqual(r['status'],'FAIL'); self.assertFalse(r['target_met'])
 def test_gate_unknown(self):
  self.complete(self.row); self.row['gates']['compile']['status']='NOT_RUN'; self.assertEqual(b.score(self.row,self.task)['status'],'INCOMPLETE')
 def test_no_evidence(self):
  self.complete(self.row); self.row['gates']['compile']['evidence']=''
  with self.assertRaises(ValueError): b.score(self.row,self.task)
 def test_invalid_rating(self):
  self.complete(self.row); self.row['scores']['visual']['value']=True
  with self.assertRaises(ValueError): b.score(self.row,self.task)
 def test_acceptance_failure(self):
  self.complete(self.row); self.row['acceptance'][0]['status']='FAIL'; self.assertEqual(b.score(self.row,self.task)['status'],'FAIL')
 def test_metric(self):
  self.row['metrics']['input_tokens']=-1
  with self.assertRaises(ValueError): b.score(self.row,self.task)
 def test_missing_pair(self):
  s=b.summarize(self.key,[self.complete(self.row)]); self.assertEqual(s['paired']['rated_pairs'],0); self.assertIsNone(s['paired']['mean_paired_delta'])
 def test_delta(self):
  rs=[]
  for x in self.key:
   r=b.blank(x,self.task);r['reviewer_id']='judge';rs.append(self.complete(r,4 if x['arm']=='skill' else 3))
  s=b.summarize(self.key,rs); self.assertEqual(s['paired']['mean_paired_delta'],25); self.assertEqual(s['paired']['both_gates_pass_pairs'],1)
 def test_duplicate_result(self):
  with self.assertRaises(ValueError): b.summarize(self.key,[self.row,self.row])
 def test_empty(self):
  s=b.summarize(self.key,[]);self.assertEqual(s['arms']['skill']['incomplete_or_missing'],1);self.assertEqual(s['paired']['rated_pairs'],0)
if __name__=='__main__': unittest.main()
