"""Regression cases from the Codex role, Android examples and tooling audit."""
import copy
import json
import struct
import subprocess
import sys
import tempfile
import unittest
import zlib
from pathlib import Path
from unittest.mock import patch

ROOT=Path(__file__).resolve().parents[1]
EX=ROOT/"examples"
sys.path.insert(0,str(ROOT/"scripts"))
import agent_brief as dispatch
import check_material_free as guard
import design_dna as dna
import generate_theme as theme
import quality_runner as runner
import product_options as product
import strict_json
import ui_tools
import validate_agent_run as ledger
import validate_art_direction as art
import validate_reference as reference
import validate_visual_audit as visual


def example(name):
    return strict_json.load(EX/(name+".json"))


def invoke(script,*args):
    return subprocess.run([sys.executable,"-B","-X","utf8",str(ROOT/"scripts"/(script+".py")),*map(str,args)],
                          cwd=ROOT,capture_output=True,text=True,encoding="utf-8",timeout=30)


class DispatchTests(unittest.TestCase):
    def test_role_sources_stay_in_sync(self):
        self.assertEqual(dispatch.check(),[])
        for role in dispatch.ROLES:
            self.assertIn("Never delegate",dispatch.instructions(role))
            self.assertIn("Do not self-approve",dispatch.instructions(role))

    def test_build_orders_phases_without_claiming_execution(self):
        p=dispatch.plan("build",motion=True,performance=True)
        self.assertFalse(p["spawned"])
        self.assertEqual(p["phases"],[["art-director","ux-architect"],["ui-designer"],
                                      ["motion-designer"],["compose-engineer"],
                                      ["visual-critic","accessibility-expert","performance-expert"],
                                      ["motion-designer"]])
        self.assertEqual(p["review_starts_at_phase"],5)

    def test_design_only_never_assigns_writer(self):
        self.assertNotIn("compose-engineer",sum(dispatch.plan("design")["phases"],[]))

    def test_audit_review_is_read_only_even_when_layout_is_fixed(self):
        p=dispatch.plan("audit",open_layout=False,performance=True,motion=True)
        self.assertEqual(set(sum(p["phases"],[])),{"visual-critic","accessibility-expert","performance-expert","motion-designer","ux-architect"})
        self.assertTrue(all(len(wave)<=3 for wave in p["phases"]))

    def test_small_and_locked_changes_skip_concepts(self):
        self.assertFalse(dispatch.plan("redesign",small=True)["phases"])
        self.assertFalse(dispatch.plan("build",open_layout=False)["phases"])

    def test_no_agents_disclosure(self):
        self.assertEqual(dispatch.plan("audit",sequential=True)["review"],"sequential")
        p=invoke("agent_brief","plan","build","--sequential")
        self.assertEqual(json.loads(p.stdout)["phases"],[])

    def test_explicit_writer(self):
        txt=dispatch.handoff("compose-engineer","build","cart","s1",["accepted.md"],["app/Cart.kt"])
        self.assertIn("Authorized writes - app/Cart.kt",txt)
        for role in dispatch.ROLES:
            if role!="compose-engineer":
                self.assertRaises(ValueError,dispatch.handoff,role,"build","cart","s1",["a"],["a.kt"])
        self.assertRaises(ValueError,dispatch.handoff,"compose-engineer","audit","cart","s1",["a"],["a.kt"])

    def test_writes_must_name_specific_files(self):
        for path in ("*.kt","..\\a.kt","../a.kt",".","app/","app\\","/","C:\\","\n"):
            with self.subTest(path=path):
                self.assertRaises(ValueError,dispatch.handoff,"compose-engineer","build","x","s1",["brief"],[path])

    def test_snapshot_and_inputs_required(self):
        for sig,inputs in (("",["brief"]),("s",[]),("s",[" "])):
            self.assertRaises(ValueError,dispatch.handoff,"visual-critic","audit","x",sig,inputs)

    def tracked(self):
        run=example("agent-run")
        run.update(version="1.1",execution_mode="native")
        for report in run["reports"]:
            report["actor"]="workers/"+report["role"]
        return run

    def test_tracked_reports_never_authenticate_agents(self):
        result=ledger.validate(self.tracked())
        self.assertEqual(len(result["declared_delegates"]),3)
        self.assertFalse(result["independent_review_verified"])
        self.assertFalse(result["release_approved"])

    def test_false_independence(self):
        for actor in ("parent","agent"," "):
            run=self.tracked()
            for row in run["reports"]:
                row["actor"]=actor
            self.assertRaises(ValueError,ledger.validate,run)
        run=example("agent-run")
        run["execution_mode"]="native"
        self.assertRaises(ValueError,ledger.validate,run)

    def test_mixed_mode(self):
        run=self.tracked()
        run["reports"][0]["actor"]="parent"
        self.assertRaises(ValueError,ledger.validate,run)
        run["execution_mode"]="mixed"
        self.assertEqual(ledger.validate(run)["execution_mode"],"mixed")

    def test_eligible_owner_and_incomplete_peer(self):
        run=self.tracked()
        report=next(r for r in run["reports"] if r["role"]=="performance-expert")
        gate=next(g for g in report["gates"] if g["id"]=="material_free")
        gate.update(status="PASS",evidence=["synthetic fixture"])
        final=next(g for g in run["final_gates"] if g["id"]=="material_free")
        final.update(gate)
        self.assertEqual(ledger.validate(run)["status"],"INCOMPLETE")
        other=copy.deepcopy(report)
        other.update(role="compose-engineer",actor="workers/engineer",
                     gates=[{"id":"material_free","status":"NOT_RUN","evidence":[]}])
        run["reports"].append(other)
        self.assertRaises(ValueError,ledger.validate,run)

    def test_incomplete_is_not_a_successful_gate(self):
        for cmd,name in (("validate_agent_run","agent-run"),("validate_visual_audit","visual-audit")):
            result=invoke(cmd,EX/(name+".json"))
            self.assertEqual(result.returncode,2,result.stderr)
            self.assertIn("INCOMPLETE",result.stdout)
        self.assertEqual(invoke("validate_visual_audit",EX/"visual-audit.json","--structure-only").returncode,0)

    def test_ledger_stays_separate_from_independence(self):
        with patch.object(runner,"CHECKS",[]):
            result=runner.run(ledger=EX/"agent-run.json")
        self.assertEqual(result["checks"][0]["status"],"INCOMPLETE")
        self.assertEqual(result["status"],"INCOMPLETE")
        self.assertFalse(result["independent_review_verified"])
        self.assertFalse(result["evidence_authenticated"])

    def test_multiline_and_scalar_paths_rejected(self):
        for items in [["a.md\nextra"],"file.md"]:
            self.assertRaises(ValueError,dispatch.handoff,"art-director","build","t","s1",items)

    def test_visual_capture_context(self):
        r=example("visual-audit")
        r["context"].update(density="440dpi",insets="none",keyboard="hidden",revision="fixture")
        visual.summarize(r)
        r["context"]["unrecognized"]="x"
        self.assertRaises(ValueError,visual.summarize,r)
        for k in visual.EXTRA_CONTEXT:r["context"].pop(k,None)
        r["context"].pop("unrecognized")
        visual.summarize(r)


class ProductTests(unittest.TestCase):
    def test_jobs_do_not_imply_commerce_or_calendar(self):
        p=product.options(["choose","configure","schedule"])
        self.assertFalse({"CMP-057","CMP-017","LAY-048","CMP-043"} & set(p["patterns"]))

    def test_read_only_data(self):
        p=product.options(["monitor","review"],["series","compare","goal"],True)
        self.assertTrue({"DAT-004","DAT-030","DAT-020","DAT-027"} <= set(p["patterns"]))
        self.assertFalse({"INT-007","INT-005"} & set(p["patterns"]))
        self.assertRaises(ValueError,product.options,["edit"],[],True)

    def test_price_photo_and_filters_are_conditional(self):
        p=product.options(["choose"],["photo","price","filter"])
        self.assertTrue({"CMP-057","INT-018","CMP-043"} <= set(p["patterns"]))
        self.assertTrue(all(r["compact"] for r in p["decisions"]["choose"]))
        self.assertGreater(len(p["decisions"]["choose"]),2)

    def test_full_library_paths_resolve_with_no_stale_records(self):
        for job in product.TASKS:
            output=product.options([job],list(product.FACTS))
            rows=output["decisions"][job]
            self.assertEqual(len(rows),len({row["candidates"][0] for row in rows}))
            for row in rows:
                self.assertTrue(all(output["patterns"][k]["verify"] for k in row["candidates"]))

    def test_unused_facts_are_reported(self):
        self.assertEqual(product.options(["read"],["goal"])["unused_facts"],["goal"])

    def test_identity_supports_distinct_screens(self):
        profile,screen,contract,tokens=map(example,["DESIGN-DNA","screen-identity","art-direction-contract","design-tokens"])
        profile["approval"]="approved"
        self.assertNotIn("recent transactions third",profile["decisions"]["composition"]["decision"])
        screen.update(screen_id="transaction-detail",patterns=[])
        self.assertEqual(dna.compare(profile,screen,contract,tokens)["status"],"MATCH")
        screen["token_overrides"][profile["locked_roles"][0]]="a new value"
        self.assertEqual(dna.compare(profile,screen,contract,tokens)["status"],"CONFLICT")

    def test_registry_range(self):
        data=example("DESIGN-DNA")
        data["revision"]=100000000
        self.assertRaises(ValueError,dna.validate,data,example("art-direction-contract"),example("design-tokens"))

    def test_draft_comparison_exit(self):
        run=invoke("design_dna","compare",EX/"DESIGN-DNA.json",EX/"screen-identity.json",
                   "--art",EX/"art-direction-contract.json","--tokens",EX/"design-tokens.json")
        self.assertEqual(run.returncode,2,run.stderr)
        self.assertEqual(json.loads(run.stdout)["status"],"REVIEW_REQUIRED")

    def test_catalog_snapshot_does_not_leak(self):
        with patch.object(art,"load_catalog",wraps=art.load_catalog) as load:
            with art.library_snapshot():
                for _ in range(5):
                    dna.compare(example("DESIGN-DNA"),example("screen-identity"),example("art-direction-contract"),example("design-tokens"))
            self.assertEqual(load.call_count,1)
            art.pattern_ids()
            self.assertEqual(load.call_count,2)


class InputTests(unittest.TestCase):
    def setUp(self):
        holder=tempfile.TemporaryDirectory()
        self.addCleanup(holder.cleanup)
        self.root=Path(holder.name)
        self.file=self.root/"input.json"
        self.kt=self.root/"Ui.kt"
        self.kt.write_text("fun Screen() = Unit",encoding="utf-8")

    def test_strict_numbers_and_keys(self):
        for text in ['{"x":1,"x":2}','{"x":1e350}','{"x":NaN}',"[Infinity]","[-Infinity]"]:
            self.file.write_text(text,encoding="utf-8")
            self.assertRaises(ValueError,strict_json.load,self.file)

    def test_duplicate_contract_and_bounds(self):
        for name,data in (("validate_art_direction",'{"scope":"bad",'+(EX/"art-direction-contract.json").read_text(encoding="utf-8")[1:]),
                          ("preview_bounds",'{"width":2,"width":3,"height":2,"children":[]}')):
            self.file.write_text(data,encoding="utf-8")
            r=invoke(name,self.file)
            self.assertNotEqual(r.returncode,0)
            self.assertIn("Duplicate",r.stderr)
            self.assertNotIn("Traceback",r.stderr)

    def test_generator_protects_names_and_overflow(self):
        data=example("design-tokens")
        data["spacing"]["touchTarget"]=10**350
        self.assertRaises(ValueError,theme.validate,data)
        for pkg in ("androidx.compose.material3","com.google.android.material.theme"):
            data=example("design-tokens")
            data["package"]=pkg
            self.assertRaises(ValueError,theme.validate,data)
            self.assertRaises(ValueError,ui_tools.identifiers,pkg,"Demo","org.test")

    def test_real_surface_contrast(self):
        for role in ("primary","error","outline"):
            data=example("design-tokens")
            c=data["colors"]["light"]
            c[role]=c["surface"]
            if role!="outline":c["on"+role.title()]=c["onSurface"]
            self.assertRaisesRegex(ValueError,role,theme.validate,data)

    def test_gradle_ansi_and_malformed_branch(self):
        self.file.write_text("\x1b[31m+--- org.demo:lib:1.2\x1b[0m\n",encoding="utf-8")
        self.assertEqual(guard.scan(self.root,[self.file])["status"],"clean_in_scanned_scope")
        for bad in ("+--- garbage", "+--- org.demo:lib", "+--- FAILED", "+--- :"):
            self.file.write_text("+--- org.demo:lib:1.2\n"+bad,encoding="utf-8")
            self.assertEqual(guard.scan(self.root,[self.file])["status"],"incomplete")

    def test_exclusion_only(self):
        gradle=self.root/"build.gradle.kts"
        line='exclude(group = "androidx.compose.material3")'
        gradle.write_text(line,encoding="utf-8")
        self.assertFalse(guard.scan(self.root)["findings"])
        gradle.write_text(line+'; implementation("androidx.compose.material3:material3:1")',encoding="utf-8")
        self.assertTrue(guard.scan(self.root)["findings"])

    def test_backticks_and_spacing(self):
        for line in ("import androidx . compose . material3 . Button",
                     "import androidx.\x60compose\x60.\x60material\x60.Button",
                     "import com.google.android.material.button.MaterialButton"):
            self.kt.write_text(line,encoding="utf-8")
            self.assertTrue(guard.scan(self.root)["findings"])
            self.assertEqual(ui_tools.lint(self.root)["status"],"FAIL")
        self.kt.write_text("import androidx.compose.materiality.View",encoding="utf-8")
        self.assertFalse(guard.scan(self.root)["findings"])

    def test_xml(self):
        (self.root/"view.xml").write_text('<com.google.android.material.button.MaterialButton />',encoding="utf-8")
        self.assertTrue(guard.scan(self.root)["findings"])

    def test_coroutine_lambda(self):
        self.kt.write_text("fun foo() { runBlocking { work() } }",encoding="utf-8")
        self.assertEqual(ui_tools.lint(self.root)["findings"][0]["rule"],"BLOCKING_CALL")

    def test_16_bit_png_is_not_silently_normalized(self):
        try: import PIL
        except ImportError: self.skipTest("Pillow not installed")
        from compare_reference_images import compare
        def chunk(tag,data):
            return struct.pack(">I",len(data))+tag+data+struct.pack(">I",zlib.crc32(tag+data))
        path=self.root/"sample.png"
        path.write_bytes(b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">IIBBBBB",1,1,16,2,0,0,0))+
                         chunk(b"IDAT",zlib.compress(b"\0\0\0\0\0\0\0"))+chunk(b"IEND",b""))
        self.assertRaises(ValueError,ui_tools.palette,path)
        self.assertRaises(ValueError,compare,path,path)
