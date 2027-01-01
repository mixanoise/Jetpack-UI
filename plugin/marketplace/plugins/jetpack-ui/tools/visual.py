"""Read-only PNG and Compose diagnostics. No Gradle, OCR or network access."""

import hashlib
import io
import json
import os
from collections import OrderedDict
from copy import deepcopy
from itertools import combinations
from pathlib import Path

from semantics import measure, parse

SHORT = {"type": "string", "minLength": 1, "maxLength": 100}
SCREEN = {
    "image_path": {"type": "string", "description": "Absolute local PNG"},
    "semantics_path": {
        "type": "string",
        "description": "Absolute matching printToString .txt or pixels only",
    },
    "primary_label": {
        **SHORT,
        "description": "Unique clickable label fragment. Needs semantics.",
    },
}
REGION = {
    "type": "object",
    "properties": {
        "label": SHORT,
        "box": {
            "type": "array",
            "minItems": 4,
            "maxItems": 4,
            "items": {"type": "integer"},
            "description": "Tight [left,top,right,bottom) px around single-color text/icon and flat background.",
        },
        "kind": {"type": "string", "enum": ["text", "large_text", "ui"]},
    },
    "required": ["label", "box"],
    "additionalProperties": False,
}
AUDIT_TOOL = {
    "name": "audit",
    "title": "Визуальный аудит",
    "description": "Read-only PNG audit of geometry, accessibility, scrolling and contrast risks.",
    "inputSchema": {
        "type": "object",
        "properties": {
            **SCREEN,
            "density_dpi": {
                "type": "integer",
                "minimum": 40,
                "maximum": 1600,
                "description": "Render DPI for 48 dp checks",
            },
            "contrast_regions": {"type": "array", "maxItems": 20, "items": REGION},
        },
        "required": ["image_path"],
        "additionalProperties": False,
    },
}
COMPARE_TOOL = {
    "name": "layout_diff",
    "title": "Сравнение макетов",
    "description": "Detect repetition across like states. Add semantics and primary label for actions. No quality score.",
    "inputSchema": {
        "type": "object",
        "properties": {
            "screens": {
                "type": "array",
                "minItems": 2,
                "maxItems": 8,
                "items": {
                    "type": "object",
                    "properties": {**SCREEN, "label": SHORT},
                    "required": ["image_path", "label"],
                    "additionalProperties": False,
                },
            }
        },
        "required": ["screens"],
        "additionalProperties": False,
    },
}


def short(value):
    if not isinstance(value, str) or not value.strip() or len(value) > 100:
        raise ValueError("Expected a nonempty label up to 100 characters")
    return value.strip()


def read_file(value, suffix, limit):
    if not isinstance(value, str) or value.startswith(("//", "\\\\")):
        raise ValueError("Expected a local path")
    p = Path(value)
    if not p.is_absolute() or p.suffix.lower() != suffix or not p.is_file():
        raise ValueError(f"Expected existing absolute {suffix} file")
    with p.open("rb") as f:
        # On Windows a read of limit+1 allocates the whole cap even for a
        # small PNG. Bound the read to this handle's size and reject races.
        size = os.fstat(f.fileno()).st_size
        if size > limit:
            raise ValueError("Input too large")
        data = f.read(size + 1)
        if len(data) != size:
            raise ValueError("Input size changed during read")
    return data


def pixels(value):
    raw = read_file(value, ".png", 32 * 1024**2)
    return decode_png(raw), hashlib.sha256(raw).hexdigest()


def decode_png(raw):
    try:
        import numpy as np
        from PIL import Image
    except ImportError as e:
        raise ValueError(
            "P1 tools require Pillow and numpy in the MCP interpreter"
        ) from e
    with Image.open(io.BytesIO(raw), formats=["PNG"]) as im:
        w, h = im.size
        if not (
            32 <= min(w, h)
            and max(w, h) <= 8192
            and w * h <= 12_000_000
            and im.n_frames == 1
        ):
            raise ValueError("Use one 32–8192 px PNG up to 12 MP")
        if "A" in im.getbands() or "transparency" in im.info:
            # Android renders are already RGBA. Keep one decoded buffer and
            # a three-channel view after checking every alpha value.
            rgba = np.asarray(im if im.mode == "RGBA" else im.convert("RGBA"))
            if rgba[:, :, 3].min() != 255:
                raise ValueError("Render on an opaque background before auditing")
            rgb = rgba[:, :, :3]
        else:
            rgb = np.asarray(im if im.mode == "RGB" else im.convert("RGB"))
    return rgb


def edge_map(rgb):
    """Count horizontal and vertical changes, ignoring polarity and absolute hue."""
    import numpy as np

    h, w = rgb.shape[:2]
    mask = np.zeros((h, w), dtype=bool)
    # Work in small strips rather than allocating several full-size int16
    # planes. Include one previous row for vertical edges at strip boundaries.
    rows_per_strip = max(1, 65536 // w)
    for top in range(0, h, rows_per_strip):
        bottom = min(h, top + rows_per_strip)
        start = max(0, top - 1)
        for channel in range(3):
            plane = rgb[start:bottom, :, channel].copy()
            # max - min is the exact absolute difference, safe in uint8.
            a, b = plane[1:], plane[:-1]
            mask[start + 1 : bottom] |= np.maximum(a, b) - np.minimum(a, b) >= 24
            current = plane[top - start :]
            a, b = current[:, 1:], current[:, :-1]
            mask[top:bottom, 1:] |= np.maximum(a, b) - np.minimum(a, b) >= 24

    # Summing contiguous runs first bounds each partial count to 512 (8192/16).
    rows, cols = 32, 16
    runs = np.add.reduceat(mask, np.arange(cols) * w // cols, axis=1, dtype=np.uint16)
    grid = np.add.reduceat(runs, np.arange(rows) * h // rows, axis=0, dtype=np.int32)
    count = int(grid.sum())
    denominator = max(1, count)
    hist = grid / denominator
    stats = {
        "edge_fraction": round(count / mask.size, 5),
        "edge_share_top_middle_bottom": [
            round(np.count_nonzero(part) / denominator, 3)
            for part in np.array_split(mask, 3)
        ],
    }
    return mask, hist, stats


def contrast(rgb, region):
    import numpy as np

    if not isinstance(region, dict) or set(region) - {"box", "kind", "label"}:
        raise ValueError("Invalid region")
    box = region.get("box")
    kind = region.get("kind", "text")
    if (
        kind not in ("text", "large_text", "ui")
        or not isinstance(box, list)
        or len(box) != 4
        or not all(type(x) is int for x in box)
    ):
        raise ValueError("Invalid contrast box or kind")
    l, t, r, b = box
    if not (
        0 <= l < r <= rgb.shape[1]
        and 0 <= t < b <= rgb.shape[0]
        and (r - l) * (b - t) <= 500000
    ):
        raise ValueError("Contrast region outside PNG or larger than 500000 pixels")
    limit = 4.5 if kind == "text" else 3
    result = {
        "label": short(region.get("label")),
        "box": box,
        "minimum": limit,
        "status": "inconclusive",
    }
    patch = rgb[t:b, l:r].astype(np.uint32)
    colors, counts = np.unique(
        (patch[:, :, 0] << 16) + (patch[:, :, 1] << 8) + patch[:, :, 2],
        return_counts=True,
    )
    # Pick the modal solid background and well-supported ink, ignoring AA fringes.
    order = counts.argsort()[::-1]
    if counts[order[0]] < counts.sum() * 0.45:
        return result
    common = colors[order[counts[order] >= max(4, counts.sum() * 0.005)]]
    if len(common) < 2:
        return result
    channels = ((common[:, None] >> [16, 8, 0]) & 255).astype(float)
    delta = np.abs(channels - channels[0]).max(axis=1)
    candidates = np.flatnonzero(delta >= 8)
    if not candidates.size:
        return result
    fg = int(candidates[0])
    if any(
        np.abs(channels[i] - channels[fg]).max() > 16 and delta[i] > delta[fg] + 16
        for i in candidates
    ):
        return result
    c = channels[[0, fg]] / 255
    y = np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4) @ [
        0.2126,
        0.7152,
        0.0722,
    ]
    ratio = float((y.max() + 0.05) / (y.min() + 0.05))
    result.update(
        background=f"#{common[0]:06X}",
        ink=f"#{common[fg]:06X}",
        ratio=round(ratio, 2),
        status="below" if ratio < limit else "meets",
    )
    return result


def inputs(args):
    png = read_file(args.get("image_path"), ".png", 32 * 1024**2)
    tree = (
        read_file(args["semantics_path"], ".txt", 2 * 1024**2)
        if "semantics_path" in args
        else None
    )
    return (
        png,
        hashlib.sha256(png).hexdigest(),
        tree,
        hashlib.sha256(tree).hexdigest() if tree is not None else None,
    )


def inspect_screen(args, *, auto_text=False, evidence=None):
    png, digest, raw, tree_hash = evidence if evidence is not None else inputs(args)
    primary = short(args["primary_label"]) if "primary_label" in args else None
    dpi = args.get("density_dpi")
    if "density_dpi" in args and (type(dpi) is not int or not 40 <= dpi <= 1600):
        raise ValueError("Invalid density_dpi")
    rgb = decode_png(png)
    h, w = rgb.shape[:2]
    mask, hist, stats = edge_map(rgb)
    issues = []
    result = {
        "png_sha256": digest,
        "size_px": [w, h],
        "pixels": stats,
        "semantics": None,
    }
    features = None
    if not mask.any():
        issues.append({"code": "no_strong_edges"})
    if raw is not None:
        nodes = parse(raw.decode("utf-8-sig"), w, h)
        stats, features, visible = measure(nodes, w, h, dpi, primary, issues)
        result.update(semantics=stats, semantics_sha256=tree_hash)
        estimates = []
        for n in visible:
            l, t, r, b = map(round, n.box)
            if (
                auto_text
                and n.plain_text
                and not n.children
                and not n.click
                and len(estimates) < 24
                and 0 <= l < r <= w
                and 0 <= t < b <= h
                and (r - l) * (b - t) <= 120000
            ):
                sample = contrast(rgb, {"label": f"node-{n.id}", "box": [l, t, r, b]})
                estimates.append(sample)
                if sample["status"] == "below":
                    issues.append(
                        {
                            "code": "possible_low_text_contrast",
                            "node": n.id,
                            "ratio": sample["ratio"],
                        }
                    )
            if (
                n.name.strip()
                and l >= 0
                and t >= 0
                and r <= w
                and b <= h
                and not mask[t + 1 : b, l + 1 : r].any()
            ):
                issues.append(
                    {
                        "code": "no_strong_edges_in_named_node",
                        "node": n.id,
                        "box": n.box,
                    }
                )
        if auto_text:
            result["auto_text_estimates"] = estimates
    elif primary:
        raise ValueError("primary_label requires semantics_path")
    return result, rgb, hist, features, issues


# Never retain bitmaps, source files, or project paths. Each call reads both
# files afresh and validates them against exactly the same bytes used for analysis.
_AUDITS = OrderedDict()


def audit_render(args):
    if set(args) - AUDIT_TOOL["inputSchema"]["properties"].keys():
        raise ValueError("Unexpected audit option")
    regions = args.get("contrast_regions", [])
    if not isinstance(regions, list) or len(regions) > 20:
        raise ValueError("Expected up to 20 contrast regions")
    evidence = inputs(args)
    settings = {
        k: v for k, v in args.items() if k not in ("image_path", "semantics_path")
    }
    key = (
        evidence[1],
        evidence[3],
        json.dumps(settings, sort_keys=True, allow_nan=False),
    )
    if key in _AUDITS:
        _AUDITS.move_to_end(key)
        return deepcopy(_AUDITS[key])
    result, rgb, _, features, issues = inspect_screen(
        args, auto_text=True, evidence=evidence
    )
    skipped = [
        "glyph clipping and ellipsis inside merged nodes",
        "real hit slop, TalkBack and navigation",
    ]
    if not features:
        skipped.extend(["names and roles", "bounds and scrolling"])
    if not features or "density_dpi" not in args:
        skipped.append("48 dp target bounds")
    samples = [contrast(rgb, r) for r in regions]
    for sample in samples:
        if sample["status"] != "meets":
            issues.append(
                {"code": "contrast_" + sample["status"], "region": sample["label"]}
            )
    skipped.append(
        "contrast outside sampled regions and inconclusive samples"
        if samples or result.get("auto_text_estimates")
        else "contrast (no regions)"
    )
    result.update(
        density_dpi=args.get("density_dpi"),
        contrast_estimates=samples,
        verdict="review" if issues else "no_flags_in_checked_scope",
        finding_count=len(issues),
        findings=issues[:40],
        not_verified=skipped,
    )
    if len(key[2]) <= 8192 and len(json.dumps(result)) <= 65536:
        _AUDITS[key] = deepcopy(result)
        if len(_AUDITS) > 16:
            _AUDITS.popitem(last=False)
    return result


def box_similarity(left, right):
    """Pair in reading order, penalizing missing nodes and displaced edges."""
    if not left and not right:
        return None

    def key(box):
        return (box[1], box[0])

    # Ordered alignment lets a split caption insert one node without shifting
    # every subsequent match. Use vectorized distances for long lists.
    import numpy as np

    if not left or not right:
        return 0.0
    a, b = np.asarray(sorted(left, key=key)), np.asarray(sorted(right, key=key))
    prev = np.zeros(len(b) + 1)
    for box in a:
        similarity = 1 - np.abs(b - box).sum(axis=1)
        prev[1:] = np.maximum.accumulate(np.maximum(prev[1:], prev[:-1] + similarity))
    return float(prev[-1]) / max(len(left), len(right))


def pair(a, b):
    import numpy as np

    left, x, la = a
    right, y, lb = b
    out = {
        "labels": [left["label"], right["label"]],
        "same_png": left["png_sha256"] == right["png_sha256"],
    }
    w, h = left["size_px"]
    u, v = right["size_px"]
    if not x.any() or not y.any():
        return {**out, "signal": "insufficient_edges", "score": None}

    def coarse(m):
        return m.reshape(8, 4, 4, 4).sum(axis=(1, 3))

    def shared(p, q):
        return float(np.minimum(p, q).sum())

    parts = {
        "edge_grid": shared(x, y),
        "coarse_grid": shared(coarse(x), coarse(y)),
        "vertical_weight": shared(x.sum(axis=1), y.sum(axis=1)),
    }
    visual = (
        0.3 * parts["edge_grid"]
        + 0.4 * parts["coarse_grid"]
        + 0.3 * parts["vertical_weight"]
    )
    score = visual
    structure = None
    if la and lb:
        acc = weight = 0
        for k, factor in (("action", 4), ("heading", 2), ("text", 2), ("primary", 2)):
            if k == "primary" and not (la[k] and lb[k]):
                continue
            value = box_similarity(la[k], lb[k])
            if value is not None:
                parts[k] = value
                acc += factor * value
                weight += factor
        if weight:
            structure = acc / weight
            score = 0.55 * structure + 0.45 * visual
    if max(w * v, u * h) > 1.1 * min(w * v, u * h):
        signal = "check_aspect_ratio"
    elif score >= 0.85:
        signal = "near_repeat"
    elif score >= 0.70:
        signal = "similar"
    else:
        signal = "different"
    return {
        **out,
        "score": round(score, 4),
        "signal": signal,
        "structure": None if structure is None else round(structure, 4),
        "visual": round(visual, 4),
        "components": {k: round(v, 4) for k, v in parts.items()},
    }


def compare_layouts(args):
    screens = args.get("screens")
    if (
        set(args) != {"screens"}
        or not isinstance(screens, list)
        or not 2 <= len(screens) <= 8
    ):
        raise ValueError("Supply 2–8 screens")
    seen = set()
    items = []
    for screen in screens:
        if not isinstance(screen, dict) or set(screen) - SCREEN.keys() - {"label"}:
            raise ValueError("Invalid screen options")
        label = short(screen.get("label"))
        if label in seen:
            raise ValueError("Use distinct labels")
        seen.add(label)
        data, rgb, hist, features, issues = inspect_screen(screen)
        del rgb
        data["label"] = label
        data["warnings"] = [x for x in issues if x["code"].startswith("primary")]
        items.append((data, hist, features))
    pairs = [pair(a, b) for a, b in combinations(items, 2)]
    pairs.sort(key=lambda x: x["score"] if x["score"] is not None else -1, reverse=True)
    return {
        "screens": [i[0] for i in items],
        "pairs": pairs,
        "thresholds": {"similar": 0.70, "near_repeat": 0.85},
        "interpretation": "Heuristic proximity, not a quality score. Compare like states. A null structure means pixels only. Check hierarchy, action placement and repeated rows before changing intentional consistency.",
    }
