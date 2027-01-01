"""Hash checks for the opt-in evidence replay, with no Android dependency."""

import json
import tempfile
import unittest
from pathlib import Path

from fast_pair_qa import ARMS, frozen, hashes, sha, verify_existing


class EvidenceReplay(unittest.TestCase):
    def test_changed_inputs_and_results_are_rejected(self):
        with tempfile.TemporaryDirectory() as tmp:
            pair = Path(tmp)
            proof = pair / "proof"
            proof.mkdir()
            events = []
            for arm in ARMS:
                (pair / arm).mkdir()
                path = pair / arm / "ExpenseScreen.kt"
                path.write_text(arm)
                (proof / f"{arm}-final.kt").write_text(arm)
                events.append(
                    {"event": "freeze", "condition": arm, "sha256": sha(path)}
                )
            (proof / "events.jsonl").write_text("\n".join(map(json.dumps, events)))
            (pair / "host").mkdir()
            (pair / "host/build.gradle").write_text("host")
            (proof / "inputs.json").write_text(
                json.dumps({"host": hashes(pair / "host")})
            )
            (pair / "Capture.kt").write_text("test")
            out = pair / "output"
            out.mkdir()
            (out / "screen.png").write_bytes(b"original")
            reference = pair / "qa/plugin/captures"
            reference.mkdir(parents=True)
            (reference / "screen.png").write_bytes(b"original")
            receipt = out / "receipt.json"
            receipt.write_text(
                json.dumps(
                    {
                        "inputs": frozen(pair),
                        "outputs": hashes(out),
                        "results": {arm: {"test": "executed"} for arm in ARMS},
                    }
                )
            )
            self.assertEqual(verify_existing(receipt, frozen(pair)), 1)
            for name in (
                "plugin/ExpenseScreen.kt",
                "proof/skill-final.kt",
                "Capture.kt",
                "host/build.gradle",
                "output/screen.png",
                "qa/plugin/captures/screen.png",
            ):
                with self.subTest(name=name):
                    path = pair / name
                    original = path.read_bytes()
                    path.write_bytes(b"modified")
                    with self.assertRaises(ValueError):
                        verify_existing(receipt, frozen(pair))
                    path.write_bytes(original)
