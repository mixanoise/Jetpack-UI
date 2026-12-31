#!/usr/bin/env python3
"""Offline benchmark coordinator. Does not invoke models or Android tools."""
import argparse, hashlib, json, random, statistics, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
WEIGHTS={'visual':20,'usability':20,'hierarchy':15,'system':15,'engineering':15,'originality':10,'accessibility':5}
STATES={'PASS','FAIL','NOT_RUN'}
def load(path): return json.loads(Path(path).read_text(encoding='utf-8'))
def write(path,data):
    with Path(path).open('x',encoding='utf-8') as f: json.dump(data,f,indent=2,ensure_ascii=False); f.write('\n')
def tasks(): return load(ROOT/'tasks.json')
def digest(path): return hashlib.sha256(Path(path).read_bytes()).hexdigest()
def init_plan(seed,repeats,task_ids):
    if type(repeats) is not int or not 1<=repeats<=20: raise ValueError('repeats must be 1..20')
    if len(task_ids)!=len(set(task_ids)) or not task_ids: raise ValueError('task IDs must be unique and nonempty')
    index={t['id']:t for t in tasks()}
    if not set(task_ids)<=index.keys(): raise ValueError('unknown task ID')
    rng=random.Random(seed); private=[]; public=[]
    for tid in task_ids:
        for repeat in range(1,repeats+1):
            order=['baseline','skill']; rng.shuffle(order)
            for arm in order:
                run_id=f'R{rng.getrandbits(96):024x}'
                private.append({'run_id':run_id,'task_id':tid,'repeat':repeat,'arm':arm})
                public.append({'run_id':run_id,'task_id':tid,'repeat':repeat})
    rng.shuffle(private); rng.shuffle(public)
    return private,public

def prompt(task):
    common='''Use Kotlin and native Jetpack Compose Runtime, UI, Foundation and Animation as needed. No Material 2, Material 3, Material icons/ripple/adaptive, classic Android Material, HTML or WebView. Preserve task scope. Use the supplied project and its pinned dependency versions when available; no unrelated upgrades. Use local deterministic mock data; no network/backend required. For implementation tasks deliver source changes, rendered screenshots if possible, runnable interaction tests or documented reproduction steps, and build/dependency/accessibility check evidence. Report unavailable checks as NOT_RUN. For audit tasks deliver findings with location, observed evidence, impact, suggested fix and verification; do not edit. Do not claim checks not performed.''' 
    return common+'\n\n'+(ROOT/'tasks'/f"{task['id']}.md").read_text(encoding='utf-8')

def blank(row,task):
    return {'run_id':row['run_id'],'task_id':row['task_id'],'reviewer_id':'','scores':{k:{'value':None,'evidence':''} for k in WEIGHTS},'gates':{k:{'status':'NOT_RUN','evidence':''} for k in task['gates']},'acceptance':[{'criterion':c,'status':'NOT_RUN','evidence':''} for c in task['acceptance']],'metrics':{'input_tokens':None,'output_tokens':None,'wall_seconds':None},'notes':''}

def nonblank(x): return isinstance(x,str) and bool(x.strip())
def checked_status(x):
    if not isinstance(x,dict) or x.get('status') not in STATES or not isinstance(x.get('evidence'),str): raise ValueError('invalid check')
    if x['status']!='NOT_RUN' and not nonblank(x['evidence']): raise ValueError('check requires evidence')
    return x['status']
def score(record,task):
    if record.get('task_id')!=task['id'] or not nonblank(record.get('reviewer_id')): raise ValueError('task mismatch or missing reviewer')
    s=record['scores']; g=record['gates']; a=record['acceptance']
    if set(s)!=set(WEIGHTS) or set(g)!=set(task['gates']): raise ValueError('score/gate keys mismatch')
    if not isinstance(a,list) or [x.get('criterion') for x in a]!=task['acceptance']: raise ValueError('acceptance criteria mismatch')
    for v in s.values():
        n=v.get('value')
        if n is not None and (type(n) is not int or not 0<=n<=4 or not nonblank(v.get('evidence'))): raise ValueError('rating must be 0..4 with evidence or null')
    statuses=[checked_status(x) for x in g.values()]+[checked_status(x) for x in a]
    total=None if any(v['value'] is None for v in s.values()) else sum(WEIGHTS[k]*s[k]['value']/4 for k in WEIGHTS)
    metrics=record.get('metrics',{})
    if set(metrics)!={'input_tokens','output_tokens','wall_seconds'}: raise ValueError('metrics mismatch')
    for k,v in metrics.items():
        if v is not None and (type(v) not in (int,float) or not 0<=v<float('inf') or (k.endswith('tokens') and type(v) is not int)): raise ValueError('invalid metric')
    status='FAIL' if 'FAIL' in statuses else 'INCOMPLETE' if 'NOT_RUN' in statuses or total is None else 'PASS'
    return {'score':total,'status':status,'target_met':status=='PASS' and total>=90,'metrics':metrics}

def summarize(key,records):
    index={t['id']:t for t in tasks()}; ids={r['run_id']:r for r in key}
    if len(ids)!=len(key): raise ValueError('duplicate run ID in key')
    pairs={}
    for row in key:
        if row['arm'] not in {'baseline','skill'} or row['task_id'] not in index: raise ValueError('invalid key row')
        pair=pairs.setdefault((row['task_id'],row['repeat']),{})
        if row['arm'] in pair: raise ValueError('duplicate arm')
        pair[row['arm']]=row['run_id']
    if any(set(v)!={'baseline','skill'} for v in pairs.values()): raise ValueError('unpaired key')
    found={}
    for r in records:
        rid=r['run_id']
        if rid not in ids or rid in found: raise ValueError('unknown or duplicate result ID')
        found[rid]=score(r,index[ids[rid]['task_id']])
    armstats={}
    for arm in ('baseline','skill'):
        rs=[found.get(x['run_id']) for x in key if x['arm']==arm]; rated=[x['score'] for x in rs if x and x['score'] is not None]
        armstats[arm]={'planned':len(rs),'submitted':sum(x is not None for x in rs),'rated':len(rated),'mean_rated_score':statistics.mean(rated) if rated else None,'pass':sum(bool(x and x['status']=='PASS') for x in rs),'fail':sum(bool(x and x['status']=='FAIL') for x in rs),'incomplete_or_missing':sum(x is None or x['status']=='INCOMPLETE' for x in rs),'target_met':sum(bool(x and x['target_met']) for x in rs)}
    results=[]
    for (tid,rep),pair in sorted(pairs.items()):
        a=found.get(pair['baseline']); b=found.get(pair['skill']); comparable=bool(a and b and a['score'] is not None and b['score'] is not None)
        results.append({'task_id':tid,'category':index[tid]['category'],'repeat':rep,'baseline':a,'skill':b,'delta':b['score']-a['score'] if comparable else None,'both_gates_pass':bool(a and b and a['status']==b['status']=='PASS')})
    def stats(rows):
        ds=[x['delta'] for x in rows if x['delta'] is not None]; clean=[x['delta'] for x in rows if x['both_gates_pass']]
        return {'planned_pairs':len(rows),'rated_pairs':len(ds),'mean_paired_delta':statistics.mean(ds) if ds else None,'median_paired_delta':statistics.median(ds) if ds else None,'wins':sum(d>0 for d in ds),'ties':sum(d==0 for d in ds),'losses':sum(d<0 for d in ds),'both_gates_pass_pairs':len(clean),'mean_delta_both_pass':statistics.mean(clean) if clean else None}
    return {'arms':armstats,'paired':stats(results),'by_category':{c:stats([r for r in results if r['category']==c]) for c in sorted({r['category'] for r in results})},'pairs':results,'warning':'Descriptive results only; missing checks are not passes. Rated deltas may include failed/incomplete gates. No causal or statistical significance claim.'}

def main():
    ap=argparse.ArgumentParser(description=__doc__); sub=ap.add_subparsers(dest='cmd',required=True)
    i=sub.add_parser('init'); i.add_argument('output',type=Path); i.add_argument('--seed',type=int,default=2026); i.add_argument('--repeats',type=int,default=1); i.add_argument('--tasks',nargs='+',default=[t['id'] for t in tasks()]); i.add_argument('--model',required=True); i.add_argument('--environment',required=True,help='Identifier for pinned project, tools and settings')
    r=sub.add_parser('report'); r.add_argument('key',type=Path); r.add_argument('results',type=Path); r.add_argument('--out',type=Path)
    args=ap.parse_args()
    if args.cmd=='init':
        private,public=init_plan(args.seed,args.repeats,args.tasks); args.output.mkdir(parents=True,exist_ok=False); (args.output/'private').mkdir(); (args.output/'review').mkdir(); (args.output/'prompts').mkdir(); index={t['id']:t for t in tasks()}
        write(args.output/'private'/'key.json',{'model':args.model,'environment':args.environment,'seed':args.seed,'tasks_sha256':digest(ROOT/'tasks.json'),'runs':private}); write(args.output/'review'/'manifest.json',public)
        for row in public: write(args.output/'review'/f"{row['run_id']}.json",blank(row,index[row['task_id']]))
        for tid in args.tasks: (args.output/'prompts'/f'{tid}.md').write_text(prompt(index[tid]),encoding='utf-8')
        print(f'Prepared {len(public)} runs. Keep private/key.json away from reviewers.')
    else:
        key=load(args.key)
        if key['tasks_sha256']!=digest(ROOT/'tasks.json'): raise ValueError('task manifest changed since init')
        records=[load(f) for f in sorted(args.results.glob('R*.json'))]; result=summarize(key['runs'],records); result['model']=key['model']; result['environment']=key['environment']
        if args.out: write(args.out,result)
        else: print(json.dumps(result,indent=2,ensure_ascii=False))
if __name__=='__main__':
    try: main()
    except (ValueError,KeyError,TypeError,OSError) as exc: sys.exit(f'Error: {exc}')
