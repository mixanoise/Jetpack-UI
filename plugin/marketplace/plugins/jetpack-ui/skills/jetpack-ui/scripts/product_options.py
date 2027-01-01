#!/usr/bin/env python3
"""Offer alternative relationships between real content, controls and data for one job."""
import argparse
import json
import math

from find_patterns import load_catalog

# Paths are hypotheses. The brief decides which facts exist. Do not invent data to fit a path.
TASKS = {
    "choose": (
        ("Can people scan the deciding attribute without opening each item?", "LAY-015 CMP-059", "Keep identifying data together when the row wraps."),
        ("Can a selected object keep its context among the other choices?", "LAY-028 CMP-100", "Check that expanding the selection preserves the next option.")),
    "configure": (
        ("Can mutually exclusive settings show their consequence locally?", "LAY-017 CMP-013", "Reflow secondary text below the label."),
        ("Could the result own its controls while alternatives remain visible?", "LAY-023 CMP-009", "Use rows when segments truncate. Keep the live result close.")),
    "triage": (
        ("Can users see the exception at the affected record?", "LAY-015 CMP-068", "Keep status attached to its record when text wraps."),
        ("Do existing queues have different urgency or ownership?", "LAY-016 CMP-051 INT-035", "Remove sticky headers when they consume the work area.")),
    "schedule": (
        ("Would a sequence make availability or conflict easier to see?", "LAY-015 CMP-061", "Keep each interval intact."),
        ("Which feasible alternative is closest to the selected constraint?", "LAY-018 CMP-059", "Move secondary context below the option on compact screens.")),
    "monitor": (
        ("Which current measure deserves priority and an explanation?", "LAY-003 DAT-001", "Never crop the unit, freshness or value."),
        ("Can people find the exception across subjects at a glance?", "LAY-018 CMP-068", "Preserve subject and status as one reading group.")),
    "control": (
        ("Which value needs focused adjustment and immediate feedback?", "LAY-002 CMP-068", "Keep safe limits and current state in reach."),
        ("Which settings need comparison or simultaneous access?", "LAY-017 CMP-050", "Stack the label and control if needed.")),
    "review": (
        ("Where must the user verify each value?", "LAY-018 CMP-060", "Prioritize identifying labels on narrow screens."),
        ("Which sections can be checked separately while preserving context?", "LAY-016 CMP-051 INT-035", "Return to the affected section after inspecting detail.")),
    "read": (
        ("Does the material have sections that people revisit?", "LAY-016 CMP-051 INT-035", "Reduce sticky content with large type."),
        ("Does evidence belong beside a specific passage?", "LAY-001 CMP-059", "Keep reading order intact across line breaks.")),
    "edit": (
        ("Can fields be corrected precisely where they are reviewed?", "LAY-017 INT-007 INT-021", "Place errors with their fields."),
        ("Which inputs must remain visible during validation?", "LAY-020 LAY-039 INT-031", "Keep focus above the keyboard and preserve typed values.")),
}

# Scope by task as well as fact. Each tuple adds a mechanic to one route or a third
# competing composition. A photo, for example, does not require a gallery.
FACTS = {
    "price": {"choose":(0,"CMP-057"),"configure":(1,"CMP-057"),"review":(0,"CMP-057")},
    "quantity": {"configure":(1,"CMP-017"),"control":(0,"CMP-018")},
    "editable": {"review":(0,"INT-007"),"triage":(0,"INT-007"),"configure":(0,"INT-020")},
    "dates": {"schedule":(0,"LAY-048 CMP-093")},
    "intervals": {"schedule":(0,"DAT-028"),"monitor":(1,"DAT-028")},
    "goal": {"monitor":(0,"DAT-020")},
    "series": {"monitor":(0,"DAT-004 DAT-030"),"review":(1,"DAT-003")},
    "range": {"control":(0,"CMP-019"),"monitor":(0,"DAT-022")},
    "filter": {"choose":(0,"INT-018"),"triage":(1,"INT-017"),"schedule":(1,"INT-018")},
    "binary": {"control":(1,"CMP-014"),"configure":(0,"CMP-014")},
    "photo": {},
    "compare": {},
}
EXTRA = {
    "photo": {
        "choose":("Does recognition by real images outweigh the cost of a denser grid?", "LAY-011 CMP-043", "Use one column if names, price or targets no longer fit."),
        "read":("Is the image itself the object under inspection?", "LAY-005 CMP-059", "Preserve the subject and move text off busy pixels.")},
    "compare": {j:("Do two or more items share values that need a common scale?", "LAY-027 DAT-027", "Stack matched pairs at compact width. Keep units and headers visible.")
                for j in ("choose","configure","monitor","review","schedule")},
}
MUTATING = {"quantity","editable","binary"}


# Spatial relationships require actual content and space. Never assume a wide display
# can support three useful columns, or a phone can only show a vertical feed.
RELATIONS = {
    "inspect": (
        ("choose triage read review", "LAY-007 INT-035", 640,
         "Can the active record and its source stay visible together?",
         "Open the selected record in place of the list. Back restores the exact row and scroll anchor."),
        ("configure monitor edit control review", "LAY-008 CMP-059", 720,
         "Can a changing result stay in view beside its inspector?",
         "Show the active object above the settings. Keep its identity and latest changed value on return.")),
    "multiple-objects": (
        ("choose review monitor triage edit", "LAY-009 CMP-059", 1100,
         "Does a source, selected object and independent inspector each need persistent space?",
         "Drop the inspector first, then show one object at a time. Preserve all three anchors."),
        ("choose review triage", "LAY-010 CMP-059", 840,
         "Is selection easier when neighbouring objects remain in a grid?",
         "Use the selected item's stable key to reopen the right detail after reflow.")),
    "dense": (
        ("configure review schedule monitor triage choose", "LAY-019 DAT-027", 0,
         "Which repeated quantities need alignment across records rather than a series of cards?",
         "Keep the subject and unit with each pair. Retain the selected column through reflow."),
        ("monitor triage review", "LAY-047 DAT-001", 0,
         "Can one exception reorder or filter several measurements without losing their common scope?",
         "Keep the exception and its affected records together, then reflow by task priority.")),
    "independent-scroll": (
        ("review edit read triage choose monitor", "LAY-050 CMP-059", 720,
         "Do both views need independent scroll positions as selection changes?",
         "Store a stable item and offset per view. Restore each anchor after navigation and resize."),),
    "canvas": (
        ("monitor control review configure", "LAY-033 CMP-068", 0,
         "Which controls can move to the perimeter of a live surface without hiding the selected object?",
         "Measure the visible focus area against overlays, labels, attribution, gestures and large text."),
        ("monitor control configure", "LAY-034 CMP-068", 0,
         "Can a readout and its corrective action form one stable instrument while the subject stays visible?",
         "Reserve the action at its real touch size. Check the subject after rotation and during recovery.")),
    "paired-values": (
        ("control review configure schedule choose monitor", "LAY-012 DAT-027", 0,
         "Can each complete column be a choice with consequences aligned before selection?",
         "Use matching labelled records on narrow screens. Keep the selected choice and its accessible description."),),
    "inspect-in-place": (
        ("read review monitor control configure", "LAY-043 INT-035", 0,
         "Can temporary details preserve context without covering the user's target?",
         "Bound the surface. Keep close, keyboard focus, interruption and return working."),),
}
FACTS.update({name:{} for name in RELATIONS})


def spatial_options(job, facts, width, height, scale):
    candidates = []
    used = set()
    for name in facts:
        for jobs, ids, minimum, question, compact in RELATIONS.get(name, ()):
            if job not in jobs.split():
                continue
            if minimum and (width is None or width < minimum):
                continue
            if ids.startswith("LAY-009") and "inspect" not in facts:
                continue
            if minimum and scale > 1.0:
                compact = ("Measure the longest labels at the requested font scale, pane minima and gutters. "
                           "Do not scale the entire viewport. " + compact)
            candidates.append((question, ids, compact))
            used.add(name)
    if height is not None and height < 480 and width is not None and width > height:
        candidates.append(("Could the live subject and controls share the short dimension?",
                           "LAY-036 CMP-059", "Test the shortest supported height with system bars and the longest error."))
    if scale > 1.25:
        candidates.append(("What must stay visible when headings and values wrap independently?",
                           "LAY-037 CMP-059", "Keep units and accessible names intact. Preserve the selected object and focus."))
    return candidates, used


def options(jobs, facts=(), read_only=False, *, width=None, height=None, font_scale=1.0, by_id=None):
    if any(v is not None and (type(v) is not int or v <= 0) for v in (width, height)):
        raise ValueError("Choose positive integer viewport dimensions in dp")
    if type(font_scale) not in (float, int) or not math.isfinite(font_scale) or font_scale <= 0:
        raise ValueError("Choose a finite positive font scale")
    if not jobs or any(j not in TASKS for j in jobs):
        raise ValueError("Choose one or more supported tasks")
    facts=sorted(set(facts))
    if any(f not in FACTS for f in facts):
        raise ValueError("Unknown fact")
    if read_only and (set(jobs) & {"edit","control","configure"} or set(facts) & MUTATING):
        raise ValueError("Read-only inspection cannot request editing or adjustment")
    if by_id is None:
        by_id = {row["id"]: row for row in load_catalog()}
    result = {"decisions": {}, "patterns": {}, "facts": facts, "read_only": read_only}
    result["window"] = {"width_dp": width, "height_dp": height, "font_scale": font_scale}
    spatial_facts = set()
    for job in dict.fromkeys(jobs):
        routes = result["decisions"][job] = []
        candidates=list(TASKS[job])+[EXTRA[f][job] for f in facts if job in EXTRA.get(f,{})]
        extras, used = spatial_options(job, facts, width, height, font_scale)
        spatial_facts.update(used)
        candidates.extend(extras)
        for ix,(question, references, compact) in enumerate(candidates):
            ids = references.split()
            for fact in facts:
                route, extra=FACTS[fact].get(job,(-1,""))
                if ix==route:
                    ids.extend(extra.split())
            routes.append({"question": question, "candidates": ids, "compact":compact})
            for key in ids:
                result["patterns"][key] = {field: by_id[key][field] for field in ("title","recipe","avoid","verify")}
    result["unused_facts"]=[f for f in facts if f not in spatial_facts and not any(j in FACTS[f] or j in EXTRA.get(f,{}) for j in jobs)]
    return result


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jobs", nargs="+", choices=sorted(TASKS))
    parser.add_argument("--fact", action="append", default=[], choices=sorted(FACTS),
                        help="Repeat only for existing data or permitted capabilities")
    parser.add_argument("--read-only", action="store_true",help="Data cannot be edited")
    parser.add_argument("--width-dp", type=int, help="Available width after persistent insets")
    parser.add_argument("--height-dp", type=int, help="Available height after persistent insets")
    parser.add_argument("--font-scale", type=float, default=1.0)
    args = parser.parse_args()
    try:
        print(json.dumps(options(args.jobs, args.fact, args.read_only, width=args.width_dp,
                                 height=args.height_dp, font_scale=args.font_scale), ensure_ascii=True, indent=2))
    except ValueError as exc:
        parser.error(str(exc))
