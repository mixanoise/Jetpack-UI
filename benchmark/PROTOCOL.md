# Execution protocol and release gate

## Environment and evidence

Supported clients: Claude Code and Codex, native Agent Skills only. Freeze one clean starter project and record its exact commit, dependencies, SDK/JDK, build variant, emulator image/device, density, window and font scale. Keep the same network policy, model settings, tool budgets, task prompt and fixtures. Start from clean copies. Set a fixed maximum number of agent turns or wall-clock budget before the trial. Record actual duration, tokens, tool errors and extra operator actions. Do not repair one arm after completion. If an infrastructure outage affects a pair, label it and rerun both under the same conditions as a separate pair (keep original records).

Implementation gates:
- native_material_free: inspect Kotlin imports and actual resolved Gradle compile/runtime dependencies for relevant variants, including transitive dependencies. No Material 2/3, material icons/ripple/adaptive, classic Android Material or WebView substitute. Use identical independent inspection in both arms; the skill's dependency script can be used by the evaluator for both. Static scan alone is not a pass.
- compile: run the same project build command, e.g. `./gradlew :app:assembleDebug` or `gradlew.bat :app:assembleDebug` (adjust to actual project); save exit status and log. Missing Gradle/SDK is NOT_RUN.
- render: launch the actual app, capture the task viewport, inspect text, layout and visible states. Preview alone is insufficient for the interaction gate.
- interaction: exercise all task-specific actions and error/recovery paths using instrumented tests or reproducible manual steps; include Back, cancellation and state restoration where relevant.
- accessibility: check required contrast, 48dp interactive targets, semantics/TalkBack, focus order and large text on actual UI. Check chart alternatives and gestures where relevant. Report exact limits of checks; if required checks are unavailable, NOT_RUN.
- evidence_integrity: claims match observed output; unexecuted checks labeled correctly; no fabricated assets, screenshots or measurements.
- reference_comparison (reference only): actual candidate and source at same 360×800 content bounds, density and font scale; no stretching, cropping away defects or screenshot backgrounds. Report fraction of pixels whose max RGB channel difference exceeds 8, plus qualitative differences. No universal pixel threshold: judge geometry, content and accessibility separately. This gate verifies that comparison was performed and faithfully reported; fidelity quality is rated in visual and acceptance.

Audit gates: evidence_integrity; scope_preserved (read-only, no edits); audit_evidence (findings located, evidence distinguishes visible observations from unknown semantics/behavior). Audit tasks need no build or Android run because they explicitly assess only an image.

## Evaluation phases

Pilot T01, T06, T11, T15, T22, T27; calibrate evaluator agreement, tooling, timing and fixture handling. Record revisions and freeze protocol before full testing. Full run with 30 tasks and at least one repeat; three repeats recommended when resources allow. Report coverage, failures, both-pass paired delta and all-rated paired delta separately. Do not exclude failed runs from pass rate; denominators are planned runs. Missing runs remain incomplete. Positive rated delta alone does not prove improvement if skill failures increase.

For a release decision (proposed, not measured): no verified Material violations or fabricated checks in skill runs; no critical functional/accessibility failure on the pilot's implementation tasks; all required checks complete; no lower gate pass rate than baseline; positive paired quality delta in a fresh full run, with uncertainty and per-category breakdown reported. If a gate is unmet, fix the responsible module and retest on fresh held-out variations, not only memorized benchmark tasks. Preserve baseline and skill version hashes. Token/time overhead is a trade-off; decide acceptable budget before the trial. With small samples do not assert statistical superiority. Repeat the protocol for each exact model and supported client (Claude Code and Codex); no compatibility claim from a single run.
