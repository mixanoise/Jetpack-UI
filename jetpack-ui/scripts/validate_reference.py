#!/usr/bin/env python3
"""Validate the reference analysis contract; does not inspect images."""
import argparse
import json
import math
import re
import sys
from pathlib import Path

# Also support a standalone file import by the audit fixtures.
if str(Path(__file__).resolve().parent) not in sys.path:
    sys.path.insert(0, str(Path(__file__).resolve().parent))
from strict_json import load as read_json

ID = re.compile(r'[a-z][a-z0-9]*(?:-[a-z0-9]+)*')
CONF = ('observed','inferred','unknown')

def fields(v, keys):
    return isinstance(v, dict) and set(v) == set(keys.split())

def text(v):
    return isinstance(v, str) and bool(v.strip())

def ident(v):
    return isinstance(v, str) and bool(ID.fullmatch(v))

def positive(v):
    return v is None or (type(v) in (int,float) and 0 < v <= 100000 and math.isfinite(v))

def rect(v, outer):
    return (isinstance(v, list) and len(v)==4 and all(type(n) is int for n in v)
            and outer[0] <= v[0] < v[2] <= outer[2] and outer[1] <= v[1] < v[3] <= outer[3])

def validate(d):
    if not fields(d,'schemaVersion mode source elements colors assets deviations') or d['schemaVersion']!='1.0':
        return ['Invalid contract fields or version']
    e=[]
    if d['mode'] not in ('faithful','inspiration','redesign'): e.append('Invalid mode')
    s=d['source']
    if not fields(s,'widthPx heightPx contentBounds densityDpi exportScale fontScale theme locale state notes'):
        return e+['Invalid source fields']
    if any(type(s[k]) is not int or not 0 < s[k] <= 100000 for k in ('widthPx','heightPx')):
        return e+['Invalid source dimensions']
    b=s['contentBounds']
    if not rect(b,[0,0,s['widthPx'],s['heightPx']]): return e+['Invalid content bounds']
    if any(not positive(s[k]) for k in ('densityDpi','exportScale','fontScale')): e.append('Invalid source scale')
    if any(not text(s[k]) for k in ('theme','locale','state','notes')): e.append('Missing source metadata')
    rows=d['elements']; nodes={}
    if not isinstance(rows,list) or not rows: e.append('Missing elements'); rows=[]
    for r in rows:
        if not fields(r,'id parent role bounds confidence evidence') or not ident(r['id']):
            e.append('Invalid element'); continue
        k=r['id']
        if k in nodes: e.append(f'Duplicate element {k}'); continue
        p=r['parent']
        if p is not None and not ident(p): e.append(f'{k}: invalid parent'); continue
        nodes[k]=r
        if not text(r['role']) or not text(r['evidence']) or r['confidence'] not in CONF: e.append(f'{k}: invalid evidence or role')
        if r['bounds'] is not None and not rect(r['bounds'],b): e.append(f'{k}: invalid bounds')
        if r['confidence']=='unknown' and r['bounds'] is not None: e.append(f'{k}: unknown bounds must be null')
    roots=[k for k,r in nodes.items() if r['parent'] is None]
    if len(roots)!=1: e.append('Exactly one root required')
    elif nodes[roots[0]]['role']!='container' or nodes[roots[0]]['bounds']!=b: e.append('Root must cover content bounds and be a container')
    visited=set()
    for k in nodes:
        cur=k; seen=set()
        while cur is not None and cur not in visited:
            if cur in seen: e.append(f'{k}: cyclic parent chain'); break
            if cur not in nodes: e.append(f'{k}: missing parent {cur}'); break
            seen.add(cur); cur=nodes[cur]['parent']
        visited.update(seen)
    for category,keys,identifier in [('colors','name hex confidence evidence','name'),('assets','id status notes','id')]:
        rows=d[category]; seen=set()
        if not isinstance(rows,list): e.append(f'Invalid {category}'); continue
        for r in rows:
            if not fields(r,keys) or not ident(r[identifier]): e.append(f'Invalid {category} entry'); continue
            k=r[identifier]
            if k in seen: e.append(f'Duplicate {category} {k}')
            seen.add(k)
            if category=='colors':
                v=r['hex']
                if v is not None and (not isinstance(v,str) or not re.fullmatch(r'#[0-9A-Fa-f]{6}',v)): e.append(f'{k}: invalid hex')
                if r['confidence'] not in CONF or not text(r['evidence']) or (r['confidence']=='unknown' and v is not None): e.append(f'{k}: invalid color evidence')
            elif r['status'] not in ('provided','project','approximate','missing') or not text(r['notes']): e.append(f'{k}: invalid asset')
    if not isinstance(d['deviations'],list) or not all(text(v) for v in d['deviations']): e.append('Invalid deviations')
    return e

def unique(pairs):
    obj={}
    for k,v in pairs:
        if k in obj: raise ValueError(f'Duplicate field {k}')
        obj[k]=v
    return obj

def main():
    p=argparse.ArgumentParser(description=__doc__); p.add_argument('contract',type=Path); a=p.parse_args()
    try:
        d=read_json(a.contract)
        errors=validate(d)
    except (OSError,ValueError,RecursionError) as exc: errors=[str(exc)]
    if errors:
        for error in errors: print('FAIL:',error,file=sys.stderr)
        return 1
    print(f"PASS: {len(d['elements'])} reference elements (structural checks only)"); return 0

if __name__=='__main__': sys.exit(main())
