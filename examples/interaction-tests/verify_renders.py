"""Compare locally rendered Compose PNG files with the recorded Robolectric run."""
import hashlib
from pathlib import Path
import sys


def main():
    here = Path(__file__).resolve().parent
    app = here / "app"
    evidence = here.parents[1] / "docs/verification/interaction"
    expected = (evidence / "render-sha256.txt").read_text(encoding="utf-8").splitlines()
    failed = 0
    for row in expected:
        digest, name = row.split("  ", 1)
        path = app / name
        if not path.is_file():
            print("Missing", name)
        elif hashlib.sha256(path.read_bytes()).hexdigest() != digest:
            print("Changed", name)
        else:
            continue
        failed += 1
    print(f"{len(expected) - failed}/{len(expected)} PNGs match the recorded run.")
    for name, source in (("previous", "old"), ("film", "new")):
        actual = app / name / "index.csv"
        reference = evidence / "frames" / source / "index.csv"
        if not actual.is_file() or actual.read_text(encoding="utf-8") != reference.read_text(encoding="utf-8"):
            print("Missing or changed timeline", name)
            failed += 1
    if not expected or failed:
        return 1
    print("Both action timelines match.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
