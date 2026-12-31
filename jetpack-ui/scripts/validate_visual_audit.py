#!/usr/bin/env python3
"""Validate a report, not an actual screenshot, application, or test result."""
import argparse
import json
from pathlib import Path

WEIGHTS = dict(aesthetics=20, usability=20, hierarchy=15, system=15, engineering=15, brief_fit=10, accessibility=5)
GATES = ('visual', 'ux', 'accessibility', 'build', 'material_free')
CONTEXT = ('screen_state', 'viewport', 'theme', 'font_scale', 'locale', 'fixture', 'renderer')
BASES = ('spec', 'static', 'render', 'test')


def require(condition, message):
    if not condition:
        raise ValueError(message)


def nonempty(value):
    return isinstance(value, str) and bool(value.strip())


def exact_keys(obj, keys, label):
    require(isinstance(obj, dict) and set(obj) == set(keys), f'{label}: expected keys {sorted(keys)}')


def summarize(report):
    exact_keys(report, ('version', 'scope', 'subject', 'context', 'criteria', 'gates', 'findings'), 'report')
    require(type(report['version']) is int and report['version'] == 1, 'version must be 1')
    scope = report['scope']
    require(scope in ('design', 'build'), 'invalid scope')
    require(nonempty(report['subject']), 'subject required')
    exact_keys(report['context'], CONTEXT, 'context')
    require(all(nonempty(v) for v in report['context'].values()), 'context must contain text or unknown')
    exact_keys(report['criteria'], WEIGHTS, 'criteria')
    rated = applicable = weighted = 0
    for name, w in WEIGHTS.items():
        c = report['criteria'][name]
        exact_keys(c, ('status', 'rating', 'basis', 'evidence'), name)
        status = c['status']
        require(status in ('RATED', 'NOT_RUN', 'NA'), f'{name}: invalid status')
        require(nonempty(c['evidence']), f'{name}: evidence/reason required')
        if status != 'NA':
            applicable += w
        if status == 'NA':
            require(scope == 'design' and name == 'engineering', f'{name}: NA not permitted for scope')
        if status == 'RATED':
            require(type(c['rating']) is int and 0 <= c['rating'] <= 4, f'{name}: rating must be 0–4')
            require(c['basis'] in BASES, f'{name}: evidence basis required')
            rated += w
            weighted += w*c['rating']/4
        else:
            require(c['rating'] is None and c['basis'] == 'none', f'{name}: unrated must use null/none')
    exact_keys(report['gates'], GATES, 'gates')
    statuses = []
    for name in GATES:
        g = report['gates'][name]
        exact_keys(g, ('status', 'basis', 'evidence'), name)
        s = g['status']
        require(s in ('PASS', 'FAIL', 'NOT_RUN', 'NA'), f'{name}: invalid gate status')
        require(nonempty(g['evidence']), f'{name}: evidence/reason required')
        na = scope == 'design' and name in ('build', 'material_free')
        require((s == 'NA') == na, f'{name}: NA inconsistent with scope')
        if s in ('PASS', 'FAIL'):
            require(g['basis'] in BASES, f'{name}: observed evidence basis required')
            if s == 'PASS' and scope == 'build':
                require(g['basis'] in (('render', 'test') if name == 'visual' else ('test',)), f'{name}: insufficient basis for PASS')
        else:
            require(g['basis'] == 'none', f'{name}: unrun gate requires none')
        statuses.append(s)
    require(isinstance(report['findings'], list), 'findings must be a list')
    ids = set()
    critical = high = 0
    for f in report['findings']:
        exact_keys(f, ('id', 'severity', 'status', 'location', 'evidence', 'impact', 'fix', 'verification'), 'finding')
        require(all(nonempty(v) for v in f.values()), 'finding fields must be nonempty text')
        require(f['id'] not in ids, 'duplicate finding ID')
        ids.add(f['id'])
        require(f['severity'] in ('critical', 'high', 'medium', 'low'), 'invalid severity')
        require(f['status'] in ('observed', 'suspected', 'resolved'), 'invalid finding status')
        if f['status'] != 'resolved':
            critical += f['severity'] == 'critical'
            high += f['severity'] == 'high'
    result = 'BLOCKED' if critical or 'FAIL' in statuses else 'INCOMPLETE' if high or 'NOT_RUN' in statuses or rated < applicable else 'REVIEW_COMPLETE'
    return dict(score=round(100*weighted/rated) if rated else None, coverage=round(100*rated/applicable) if applicable else None, provisional=rated < applicable, rated_weight=rated, applicable_weight=applicable, unresolved_critical=critical, unresolved_high=high, report_status=result, note='Report arithmetic only; no independent verification of evidence.')


def unique_object(pairs):
    result = {}
    for key, value in pairs:
        require(key not in result, f'duplicate JSON key: {key}')
        result[key] = value
    return result


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('report', type=Path)
    args = p.parse_args()
    try:
        report = json.loads(args.report.read_text(encoding='utf-8'), object_pairs_hook=unique_object)
        print(json.dumps(summarize(report), indent=2, ensure_ascii=False))
    except (ValueError, OSError) as exc:
        p.exit(2, f'Invalid report: {exc}\n')


if __name__ == '__main__':
    main()
