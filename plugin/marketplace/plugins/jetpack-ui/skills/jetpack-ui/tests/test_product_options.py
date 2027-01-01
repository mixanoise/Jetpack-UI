import json
import subprocess
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

class ProductOptions(unittest.TestCase):
    def call(self,*args):
        return subprocess.run([sys.executable,"-B",str(ROOT/"scripts/product_options.py"),*args],
                              capture_output=True,text=True,encoding="utf-8")

    def test_jobs_offer_distinct_mechanics_from_catalogue(self):
        jobs = "choose configure triage schedule monitor control review read edit".split()
        run = self.call(*jobs)
        self.assertEqual(run.returncode,0,run.stderr)
        data=json.loads(run.stdout)
        catalog={row["id"]:row for file in (ROOT/"patterns").glob("*.json")
                 for row in json.loads(file.read_text(encoding="utf-8")) if isinstance(row,dict) and "id" in row}
        self.assertEqual(set(data["decisions"]),set(jobs))
        for job in jobs:
            paths=data["decisions"][job]
            self.assertGreaterEqual(len(paths),2)
            layouts=[]
            for choice in paths:
                ids=choice["candidates"]
                layouts.append(next(k for k in ids if k.startswith("LAY-")))
                self.assertTrue(any(k.startswith(("CMP-","INT-","DAT-")) for k in ids))
                for key in ids:
                    for field in ("title","recipe","avoid","verify"):
                        self.assertEqual(data["patterns"][key][field],catalog[key][field])
            self.assertEqual(len(set(layouts)),len(layouts))

    def test_selection_is_reproducible_and_limited(self):
        a=self.call("schedule","schedule")
        b=self.call("schedule")
        self.assertEqual(a.returncode,0,a.stderr)
        self.assertEqual(a.stdout,b.stdout)
        payload=json.loads(a.stdout)
        self.assertEqual(list(payload["decisions"]),["schedule"])
        self.assertEqual(set(payload["patterns"]),{k for alt in payload["decisions"]["schedule"] for k in alt["candidates"]})

    def test_invalid_arguments(self):
        for args in [(),("unregistered",)]:
            run=self.call(*args)
            self.assertNotEqual(run.returncode,0)
            self.assertNotIn("Traceback",run.stderr)
