from pathlib import Path
from collections import Counter
from copy import deepcopy
import time,sys,json,tempfile
a=Path(__file__).resolve().parent
root=Path(sys.argv[1])
sys.path.insert(0,str(root/'scripts'))
import generate_theme as theme
import validate_ux_flow as ux
import validate_visual_audit as visual
import validate_motion as motion
import validate_agent_run as agent
import validate_reference as ref
import validate_art_direction as art
import design_dna as dna
import living_design as living
def load(n):return theme.load(root/'examples'/(n+'.json'))
c=load('art-direction-contract')
t=load('design-tokens')
d=load('DESIGN-DNA')
validators={'design-tokens':theme.validate,'motion-contract':motion.validate,'art-direction-contract':art.validate,
    'visual-audit':visual.summarize,'agent-run':agent.validate,'ux-flow':ux.validate,'reference-contract':ref.validate,
    'DESIGN-DNA':lambda r:dna.validate(r,c,t),'screen-identity':lambda r:dna.compare(d,r,c,t)}
def walks(v,p=[]):
    if isinstance(v,dict):
        for k,w in v.items():
            yield p+[k]
            yield from walks(w,p+[k])
    if isinstance(v,list) and v:
        yield p+[0]
        yield from walks(v[0],p+[0])
stats={}
for k,f in validators.items():
    data=load(k)
    n=0
    unknown={}
    for path in walks(data):
        parent=data
        for x in path[:-1]:parent=parent[x]
        original=parent[path[-1]]
        for candidate in (None,[],{},False,10**350,''):
            n+=1
            parent[path[-1]]=candidate
            try:
                f(data)
            except ValueError:pass
            except Exception as exc:
                unknown[str(path)]=(type(exc).__name__,str(exc)[:90])
            finally: parent[path[-1]]=original
    stats[k]={'cases':n,'unexpected':unknown}
    print(k,n,'uncaughtTypes',len(unknown),list(unknown.items())[:4])
def bench():
    with tempfile.TemporaryDirectory() as tmp:
        p=Path(tmp)
        d['approval']='approved'
        living.initialize(p,d,c,t)
        ids=[]
        design=p/'design'
        for i in range(20):
            name='screen-'+str(i)
            screen=load('screen-identity')
            screen['screen_id']=name
            rel=f'SCREENS/{name}.json'
            (design/rel).write_text(json.dumps(screen),encoding='utf8')
            ids.append(dict(id=name,declaration=rel,baselines=[]))
        (design/'SCREEN-REGISTRY.json').write_text(json.dumps(dict(version="1.0",product_id=d['product_id'],screens=ids)),encoding='utf8')
        calls=[]
        original=Path.read_text
        def wrap(p,*args,**kwargs):
            calls.append(str(p))
            return original(p,*args,**kwargs)
        Path.read_text=wrap
        try:
            start=time.perf_counter()
            result=living.check(p)
            elapsed=time.perf_counter()-start
        finally: Path.read_text=original
        print('registry20',result['status'],'reads',len(calls),'timeMs',round(elapsed*1000,1))
        return {'screens':20,'status':result['status'],'reads':len(calls),'elapsed_ms':round(elapsed*1000,1)}
stats['bench']=bench()
(a/'logs'/('stress-'+sys.argv[2]+'.json')).write_text(json.dumps(stats,indent=2),encoding='utf-8')
