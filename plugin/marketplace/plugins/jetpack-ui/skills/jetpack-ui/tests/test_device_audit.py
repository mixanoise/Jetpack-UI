"""Deterministic offline audit checks. These tests never connect to Android."""
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import agent_brief as roles
import device_frames as frames
import quality_runner
import validate_agent_run as ledger


def snapshot(total, late, rows, pid=47, epoch=300, name="example.app", inputs=True):
    keys = ["Flags", "IntendedVsync", "FrameCompleted", "FrameDeadline", "InputEventId"]
    content = [
        f"** Graphics info for pid {pid} [{name}] **",
        f"Stats since: {epoch}ns", f"Total frames rendered: {total}", f"Janky frames: {late} (10%)",
        "---PROFILEDATA---", ",".join(keys if inputs else keys[:-1]) + ",",
    ]
    content += [",".join(map(str, row if inputs else row[:-1])) + "," for row in rows]
    return "\n".join(content + ["---PROFILEDATA---", ""])


def frame(ms, cost=8, budget=16, action=0, flags=0):
    return [flags, ms*1000000, (ms+cost)*1000000, (ms+budget)*1000000, action]


class DeviceFrames(unittest.TestCase):
    def setUp(self):
        self.rows = [frame(10), frame(30)]
        self.first = snapshot(240, 7, self.rows)

    def test_summary_is_a_delta_and_keeps_first_outlier(self):
        batch = self.rows + [frame(50, 111, action=13)] + [frame(180+i*10) for i in range(40)]
        r = frames.compare(self.first, snapshot(281, 8, batch), package="example.app")
        self.assertEqual(r["android_counters"], {"frames":41, "janky":1})
        self.assertEqual(r["sample"]["p95_ms"], 8)
        self.assertEqual(r["first_window"]["max_ms"], 111)
        self.assertEqual(r["first_window"]["frames"], 13)
        self.assertFalse(r["performance_pass"])
        self.assertFalse(r["input_latency_verified"])
        self.assertNotIn("example.app", json.dumps(r))

    def test_deadline_is_per_frame(self):
        after = snapshot(242, 8, self.rows + [frame(40, 13, budget=8), frame(58, 20, budget=27)])
        self.assertEqual(frames.compare(self.first, after)["sample"]["after_deadline"], 1)

    def test_reject_unrelated_process_and_reset(self):
        for kwargs in (dict(pid=48), dict(name="other.app"), dict(epoch=301)):
            with self.assertRaises(ValueError):
                frames.compare(self.first, snapshot(240, 7, self.rows, **kwargs))
        with self.assertRaises(ValueError):
            frames.compare(self.first, self.first, package="another.package")
        with self.assertRaises(ValueError):
            frames.compare(self.first, snapshot(239, 7, self.rows))

    def test_reject_truncated_or_ambiguous_rows(self):
        for b in ("", self.first[:-16], self.first + self.first,
                  snapshot(240, 7, self.rows * 2), self.first.replace("FrameDeadline", "Other")):
            with self.assertRaises(ValueError):
                frames.compare(self.first, b)

    def test_idle_does_not_mean_an_animation_pass(self):
        self.assertEqual(frames.compare(self.first, self.first, idle=True)["status"], "OBSERVED")
        self.assertEqual(frames.compare(self.first, self.first)["status"], "CHECK_WINDOW")
        dirty = snapshot(241, 7, self.rows + [frame(98, action=-4)])
        self.assertIn("possible_input_during_idle", frames.compare(self.first, dirty, idle=True)["issues"])
        old = snapshot(241, 7, self.rows + [frame(98)], inputs=False)
        self.assertIn("idle_input_unknown", frames.compare(self.first, old, idle=True)["issues"])

    def test_sampling_gap_and_exclusions(self):
        b = snapshot(400, 7, [frame(56), frame(100, flags=1), frame(120)])
        r = frames.compare(self.first, b)
        self.assertEqual(r["status"], "CHECK_WINDOW")
        self.assertEqual(r["sample"]["frames"], 2)
        self.assertEqual(set(r["issues"]), {"excluded_frames", "counter_sample_difference", "no_overlap"})

    def test_unknown_completion_and_reversed_pair(self):
        row = frame(70)
        row[2] = 2**63-1
        self.assertIn("excluded_frames", frames.compare(self.first, snapshot(241, 7, self.rows+[row]))["issues"])
        with self.assertRaises(ValueError):
            frames.compare(self.first, snapshot(240, 7, self.rows[:1]))

    def test_cli_does_not_echo_private_lines(self):
        with tempfile.TemporaryDirectory() as folder:
            a, b = Path(folder)/"a.txt", Path(folder)/"b.txt"
            a.write_text(self.first, encoding="utf-16")
            b.write_text("private marker\n" + snapshot(241, 7, self.rows+[frame(93, action=16)]), encoding="utf-8-sig")
            r = subprocess.run([sys.executable, "-B", str(ROOT/"scripts/device_frames.py"), str(a), str(b),
                                "--idle"], capture_output=True, text=True)
            self.assertEqual(r.returncode, 2)
            self.assertNotIn("private marker", r.stdout + r.stderr)
            self.assertEqual(json.loads(r.stdout)["nonzero_input_ids"], 1)


def audit(gates):
    rows, final = [], []
    for gid, owner in gates:
        item = {"id":gid, "status":"PASS", "evidence":["fixture"]}
        final.append(item)
        rows.append({"task_id":"device", "role":owner, "snapshot":"a", "dna_fingerprint":None,
                     "actor":"parent", "gates":[item], "changed_files":[], "findings":[]})
    return {"version":"1.1", "task_id":"device", "scope":"audit", "execution_mode":"sequential",
            "review_snapshot":"a", "dna_fingerprint":None, "required_gates":[r["id"] for r in final],
            "reports":rows, "final_gates":final, "blockers":[]}


class DeviceRouting(unittest.TestCase):
    base = [("scope","orchestrator"), ("visual","visual-critic"), ("accessibility","accessibility-expert")]

    def test_phone_audit_owners_and_budget(self):
        p = roles.plan("audit", device=True, open_layout=False, performance=True)
        reviewers = sum(p["phases"], [])
        self.assertTrue(all(0 < len(phase) <= 3 for phase in p["phases"]))
        self.assertEqual(set(reviewers), {"visual-critic","ux-architect","accessibility-expert",
                                          "performance-expert","motion-designer"})
        self.assertFalse(p["device_access_granted_by_plan"])
        self.assertFalse(p["spawned"])
        self.assertEqual(p["device_operator"], "parent")
        for gate in p["required_gates"]:
            self.assertTrue(ledger.GATE_OWNERS[gate] & {"orchestrator",*reviewers})
        self.assertEqual(sum(roles.plan("audit",device=True,sequential=True)["phases"],[]), [])

    def test_static_device_review_stays_static(self):
        p = roles.plan("audit",device=True,motion=False)
        self.assertEqual(set(p["required_gates"]), {"scope","visual","accessibility"})
        self.assertEqual(set(sum(p["phases"], [])), {"visual-critic","accessibility-expert"})
        with self.assertRaises(ValueError):
            roles.plan("design",device=True)

    def test_handoffs_are_read_only(self):
        for role in roles.ROLES:
            s = roles.handoff(role,"audit","a","b",["d/"],device=True)
            self.assertIn("Only the parent operates the device",s)
            self.assertIn("Work read-only",s)
            self.assertIn("references/device-audit.md",s)
        with self.assertRaises(ValueError):
            roles.handoff("compose-engineer","audit","a","b",["d/"],["a.kt"],device=True)

    def test_required_gates_preserve_open_and_fixed_scope(self):
        for scope in ("design","build","redesign"):
            for open_layout in (True, False):
                p = roles.plan(scope,open_layout=open_layout)
                self.assertEqual("identity" in p["required_gates"],open_layout)
                if open_layout:
                    self.assertIn("visual",p["required_gates"])

    def test_gate_dropped_by_a_ledger_is_not_a_pass(self):
        run = audit(self.base)
        self.assertEqual(ledger.validate(run)["status"], "DECLARED_PASS")
        r = ledger.validate(run,expected_gates=roles.plan("audit",device=True,performance=True)["required_gates"])
        self.assertEqual(r["status"], "INCOMPLETE")
        self.assertEqual(r["missing_planned_gates"], ["interaction","motion","performance"])
        with self.assertRaises(ValueError):
            ledger.validate(run,expected_gates=["typo"])
        with self.assertRaises(ValueError):
            quality_runner.run(expected_gates=["motion"])

    def test_motion_requires_interaction_on_audit(self):
        checks = self.base + [("motion","motion-designer")]
        self.assertEqual(ledger.validate(audit(checks))["pending_required_gates"], ["interaction"])
        run = audit(checks + [("interaction","ux-architect")])
        self.assertEqual(ledger.validate(run)["status"],"DECLARED_PASS")
        run["final_gates"][-1]["status"] = "NOT_RUN"
        self.assertEqual(ledger.validate(run)["status"], "INCOMPLETE")

    def test_cli_orders_the_two_review_groups(self):
        r = subprocess.run([sys.executable,"-B",str(ROOT/"scripts/agent_brief.py"),"plan","audit",
                            "--fixed","--device","--performance"], capture_output=True,text=True)
        self.assertEqual(r.returncode,0)
        p=json.loads(r.stdout)
        self.assertEqual(p["review_starts_at_phase"],1)
        self.assertEqual(len(p["phases"]),2)
