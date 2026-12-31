# Cross-platform pilot v1.0

This is an execution kit, not a report of model performance. No external model
was called and no cross-platform result is currently measured.

## Freeze the experiment

1. Wait for a successful neutral starter build. Record Git commit, starter hash,
   skill hash, task/fixture hashes, device image, JDK, SDK, Gradle, density, font
   scale, time/turn budget and evaluator identities.
2. Select exact model ID and client version; record available context, tool
   permissions, reasoning mode, temperature and network policy. Unknown fields
   remain unknown rather than guessed.
3. Use six pilot tasks: T01, T06, T11, T15, T22, T27. Run both arms in fresh
   independent sessions with identical prompts and the same clean starter.
4. Use a separate paired experiment per model, client and activation mechanism.
   For Native Skill vs Baseline, skill arm receives full skill only; for Universal
   Prompt vs Baseline, skill arm receives only the frozen fallback prompt.
   Never pool these two kinds of skill arms. A third exploratory comparison can
   reuse the protocol with two named activation arms, but is not scored by the
   current two-arm CLI. Use fresh baseline runs for independent comparisons.
5. Record activation evidence, outputs, logs, artifacts and failures. For the
   native arm, prove discovery and activation using actual client evidence;
   for fallback, save the exact inserted prompt. No hidden extra repairs.
6. Have an independent operator render/test both submissions under identical
   Android conditions, then send blinded evidence to an evaluator. Preserve
   originals separately. Use the existing rubric and report CLI.

## Isolated bundles

From repository root, choose a directory outside the checkout:
```sh
python3 benchmark/cross-platform/prepare.py /tmp/jetpack-ui-pilot \
  --model 'exact-model-id' --client 'exact-client-version' \
  --mode native --environment 'device/sdk/budget identifier'
```

Use a new destination for another experiment. For each run, the operator gets a
separate directory containing only the prompt, required fixtures, neutral Android
starter for implementation tasks and (skill arm only) either skill files or
fallback prompt. Use a new client session scoped to the run directory, not the
parent or repository. Disable global skills and memory for baseline; ensure it
cannot read sibling runs, repository, private mapping, fixtures not assigned,
or the installed global skill. Operator-only files contain the group mapping.
Do not give reviewer the run folders, activation material or private metadata.
All produced runs and reports stay outside version control.

```sh
python3 benchmark/scripts/benchmark.py report \
  /tmp/jetpack-ui-pilot/plan/private/key.json \
  /tmp/jetpack-ui-pilot/plan/completed --out /tmp/jetpack-ui-pilot-report.json
```

Copy only completed reviewer JSONs into plan/completed (create it as needed).
Do not fill unavailable scores or checks. The exporter does not enforce sandbox
permissions, activate tools, call models, build Android or anonymize submissions.

## Pilot matrix

| Client | Native route to verify | Alternative | Measured |
|---|---|---|---|
| Codex | .agents/skills/jetpack-ui | fallback | NOT_RUN |
| Claude Code | .claude/skills/jetpack-ui | fallback | NOT_RUN |
| ChatGPT | Skills upload if available | fallback | NOT_RUN |
| Cursor | .cursor/skills/jetpack-ui | fallback | NOT_RUN |
| Gemini CLI | supported skill directory | fallback | NOT_RUN |
| GitHub Copilot | supported skill directory | fallback | NOT_RUN |
| Other/local | client-specific | fallback | NOT_RUN |

See ../../jetpack-ui/adapters/INSTALL.md for discovery details. Chat-only clients
without identical coding/build tools should be evaluated in separate exploratory
strata. Do not rank model names across unequal environments or claim universal
compatibility based on native discovery alone.
