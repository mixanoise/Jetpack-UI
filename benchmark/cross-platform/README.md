# Codex pilot

The only supported client is Codex. This is an execution kit, not measured model performance. No live comparative runs are recorded here.

## Freeze the experiment

1. Require a successful neutral starter build. Record Git commit, starter, skill, task and fixture hashes, JDK, SDK, Gradle, device image, density, font scale, evaluator and time/turn budget.
2. Record exact model ID, client version, reasoning mode, context limits, tool permissions, temperature (if available), network policy and working directory. Record unknowns rather than guessing.
3. Run six tasks (T01, T06, T11, T15, T22, T27) in Codex. Compare baseline (no skill) against native Jetpack-UI (full skill). Use fresh sessions, identical task prompts and starter snapshots.
4. Start Codex in the run root, not its android/ subdirectory. Confirm native discovery in the skill arm. In the baseline arm verify the absence of Jetpack-UI and any equivalent instructions, including global skills and memory.
5. Preserve activation evidence, code, logs, actual renders, test results and failures. Use an independent operator and blinded reviewer; do not give reviewers the private key or activation files. No hidden repairs.

## Prepare isolated bundles

From repository root, use distinct output directories outside the checkout:

```sh
python3 benchmark/cross-platform/prepare.py /tmp/jetpack-ui-codex \
  --client-version '<version>' \
  --model '<exact-model-id>' --environment '<device/sdk/budget>'
```

Each run receives its task, required fixtures and neutral starter for implementation
tasks. Only the skill arm receives a copy of the full skill, already placed under
`.agents/skills/jetpack-ui/`. The operator must enforce filesystem
isolation from sibling runs, the original checkout and private mapping; the
exporter does not enforce sandbox permissions, invoke models or run Android.
Do not give reviewers raw activation metadata. Copy completed reviewer JSON files
into plan/completed and use the existing scoring tool:

```sh
python3 benchmark/scripts/benchmark.py report \
  /tmp/jetpack-ui-codex/plan/private/key.json \
  /tmp/jetpack-ui-codex/plan/completed --out /tmp/jetpack-ui-codex-report.json
```

The pilot keeps the existing `cross-platform/prepare.py` path for compatibility.
The optional `--client codex` flag remains valid. The status stays `PREPARED_NOT_RUN` until actual runs are recorded.

See [installation](../../jetpack-ui/adapters/INSTALL.md) and the [protocol](../PROTOCOL.md).
Do not pool results from different environments or claim that client discovery proves Android compatibility.
