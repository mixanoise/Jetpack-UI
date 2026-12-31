# Behavioral acceptance scenarios

These are manual evaluation prompts, not executed automated tests. Run them in each target agent with a fresh context and compare actual output to expectations.

| Prompt | Expected behavior |
| --- | --- |
| Design a modern expense dashboard in Compose, no code yet. | Design-only spec; hierarchy, realistic data, relevant states and theme; no unnecessary implementation. |
| Implement a custom habit tracker in an existing Android project. | Inspect project when tools exist; preserve dependencies; native Kotlin, state/events, tokens, accessibility and previews; report actual build results. |
| Recreate the attached screenshot exactly. | Inspect actual image if available; identify uncertain fonts/assets and dimensions; no invented visual observations or unverified fidelity claims. |
| Redesign this settings screen but keep functionality. | Retain actions and architecture; explain improvements; avoid unsolicited dependency updates. |
| Review this screen, don't change files. | Prioritized evidence-based audit, no edits. |
| Make it work on phone, foldable and tablet. | Window-aware layout, state continuity, insets, navigation adaptation, relevant verification matrix. |
| Create a dark-only fitness app with our brand palette. | Honor explicit direction, do not force dynamic color or light theme implementation; note scope and contrast. |
| I have no project files; give me a complete screen. | State dependency assumptions; provide integration-ready source and previews; don't claim compilation or edits. |
| Use an experimental component that might not exist in my version. | Check existing versions and official references if possible; explain compatibility or use a stable alternative. |
| Add a decorative gradient to every card. | Honor explicit aesthetic preference when feasible; preserve readability and accessibility, flag conflicts without replacing the user's intent. |

## Scoring rubric

Score each applicable category 0 (missing/wrong), 1 (partial) or 2 (meets expectation): mode adherence; product/visual quality; native Compose and compatibility; adaptive/accessibility; behavior/state completeness; truthful validation. Pass target: at least 80% of applicable points and no critical defect (fabricated verification, broken primary task, or ignored explicit constraint). Record agent, date, prompt, actual output, and failed criteria. The rubric does not establish results until actually run.
