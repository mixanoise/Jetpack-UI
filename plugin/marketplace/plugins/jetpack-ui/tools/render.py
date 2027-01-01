"""Compile trusted, standalone Android Compose sources in a local offline host."""

import hashlib
import json
import math
import os
import re
import struct
import subprocess
import tempfile
import time
from pathlib import Path

import journeys
import warm_host

TEMPLATE = Path(__file__).parent / "host"
DEFAULT_ENV = Path.home() / ".codex" / "jetpack-ui" / "android"
IDENT = r"[A-Za-z_][A-Za-z_0-9]*"
ENTRY = re.compile(rf"{IDENT}(?:\.{IDENT})*")
VARIANT = {
    "type": "object",
    "additionalProperties": False,
    "properties": {
        "width_dp": {
            "type": "integer",
            "minimum": 240,
            "maximum": 1200,
            "default": 393,
        },
        "height_dp": {
            "type": "integer",
            "minimum": 240,
            "maximum": 1600,
            "default": 852,
        },
        "font_scale": {"type": "number", "minimum": 0.75, "maximum": 2, "default": 1.0},
    },
}
TOOL = {
    "name": "render",
    "title": "Рендер экрана",
    "description": (
        "Offline Robolectric API 35 executes trusted user-authorized Kotlin locally. "
        "Put helpers in additional_sources. PNG, merged semantics and log paths. Main "
        "view at 2x only. No install, dialogs or popups."
    ),
    "annotations": {
        "readOnlyHint": False,
        "destructiveHint": False,
        "openWorldHint": True,
    },
    "inputSchema": {
        "type": "object",
        "additionalProperties": False,
        "required": ["source_path", "composable"],
        "properties": {
            **journeys.FIELDS,
            "host_mode": {
                "type": "string",
                "enum": ["warm", "cold"],
                "default": "warm",
                "description": "Warm reuses JVM/project. Cold restarts. Both redraw.",
            },
            "source_path": {
                "type": "string",
                "description": "Absolute trusted .kt path",
            },
            "composable": {
                "type": "string",
                "description": "Top-level composable callable with no args. Omit ().",
            },
            "additional_sources": {
                "type": "array",
                "maxItems": 24,
                "items": {"type": "string"},
            },
            "variants": {
                "type": "array",
                "minItems": 1,
                "maxItems": 4,
                "items": VARIANT,
            },
            "output_dir": {
                "type": "string",
                "description": "Absolute parent directory",
            },
            "inline_image": {
                "type": "boolean",
                "default": True,
                "description": "PNG up to 2 MiB total",
            },
        },
    },
}


def absolute(s, name):
    if not isinstance(s, str) or not s.strip() or any(c in s for c in "\0\r\n"):
        raise ValueError(f"{name} must be a local absolute path")
    p = Path(s).expanduser()
    if not p.is_absolute() or str(p).startswith(("\\\\", "//")):
        raise ValueError(f"{name} must be a local absolute path")
    return p.resolve()


def variants(raw):
    if not isinstance(raw, list) or not 1 <= len(raw) <= 4:
        raise ValueError("variants must contain 1–4 objects")
    result = []
    for row in raw:
        if not isinstance(row, dict) or set(row) - set(VARIANT["properties"]):
            raise ValueError("Use width_dp, height_dp and font_scale in each variant")
        w, h, s = (
            row.get("width_dp", 393),
            row.get("height_dp", 852),
            row.get("font_scale", 1.0),
        )
        if (
            type(w) is not int
            or type(h) is not int
            or not (240 <= w <= 1200 and 240 <= h <= 1600)
        ):
            raise ValueError(
                "width_dp must be 240–1200 and height_dp 240–1600 (integers)"
            )
        if type(s) not in (int, float) or not math.isfinite(s) or not 0.75 <= s <= 2:
            raise ValueError("font_scale must be 0.75–2.0")
        result.append((w, h, float(s)))
    return result


def environment():
    home = Path.home()
    local = Path(os.getenv("LOCALAPPDATA", home / "AppData/Local"))
    host = Path(os.environ.get("JETPACK_UI_HOST", DEFAULT_ENV)).resolve()
    if not (host / "maven").is_dir() or not list(
        (host / "sdks").glob("android-all-instrumented-15-*.jar")
    ):
        raise ValueError(
            f"Offline Maven or Robolectric API 35 missing in {host}. Set JETPACK_UI_HOST to the prepared Android directory."
        )
    android = Path(
        os.getenv("ANDROID_HOME")
        or os.getenv("ANDROID_SDK_ROOT")
        or local / "Android/Sdk"
    )
    java = Path(os.getenv("JAVA_HOME") or local / "jdk-17")
    executable = "gradle.bat" if os.name == "nt" else "gradle"
    dist = (
        Path(os.getenv("GRADLE_USER_HOME", home / ".gradle"))
        / "wrapper/dists/gradle-8.11.1-bin"
    )
    gradle = next(dist.glob("*/gradle-8.11.1/bin/" + executable), None)
    if not gradle:
        raise ValueError(f"Gradle 8.11.1 distribution missing under {dist}")
    if not (android / "platforms/android-35/android.jar").is_file():
        raise ValueError(f"Missing Android SDK 35 under {android}. Set ANDROID_HOME.")
    if not (java / "bin" / ("java.exe" if os.name == "nt" else "java")).is_file():
        raise ValueError(f"Missing JDK under {java}. Set JAVA_HOME to JDK 17.")
    return gradle, dict(
        os.environ,
        JETPACK_UI_HOST=str(host),
        ANDROID_HOME=str(android),
        ANDROID_SDK_ROOT=str(android),
        JAVA_HOME=str(java),
    )


def test_code(entry, sizes, *, runtime_scales=False):
    tests = []
    for i, (w, h, scale) in enumerate(sizes):
        orientation = "land" if w > h else "port"
        q = f"en-rUS-w{w}dp-h{h}dp-{orientation}-notnight-320dpi"
        args = (
            f'"preview-" + System.getProperty("jetpack.index"), {w}, {h}, requireNotNull(System.getProperty("jetpack.scale")).toFloat()'
            if runtime_scales
            else f'"preview-{i}", {w}, {h}, {scale}f'
        )
        tests.append(
            f'    @Test @Config(sdk = [35], qualifiers = "{q}")\n'
            f"    fun test{i}() = capture({args})"
        )
    return (
        (TEMPLATE / "Capture.kt.in")
        .read_text(encoding="utf8")
        .replace("@ENTRY@", entry)
        .replace("@TESTS@", "\n\n".join(tests))
    )


def compile_host(work, env, gradle, log, warm=False):
    # No project wrapper, scripts, build files or caller-supplied Gradle flags.
    cmd = [
        str(gradle),
        "--offline",
        # Reuse Gradle's input-keyed compilation/resource outputs across temporary
        # hosts. The capture task itself must always run (see host/build.gradle).
        "--build-cache",
        "--console=plain",
        *(
            ["preparePreviewRuntime"]
            if warm
            else ["testDebugUnitTest", "--tests", "jetpack.preview.host.Capture"]
        ),
    ]
    with log.open("wb") as stream:
        proc = subprocess.Popen(
            cmd,
            cwd=work,
            env=env,
            stdin=subprocess.DEVNULL,
            stdout=stream,
            stderr=subprocess.STDOUT,
        )
        try:
            code = proc.wait(timeout=260 if warm else 360)
        except subprocess.TimeoutExpired:
            if os.name == "nt":
                subprocess.run(
                    ["taskkill.exe", "/T", "/F", "/PID", str(proc.pid)],
                    stdout=subprocess.DEVNULL,
                    stderr=subprocess.DEVNULL,
                    timeout=10,
                    check=False,
                )
            else:
                proc.kill()
            proc.wait(timeout=10)
            raise ValueError(f"Preview timed out. Log: {log}") from None
    if code:
        lines = log.read_text(encoding="utf8", errors="replace").splitlines()
        messages = [
            l
            for l in lines
            if re.search(r"^e: |FAILED|Exception:|Error:|^> (?!Task )", l)
        ]
        raise ValueError(
            f"Gradle failed ({code}). Log: {log}\n"
            + "\n".join(messages[:12] or lines[-18:])[:3500]
        )


def render(args):
    start = time.monotonic()
    if set(args) - set(TOOL["inputSchema"]["properties"]):
        raise ValueError(
            "Unsupported preview argument. Use variants for viewport settings."
        )
    if type(args.get("inline_image", True)) is not bool:
        raise ValueError("inline_image must be boolean")
    flow = journeys.resolve(args)
    mode = args.get("host_mode", "warm")
    if mode not in ("warm", "cold"):
        raise ValueError("host_mode must be warm or cold")
    sizes = variants(args.get("variants", [{}]))
    extra = args.get("additional_sources", [])
    if not isinstance(extra, list) or len(extra) > 24:
        raise ValueError("additional_sources must list at most 24 Kotlin files")
    sources = {}
    for s in [args.get("source_path"), *extra]:
        p = absolute(s, "source_path")
        if p.suffix != ".kt" or not p.is_file() or p.stat().st_size > 1024 * 1024:
            raise ValueError(f"Expected an existing .kt file up to 1 MiB: {p}")
        if p in sources:
            raise ValueError("Duplicate Kotlin source")
        sources[p] = p.read_bytes()
    entry = args.get("composable")
    if not isinstance(entry, str) or not ENTRY.fullmatch(entry):
        raise ValueError(
            "composable must be a Kotlin function name without parentheses"
        )
    if "." not in entry:
        text = next(iter(sources.values())).decode("utf-8-sig")
        package = re.search(
            rf"(?m)^[ \t]*package[ \t]+({IDENT}(?:\.{IDENT})*)[ \t]*;?[ \t]*(?://.*)?\r?$",
            text,
        )
        if package:
            entry = package[1] + "." + entry
    gradle, env = environment()
    parent = (
        absolute(args["output_dir"], "output_dir")
        if "output_dir" in args
        else (
            Path(os.getenv("LOCALAPPDATA", Path.home() / ".cache"))
            / "JetpackUI/renders"
        )
    )
    parent.mkdir(parents=True, exist_ok=True)
    out = Path(tempfile.mkdtemp(prefix="compose-", dir=parent))
    env["JETPACK_UI_OUT"] = str(out)
    log = out / "gradle.log"
    files = {
        Path("src/main/java") / f"input{i}" / p.name: data
        for i, (p, data) in enumerate(sources.items())
    }
    files[Path("src/main/java/Entry.kt")] = (
        (TEMPLATE / "Entry.kt.in")
        .read_text("utf8")
        .replace("@ENTRY@", entry)
        .encode("utf8")
    )
    # Only window geometry affects the Robolectric test annotations. A font
    # scale, repeated size or reordered batch should not invalidate the JVM.
    if mode == "warm":
        geometry = sorted({(w, h) for w, h, _ in sizes})
        plan = "".join(f"{geometry.index((w, h))} {scale}\n" for w, h, scale in sizes)
        (out / "variants.txt").write_text(plan, encoding="ascii")
        tests = test_code(
            entry, [(w, h, 1.0) for w, h in geometry], runtime_scales=True
        )
    else:
        tests = test_code(entry, sizes)
    files[warm_host.CAPTURE] = tests.encode("utf8")
    for filename in ("Scenario.kt", "PreviewWorker.kt"):
        files[Path("src/test/java") / filename] = (
            TEMPLATE / (filename + ".in")
        ).read_bytes()
    if flow:
        (out / "scenario.json").write_bytes(journeys.encode(flow))
    host = warm_host.execute(
        TEMPLATE, files, env, gradle, log, len(sizes), mode, compile_host
    )
    if mode == "warm" and (out / "variants.txt").read_text("ascii") != plan:
        raise ValueError("Viewport settings changed during execution")
    if flow and (out / "scenario.json").read_bytes() != journeys.encode(flow):
        raise ValueError("Scenario changed during execution")
    shots = []
    for i, size in enumerate(sizes):
        key = f"preview-{i}"
        shot = capture(out, key, *size)
        if flow:
            shot["scenario"] = journeys.collect(out, key, flow, size, capture)
        shots.append(shot)
    result = {
        "renderer": "Robolectric 4.14.1 Android API 35, native graphics, Compose 1.7.8",
        "composable": entry,
        "density_dpi": 320,
        "locale": "en-US",
        "appearance": "light",
        "screens": shots,
        "host": host,
        "build_log": str(log),
        "seconds": round(time.monotonic() - start, 2),
        "sources": {str(p): hashlib.sha256(b).hexdigest() for p, b in sources.items()},
    }
    (out / "render.json").write_text(
        json.dumps(result, ensure_ascii=False, indent=2), encoding="utf8"
    )
    return result


def capture(out, key, w, h, scale):
    png, tree = out / f"{key}.png", out / f"{key}.txt"
    if not png.is_file() or not tree.is_file() or not tree.stat().st_size:
        raise ValueError(f"Render output missing. Log: {out / 'gradle.log'}")
    data = png.read_bytes()
    if (
        len(data) < 33
        or data[:8] != b"\x89PNG\r\n\x1a\n"
        or struct.unpack(">II", data[16:24]) != (2 * w, 2 * h)
    ):
        raise ValueError(f"Invalid PNG or dimensions: {png}")
    return {
        "png": str(png),
        "semantics": str(tree),
        "width_dp": w,
        "height_dp": h,
        "font_scale": scale,
        "width_px": 2 * w,
        "height_px": 2 * h,
        "sha256": hashlib.sha256(data).hexdigest(),
        "semantics_sha256": hashlib.sha256(tree.read_bytes()).hexdigest(),
    }
