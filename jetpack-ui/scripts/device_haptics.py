#!/usr/bin/env python3
"""Aggregate local Android vibration diagnostics for one app and a bounded action. No device access."""
import argparse
import collections
from datetime import datetime, timedelta
import json
import re
import sys

DATE = "%Y-%m-%d %H:%M:%S.%f"
MAX_BYTES = 8 * 1024 * 1024


def summarize(lines, package, start, end, expected=None):
    """Consume all sections. Recent and historical blocks need not be chronological."""
    if not re.fullmatch(r"[A-Za-z][\w]*(?:\.[A-Za-z][\w]*)+", package, re.ASCII):
        raise ValueError("Expected one Android application ID")
    first, last = (datetime.strptime(x, DATE) for x in (start, end))
    if not timedelta() < last-first <= timedelta(minutes=15):
        raise ValueError("Supply a short positive action interval in device time")
    if expected is not None and expected < 0:
        raise ValueError("Invalid expected count")
    owner = re.compile(r"(?:^|\|)\s*" + re.escape(package) + r"\s+\(")
    found = set()
    unparsed = duplicates = 0
    for line in lines:
        if not owner.search(line):
            continue
        cols = [x.strip() for x in line.split("|")]
        stamps = []
        for year in {first.year, last.year}:
            try:
                stamps.append(datetime.strptime(str(year) + "-" + cols[0], DATE))
            except ValueError:
                continue
        if not stamps:
            unparsed += 1
            continue
        if not any(first <= stamp < last for stamp in stamps):
            continue
        constant = re.search(r"\bconstant=(\d{1,5})\b", line)
        if len(cols) < 4 or not constant or not re.fullmatch(r"[A-Za-z_]{1,48}", cols[2]):
            unparsed += 1
            continue
        key = (cols[0], int(constant[1]), cols[2].lower())
        if key in found:
            duplicates += 1
        found.add(key)
    status = collections.Counter(s for _, _, s in found)
    issues = []
    if not found:
        issues.append("no_matching_records")
    if unparsed:
        issues.append("unparsed_target_records")
    if duplicates:
        issues.append("duplicate_or_ambiguous_records")
    if expected is not None and len(found) != expected:
        issues.append("count_differs")
    if "ignored_unsupported" in status:
        issues.append("unsupported_effect")
    if any(s not in ("finished", "ignored_unsupported") for s in status):
        issues.append("check_platform_status")
    return {"status": "UNKNOWN" if not found else "CHECK_WINDOW" if issues else "OBSERVED",
            "issues": issues, "unique_records": len(found),
            "constants": dict(sorted(collections.Counter(c for _, c, _ in found).items())),
            "results": dict(sorted(status.items())),
            "physical_feel_verified": False, "silence_verified": False}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--package", required=True)
    p.add_argument("--start", required=True, help="Inclusive device time YYYY-MM-DD HH:MM:SS.mmm")
    p.add_argument("--end", required=True, help="Exclusive device time YYYY-MM-DD HH:MM:SS.mmm")
    p.add_argument("--expected", type=int)
    args = p.parse_args()
    data = sys.stdin.buffer.read(MAX_BYTES + 1)
    if len(data) > MAX_BYTES:
        p.error("Filter to the authorized package before supplying the data")
    try:
        raw = data.decode("utf-16" if data.startswith((b"\xff\xfe", b"\xfe\xff")) else "utf-8-sig")
        result = summarize(raw.splitlines(), args.package, args.start, args.end, args.expected)
    except ValueError:
        p.error("Invalid application ID, encoding, expected count or action interval")
    print(json.dumps(result, indent=2))
    return 0 if result["status"] == "OBSERVED" else 2


if __name__ == "__main__":
    sys.exit(main())
