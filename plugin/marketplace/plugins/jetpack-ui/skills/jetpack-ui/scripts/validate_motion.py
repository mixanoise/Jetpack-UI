#!/usr/bin/env python3
"""Validate the portable motion contract; does not run Compose or measure motion."""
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

ROLES = ('instant', 'fast', 'normal', 'slow')
FIELDS = {'id','intent','trigger','property','spec','interrupt','reducedMotion','acceptance'}

def validate(data, tokens=None):
    errors = []
    if not isinstance(data, dict) or set(data) != {'schemaVersion','animations'} or data.get('schemaVersion') != '1.0':
        return ['Expected schemaVersion 1.0 and animations']
    if tokens is not None:
        motion = tokens.get('motion') if isinstance(tokens, dict) else None
        if not isinstance(motion, dict) or set(motion) != set(ROLES) or any(type(motion[r]) is not int or not 0 <= motion[r] <= 2000 for r in ROLES):
            errors.append('Invalid motion token roles or durations')
        elif motion['instant'] != 0 or [motion[r] for r in ROLES] != sorted(motion.values()):
            errors.append('Motion durations must be ordered and instant zero')
    rows = data['animations']
    if not isinstance(rows, list) or not rows:
        return errors + ['animations must be a nonempty array']
    seen = set()
    for i, item in enumerate(rows):
        p = f'animations[{i}]'
        if not isinstance(item, dict) or set(item) != FIELDS:
            errors.append(f'{p}: invalid fields'); continue
        name = item['id']
        if not isinstance(name, str) or not re.fullmatch(r'[a-z][a-z0-9]*(?:-[a-z0-9]+)*', name):
            errors.append(f'{p}: invalid id')
        elif name in seen:
            errors.append(f'{p}: duplicate id')
        else:
            seen.add(name)
        for field in ('intent','trigger','property','acceptance'):
            if not isinstance(item[field], str) or not item[field].strip(): errors.append(f'{p}: missing {field}')
        if item['interrupt'] not in ('retarget','cancel','settle'): errors.append(f'{p}: invalid interruption')
        if item['reducedMotion'] not in ('snap','fade'): errors.append(f'{p}: missing reduced motion alternative')
        spec = item['spec']
        if not isinstance(spec, dict):
            errors.append(f'{p}: invalid spec'); continue
        if spec.get('type') == 'tween':
            if set(spec) != {'type','token','easing'} or spec['token'] not in ROLES or spec['easing'] not in ('standard','enter','exit','linear'):
                errors.append(f'{p}: invalid tween')
        elif spec.get('type') == 'spring':
            if set(spec) != {'type','dampingRatio','stiffness'}:
                errors.append(f'{p}: invalid spring fields'); continue
            for key, low, high in [('dampingRatio',0.1,2),('stiffness',1,10000)]:
                v = spec[key]
                if type(v) not in (int,float) or not low <= v <= high or not math.isfinite(v): errors.append(f'{p}: invalid {key}')
        else: errors.append(f'{p}: unknown spec type')
    return errors

def unique_object(pairs):
    obj = {}
    for k, v in pairs:
        if k in obj: raise ValueError(f'Duplicate field: {k}')
        obj[k] = v
    return obj

def read(path):
    return read_json(path)

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('contract', type=Path)
    parser.add_argument('--tokens', type=Path)
    args = parser.parse_args()
    try:
        tokens = read(args.tokens) if args.tokens else None
        if args.tokens and tokens is None: raise ValueError('Token document cannot be null')
        data = read(args.contract)
        errors = validate(data, tokens)
    except (OSError, ValueError, RecursionError) as exc: errors = [str(exc)]
    if errors:
        for e in errors: print('FAIL:', e, file=sys.stderr)
        return 1
    print(f"PASS: {len(data['animations'])} motion contracts (structural checks only)")
    return 0

if __name__ == '__main__': sys.exit(main())
