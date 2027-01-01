# Visual Critic — evidence-driven audit

## Quick guidance

Keep audits read-only unless fixes were requested. Rank blockers before polish. Cite a state or bound for each finding. Pixels cannot prove behavior or TalkBack.

Use for substantial new UI, redesigns, screenshot reviews, comparisons and final visual QA. For small edits, apply only relevant checks. Preserve the brief, existing product behavior, approved visual identity, and Material-free architecture. Audit mode is read-only. Never treat aesthetic preferences as defects without explaining the user impact or conflict with the brief.

## 1. Establish comparable evidence

Record screen/state, revision, viewport (dp if known), pixel dimensions, density, font scale, theme, locale, data fixture, insets and keyboard status, renderer/device and source revision. Unknown stays unknown; pixels alone do not establish dp, font family, semantics, actions or exact contrast. Redact private data and prefer deterministic fixtures. Do not upload screenshots to a third-party service without permission. A mockup is design evidence, not runtime proof. A screenshot is visual evidence, not proof of interaction, build, TalkBack or accessibility compliance. If vision is unavailable, review code/spec only and mark render checks NOT RUN.

For comparisons, hold screen state, viewport, density, font scale, theme, locale, fixture and renderer constant; record deviations. Do not treat responsive reflow or data changes as defects by default. Use the existing screenshot infrastructure if available; do not introduce a version-sensitive plugin without project compatibility checks. Compare approved baselines rather than automatically replacing them. Review intended differences separately from regressions.

## 2. Inspect systematically

For a product UI check task completion, legibility, alignment, relevant records, navigation and recovery. Do not criticize a familiar convention simply for recurring. For new layouts and product comparisons apply [Independent product layouts](product-alternatives.md). Check both the body structure and a user benefit for every screen. Flag dependence on the same generic layout when a distinct alternative was requested. Preserve first renders for evaluations and label repairs.

| Lens | Inspect | Typical targeted correction |
|---|---|---|
| Composition | focal point, alignment, edge rhythm, whitespace, grouping, scroll boundaries | reduce competing surfaces; align to a shared content grid |
| Hierarchy | reading order, type roles, action prominence, content density | differentiate title/body/metadata; strengthen primary action |
| Color | semantic roles, visual contrast, state cues, light/dark behavior | correct paired tokens; add non-color cues |
| Typography | line height, legibility, wrapping, truncation, scale, locale | use semantic styles and flexible layout; test long text |
| Identity | brand fit, intentional shapes, icon grammar, purposeful imagery | remove arbitrary effects, preserve useful signature details |
| Interaction | discoverability, enabled/disabled/pressed/focused/selected states, loading and recovery | use Foundation interaction primitives, expose state and callbacks |
| System | token drift, repeated patterns, component variants, local exceptions | consolidate semantic tokens; avoid unrelated refactors |
| Adaptive | compact/wide layout, IME, edge-to-edge, RTL and scaling | use available constraints, scroll/reflow, safe insets |
| Accessibility | targets, roles, labels, traversal, contrast, reduced motion | inspect semantics and run assistive/manual checks |
| Engineering | state ownership, API compatibility, build, no Material dependencies | inspect Gradle graph and imports; preserve project architecture |

Apply anti-template diagnostics from `design-critique.md`: cards, gradients, pills and expressive styling are not intrinsically bad. Judge fit to the task. Do not recommend Material components, icon packs, ripple or themes; use Compose Foundation/UI/Runtime/Animation and existing custom tokens.

## 3. Record findings with traceability

Give each issue a stable ID, severity, category, location (screen/state/component, file/line or image region), evidence, user impact, fix and verification method. Use normalized image bounds only if measured; do not invent exact coordinates. Distinguish observed from suspected; suspected issues need verification, not claims of failure. Avoid duplicate findings for the same root cause.

Severity: critical = core task impossible, serious accessibility blocker, data loss or build-blocking defect; high = substantial impediment without reasonable recovery, major visual/interaction regression; medium = meaningful friction or coherence problem; low = polish. Critical findings block acceptance; high findings require resolution or documented owner-approved exception, not an automatic pass. Keep evidence and priority separate from estimated effort.

## 4. Refine and compare

Prioritize critical then high, then task impact and recurrence. Fix root token/component problems before scattered overrides. Propose a minimal correction and verification for each issue; preserve working states and existing design identity. If asked to implement, patch only relevant files; use actual render/test tools if authorized. In audit-only mode, deliver recommendations. Stop when the agreed scope and checks are satisfied, the user's budget is reached or further progress needs unavailable evidence. Recheck fixes that change a consequential state. Do not run repeated edits merely to inflate a score. Retain before/after findings; mark resolved only with appropriate new evidence. A new critical regression blocks the new revision even if its score rises.

## 5. Report quality without false confidence

For a premium product review, perform the [phone-scale craft check](product-craft.md) before any scoring. Record which visible decision, alignment or state is stronger, where the alternative is better and what would reverse your judgement. Permit a tie or a loss. An unusual composition with poorer legibility or reach fails the task. When the root defect is structural, rework the body or interaction instead of limiting the fix to spacing.

When a score is requested or useful, use the original seven weights and 0–4 anchors in `design-critique.md`. For each criterion report rating or NOT RUN/N/A, evidence basis and actual evidence. Use the portable report format in `visual-audit-format.md` when useful. Coverage is rated weight / applicable weight; a partial score is provisional. Never compare ratings unless scope, rated criteria, evidence basis and capture context match. A numerical comparison is advisory, not objective proof of superiority.

For build scope, gates include visual render, UX interaction tests, accessibility runtime checks, Android build and Material-free dependency checks. For design-only scope, runtime gates may be N/A, but visual/UX/accessibility design checks remain relevant. Explicitly document reasons for N/A and NOT RUN. An observed critical finding, failed gate or unresolved suspected critical finding prevents verified-ready; required checks not run also prevent that claim. A validator can confirm report structure and arithmetic, not the truth of evidence or usability. A high score does not waive gates. The 90-point threshold is aspirational. Use `workflow-qa.md` for detailed checks and official Android documentation for tooling.

Deliver: brief and scope, evidence inventory, top findings, concrete fixes, score/coverage (if assessed), gate outcomes, unresolved uncertainties and next verification. If no screenshots or build tools, state what was not inspected rather than inventing results.

## Paired render inspection

Compare the same screen and state across variants first, then compare the two states within each variant. For each screen identify a concrete benefit, a cost or lost cue if observed, and the region that supports the observation. Verify the first screen after returning from the action. Look for displaced controls, mismatched totals, lost units, decorative scales and illegible small annotations. Check whether a meaningful chart, map or explanation was replaced with a decorative repeat. Use component bounds and semantics when available, and compare them with the pixels. A visible state in a preview supplies no evidence of runtime transitions. Keep unrendered cases and repairs in the report. Never infer a general advantage from a few handpicked examples.

## When a revision loses

Keep the stronger prior result visible in the comparison. Identify the decision that regressed, including a lost brand cue or a summary that has dropped information. Reopen the affected composition if polishing small details would leave the same issue. Ask the writer to address an observed cost in their own design without giving them the competing interface in a blind trial. Do not choose a revision because it used more agents. When a tested earlier version of the user's own product is stronger, recommend retaining the relevant proven behavior and mark any proposed integration as untested until it is re-rendered. Preserve the verdict for every frozen iteration. Compare like-for-like time budgets before claiming a general improvement.

## Interactions between frames

For an interactive product inspect [contact and change](interaction-feedback.md). Pause just after release, during maximum overlap and near rest, in both directions. Check text against moving borders and masks, contrast of already active choices, clipping at inner padding, duplicate selection and content that lies across reachable targets. Compare the hit region with the visible region on the same frame. Check a second tap and keyboard focus. A correct beginning and end can still hide a broken transition.
