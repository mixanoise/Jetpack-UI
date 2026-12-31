# Contributing

Jetpack-UI is an Agent Skill plus local Python tools, Design Lab and a
benchmark kit. Keep Material 2/3 out of delivered UI examples and test apps.

1. Open a focused change against `main`.
2. Run the Python suites from the repository root:

```bash
python -m unittest discover -s jetpack-ui/tests -p "test_*.py"
python -m unittest discover -s tools/tests -p "test_*.py"
python -m unittest discover -s benchmark/tests -p "test_*.py"
python -m unittest discover -s benchmark/cross-platform -p "test_*.py"
python jetpack-ui/scripts/find_patterns.py --check
```

3. For Android changes, use the Gradle Wrapper in `design-lab/` or
   `benchmark/starter/` and keep `verifyMaterialFree` intact.
4. Do not claim client discovery, device accessibility, visual baselines or
   benchmark uplift without recorded evidence.

See [RELEASE.md](RELEASE.md) and [benchmark/PROTOCOL.md](benchmark/PROTOCOL.md).
