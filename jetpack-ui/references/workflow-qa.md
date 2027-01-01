# Workflows and quality gates

## Design or build

1. Extract the product objective, primary action, constraints, existing brand and integration environment.
2. Map the minimum necessary navigation and user states. Identify any missing requirements as assumptions.
3. Choose visual direction; define semantic tokens and components. Sketch layout in text or an available visual tool if useful; do not substitute a mockup for requested Kotlin code.
4. Implement within existing architecture, or produce a clear design spec if no implementation is requested.
5. Validate behavior, semantics, visual coherence and compatibility. Iterate on observed results.
6. Deliver output with verification status and unresolved issues.

## Screenshot-to-Compose

When image input is available, inspect the supplied reference. Note viewport, apparent insets, sections, relative geometry, focal point, type hierarchy, color relationships, shapes and states. Exact dp/sp values and font families cannot generally be inferred from pixels alone; identify estimates. Preserve reference layout and visual language unless the user requests changes. Use actual assets when available; identify approximations. Implement scalable constraints instead of hard-coded pixel coordinates. Compare actual rendered screenshots at equivalent viewport/theme/content if tools exist; prioritize visible mismatches. Keep a distinction between faithful reproduction and intentionally adapted accessibility or native behavior. Do not claim exact matching without evidence.

## Audit

For interactive audits include the user task and its return path, motion evidence and a specific control case. For [on-device checks](device-audit.md) preserve personal choices and compare the exact builds. A static audit stays within the supplied artifacts.

Use [Visual Critic](visual-critic.md) for structured evidence, priorities and regression review. A report validator does not independently verify any finding.

Inspect source and screenshots if available. For each issue give: severity (critical/high/medium/low), observed evidence, user impact, recommended fix, and verification method. Distinguish static review from rendered review. Prioritize broken tasks, accessibility, unreadable or clipped content and navigation before polish. Offer specific Compose changes when useful. Do not modify the project in audit-only mode.

## Motion

For runnable work check [interaction feedback](interaction-feedback.md) and apply [Motion Engine](motion-engine.md). Check a quick tap, drag to cancel, deliberate repeat, replacement under the same finger, and return. Record visible movement, accepted effects and device observations separately. Test interruption, reduced motion, system scale and actual final states; record runtime checks separately from contract validation.

Use motion to clarify transitions, state change, spatial continuity or feedback. Keep timing purposeful, avoid excessive entrance effects, and avoid animation that delays essential interaction. Use appropriate Compose animation APIs compatible with the project, e.g. AnimatedVisibility, animate*AsState or transitions. Respect reduced motion; verify behavior rather than assuming every custom animation follows system settings. Avoid rebuilding large lists or running costly drawing every frame without measurement.

## Quality gate

Mark each applicable item PASS (observed), FAIL (observed), NOT RUN, or N/A. Never infer PASS for a build/device check from source inspection alone.

- UX: trace critical flows including Back, cancellation, retry, offline, restoration and alternate entries; use [UX Intelligence](ux-intelligence.md) and report graph checks separately from real interaction tests.
- Product: primary task clear; content and navigation coherent; interactions have feedback; required states present.
- Visual: consistent tokens, spacing, hierarchy and alignment; contrast; appropriate density; no gratuitous decoration; fidelity to reference if required.
- Behavior: controls wired or integration points clearly labeled; state and errors handled; no unexpected destructive effects.
- Android: edge-to-edge, IME, back behavior, scroll and resizing; light/dark; stable project-compatible APIs.
- Accessibility: touch targets, semantics, focus, font scale, localization, contrast and motion.
- Engineering: compile checks when possible, correct imports/resources/dependencies, previews, no unnecessary architecture or dependency changes, meaningful tests.

For repository work, run existing scoped build/test commands if authorized and available (for example, the project's applicable Gradle module compile/test tasks, not guessed module names). Preserve unrelated files. For UI tests, assert visible states, action callbacks and navigation where relevant; use semantics rather than brittle coordinates. Screenshot testing should use controlled fonts, densities, themes and deterministic data when possible. Report exact commands and outcomes, including failures. If tools are unavailable, present manual verification steps and clearly mark NOT RUN.

## Reference fidelity addendum

Apply [Reference Intelligence](reference-intelligence.md) to reference-driven tasks. Record actual capture conditions, distinguish measured pixels from inferred dp, compare equivalent app content without implicit image transforms, and disclose font/asset substitutions. Pixel diagnostics never replace semantic, responsive or functional tests. No real render means fidelity remains unverified.
