# Claude Code and Codex pilot

Only Claude Code and Codex are supported. This is an execution kit, not measured model performance. No live comparative runs are recorded here.

## Freeze the experiment

1. Require a successful neutral starter build. Record Git commit, starter, skill, task and fixture hashes, JDK, SDK, Gradle, device image, density, font scale, evaluator and time/turn budget.
2. Record exact model ID, client version, reasoning mode, context limits, tool permissions, temperature (if available), network policy and working directory. Record unknowns rather than guessing.
3. Run six tasks (T01, T06, T11, T15, T22, T27) separately for each client. Compare baseline (no skill) against native Jetpack-UI (full skill). Use fresh sessions, identical task prompts and starter snapshots.
4. Start the client in the run root, not its android/ subdirectory. Confirm native discovery in the skill arm. In the baseline arm verify the absence of Jetpack-UI and any equivalent instructions, including global skills and memory.
5. Preserve activation evidence, code, logs, actual renders, test results and failures. Use an independent operator and blinded reviewer; do not give reviewers the private key or activation files. No hidden repairs.

## Prepare isolated bundles

From repository root, use distinct output directories outside the checkout:

```sh
python3 benchmark/cross-platform/prepare.py /tmp/jetpack-ui-codex \
  --client codex --client-version '<version>' \
  --model '<exact-model-id>' --environment '<device/sdk/budget>'
python3 benchmark/cross-platform/prepare.py /tmp/jetpack-ui-claude \
  --client claude-code --client-version '<version>' \
  --model '<exact-model-id>' --environment '<device/sdk/budget>'
```

Each run receives its task, required fixtures and neutral starter for implementation
tasks. Only the skill arm receives a copy of the full skill, already placed under
the selected client's native discovery path. The operator must enforce filesystem
isolation from sibling runs, the original checkout and private mapping; the
exporter does not enforce sandbox permissions, invoke models or run Android.
Do not give reviewers raw activation metadata. Copy completed reviewer JSON files
into plan/completed and use the existing scoring tool:

```sh
python3 benchmark/scripts/benchmark.py report \
  /tmp/jetpack-ui-codex/plan/private/key.json \
  /tmp/jetpack-ui-codex/plan/completed --out /tmp/jetpack-ui-codex-report.json
```

Repeat separately for Claude Code. No universal-prompt arm is supported.

## Supported targets

| Client | Native path relative to run root | Live tests |
|---|---|---|
| Claude Code | .claude/skills/jetpack-ui | NOT_RUN |
| Codex | .agents/skills/jetpack-ui | NOT_RUN |

See [installation](../../jetpack-ui/adapters/INSTALL.md) and the [protocol](../PROTOCOL.md).
Do not pool results from different environments or claim that client discovery proves Android compatibility.
