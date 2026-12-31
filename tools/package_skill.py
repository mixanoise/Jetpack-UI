#!/usr/bin/env python3
"""Produce a deterministic local skill ZIP and SHA-256 file from reviewed source."""
import argparse
import hashlib
import json
import zipfile
from pathlib import Path

from manage_skill import ROOT, source_info, require

def package(source, destination):
    source, destination = Path(source), Path(destination)
    info = source_info(source)
    require(destination.is_dir(), "destination must exist")
    require(not destination.resolve().is_relative_to(source.resolve()), "output cannot be inside skill")
    archive = destination / ("jetpack-ui-v" + info["version"] + ".zip")
    checksum = archive.with_suffix(".zip.sha256")
    require(not archive.exists() and not checksum.exists(), "output already exists")
    with zipfile.ZipFile(archive, "x", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name, digest in sorted(info["files"].items()):
            data = (source / name).read_bytes()
            require(hashlib.sha256(data).hexdigest() == digest, "source changed during packaging")
            entry = zipfile.ZipInfo("jetpack-ui/" + name, (1980, 1, 1, 0, 0, 0))
            entry.create_system = 3
            entry.external_attr = 0o100644 << 16
            entry.compress_type = zipfile.ZIP_DEFLATED
            z.writestr(entry, data, compresslevel=9)
    with zipfile.ZipFile(archive) as z:
        require(z.testzip() is None, "archive integrity failure")
        require(set(z.namelist()) == {"jetpack-ui/" + p for p in info["files"]}, "archive inventory mismatch")
    digest = hashlib.sha256(archive.read_bytes()).hexdigest()
    with checksum.open("x", encoding="ascii") as out:
        out.write(digest + "  " + archive.name + "\n")
    return {"archive": str(archive), "sha256": digest, "files": len(info["files"]), "version": info["version"]}

if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("destination", type=Path)
    p.add_argument("--source", type=Path, default=ROOT / "jetpack-ui")
    a = p.parse_args()
    print(json.dumps(package(a.source, a.destination), indent=2))
