#!/usr/bin/env python3
"""Conservative, read-only lexical scan and optional Gradle report checks."""
import argparse
import json
import os
from pathlib import Path
import re

FORBIDDEN = re.compile(r'(?<![\w.])(?:androidx\.compose\.material(?:3)?(?=[.:\s"\'`]|$)|com\.google\.android\.material(?=[.:\s"\'`]|$))')
SKIP = {"build", "out", "node_modules", "__pycache__"}
TREE = re.compile(r'(?m)^\s*(?:[| ]*\+---|[| ]*\\---)\s+\S|^\s*No dependencies\s*$')
UNRESOLVED = re.compile(r'(?im)\bFAILED\b|\bUNRESOLVED\b|\(n\)|could not resolve|could not find')

def scan(root, reports=()):
    root = Path(root)
    findings, problems, scanned, checked = [], [], [], []
    def inspect(path, kind):
        try:
            content = path.read_text(encoding="utf-8")
        except (OSError, UnicodeError) as exc:
            problems.append(f"Cannot read {path}: {exc}")
            return None
        for line_no, line in enumerate(content.splitlines(), 1):
            for match in FORBIDDEN.finditer(line):
                findings.append(dict(file=str(path), line=line_no, token=match.group(), kind=kind))
        return content
    if not root.is_dir() or root.is_symlink():
        problems.append("Project root must be an existing non-symlink directory")
    else:
        def walk_error(exc):
            problems.append(str(exc))
        for base, dirs, files in os.walk(root, onerror=walk_error, followlinks=False):
            dirs[:] = sorted(d for d in dirs if not d.startswith('.') and d not in SKIP and not (Path(base)/d).is_symlink())
            for name in sorted(files):
                p = Path(base)/name
                if p.is_symlink() or name.startswith('.'):
                    continue
                if p.suffix in {'.kt', '.kts', '.java', '.gradle', '.toml', '.properties'}:
                    if inspect(p, 'source') is not None:
                        scanned.append(str(p))
    if not scanned:
        problems.append('No supported source/build files scanned')
    if not reports:
        problems.append('No Gradle dependency reports provided; transitive check not run')
    for report in reports:
        p = Path(report)
        content = inspect(p, 'report')
        if content is not None:
            if not TREE.search(content):
                problems.append(f'No recognized dependency tree in {p}')
            elif UNRESOLVED.search(content):
                problems.append(f'Unresolved dependency or failed report in {p}')
            else:
                checked.append(str(p))
    status = 'findings' if findings else 'incomplete' if problems else 'clean_in_scanned_scope'
    return dict(status=status, findings=findings, problems=problems, scanned_files=scanned,
                checked_reports=checked, incomplete=bool(problems),
                limitations='Lexical scan only; aliases, dynamically constructed coordinates, skipped paths, report provenance and configuration coverage require manual review.')

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root', type=Path)
    parser.add_argument('--report', type=Path, action='append', default=[])
    args = parser.parse_args()
    result = scan(args.root, args.report)
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return {'findings': 1, 'incomplete': 2, 'clean_in_scanned_scope': 0}[result['status']]

if __name__ == '__main__':
    raise SystemExit(main())
