"""Run the trusted 0.4-style frozen pair without touching its original files.

One Gradle invocation, two independent Android projects and two unchanged
Capture.kt tests. --verify-existing checks evidence only, without running
Gradle or claiming anything about a new runtime environment.
"""

import argparse
import hashlib
import json
import os
import shutil
import subprocess
import tempfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ARMS = ("plugin", "skill")


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def hashes(folder):
    return {
        f.relative_to(folder).as_posix(): sha(f)
        for f in sorted(folder.rglob("*"))
        if f.is_file() and f != folder / "receipt.json"
    }


def frozen(pair):
    proof = pair / "proof"
    events = [json.loads(s) for s in (proof / "events.jsonl").read_text().splitlines()]
    host = hashes(pair / "host")
    if host != json.loads((proof / "inputs.json").read_text(encoding="utf8"))["host"]:
        raise ValueError("Host differs from the frozen experiment")
    inputs = {"Capture.kt": sha(pair / "Capture.kt"), "host": host}
    for arm in ARMS:
        recorded = [
            e["sha256"]
            for e in events
            if e["condition"] == arm and e["event"] == "freeze"
        ]
        if recorded != [sha(proof / f"{arm}-final.kt")] or recorded != [
            sha(pair / arm / "ExpenseScreen.kt")
        ]:
            raise ValueError(f"Frozen inputs do not match for {arm}")
        inputs[arm] = recorded[0]
        reference = pair / "qa" / arm / "captures"
        if reference.is_dir():
            inputs[f"{arm}_reference"] = hashes(reference)
    return inputs


def gradle_command():
    home = Path(os.getenv("GRADLE_USER_HOME", Path.home() / ".gradle"))
    name = "gradle.bat" if os.name == "nt" else "gradle"
    return next(
        (home / "wrapper/dists/gradle-8.11.1-bin").glob(f"*/gradle-8.11.1/bin/{name}")
    )


def prepare(pair, project, android, inputs):
    host = pair / "host"
    proof = pair / "proof"
    if not all((android / d).is_dir() for d in ("maven", "sdks")):
        raise ValueError("Expected the offline Android maven and sdks directories")
    artifacts = android.as_posix().replace("'", "\\'")
    settings = (host / "settings.gradle").read_text(encoding="utf8")
    settings = settings.replace("uri('maven')", f"uri('{artifacts}/maven')")
    (project / "settings.gradle").write_text(
        settings + "\ninclude ':plugin', ':skill'\n", encoding="utf8"
    )
    shutil.copy2(host / "gradle.properties", project)
    build = (host / "build.gradle").read_text(encoding="utf8")
    build = build.replace("file('sdks')", f"file('{artifacts}/sdks')")
    marker = "outputs.upToDateWhen { false }"
    if build.count(marker) != 1:
        raise ValueError("Unexpected host test configuration")
    # Gradle may reuse compilation outputs, never the test itself.
    build = build.replace(
        marker,
        marker + "\n   outputs.doNotCacheIf('Fresh captures') { true }",
    )
    for arm in ARMS:
        module = project / arm
        shutil.copytree(host / "src", module / "src")
        (module / "build.gradle").write_text(build, encoding="utf8")
        capture = module / "src/test/java/trial/host/Capture.kt"
        capture.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(pair / "Capture.kt", capture)
        source = module / "src/main/java/ExpenseScreen.kt"
        shutil.copy2(proof / f"{arm}-final.kt", source)
        if sha(source) != inputs[arm] or sha(capture) != inputs["Capture.kt"]:
            raise ValueError(f"Frozen inputs do not match for {arm}")


def collect(pair, project, output, arm, apk):
    module = project / arm
    result = output / arm
    xml = module / "build/test-results/testDebugUnitTest/TEST-trial.host.Capture.xml"
    suite = ET.parse(xml).getroot()
    if any(suite.get(x) != "0" for x in ("failures", "errors", "skipped")) or not (
        suite.findall("testcase[@name='checkScreen']")
    ):
        raise RuntimeError(f"Missing or failed Capture.checkScreen for {arm}")
    log = (output / "build.log").read_text(encoding="utf8", errors="replace")
    if f"> Task :{arm}:testDebugUnitTest" not in log.splitlines():
        raise RuntimeError(f"Missing fresh test execution for {arm}")
    shutil.copytree(module / "captures", result)
    outputs = {f.name: sha(f) for f in result.iterdir() if f.is_file()}
    for name in ("screen.png", "large.png", "return.png", "detail.txt", "back.txt"):
        if name not in outputs:
            raise RuntimeError(f"Missing {arm}/{name}")
    reference = pair / "qa" / arm / "captures"
    if reference.is_dir():
        expected = {f.name: sha(f) for f in reference.iterdir() if f.is_file()}
        different = [
            k
            for k in expected.keys() | outputs.keys()
            if expected.get(k) != outputs.get(k)
        ]
        if different:
            raise RuntimeError(f"{arm} reference mismatch: {sorted(different)}")
    shutil.copy2(xml, result)
    if apk:
        (app,) = (module / "build/outputs/apk/debug").glob("*.apk")
        shutil.copy2(app, result / f"{arm}-debug.apk")
    return {
        "test": "executed",
        "reference_matches": len(outputs) if reference.is_dir() else None,
        "png": len([n for n in outputs if n.endswith(".png")]),
    }


def verify_existing(receipt, inputs):
    saved = json.loads(receipt.read_text(encoding="utf8"))
    if saved.get("inputs") != inputs or saved.get("outputs") != hashes(receipt.parent):
        raise ValueError("Inputs or recorded files changed; run the pair again")
    for arm in ARMS:
        if saved["results"][arm]["test"] != "executed":
            raise ValueError(f"No fresh test evidence for {arm}")
    return len(saved["outputs"])


def run(args):
    start = time.perf_counter()
    pair = args.pair.resolve()
    inputs = frozen(pair)
    if args.verify_existing:
        size = verify_existing(args.verify_existing.resolve(), inputs)
        print(
            f"Verified {size} saved files in {time.perf_counter() - start:.3f}s. No tests executed."
        )
        return
    android = (args.android or pair.parent / "one-run/android").resolve()
    if os.name == "nt":
        local = Path(os.environ["LOCALAPPDATA"])
        os.environ.setdefault("JAVA_HOME", str(local / "jdk-17"))
        os.environ.setdefault("ANDROID_HOME", str(local / "Android/Sdk"))
    out = args.output.resolve()
    out.mkdir(parents=True, exist_ok=True)
    dest = Path(tempfile.mkdtemp(prefix="pair-", dir=out))
    print(dest, flush=True)
    with tempfile.TemporaryDirectory(prefix="pair-gradle-") as tmp:
        project = Path(tmp)
        prepare(pair, project, android, inputs)
        command = [
            str(gradle_command()),
            "--offline",
            "--build-cache",
            "--console=plain",
            "--parallel",
            "--max-workers=2",
            "--continue",
            "testDebugUnitTest",
            "deps",
        ]
        if args.apk:
            command.append("assembleDebug")
        with (dest / "build.log").open("wb") as log:
            subprocess.run(
                command,
                cwd=project,
                stdin=subprocess.DEVNULL,
                stdout=log,
                stderr=subprocess.STDOUT,
                timeout=600,
                check=True,
            )
        results = {arm: collect(pair, project, dest, arm, args.apk) for arm in ARMS}
    receipt = {
        "seconds": round(time.perf_counter() - start, 2),
        "command": command,
        "inputs": inputs,
        "results": results,
        "outputs": hashes(dest),
    }
    (dest / "receipt.json").write_text(json.dumps(receipt, indent=2), encoding="utf8")
    print(receipt["seconds"], {arm: v["test"] for arm, v in results.items()})


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("pair", type=Path)
    parser.add_argument(
        "--output", type=Path, default=Path("evidence/p2-patch/qa-speed")
    )
    parser.add_argument("--android", type=Path, help="Offline maven and sdks directory")
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--apk", action="store_true", help="Also assemble both APKs")
    mode.add_argument(
        "--verify-existing",
        type=Path,
        metavar="RECEIPT",
        help="Verify saved files only",
    )
    run(parser.parse_args())
