#!/usr/bin/env python3
"""Small explicit tooling operations; no network, Gradle execution or auto-edits."""
import argparse
import json
import os
import re
import sys
from collections import Counter
from pathlib import Path

from generate_theme import contrast, KEYWORDS

SKIP = {"build", "out", "node_modules", "__pycache__", "generated"}
SOURCE = {".kt", ".java", ".kts", ".gradle", ".toml", ".properties", ".xml"}
HEX = re.compile(r"#[0-9a-fA-F]{6}")
PACKAGE = re.compile(r"[a-z][a-z0-9_]*(?:\.[a-z][a-z0-9_]*)+")
NAME = re.compile(r"[A-Z][A-Za-z0-9]*")
MAX_PIXELS = 20_000_000

def contrast_pair(foreground, background, minimum=4.5):
    if not all(isinstance(c, str) and HEX.fullmatch(c) for c in (foreground, background)):
        raise ValueError("Use opaque sRGB #RRGGBB values")
    if minimum not in (3.0, 4.5, 7.0):
        raise ValueError("Choose threshold 3, 4.5 or 7")
    ratio = contrast(foreground, background)
    return {"ratio": ratio, "threshold": minimum,
            "status": "PASS" if ratio >= minimum else "FAIL",
            "scope": "opaque color pair only; no rendered contrast or accessibility certification"}

def palette(path, limit=8):
    if type(limit) is not int or not 1 <= limit <= 16:
        raise ValueError("limit must be 1..16")
    from PIL import Image
    with Image.open(path) as image:
        if not 0 < image.width * image.height <= MAX_PIXELS:
            raise ValueError("unsupported pixel count")
        if image.mode not in ("RGB", "RGBA") or image.info.get("icc_profile") or image.info.get("transparency") is not None:
            raise ValueError("Normalize to opaque sRGB RGB/RGBA without embedded profile")
        if getattr(image, "n_frames", 1) != 1 or image.getexif().get(274, 1) != 1:
            raise ValueError("Use a single frame with normal orientation")
        if image.mode == "RGBA" and image.getchannel("A").getextrema() != (255, 255):
            raise ValueError("Composite transparent pixels explicitly first")
        rgb = image.convert("RGB")
        data = rgb.get_flattened_data() if hasattr(rgb, "get_flattened_data") else rgb.getdata()
        # 16 levels per channel: bounded histogram with actual first pixel representative.
        counts, representatives = Counter(), {}
        for r, g, b in data:
            key = (r // 16, g // 16, b // 16)
            counts[key] += 1
            representatives.setdefault(key, (r, g, b))
        total = image.width * image.height
        entries = []
        for key, count in sorted(counts.items(), key=lambda item: (-item[1], item[0]))[:limit]:
            entries.append({"hex": "#%02X%02X%02X" % representatives[key],
                            "pixels_in_bin": count, "fraction": count / total})
        return {"palette": entries, "pixel_count": total, "method": "16-level RGB bin histogram",
                "scope": "approximate dominant pixel colors; not semantic tokens or inferred brand palette"}

def project_files(root):
    root = Path(root)
    if not root.is_dir() or root.is_symlink():
        raise ValueError("Project root must be an existing non-symlink directory")
    found, skipped, errors = [], [], []
    def onerror(exc):
        errors.append(str(exc))
    for base, dirs, names in os.walk(root, followlinks=False, onerror=onerror):
        dirs[:] = sorted(d for d in dirs if not d.startswith(".") and d not in SKIP
                         and not (Path(base) / d).is_symlink())
        for name in sorted(names):
            path = Path(base) / name
            if path.is_symlink() or name.startswith(".") or path.suffix not in SOURCE:
                continue
            try:
                if path.stat().st_size > 2_000_000:
                    skipped.append(path.relative_to(root).as_posix())
                    continue
                text = path.read_text(encoding="utf-8")
            except (OSError, UnicodeError) as exc:
                errors.append(str(exc))
                continue
            found.append((path.relative_to(root).as_posix(), text))
    return found, skipped, errors

def analyze(root):
    files, skipped, errors = project_files(root)
    gradle = [p for p, _ in files if p.endswith((".gradle", ".gradle.kts"))]
    manifests = [p for p, _ in files if p.endswith("AndroidManifest.xml")]
    kotlin = [p for p, _ in files if p.endswith(".kt")]
    return {"status": "INCOMPLETE" if errors or skipped or not files else "INVENTORY",
            "kotlin_files": kotlin, "gradle_files": gradle, "manifests": manifests,
            "version_catalog_candidates": [p for p, _ in files if p.endswith(".toml")],
            "skipped_large_files": skipped, "errors": errors,
            "scope": "file inventory, not a resolved module graph or Android build"}

def lint(root):
    files, skipped, errors = project_files(root)
    rules = [
        ("FORBIDDEN_IMPORT", re.compile(r"^\s*import\s+(?:androidx\.compose\.material(?:3)?|com\.google\.android\.material)(?:\.|\s|$)"), "error"),
        ("GLOBAL_SCOPE", re.compile(r"\bGlobalScope\s*\."), "review"),
        ("BLOCKING_CALL", re.compile(r"\b(?:Thread\.sleep|runBlocking)\s*\("), "review"),
        ("UNBOUNDED_EFFECT", re.compile(r"\bLaunchedEffect\s*\(\s*Unit\s*\)"), "review"),
    ]
    findings = []
    scanned = 0
    for path, text in files:
        if not path.endswith(".kt"):
            continue
        scanned += 1
        for no, line in enumerate(text.splitlines(), 1):
            for rule, regex, severity in rules:
                if regex.search(line):
                    findings.append({"file": path, "line": no, "rule": rule, "severity": severity})
    status = "FAIL" if any(r["severity"] == "error" for r in findings) else "REVIEW_REQUIRED" if findings else "INCOMPLETE" if not scanned or skipped or errors else "NO_MATCHES"
    return {"status": status, "scanned_kotlin_files": scanned, "findings": findings,
            "skipped_large_files": skipped, "errors": errors,
            "scope": "lexical heuristics; comments/strings may match, effects may be legitimate; not compiler lint"}

def identifiers(package, name, theme_package):
    for p in (package, theme_package):
        if not PACKAGE.fullmatch(p) or any(s in KEYWORDS for s in p.split(".")):
            raise ValueError("Invalid Kotlin package")
    if not NAME.fullmatch(name):
        raise ValueError("Name must be a simple PascalCase Kotlin identifier")
    if name in {"AppButton", "AppField", "AppToggleRow", "AppTheme", "AppTokens", "Modifier"}:
        raise ValueError("Reserved design-system name")

def scaffold(package, name, theme_package, kind, preview=False):
    identifiers(package, name, theme_package)
    args = {
        "button": ("label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true",
                   "AppButton(label, onClick, modifier, enabled)", 'label = "Example", onClick = {}', "AppButton"),
        "field": ("value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, errorText: String? = null",
                  "AppField(value, onValueChange, label, modifier, enabled, errorText)", 'value = "Example", onValueChange = {}, label = "Label"', "AppField"),
        "toggle": ("label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true",
                   "AppToggleRow(label, checked, onCheckedChange, modifier, enabled)", 'label = "Example", checked = true, onCheckedChange = {}', "AppToggleRow"),
    }
    if kind not in args:
        raise ValueError("unknown component kind")
    signature, body, fixture, primitive = args[kind]
    imports = ["import androidx.compose.runtime.Composable", "import androidx.compose.ui.Modifier"]
    if package != theme_package:
        imports.append("import " + theme_package + "." + primitive)
    if preview:
        imports.append("import androidx.compose.ui.tooling.preview.Preview")
        if package != theme_package:
            imports.append("import " + theme_package + ".AppTheme")
    result = "// Generated scaffold: adapt labels, state and tests; compile in host project.\npackage " + package + "\n\n" + "\n".join(imports)
    result += f"\n\n@Composable\nfun {name}({signature}) {{\n    {body}\n}}\n"
    if preview:
        for label, width, dark in (("CompactLight", 360, "false"), ("ExpandedDark", 840, "true")):
            result += f"\n@Preview(widthDp = {width}, showBackground = true)\n@Composable\nprivate fun {name}{label}Preview() {{\n    AppTheme(darkTheme = {dark}) {{ {name}({fixture}) }}\n}}\n"
    return result

def write_new(path, content):
    path = Path(path)
    if path.suffix != ".kt":
        raise ValueError("Output must be a .kt file")
    # Existing directories only; no hidden project scaffolding or overwrite.
    with path.open("x", encoding="utf-8", newline="\n") as file:
        file.write(content)

def main():
    p = argparse.ArgumentParser(description=__doc__)
    sub = p.add_subparsers(dest="command", required=True)
    c = sub.add_parser("contrast")
    c.add_argument("foreground")
    c.add_argument("background")
    c.add_argument("--minimum", type=float, choices=(3, 4.5, 7), default=4.5)
    c = sub.add_parser("palette")
    c.add_argument("image", type=Path)
    c.add_argument("--limit", type=int, default=8)
    for name in ("project", "lint"):
        c = sub.add_parser(name)
        c.add_argument("root", type=Path)
    c = sub.add_parser("component")
    c.add_argument("--package", required=True)
    c.add_argument("--name", required=True)
    c.add_argument("--theme-package", required=True)
    c.add_argument("--kind", choices=("button", "field", "toggle"), required=True)
    c.add_argument("--preview", action="store_true")
    c.add_argument("--out", type=Path)
    a = p.parse_args()
    if a.command == "component":
        source = scaffold(a.package, a.name, a.theme_package, a.kind, a.preview)
        if a.out:
            write_new(a.out, source)
            print(json.dumps({"status": "GENERATED_NOT_COMPILED", "file": str(a.out)}))
        else:
            print(source, end="")
        return 0
    if a.command == "contrast":
        result = contrast_pair(a.foreground, a.background, a.minimum)
    elif a.command == "palette":
        result = palette(a.image, a.limit)
    else:
        result = analyze(a.root) if a.command == "project" else lint(a.root)
    print(json.dumps(result, indent=2, ensure_ascii=False))
    return 1 if result.get("status") == "FAIL" else 2 if result.get("status") in ("INCOMPLETE", "REVIEW_REQUIRED") else 0

if __name__ == "__main__":
    try:
        sys.exit(main())
    except (ValueError, OSError, ImportError, TypeError, RuntimeError) as exc:
        sys.exit(f"Error: {exc}")
