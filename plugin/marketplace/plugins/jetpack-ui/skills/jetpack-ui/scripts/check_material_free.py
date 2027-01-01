#!/usr/bin/env python3
"""Conservative, read-only lexical scan and optional Gradle report checks."""
import argparse
import json
import os
from pathlib import Path
import re

# Whitespace and backticks may occur between segments in Kotlin declarations.
DOT = r"\x60?[ \t]*\.[ \t]*\x60?"
FORBIDDEN = re.compile(r"(?<![\w.])\x60?(?:androidx"+DOT+r"compose"+DOT+
                       r"material(?:3)?|com"+DOT+r"google"+DOT+r"android"+DOT+
                       r"material)\x60?(?![\w])")
# A complete exclusion statement removes a dependency. Never ignore a line
# containing a declaration or a second expression.
EXCLUSION = re.compile(r"""^\s*exclude\s*(?:\(\s*)?group\s*[:=]\s*["'](?:androidx\.compose\.material3?|com\.google\.android\.material)["'](?:\s*,\s*module\s*[:=]\s*["'][\w.-]+["'])?\s*\)?\s*;?\s*$""")
ANSI_SGR = re.compile(r"\x1b\[[0-9;:]*m")
BAD_CONTROL = re.compile(r"[\x00-\x08\x0b\x0c\x0e-\x1f\x7f]")
SKIP = {"build", "out", "node_modules", "__pycache__"}
BRANCH = re.compile(r"^[\s|]*(?:\+|\\)---\s*(.*)$")
PROJECT = r"""project\s+(?P<q>['"]?):(?:[\w.-]+(?::[\w.-]+)*)?(?P=q)"""
COORD = re.compile(r"(?:[A-Za-z0-9_][\w.-]*:[\w.-]+(?::[^\s:]+|\s+->\s+\S+)|" + PROJECT + r")(?:\s|$)")
UNRESOLVED = re.compile(r'(?im)\bFAILED\b|\bUNRESOLVED\b|\(n\)|could not resolve|could not find')

def report_issue(content):
    if BAD_CONTROL.search(content):
        return "Unsupported control sequence"
    if UNRESOLVED.search(content):
        return "Unresolved dependency or failed report"
    found = False
    for line in content.splitlines():
        if line.strip() == "No dependencies":
            found = True
            continue
        node = BRANCH.match(line)
        if not node:
            continue
        if not COORD.match(node.group(1)):
            return "Malformed or unrecognized dependency node"
        found = True
    return None if found else "No recognized dependency tree"

def scan(root, reports=()):
    root = Path(root)
    findings, problems, scanned, checked = [], [], [], []
    def inspect(path, kind):
        try:
            content = path.read_text(encoding="utf-8-sig")
            if kind == "report":
                content = ANSI_SGR.sub("", content)
        except (OSError, UnicodeError) as exc:
            problems.append(f"Cannot read {path}: {exc}")
            return None
        for line_no, line in enumerate(content.splitlines(), 1):
            if kind == "source" and path.name.endswith((".gradle",".gradle.kts")) and EXCLUSION.fullmatch(line):
                continue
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
                if p.suffix in {'.kt', '.kts', '.java', '.gradle', '.toml', '.properties', '.xml'}:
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
            issue = report_issue(content)
            if issue:
                problems.append(f'{issue} in {p}')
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
    print(json.dumps(result, ensure_ascii=True, indent=2))
    return {'findings': 1, 'incomplete': 2, 'clean_in_scanned_scope': 0}[result['status']]

if __name__ == '__main__':
    raise SystemExit(main())
