# Design Intelligence: preliminary critique and evidence-aware scoring

This is a short pre-delivery design review. Use it for all design/build/redesign tasks; use the scoring rubric for substantial screens, comparison tasks or when requested. For substantial audits, evidence registers and controlled iteration, apply [Visual Critic](visual-critic.md). For reference reproduction prioritize fidelity in the aesthetic/originality dimensions, not novelty. For an audit do not change files unless requested.

## Review sequence

1. Check intent: does the solution address the actual task and explicit scope? Is identity aligned with the brief? Is any required content or behavior missing?
2. Inspect available evidence: design spec, code, render, screenshot or reference. Identify what each source can establish. A spec can establish intended hierarchy, not measured rendered layout. Static code can show intended semantics, not TalkBack behavior. Missing evidence is NOT RUN, never PASS.
3. Identify problems by severity: critical (blocked primary task, severe accessibility, build failure, deceptive or destructive behavior, fabricated verification), high (major task friction, brand/fidelity mismatch), medium (inconsistent hierarchy or states), low (polish). Record location/evidence, impact, concrete fix and verification method.
4. Fix critical/high issues within scope, recheck changed areas, and avoid endless aesthetic churn. Where tools are absent, review what is possible and report blocked checks. Do not edit beyond the user's mode or scope.

## Anti-template pattern diagnostic

| Symptom | Why it matters | Better alternative / exception |
| --- | --- | --- |
| Every item is a floating rounded card | Erases grouping hierarchy and wastes space | Flat rows/sections; cards for distinct content or actions |
| Pills for unrelated controls and labels | Makes every object seem equally interactive | Match shape to component role; use chips for actual filters/choices |
| Oversized greeting and decorative hero | Hides the next useful task | Lead with task or meaningful value; hero when content warrants it |
| Gradient/shadow/border on every surface | Competes with information | One coherent surface/elevation grammar; purposeful effects if brand needs them |
| Random accent colors and mixed icon families | Weak identity and misleading signals | Semantic palette, consistent icon weight, labels for unfamiliar actions |
| Low-contrast microtext or tiny targets | Excludes users and makes tasks difficult | Strong paired colors, readable type, accessible touch targets |
| Placeholder metrics, ornamental charts | Creates a false sense of functionality | Label sample data, include units/time range, use meaningful comparison |
| Custom interaction mimics a static mock | Missing focus, states, feedback or gestures alternative | Native components or equivalent tested semantics and behavior |
| Every screen has identical structure | Ignores distinct tasks | Shared system, task-specific composition |

Do not ban cards, gradients, expressive shapes or any legitimate style. Diagnose mismatches with purpose and the user's chosen reference, then change only what improves the result.

## Weighted quality rubric

For an independent product comparison review the same fixture and state at both scales. Use [Product craft](product-craft.md). Preserve the first judgement before hearing author rationale. Evaluate taste, utility and accessibility separately. A high weighted score cannot certify AAA quality. An observed regression carries more weight than the number of patterns used.

If a quantitative report is appropriate, use 0–4 per applicable criterion: 0 absent/contradictory, 1 major problems, 2 partial, 3 meets brief with minor gaps, 4 strong with supporting evidence. Record one sentence of evidence per rated criterion and the basis (spec/static/render/test). Mark N/A only for genuinely out-of-scope criteria; mark NOT RUN when a relevant criterion cannot be assessed. Avoid decimal-level pseudo-precision.

| Criterion | Weight | Evidence for high rating |
| --- | ---: | --- |
| Visual aesthetics | 20 | Coherent direction and intentional proportions/surfaces appropriate to product |
| Usability | 20 | Clear tasks, navigation, feedback and relevant states; evidence appropriate to scope |
| Hierarchy | 15 | Obvious focal point, meaningful grouping, readable type and alignment |
| Design-system coherence | 15 | Semantic roles, consistent components, spacing and states |
| Compose engineering | 15 | Native compatible code, state, resources, previews; actual build status separately |
| Product and brief fit | 10 | Realistic content, appropriate patterns, precision or requested fidelity. No novelty bonus. |
| Accessibility | 5 | Contrast, touch targets, semantics, scaling and alternative cues assessed |

Observed score = 100 * sum(weight * rating/4 for rated criteria) / sum(weight for rated criteria). Coverage = 100 * sum(rated weights) / sum(applicable weights including NOT RUN). Report integer score, coverage, evidence basis and exclusions; if nothing rated, report no score. When coverage <100%, label the score provisional. A design-only score may be complete for its own scope, but never certifies implementation. A 90/100 target is an aspirational rubric threshold, not a guarantee or a benchmark result.

## Gates and outcome

Use the PASS/FAIL/NOT RUN/N/A checks in `workflow-qa.md` independently of the weighted score. Critical defects block acceptance regardless of score. Unrun required checks block a verified-ready claim, even at 100/100. For design-only deliverables code/build checks are N/A; do not label design intent as runtime proof. Output a compact conclusion: strongest decisions, top fixes, observed score/coverage if used, gate status, and what remains to verify. Do not claim user testing, device testing, accessibility certification, or objective aesthetic superiority without evidence.

For substantial audits and controlled iteration, apply [Visual Critic](visual-critic.md). Use the original weights above; the portable report uses a conservative scope-based applicability policy.
