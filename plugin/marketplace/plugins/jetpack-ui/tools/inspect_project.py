"""Bounded read-only index of design evidence in Android projects. No Gradle or imports."""

import hashlib
import os
import re
from bisect import bisect_right
from collections import Counter, OrderedDict, defaultdict
from pathlib import Path
from xml.etree import ElementTree as ET

TOOL = {
    "name": "inspect",
    "title": "Анализ проекта",
    "description": (
        "Static Compose/XML scan of likely tokens, components, screens, navigation "
        "and themes with counts and source lines. No build."
    ),
    "annotations": {
        "readOnlyHint": True,
        "destructiveHint": False,
        "openWorldHint": False,
    },
    "inputSchema": {
        "type": "object",
        "additionalProperties": False,
        "required": ["project_path"],
        "properties": {
            "project_path": {
                "type": "string",
                "description": "Absolute folder or .kt",
            },
            "limit_per_group": {
                "type": "integer",
                "minimum": 1,
                "maximum": 60,
                "default": 10,
            },
            "include_tests": {"type": "boolean", "default": False},
        },
    },
}
SKIP = {
    "build",
    "out",
    "target",
    "dist",
    "vendor",
    "node_modules",
    "generated",
    "maven",
    "sdks",
    "caches",
    "__pycache__",
    "venv",
    "third_party",
    "external",
    "gradle-wrapper",
}
TESTS = {
    "test",
    "tests",
    "androidtest",
    "testfixtures",
    "commontest",
    "androidunittest",
    "jvmtest",
}
MAX_FILES, MAX_BYTES, MAX_FILE = 2500, 32 * 1024 * 1024, 1024 * 1024
IDENT = r"[A-Za-z_]\w*"
# Replace Kotlin non-code spans with blanks to keep original offsets and line numbers.
SPAN = re.compile(
    r'//[^\n]*|/\*.*?(?:\*/|\Z)|""".*?(?:"""|\Z)|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\'',
    re.DOTALL,
)


def mask(s):
    return SPAN.sub(lambda m: re.sub(r"[^\n]", " ", m[0]), s)


COLOR = re.compile(r"\bColor\s*\(\s*0[xX]([a-fA-F0-9_]+)[uUlL]*\s*\)")
COMPOSE = re.compile(
    r"@(?:androidx\.compose\.runtime\.)?Composable\b\s*(?:@\w+(?:\([^)]{0,400}\))?\s*)*(?:(?:internal|private|public|inline|override|open|protected|actual|expect)\s+)*fun\s+(?:<[^>]+>\s*)?(?:[\w.]+\.)?(\w+)\s*\("
)
DECL = re.compile(
    r"\b(?:val|var)\s+(\w+)(?:\s*:\s*[\w.<>?]+)?\s*(?:get\s*\(\)\s*)?=\s*$"
)
UNIT = re.compile(r"(?<![\w.])(-?\d+(?:\.\d+)?)[fF]?\s*\.\s*(dp|sp)\b")
TYPES = re.compile(
    r"\b(?:FontWeight|FontFamily|FontStyle)\.(\w+)|\b(?:FontWeight|FontFamily)\(\d+\)"
)
ROLE = re.compile(
    r"\b(?:MaterialTheme|[A-Z]\w*Theme|Local\w+\.current)\.(?:colorScheme|colors|typography|shapes|spacing|dimensions)\.\w+"
)
NAV = re.compile(
    r"\b(?:NavHost|navigation|composable|rememberNavController|navigate|popBackStack|BackHandler|Dialog|Popup|AnimatedContent)\s*(?=[({<])"
)
CALL = re.compile(r"\b([A-Z][A-Za-z_0-9]*)\s*(?:<[^>\n]{1,60}>)?\s*[(\{]")
FRAMEWORK = {
    "Box",
    "Column",
    "Row",
    "Spacer",
    "BoxWithConstraints",
    "Canvas",
    "LazyColumn",
    "LazyRow",
    "LazyVerticalGrid",
    "BasicText",
    "BasicTextField",
    "Image",
    "Text",
    "Button",
    "Icon",
    "Surface",
    "Scaffold",
    "TextField",
    "OutlinedTextField",
    "Card",
    "IconButton",
    "HorizontalPager",
    "Dialog",
}
TOKEN = re.compile(
    r"\b(?:val|var)\s+(\w+)\s*(?::\s*[\w.<>?]+)?\s*(?:get\s*\(\)\s*)?=\s*(TextStyle|Typography|RoundedCornerShape|CutCornerShape|Shapes|FontFamily|lightColorScheme|darkColorScheme|staticCompositionLocalOf|compositionLocalOf)\b"
)
BASIC = {
    "White": "FFFFFFFF",
    "Black": "FF000000",
    "Red": "FFFF0000",
    "Blue": "FF0000FF",
    "Green": "FF00FF00",
    "Transparent": "00000000",
    "Gray": "FF888888",
    "LightGray": "FFCCCCCC",
    "DarkGray": "FF444444",
    "Yellow": "FFFFFF00",
    "Magenta": "FFFF00FF",
    "Cyan": "FF00FFFF",
}


def groups():
    return defaultdict(dict)


def source_files(root, tests, skips):
    if root.is_file():
        yield root
        return

    def err(_):
        skips["unreadable"] += 1

    for current, dirs, files in os.walk(root, onerror=err, followlinks=False):
        base = Path(current)
        dirs[:] = sorted(
            d
            for d in dirs
            if not d.startswith(".")
            and d.lower() not in SKIP
            and (tests or d.lower() not in TESTS)
            and not (base / d).is_symlink()
            and not getattr(base / d, "is_junction", lambda: False)()
        )
        for f in sorted(files):
            p = base / f
            if f.startswith("."):
                continue
            if (
                f.endswith(".kt")
                or (f.endswith(".xml") and base.name.startswith("values"))
                or f in ("build.gradle", "build.gradle.kts", "libs.versions.toml")
            ) and not p.is_symlink():
                yield p


def size_kind(context, unit):
    if unit == "sp":
        m = re.search(r"(lineHeight|letterSpacing|fontSize)\s*=\s*$", context)
        return m[1] if m else "textSizeOrMetric"
    # A dp width, stroke or height is not necessarily a spacing token.
    calls = re.findall(r"(\w+)\s*\([^()]*$", context)
    call = calls[-1] if calls else ""
    if call in ("RoundedCornerShape", "CutCornerShape", "CornerSize", "CornerRadius"):
        return "corners"
    if call.lower().endswith("padding") or call in (
        "spacedBy",
        "PaddingValues",
        "offset",
    ):
        return "spacing"
    if call in (
        "height",
        "width",
        "size",
        "widthIn",
        "heightIn",
        "sizeIn",
        "requiredSize",
    ):
        return "sizes"
    if call in ("border", "BorderStroke"):
        return "strokes"
    return "dimensions"


def arguments(code, opening):
    """Split a bounded parenthesized expression after strings/comments were masked."""
    depth, start, entries = 1, opening + 1, []
    for i in range(start, min(len(code), start + 8192)):
        c = code[i]
        if c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
        if not depth or (depth == 1 and c == ","):
            entries.append(code[start:i].strip())
            start = i + 1
            if not depth:
                return entries, i + 1
    return [], opening + 1


def wrappers(code, functions):
    """Infer only direct parameter -> metric.sp mappings in same-file components."""
    result = {}
    counts = Counter(m[1] for m in functions)
    for i, m in enumerate(functions):
        if counts[m[1]] != 1:
            continue
        params, end = arguments(code, m.end() - 1)
        boundary = functions[i + 1].start() if i + 1 < len(functions) else len(code)
        body = code[end : min(boundary, end + 4096)]
        body = re.split(
            r"(?m)^(?:(?:public|private|internal|protected|inline)\s+)*fun\s+", body, 1
        )[0]
        mapping = []
        for match in re.finditer(
            r"\b(fontSize|lineHeight|letterSpacing)\s*=\s*(\w+)\.sp\b", body
        ):
            metric, param = match.groups()
            for j, p in enumerate(params):
                if re.match(re.escape(param) + r"\s*:\s*(?:Int|Float|Double)\b", p):
                    mapping.append((metric, param, j))
        if mapping:
            result[m[1]] = mapping
    return result


def wrapper_evidence(add, code, m, mapping):
    call, _ = arguments(code, m.end() - 1)
    for metric, param, j in mapping:
        named = next(
            (
                arg.split("=", 1)[1].strip()
                for arg in call
                if re.match(re.escape(param) + r"\s*=", arg)
            ),
            None,
        )
        v = named if named is not None else (call[j] if j < len(call) else "")
        if re.fullmatch(r"-?\d+(?:\.\d+)?[fF]?", v):
            add(
                "inferred" + metric[0].upper() + metric[1:],
                v.rstrip("fF") + "sp",
                m.start(),
                m[1] + "." + param,
            )


# Only cache extracted facts. Files, permissions, exclusions, paths, line numbers
# and project-wide counts are resolved anew on every scan, even on a cache hit.
_KOTLIN = OrderedDict()
_KOTLIN_BUDGET = 4 * 1024 * 1024
_cached_cost = 0


def kotlin_index(raw):
    global _cached_cost
    key = hashlib.sha256(raw.encode("utf8")).digest()
    if key in _KOTLIN:
        _KOTLIN.move_to_end(key)
        return _KOTLIN[key][1]
    result = parse_kotlin(raw)
    cost = len(raw) + 192 * sum(map(len, result))
    if cost <= _KOTLIN_BUDGET // 4:
        while _KOTLIN and (
            len(_KOTLIN) >= 1024 or _cached_cost + cost > _KOTLIN_BUDGET
        ):
            _cached_cost -= _KOTLIN.popitem(last=False)[1][0]
        _KOTLIN[key] = cost, result
        _cached_cost += cost
    return result


def parse_kotlin(raw):
    rows, colors, declarations = [], [], []
    callsites = Counter()

    def add(group, value, pos, name=None):
        rows.append((group, value, pos, name))

    code = mask(raw)

    def label(pos, code=code):
        m = DECL.search(code[max(0, pos - 160) : pos])
        return m[1] if m else None

    for m in COLOR.finditer(code):
        digits = m[1].replace("_", "").upper()
        if len(digits) <= 8:
            key = label(m.start())
            value = "#" + digits.zfill(8)
            add("colors", value, m.start(), key)
            if key:
                colors.append((key, value, m.start()))
    for m in re.finditer(r"\bColor\.(\w+)", code):
        if m[1] in BASIC:
            add("colors", "#" + BASIC[m[1]], m.start(), label(m.start()))
    for m in UNIT.finditer(code):
        kind = size_kind(code[max(0, m.start() - 140) : m.start()], m[2])
        add(kind, m[1] + m[2], m.start(), label(m.start()))
    for m in TYPES.finditer(code):
        add("fonts", m[0], m.start(), label(m.start()))
    for m in TOKEN.finditer(code):
        add("namedStyles", m[1], m.start(), m[2])
    for m in re.finditer(
        r"\b(lightColorScheme|darkColorScheme|lightColors|darkColors|MaterialTheme|Typography|Shapes)\s*\(",
        code,
    ):
        pairs, _ = arguments(code, m.end() - 1)
        for pair in pairs:
            match = re.fullmatch(r"(\w+)\s*=\s*([\w.]+)", pair)
            if match:
                add(
                    "themeBindings",
                    m[1] + "." + match[1] + " = " + match[2],
                    m.start(),
                )
    for m in ROLE.finditer(code):
        add("themeReferences", m[0], m.start())
    for m in NAV.finditer(code):
        add("navigationAndOverlays", m[0].strip(), m.start())
    for m in re.finditer(
        r"(?m)^\s*import\s+(androidx\.compose\.material3?|com\.google\.android\.material)\b",
        code,
    ):
        add("materialImports", m[1], m.start(1))
    definitions = set()
    functions = list(COMPOSE.finditer(code))
    bindings = wrappers(code, functions)
    for m in functions:
        name = m[1]
        definitions.add(m.start(1))
        private = bool(re.search(r"\bprivate\b", m[0]))
        declarations.append((name, m.start(1), private))
        if name.endswith(("Screen", "Page", "Route", "Destination")):
            add("screens", name, m.start(1))
        if name.endswith("Theme"):
            add("themeProviders", name, m.start(1))
    for m in CALL.finditer(code):
        if m.start(1) in definitions:
            continue
        name = m[1]
        if name in bindings and m[0].endswith("("):
            wrapper_evidence(add, code, m, bindings[name])
        callsites[name] += 1
        if name in FRAMEWORK:
            add("primitives", name, m.start(1))
    # Record dynamic type separately. Do not label arbitrary numeric arguments as sp.
    for m in re.finditer(
        r"\b(fontSize|lineHeight|letterSpacing)\s*=\s*([a-zA-Z_]\w*\.sp)\b", code
    ):
        add("dynamicTypography", m[1] + "=" + m[2], m.start())

    return tuple(rows), tuple(colors), tuple(declarations), tuple(callsites.items())


def inspect_project(args):
    if set(args) - set(TOOL["inputSchema"]["properties"]):
        raise ValueError("Unknown project inspection argument")
    s = args.get("project_path")
    if (
        not isinstance(s, str)
        or not s
        or not Path(s).expanduser().is_absolute()
        or s.startswith(("\\\\", "//"))
    ):
        raise ValueError("Expected an absolute local project_path")
    root = Path(s).expanduser().resolve()
    if not root.is_dir() and not (root.is_file() and root.suffix == ".kt"):
        raise ValueError("project_path must be a directory or a .kt file")
    limit = args.get("limit_per_group", 10)
    tests = args.get("include_tests", False)
    if type(limit) != int or not 1 <= limit <= 60 or type(tests) != bool:
        raise ValueError("Use limit_per_group 1..60 and boolean include_tests")
    index = groups()
    skips = Counter()
    scanned = Counter()
    localcalls = Counter()
    callsites = Counter()
    files_by_call = defaultdict(set)
    declarations = []
    total = 0
    partial = False
    token_names = defaultdict(dict)
    base = root if root.is_dir() else root.parent
    for p in source_files(root, tests, skips):
        if sum(scanned.values()) >= MAX_FILES:
            partial = True
            break
        try:
            size = p.stat().st_size
            if size > MAX_FILE:
                skips["large"] += 1
                continue
            if total + size > MAX_BYTES:
                partial = True
                break
            raw = p.read_text(encoding="utf-8-sig")
        except (OSError, UnicodeError):
            skips["unreadable"] += 1
            continue
        total += size
        rel = p.relative_to(base).as_posix()
        offsets = [m.start() for m in re.finditer("\n", raw)]

        def at(pos, rel=rel, offsets=offsets):
            return f"{rel}:{bisect_right(offsets, pos) + 1}"

        def add(group, value, pos, name=None):
            item = index[group].setdefault(
                value, {"value": value, "count": 0, "examples": []}
            )
            item["count"] += 1
            ex = at(pos)
            if len(item["examples"]) < 2 and ex not in item["examples"]:
                item["examples"].append(ex)
            if (
                name
                and name not in item.setdefault("names", [])
                and len(item["names"]) < 5
            ):
                item["names"].append(name)

        if p.suffix == ".xml":
            scanned["values_xml"] += 1
            if "<!DOCTYPE" in raw.upper():
                skips["xml_doctype"] += 1
                continue
            try:
                doc = ET.fromstring(raw)
            except ET.ParseError:
                skips["invalid_xml"] += 1
                continue
            clean = re.sub(
                r"<!--.*?-->", lambda m: " " * len(m[0]), raw, flags=re.DOTALL
            )
            pos = 0
            for el in doc:
                name = el.get("name", "")
                if not name or el.tag not in {"color", "dimen", "style"}:
                    continue
                found = re.search(
                    r"<"
                    + el.tag
                    + r'\b[^>]*\bname\s*=\s*["\x27]'
                    + re.escape(name)
                    + r'["\x27]',
                    clean[pos:],
                )
                if found:
                    pos += found.start()
                value = (el.text or "").strip()
                if el.tag == "color" and re.fullmatch(r"#[\da-fA-F]{3,8}", value):
                    digits = value[1:].upper()
                    if len(digits) in (3, 4):
                        digits = "".join(c * 2 for c in digits)
                    if len(digits) in (6, 8):
                        add(
                            "colors",
                            "#" + ("FF" if len(digits) == 6 else "") + digits,
                            pos,
                            name,
                        )
                elif el.tag == "dimen" and re.fullmatch(
                    r"-?\d+(?:\.\d+)?(?:dp|sp)", value
                ):
                    kind = (
                        "fontSize"
                        if value.endswith("sp")
                        else (
                            "corners"
                            if re.search("radius|corner", name, re.IGNORECASE)
                            else "dimensions"
                        )
                    )
                    add(kind, value, pos, name)
                elif el.tag == "style":
                    add("xmlStyles", name, pos, el.get("parent"))
                elif value.startswith(("@", "?")):
                    add("xmlReferences", value, pos, name)
            continue
        if p.suffix != ".kt":
            scanned["build_files"] += 1
            for m in re.finditer(
                r"(?:androidx\.compose\.[\w.-]+|androidx\.activity|androidx\.navigation|com\.google\.android\.material):[\w.-]+(?::[\w.-]+)?",
                raw,
            ):
                if (
                    not raw[raw.rfind("\n", 0, m.start()) + 1 : m.start()]
                    .lstrip()
                    .startswith(("//", "#"))
                ):
                    add("dependencyMentions", m[0], m.start())
            continue
        scanned["kotlin"] += 1
        rows, colors, defs, calls = kotlin_index(raw)
        for row in rows:
            add(*row)
        for name, value, pos in colors:
            token_names[name][value] = at(pos)
        declarations.extend(
            (name, at(pos), rel, private) for name, pos, private in defs
        )
        for name, count in calls:
            localcalls[(rel, name)] += count
            callsites[name] += count
            files_by_call[name].add(rel)

    def ranked(rows):
        return sorted(rows, key=lambda x: (-x["count"], x["value"]))

    result = {}
    for k in sorted(index):
        vals = ranked(index[k].values())
        if k == "colors":
            vals.sort(key=lambda v: not v.get("names"))
        result[k] = {"distinct": len(vals), "items": vals[:limit]}
    components = sorted(
        (
            {
                "name": n,
                "definition": loc,
                "visibility": "private" if private else "non-private",
                "call_sites_by_name": localcalls[(rel, n)] if private else callsites[n],
                "files_calling_by_name": int(bool(localcalls[(rel, n)]))
                if private
                else len(files_by_call[n]),
            }
            for n, loc, rel, private in declarations
        ),
        key=lambda row: (
            -row["files_calling_by_name"],
            -row["call_sites_by_name"],
            row["name"],
        ),
    )
    issues = []
    for name, values in sorted(token_names.items()):
        if len(values) > 1:
            issues.append(
                {
                    "kind": "same_name_different_colors",
                    "name": name,
                    "values": [
                        {"value": v, "source": values[v]} for v in sorted(values)[:6]
                    ],
                }
            )
    for item in ranked(index["colors"].values()):
        if len(item.get("names", [])) > 1:
            issues.append(dict(kind="same_color_multiple_names", **item))
        elif item["count"] >= 2 and not item.get("names"):
            issues.append(dict(kind="repeated_color_literal", **item))
    return {
        "project_path": str(root),
        "files": dict(scanned),
        "bytes": total,
        "skipped": dict(skips),
        "scan_truncated": partial,
        "groups": result,
        "composables": {"declarations": len(components), "items": components[:limit]},
        "review_candidates": issues[:limit],
        "limitations": [
            "Static Kotlin/XML evidence, not runtime resolution. #AARRGGBB colors.",
            "Counts are literal occurrences and call sites by name. Private names counted within file. Public overloads can coincide.",
            "Variable styles, wrappers, aliases and imports can be missed. No Gradle execution.",
            "Groups capped by limit_per_group. Excludes generated/build/cache folders and symlinks.",
        ],
    }
