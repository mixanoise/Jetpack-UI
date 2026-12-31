#!/usr/bin/env python3
"""Report local pixel changes in an ordered series of native screenshots. Read-only."""
import argparse
import json
import sys
from pathlib import Path

from image_input import check_image

MAX_PIXELS = 20_000_000


def inspect(paths, box, expect="motion", tolerance=0, minimum=1):
    """Use a first frame, one or more interior frames and two expected settled frames."""
    from PIL import Image, ImageChops
    if expect not in ("motion", "still", "atomic"):
        raise ValueError("Expected motion, still or atomic")
    if not 4 <= len(paths) <= 32:
        raise ValueError("Use 4 to 32 ordered captures, including two at rest")
    if len(box) != 4 or not all(type(x) is int for x in box):
        raise ValueError("Supply an integer box in physical pixels")
    left, top, right, bottom = box
    if not (0 <= left < right and 0 <= top < bottom):
        raise ValueError("Empty or negative box")
    area = (right-left)*(bottom-top)
    if type(minimum) is not int or not 1 <= minimum <= area:
        raise ValueError("Minimum must fit the box")
    if type(tolerance) is not int or not 0 <= tolerance < 255:
        raise ValueError("Tolerance must be an integer in 0..254")
    size = None

    def read(path):
        nonlocal size
        with Image.open(path) as im:
            if im.format != "PNG":
                raise ValueError("Use lossless PNG captures")
            check_image(im, MAX_PIXELS)
            if size is None:
                size = im.size
            if im.size != size or right > size[0] or bottom > size[1]:
                raise ValueError("Mismatched dimensions or box outside the capture")
            return im.crop(tuple(box)).convert("RGB")

    def count(a, b):
        # Process short strips. Count a pixel once even when every channel changed.
        rows = max(1, 131072 // a.width)
        total = 0
        for y in range(0, a.height, rows):
            bounds = (0, y, a.width, min(a.height, y+rows))
            red, green, blue = ImageChops.difference(a.crop(bounds), b.crop(bounds)).split()
            peak = ImageChops.lighter(red, ImageChops.lighter(green, blue))
            total += sum(peak.histogram()[tolerance+1:])
        return total

    start, end = read(paths[0]), read(paths[-1])
    changes = []
    for index, path in enumerate(paths):
        current = start if index == 0 else end if index == len(paths)-1 else read(path)
        changes.append({"index": index, "from_start": count(current, start),
                        "from_end": count(current, end)})
    middle = [row["index"] for row in changes[1:-2]
              if min(row["from_start"], row["from_end"]) >= minimum]
    settled = changes[-2]["from_end"] < minimum
    unchanged = all(item["from_start"] < minimum for item in changes)
    # In a changing reading, earlier frames must match the old value and later ones
    # the final value. A hybrid frame or a return to old digits requires inspection.
    first_final = next(row["index"] for row in changes if row["from_end"] < minimum)
    atomic = changes[0]["from_end"] >= minimum and all(
        row["from_start" if row["index"] < first_final else "from_end"] < minimum
        for row in changes
    )
    observed = settled and {"motion": bool(middle), "still": unchanged, "atomic": atomic}[expect]
    return {"status": "OBSERVED" if observed else "REVIEW_REQUIRED", "expect": expect,
            "size": list(size), "box": list(box), "min_pixels": minimum,
            "channel_tolerance": tolerance, "stable_last_pair": settled,
            "first_final_index": first_final, "interior_distinct_from_both_ends": middle, "frames": changes,
            "interpretation": "Local pixel differences only. Inspect timing, meaning, legibility and input separately."}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--box", nargs=4, required=True, type=int, metavar=("LEFT","TOP","RIGHT","BOTTOM"))
    parser.add_argument("--expect", choices=("motion","still","atomic"), default="motion")
    parser.add_argument("--tolerance", type=int, default=0)
    parser.add_argument("--min-pixels", type=int, default=1)
    parser.add_argument("frames", type=Path, nargs="+")
    args = parser.parse_args()
    try:
        from PIL import Image
        result = inspect(args.frames, args.box, args.expect, args.tolerance, args.min_pixels)
    except ImportError:
        print("Pillow is required for frame inspection", file=sys.stderr)
        return 1
    except (OSError, ValueError, SyntaxError, Image.DecompressionBombError) as exc:
        print("Frame input error:", exc, file=sys.stderr)
        return 1
    print(json.dumps(result, indent=2))
    return 0 if result["status"] == "OBSERVED" else 2


if __name__ == "__main__":
    sys.exit(main())
