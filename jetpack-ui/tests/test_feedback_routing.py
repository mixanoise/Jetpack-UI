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
                self.assertEqual(roles.count("motion-designer"),1)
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
        self.assertNotIn("motion-designer",sum(dispatch.plan("audit")["phases"],[]))
        roles=sum(dispatch.plan("audit",motion=True,open_layout=False)["phases"],[])
        self.assertEqual(set(roles),{"motion-designer","visual-critic","accessibility-expert"})

    def test_cli_defaults_and_explicit_modes(self):
        for args,expected in [(("build",),True),(("design","--static"),False),
                              (("audit","--motion"),True),(("redesign","--static"),False)]:
            result=self.cli(*args)
            self.assertEqual(result.returncode,0,result.stderr)
            self.assertEqual("motion-designer" in sum(json.loads(result.stdout)["phases"],[]),expected)
        self.assertNotEqual(self.cli("build","--static","--motion").returncode,0)

    def test_roles_share_feedback_guidance(self):
        for key in dispatch.ROLES:
            self.assertIn("references/interaction-feedback.md",dispatch.instructions(key))
        for key in ("motion-designer","compose-engineer","accessibility-expert","visual-critic"):
            handoff=dispatch.handoff(key,"audit","f1","r1",["screen.kt"])
            self.assertIn("Never delegate",handoff)
            self.assertIn("NOT_RUN",handoff)
        self.assertEqual(dispatch.check(),[])
