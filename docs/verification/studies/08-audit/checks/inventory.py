from pathlib import Path
from collections import Counter
import sys, re, hashlib, csv, ast, tomllib, json
import yaml, jsonschema
a=Path(__file__).resolve().parent
s=Path(sys.argv[1]).resolve() if len(sys.argv)>1 else a/'edit/jetpack-ui'
before=a/'before/jetpack-ui'
prefix=sys.argv[2] if len(sys.argv)>2 else "stage"
sys.path.insert(0,str(s/'scripts'))
from strict_json import load
import agent_brief,find_patterns
facts=Counter()
def index(root):
    paths={}
    for p in root.rglob('*'):
        if '.__' in p.parts or '__pycache__' in p.parts or not p.is_file():continue
        assert not p.is_symlink()
        paths[p.relative_to(root).as_posix()]=hashlib.sha256(p.read_bytes()).hexdigest()
    return paths
base=index(before)
latest=index(s)
rows=[]
unknown=[]
catalog=find_patterns.load_catalog()
ids={r['id'] for r in catalog}
errors=[]
for key,digest in sorted(latest.items()):
    path=s/key
    status='new' if key not in base else 'unchanged' if base[key]==digest else 'updated'
    facts[status]+=1
    text=path.read_text(encoding='utf-8')
    assert text.strip(),key
    ext=path.suffix.lower()
    facts[ext]+=1
    if ext=='.md':
        method='links, paths, catalogue references'
        if key=='SKILL.md':
            header=yaml.safe_load(text.split('---',2)[1])
            assert header['name']=='jetpack-ui' and len(text.splitlines())<500
        for target in re.findall(r'\]\(([^)]+)\)',text):
            if target.startswith(('#','http://','https://','mailto:')):continue
            loc=(path.parent/target.split('#')[0]).resolve()
            if not loc.is_relative_to(s) or not loc.is_file(): errors.append((key,target))
            facts['links']+=1
        for target in re.findall(r'\b(?:scripts|references|assets|examples|schemas)/[\w.-]+\.(?:md|json|py|kt)\b',text):
            if not (s/target).is_file():errors.append((key,target))
            facts['path_mentions']+=1
        if key.startswith('tests/'):
            facts['manual_items']+=sum(bool(re.match(r'^\s*(?:[0-9]+[.)]\s|\|\s*[A-Z]+-?\d+\s*\|)',line)) for line in text.splitlines())
    elif ext=='.py':
        code=ast.parse(text,filename=key)
        compile(code,key,'exec')
        method='Python parse and tests'
    elif ext=='.toml':
        r=tomllib.loads(text)
        name=r['name'].removeprefix("jetpack-ui-")
        assert text==agent_brief.template(name) and name in agent_brief.ROLES
        method='TOML, role parity'
    elif ext=='.yaml':
        assert '$jetpack-ui' in yaml.safe_load(text)['interface']['default_prompt']
        method='YAML and invocation'
    elif ext=='.json':
        data=load(path)
        method='strict JSON and bundled validators'
        if key.startswith('schemas/'):
            checker=jsonschema.validators.validator_for(data)
            checker.check_schema(data)
            case=path.name.replace('.schema.json','.json').replace('design-dna.json','DESIGN-DNA.json')
            ex=load(s/'examples'/case)
            checker(data).validate(ex)
            facts['schema_example_pairs']+=1
            method='JSON Schema and example'
        if key.startswith('patterns/'):method='typed catalogue, unique IDs, recipes, checks'
    elif ext=='.kt':
        method='Kotlin compile in Compose host'
    else:
        method='manual';unknown.append(key)
    if ext in ('.md','.json') and not key.startswith(('tests/','schemas/')):
        for pid in re.findall(r'\b(?:SCR|LAY|CMP|NAV|MOT|INT|DAT)-\d{3}\b',text):
            if pid not in ids:errors.append((key,pid))
            facts['id_mentions']+=1
    rows.append((key,status,method,base.get(key,''),digest))
facts.update(files=len(latest),original_files=len(base),patterns=len(ids),removed=len(set(base)-set(latest)))
assert not agent_brief.check(),agent_brief.check()
for k in set(base)-set(latest):errors.append((k,'removed'))
for k in unknown: errors.append((k,'unknown'))
with (a/'logs'/(prefix+'-files.csv')).open('w',encoding='utf-8-sig',newline='') as fp:
    w=csv.writer(fp)
    w.writerow(['file','change','check','sha256_before','sha256_after'])
    w.writerows(rows)
data={'counts':facts,'problems':errors}
(a/'logs'/(prefix+'-inventory.json')).write_text(json.dumps(data,indent=2),encoding='utf-8')
print(data)
raise SystemExit(int(bool(errors)))
