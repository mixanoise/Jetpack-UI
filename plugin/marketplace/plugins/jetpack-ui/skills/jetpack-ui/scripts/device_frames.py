#!/usr/bin/env python3
"""Inspect a pair of local Android gfxinfo framestats dumps. No ADB calls or third-party packages."""
import argparse
import csv
import json
import math
import re
import sys
from pathlib import Path

MAX_BYTES = 8 * 1024 * 1024
MARK = "---PROFILEDATA---"
UNKNOWN = 2 ** 63 - 1
TIMES = ("Flags", "IntendedVsync", "FrameDeadline", "FrameCompleted")


def read_file(path):
    with Path(path).open("rb") as stream:
        raw = stream.read(MAX_BYTES + 1)
    if len(raw) > MAX_BYTES:
        raise ValueError("Dump too large. Supply one package and one rendering window.")
    return raw.decode("utf-16" if raw.startswith((b"\xff\xfe", b"\xfe\xff")) else "utf-8-sig")


def parse(text):
    owners = re.findall(r"Graphics info for pid (\d+) \[([^\]\r\n]+)\]", text)
    if len(owners) != 1:
        raise ValueError("Need exactly one Android process per dump")
    parts = text.split(MARK)
    if len(parts) != 3:
        raise ValueError("Need one complete framestats window. Separate unrelated windows first.")

    def counter(pattern):
        match = re.search(pattern, parts[0], re.M)
        if not match:
            raise ValueError("Missing Android frame counters")
        return int(match.group(1))

    epoch = counter(r"^Stats since:\s*(\d+)ns")
    total = counter(r"^Total frames rendered:\s*(\d+)")
    late = counter(r"^Janky frames:\s*(\d+)")
    if late > total:
        raise ValueError("Impossible frame counters")
    reader = csv.DictReader(parts[1].strip().splitlines())
    names = reader.fieldnames or []
    if not set(TIMES).issubset(names) or len(names) != len(set(names)):
        raise ValueError("Missing or ambiguous frame timing columns")
    rows = {}
    for row in reader:
        try:
            fields = {k: int(row[k]) for k in TIMES}
            fields["InputEventId"] = int(row["InputEventId"]) if "InputEventId" in row else None
        except (KeyError, TypeError, ValueError):
            raise ValueError("Malformed framestats record") from None
        tick = fields["IntendedVsync"]
        if tick <= 0 or tick >= UNKNOWN or tick in rows:
            raise ValueError("Missing or repeated vsync timestamp")
        rows[tick] = fields
    if not rows and total:
        raise ValueError("No window frame timestamps")
    return dict(owner=owners[0], epoch=epoch, total=total, late=late, rows=rows,
                inputs="InputEventId" in names)


def summarize(rows):
    elapsed = [(r["FrameCompleted"] - r["IntendedVsync"]) / 1e6 for r in rows]
    result = {"frames": len(rows),
              "after_deadline": sum(r["FrameCompleted"] > r["FrameDeadline"] for r in rows)}
    if elapsed:
        ordered = sorted(elapsed)
        result.update(first_ms=round(elapsed[0], 2), max_ms=round(max(elapsed), 2),
                      p95_ms=round(ordered[math.ceil(.95 * len(ordered)) - 1], 2))
    return result


def compare(start, end, *, package=None, idle=False, window_ms=250):
    if not 1 <= window_ms <= 10000:
        raise ValueError("Use a transition window between 1 and 10000 ms")
    a, b = parse(start), parse(end)
    if a["owner"] != b["owner"] or a["epoch"] != b["epoch"]:
        raise ValueError("Process or counter epoch changed. Recapture this pair.")
    if package is not None and a["owner"][1] != package:
        raise ValueError("Unexpected package")
    total = b["total"] - a["total"]
    late = b["late"] - a["late"]
    if not 0 <= late <= total:
        raise ValueError("Counters decreased or are inconsistent")
    cutoff = max(a["rows"], default=0)
    if max(b["rows"], default=0) < cutoff:
        raise ValueError("Reversed or reset window")
    fresh = [r for stamp, r in sorted(b["rows"].items()) if stamp > cutoff]
    good = [r for r in fresh if r["Flags"] == 0 and
            r["IntendedVsync"] < r["FrameCompleted"] < UNKNOWN and
            r["IntendedVsync"] < r["FrameDeadline"] < UNKNOWN]
    issues = []
    if cutoff and cutoff not in b["rows"]:
        issues.append("no_overlap")
    if len(fresh) != len(good):
        issues.append("excluded_frames")
    if total != len(good):
        issues.append("counter_sample_difference")
    if not good and not (idle and total == 0 and not fresh):
        issues.append("no_timing_sample")
    inputs = sum(bool(r["InputEventId"]) for r in fresh) if b["inputs"] else None
    if idle and inputs is None:
        issues.append("idle_input_unknown")
    elif idle and inputs:
        issues.append("possible_input_during_idle")
    first = fresh[0]["IntendedVsync"] if fresh else 0
    early = [r for r in good if r["IntendedVsync"] - first < window_ms * 1000000]
    return {"status": "CHECK_WINDOW" if issues else "OBSERVED", "issues": issues,
            "android_counters": {"frames": total, "janky": late},
            "sample": summarize(good), "first_window_ms": window_ms, "first_window": summarize(early),
            "nonzero_input_ids": inputs, "input_latency_verified": False, "performance_pass": False}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("start", type=Path)
    p.add_argument("end", type=Path)
    p.add_argument("--package")
    p.add_argument("--window-ms", type=int, default=250)
    p.add_argument("--idle", action="store_true", help="Check for signs of input in a quiet interval")
    args = p.parse_args()
    try:
        data = compare(read_file(args.start), read_file(args.end), package=args.package,
                       idle=args.idle, window_ms=args.window_ms)
    except (ValueError, OSError, csv.Error):
        p.error("Invalid local pair. Check paths, package, PID, epoch, window count, timings and counters.")
    print(json.dumps(data, indent=2))
    return 0 if data["status"] == "OBSERVED" else 2


if __name__ == "__main__":
    sys.exit(main())
