#!/usr/bin/env python3
"""Propose contrasting visual constraints for original designs. Local and deterministic."""
import argparse
import hashlib
import json
import sys
from pathlib import Path

# Also support a standalone file import by the audit fixtures.
if str(Path(__file__).resolve().parent) not in sys.path:
    sys.path.insert(0, str(Path(__file__).resolve().parent))
from strict_json import load as read_json

ROOT = Path(__file__).resolve().parents[1]
VIEWS = [
    "Bird's-eye view. Use the real objects of the task as landmarks on a working surface.",
    "Extreme close-up. Crop a subject-specific detail at the screen edges, showing how it works.",
    "Section or exploded view. Reveal an interior or mechanism from the side.",
    "First-person point of view from inside the activity. Put the point of contact in the foreground.",
    "Isometric miniature. Arrange a whole environment on one plane, including accessible labels.",
    "Evidence of a recent action. Use traces, imprints and afterimages instead of depicting the actor.",
    "Optical negative space. Reveal a recognizable shape in the gap between two other large forms.",
    "Study from an unexpected direction, looking straight up or from behind the subject.",
    "Specimen or workshop sample. Enlarge the product's materials and their tactile edges.",
    "Graphic abstraction. Replace the literal location or character with an oversized mark made from the data."
]
FIELDS = [
    "A pale uninterrupted field with dark figures confined to one irregular edge.",
    "A deep saturated ground interrupted by a sharp wedge of light through the content.",
    "A high-key field with a single bold, off-center geometric mass crossing two regions.",
    "A nearly monochrome dark surround, with a tiny, intense signal in an unexpected location.",
    "Two broad interlocking planes of contrasting value. Locate key facts where they meet.",
    "A large quiet opening cut into a patterned surround, with the most important content inside the opening.",
    "A sweep of repeated, changing marks that increases in density towards a focal object.",
    "Very large numerals or lettering form the silhouette, with graphics threaded through the spaces."
]
COLORS = [
    "ink black, celadon and sharp chartreuse", "mulberry, warm bone and coral",
    "midnight indigo, pale porcelain and copper", "pine, lilac and electric mint",
    "aubergine, peach and glacier blue", "oxide red, soot and pale linen",
    "petrol teal, cool silver and vermilion", "deep olive, soft pink and tangerine",
    "ultramarine, orchid and ice", "charcoal, chalk and a single strong spot color"
]
def cards(subject, variant=0, avoid=()):
    if not subject.strip() or variant < 0:
        raise ValueError("provide a subject and nonnegative variant")
    def take(axis, values, index):
        salt = axis + "/" + " ".join(subject.casefold().split())
        order = sorted(values, key=lambda v: hashlib.sha256((salt+v).encode()).digest())
        return order[(variant + index) % len(order)]
    directions = read_json((ROOT/"art-direction/directions.json"))
    type_cards = [r["id"]+" • "+r["type"] for r in directions]
    result = []
    for index in range(3):
        result.append({"view":take("view",VIEWS,index), "value":take("value",FIELDS,index),
                       "palette":take("palette",COLORS,index), "type":take("type",type_cards,index)})
    return {"subject":subject, "exclude_unless_locked":list(avoid), "studies":result}

if __name__=="__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("subject",help="short stable name of product and task")
    p.add_argument("--variant",type=int,default=0)
    p.add_argument("--avoid",action="append",default=[],help="one previously used visual feature")
    args = p.parse_args()
    try:
        print(json.dumps(cards(args.subject,args.variant,args.avoid),indent=2,ensure_ascii=True))
    except ValueError as error:
        p.error(str(error))
