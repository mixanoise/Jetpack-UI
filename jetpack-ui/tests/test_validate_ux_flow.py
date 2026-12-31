import copy
import importlib.util
import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('validate_ux_flow', ROOT/'scripts/validate_ux_flow.py')
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

class UXFlowTests(unittest.TestCase):
    def setUp(self):
        self.flow = json.loads((ROOT/'examples/ux-flow.json').read_text())
    def test_example(self):
        self.assertEqual(module.validate(self.flow), [])
    def test_unreachable(self):
        self.flow['states'].append({'id':'hidden','kind':'exit','description':'Hidden'})
        self.assertIn('Unreachable state: hidden', module.validate(self.flow))
    def test_trap(self):
        self.flow['transitions'] = [t for t in self.flow['transitions'] if t['from'] != 'saving']
        self.flow['transitions'].append({'from':'saving','event':'wait','to':'saving'})
        self.assertIn('No path to terminal: saving', module.validate(self.flow))
    def test_entry_no_success(self):
        self.flow['entries'].append('left')
        self.assertIn('Entry has no path to success: left', module.validate(self.flow))
    def test_unknown_target(self):
        self.flow['transitions'][0]['to']='unknown'
        self.assertTrue(any('Unknown transition endpoint' in e for e in module.validate(self.flow)))
    def test_duplicate_event(self):
        self.flow['transitions'].append(copy.deepcopy(self.flow['transitions'][0]))
        self.assertTrue(any('Duplicate state/event' in e for e in module.validate(self.flow)))
    def test_duplicate_state(self):
        self.flow['states'].append(copy.deepcopy(self.flow['states'][0]))
        self.assertTrue(any('Duplicate state' in e for e in module.validate(self.flow)))
    def test_terminal_outgoing(self):
        self.flow['transitions'].append({'from':'saved','event':'back','to':'profile'})
        self.assertIn('Terminal has outgoing transition: saved', module.validate(self.flow))
    def test_invalid_shape(self):
        for data in (None, [], {'schema_version':1}, dict(self.flow, states=[{'id':[]}]), dict(self.flow, entries=[{}]), dict(self.flow, schema_version=True)):
            with self.subTest(data=data):
                self.assertTrue(module.validate(data))
    def test_duplicate_json_field(self):
        with self.assertRaises(ValueError):
            json.loads('{"name":"a","name":"b"}', object_pairs_hook=module.unique_object)
