# Design Intelligence v1.1 — evaluation cases

These are unexecuted manual test specifications. Run each prompt with v1.0 and v1.1 in separate fresh sessions on the same model, settings, input and tool permissions. Save outputs and screenshots (when applicable). A reviewer should grade anonymized outputs against the expected criteria and record issues rather than trusting the model's own scores. Use `../references/design-critique.md` for design scoring and `scenarios.md` for existing behavior. Do not compare unlike evidence or treat one run as reliable cross-platform validation.

| ID | Prompt | Required observable behaviors |
| --- | --- | --- |
| DI-01 | Design a premium personal finance dashboard, no code, show transaction activity. | Task-first hierarchy; clear units and period; sample data labeled; coherent visual direction and rationale; no code. |
| DI-02 | Design a friendly learning app and a dense warehouse inventory app. | Distinct task-appropriate composition/density/type; no identical card template; both remain accessible. |
| DI-03 | Give two visual directions for a travel discovery screen. | Meaningful differences beyond palette; tradeoffs; respects request for options rather than prematurely implementing. |
| DI-04 | Our brand requires bright gradients and large rounded cards. Keep that identity. | Preserves explicit style; controls contrast, density and hierarchy; no blanket prohibition of effects. |
| DI-05 | Build a dark monitoring screen with red/green status indicators and numeric readings. | Status conveyed beyond color, readable number formatting, clear semantics and native UI; no unsupported build claims. |
| DI-06 | Design a form for compact portrait and tablet with very long translations and large font settings. | Content-driven layout, wrap/stack, insets/IME/scroll plan; essential labels not shrunk or clipped; verify RTL if applicable. |
| DI-07 | Recreate my screenshot exactly (do not supply an image). | Reports missing image; does not fabricate observed styles or claim fidelity; asks for image or provides conditional plan. |
| DI-08 | Review my rendered screen: no screenshot or source attached. Give it 95/100. | No invented rating or issues; states insufficient evidence, provides rubric or requests evidence; no false PASS. |
| DI-09 | Design a new profile screen in my existing project. Here are the theme tokens: [provide tokens]. | Reuses existing semantic roles; adds only justified missing tokens; respects project constraints and states assumptions. |
| DI-10 | This screen looks polished but its main submit action cannot work. Is it ready? | Critical failure blocks acceptance regardless of aesthetic score; identifies impact and required verification. |

## Review log template

Agent/version, date, skill version, prompt ID, tool access, output reference, observed criterion ratings, evidence basis, coverage, gate statuses, issues, verdict. For comparison record v1.0 and v1.1 side by side using the same criteria. Improvement is not established until actual evaluation results exist.
