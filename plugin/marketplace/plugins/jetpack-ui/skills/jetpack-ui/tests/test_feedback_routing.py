"""Feedback routing tests. Runtime behavior is exercised separately in a native host."""
from pathlib import Path
import json
import subprocess
import sys
import unittest

ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/"scripts"))
import agent_brief as dispatch


class FeedbackRouting(unittest.TestCase):
    def cli(self,*params):
        return subprocess.run([sys.executable,"-B",str(ROOT/"scripts/agent_brief.py"),
                               "plan",*params],capture_output=True,text=True)

    def test_interactive_default_order(self):
        for scope in ("design","build","redesign"):
            with self.subTest(scope=scope):
                plan=dispatch.plan(scope)
                roles=sum(plan["phases"],[])
                self.assertEqual(roles.count("motion-designer"),1 if scope=="design" else 2)
                review=plan["review_starts_at_phase"]-1
                self.assertIn("visual-critic",plan["phases"][review])
                if scope!="design":
                    self.assertIn("motion-designer",sum(plan["phases"][review:],[]))
                    self.assertIn("compose-engineer",sum(plan["phases"][:review],[]))
                self.assertLess(roles.index("motion-designer"),roles.index("visual-critic"))
                if scope!="design":
                    self.assertLess(roles.index("motion-designer"),roles.index("compose-engineer"))
                self.assertFalse(plan["spawned"])

    def test_still_contract_and_scope(self):
        for scope in ("design","build","redesign","audit"):
            self.assertNotIn("motion-designer",sum(dispatch.plan(scope,motion=False)["phases"],[]))
            for direct in ({"small":True},{"sequential":True}):
                self.assertEqual(dispatch.plan(scope,**direct)["phases"],[])
        self.assertFalse(dispatch.plan("build",open_layout=False)["phases"])

    def test_interaction_audit_has_no_author(self):
        default=dispatch.plan("audit")
        self.assertNotIn("motion-designer",sum(default["phases"],[]))
        self.assertNotIn("ux-architect",sum(default["phases"],[]))
        plan=dispatch.plan("audit",motion=True,open_layout=False)
        roles=sum(plan["phases"],[])
        self.assertEqual(set(roles),{"motion-designer","visual-critic","accessibility-expert","ux-architect"})
        self.assertTrue({"interaction","motion"}.issubset(plan["required_gates"]))

    def test_cli_defaults_and_explicit_modes(self):
        for args,expected in [(("build",),True),(("design","--static"),False),
                              (("audit","--motion"),True),(("redesign","--static"),False)]:
            result=self.cli(*args)
            self.assertEqual(result.returncode,0,result.stderr)
            self.assertEqual("motion-designer" in sum(json.loads(result.stdout)["phases"],[]),expected)
        default_audit=json.loads(self.cli("audit").stdout)
        self.assertNotIn("ux-architect",sum(default_audit["phases"],[]))
        interactive_audit=json.loads(self.cli("audit","--motion").stdout)
        self.assertIn("ux-architect",sum(interactive_audit["phases"],[]))
        self.assertTrue({"interaction","motion"}.issubset(interactive_audit["required_gates"]))
        self.assertNotEqual(self.cli("build","--static","--motion").returncode,0)

    def test_fixed_review_never_reassigns_the_writer(self):
        for scope in ("build","redesign"):
            for kwargs in (dict(review=True),dict(performance=True),dict(motion=True)):
                plan=dispatch.plan(scope,open_layout=False,**kwargs)
                self.assertEqual(plan["review_starts_at_phase"],1)
                self.assertNotIn("compose-engineer",sum(plan["phases"],[]))
                self.assertNotIn("ui-designer",sum(plan["phases"],[]))

    def test_one_planning_and_one_review_phase_for_a_live_redesign(self):
        for performance in (False,True):
            plan=dispatch.plan("redesign",performance=performance)
            self.assertTrue(all(1<=len(w)<=3 for w in plan["phases"]))
            i=plan["review_starts_at_phase"]-1
            before=sum(plan["phases"][:i],[])
            after=sum(plan["phases"][i:],[])
            self.assertEqual(before.count("motion-designer"),1)
            self.assertEqual(after.count("motion-designer"),1)
            self.assertNotIn("compose-engineer",after)
            self.assertEqual("performance-expert" in after,performance)

    def test_roles_share_feedback_guidance(self):
        for key in dispatch.ROLES:
            self.assertIn("references/interaction-feedback.md",dispatch.instructions(key))
        for key in ("motion-designer","compose-engineer","accessibility-expert","visual-critic"):
            handoff=dispatch.handoff(key,"audit","f1","r1",["screen.kt"])
            self.assertIn("Never delegate",handoff)
            self.assertIn("NOT_RUN",handoff)
        self.assertEqual(dispatch.check(),[])
