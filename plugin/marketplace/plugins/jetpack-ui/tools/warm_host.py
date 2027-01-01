"""Process-local offline Android test host. Reuse runtime, never captures."""

import atexit
import base64
import hashlib
import json
import os
import shutil
import subprocess
import tempfile
import threading
import time
from collections import OrderedDict
from pathlib import Path

LOCK = threading.Lock()
_SESSION = None
CAPTURE = Path("src/test/java/Capture.kt")
JAR_LIMIT = 8 * 1024 * 1024
REVISION_LIMIT = 3


def signature(template, gradle, env):
    jars = sorted(
        (Path(env["JETPACK_UI_HOST"]) / "sdks").glob(
            "android-all-instrumented-15-*.jar"
        )
    )
    jars.append(Path(env["ANDROID_HOME"]) / "platforms/android-35/android.jar")
    return (
        gradle,
        env["JAVA_HOME"],
        env["JETPACK_UI_HOST"],
        tuple((p, p.stat().st_size, p.stat().st_mtime_ns) for p in jars),
        tuple(
            (p, hashlib.sha256(p.read_bytes()).digest())
            for p in sorted(template.rglob("*"))
            if p.is_file()
        ),
    )


def sync(root, old, files):
    for name in old.keys() - files.keys():
        (root / name).unlink(missing_ok=True)
    for name, data in files.items():
        if old.get(name) != data:
            target = root / name
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(data)


def revision(files):
    # Frame both names and file digests. Include the generated entry and test code.
    digest = hashlib.sha256()
    for name, data in sorted(files.items()):
        digest.update(name.as_posix().encode("utf8") + b"\0")
        digest.update(hashlib.sha256(data).digest())
    return digest.hexdigest()


class Host:
    def __init__(self, template, identity):
        self.temp = tempfile.TemporaryDirectory(
            prefix="jui-", ignore_cleanup_errors=True
        )
        self.root = Path(self.temp.name)
        shutil.copytree(template, self.root, dirs_exist_ok=True)
        self.identity = identity
        self.proc = None
        self.files = {}
        self.runs = 0
        self.runtime = None
        self.payload = None
        self.revisions = OrderedDict()

    def stop(self):
        if self.proc is not None:
            proc, self.proc = self.proc, None
            try:
                proc.stdin.close()
                proc.wait(timeout=3)
            except (OSError, subprocess.TimeoutExpired):
                proc.kill()
                proc.wait(timeout=5)
        self.runs = 0

    def close(self):
        self.stop()
        self.temp.cleanup()

    def clear_revisions(self):
        for jar, _ in self.revisions.values():
            jar.unlink(missing_ok=True)
        self.revisions.clear()

    def prepare(self, files, env, gradle, log, compile_host):
        if self.files.get(CAPTURE) != files[CAPTURE]:
            self.stop()
            self.clear_revisions()

        key = revision(files)
        if key in self.revisions:
            jar, expected = self.revisions[key]
            if (
                jar.is_file()
                and jar.stat().st_size <= JAR_LIMIT
                and hashlib.sha256(jar.read_bytes()).digest() == expected
            ):
                self.revisions.move_to_end(key)
                self.payload = jar
                log.write_text(
                    "Reusing verified Kotlin classes. Running fresh JUnit tests.\n",
                    encoding="utf8",
                )
                return False
            self.revisions.pop(key)
            jar.unlink(missing_ok=True)

        # Keep self.files in sync with the Gradle tree, not the active JAR.
        sync(self.root, self.files, files)
        self.files = files
        (self.root / "runtime.json").unlink(missing_ok=True)
        compile_host(self.root, env, gradle, log, warm=True)
        cp = json.loads((self.root / "runtime.json").read_text("utf8"))
        payloads = [p for p in cp if "runtime_app_classes_jar" in Path(p).parts]
        if len(payloads) != 1 or not Path(payloads[0]).is_file():
            raise ValueError(f"Cannot isolate compiled preview classes. Log: {log}")
        # User classes never enter the parent loader. A fresh child opens the
        # rebuilt app jar for each viewport, even when the path is unchanged.
        cp.remove(payloads[0])
        runtime = (payloads[0], os.pathsep.join(Path(p).as_posix() for p in cp))
        if runtime != self.runtime:
            self.stop()
            self.clear_revisions()
            self.runtime = runtime
        # Gradle owns the mutable build output. Keep up to three immutable
        # app-only JARs in this process's private temporary project.
        compiled = Path(payloads[0])
        self.payload = compiled
        if compiled.stat().st_size <= JAR_LIMIT:
            data = compiled.read_bytes()
            jar = self.root / "revisions" / f"{key}.jar"
            jar.parent.mkdir(exist_ok=True)
            if len(self.revisions) >= REVISION_LIMIT:
                _, (old, _) = self.revisions.popitem(last=False)
                old.unlink(missing_ok=True)
            jar.write_bytes(data)
            self.revisions[key] = (jar, hashlib.sha256(data).digest())
            self.payload = jar
        return True

    def run(self, env, log, count):
        out = Path(env["JETPACK_UI_OUT"])
        status = out / ".worker-done"
        trace = self.root / "worker.log"
        mark = trace.stat().st_size if trace.exists() else 0
        if self.proc is None or self.proc.poll() is not None or self.runs >= 32:
            self.stop()
            _, paths = self.runtime
            (self.root / "worker.args").write_text(
                '-classpath "' + paths + '"\n', encoding="utf8"
            )
            java = (
                Path(env["JAVA_HOME"])
                / "bin"
                / ("java.exe" if os.name == "nt" else "java")
            )
            cmd = [
                str(java),
                "-ea",
                "-Xmx2g",
                # Short, bounded preview batches favour low JIT startup cost.
                "-XX:TieredStopAtLevel=1",
                "-Dfile.encoding=UTF-8",
                "-Drobolectric.offline=true",
                "-Drobolectric.dependency.dir="
                + str(Path(env["JETPACK_UI_HOST"]) / "sdks"),
                "@worker.args",
                "jetpack.preview.host.PreviewWorker",
            ]
            with trace.open("ab") as stream:
                self.proc = subprocess.Popen(
                    cmd,
                    cwd=self.root,
                    env={k: v for k, v in env.items() if k != "JETPACK_UI_OUT"},
                    stdin=subprocess.PIPE,
                    stdout=stream,
                    stderr=subprocess.STDOUT,
                )
        try:
            fields = (
                base64.b64encode(str(path).encode("utf8"))
                for path in (out, self.payload)
            )
            self.proc.stdin.write(b" ".join(fields) + b"\n")
            self.proc.stdin.flush()
            deadline = time.monotonic() + 120
            while not status.is_file():
                if self.proc.poll() is not None:
                    raise ValueError(f"Android host exited. Log: {log}")
                if time.monotonic() >= deadline:
                    raise ValueError(f"JUnit exceeded 120 s. Log: {log}")
                time.sleep(0.025)
            if status.read_text("utf8") != f"pass {count}":
                raise ValueError(f"Android capture failed. Log: {log}")
            status.unlink()
            self.runs += 1
            return self.runs > 1
        finally:
            with trace.open("rb") as src, log.open("ab") as dest:
                src.seek(mark)
                shutil.copyfileobj(src, dest)


def shutdown():
    global _SESSION
    if _SESSION is not None:
        session, _SESSION = _SESSION, None
        session.close()


atexit.register(shutdown)


def execute(template, files, env, gradle, log, count, mode, compile_host):
    global _SESSION
    with LOCK:
        started = time.monotonic()
        info = {
            "mode": mode,
            "reused": False,
            "project_reused": False,
            "compiled": True,
        }
        if mode == "cold":
            with tempfile.TemporaryDirectory(
                prefix="jui-", ignore_cleanup_errors=True
            ) as tmp:
                root = Path(tmp)
                shutil.copytree(template, root, dirs_exist_ok=True)
                sync(root, {}, files)
                compile_host(root, env, gradle, log)
            info["gradle_including_tests_s"] = round(time.monotonic() - started, 3)
            return info
        if mode != "warm":
            raise ValueError("host_mode must be warm or cold")
        identity = signature(template, gradle, env)
        if _SESSION and _SESSION.identity != identity:
            shutdown()
        info["project_reused"] = _SESSION is not None
        try:
            if _SESSION is None:
                _SESSION = Host(template, identity)
            info["compiled"] = _SESSION.prepare(files, env, gradle, log, compile_host)
            prepared = time.monotonic()
            info["prepare_s"] = round(prepared - started, 3)
            info["reused"] = _SESSION.run(env, log, count)
            info["junit_s"] = round(time.monotonic() - prepared, 3)
            return info
        except BaseException:
            # Never trust a partially compiled tree or an interrupted worker.
            shutdown()
            raise
