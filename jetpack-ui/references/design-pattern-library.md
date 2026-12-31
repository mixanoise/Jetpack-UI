# Design Pattern Library — native Compose

A curated catalogue of 370 concise **implementation specifications**, not 370
compiled composables or screen templates. Select by user job and constraints,
then adapt to the existing design system and visual direction. Do not impose
a pattern on a faithful reference or use the library to override user scope.
All patterns are Material-free; choose verified Compose Foundation/UI/Runtime/
Animation APIs available in the host project. A recipe is a starting point,
not a guarantee of compilation or accessibility.

For open product layouts, use [Independent product layouts](product-alternatives.md) and `python3 -B scripts/product_options.py JOB [JOB ...]` to compare alternatives for each user decision. Use the listed records as ingredients and verify the selected behavior.

## Progressive retrieval

From the skill root (Python is optional):

    python3 scripts/find_patterns.py --query "finance dashboard" --category screens --limit 5
    python3 scripts/find_patterns.py --category layouts --tag adaptive --limit 6
    python3 scripts/find_patterns.py --id CMP-005
    python3 scripts/find_patterns.py --check
    python3 scripts/find_patterns.py --study industrial LAY-012 LAY-023 DAT-027

Use a task query by default. The optional `--study` combines a direction and pattern IDs for a brief explicitly requesting art direction.

Search indexes titles, tags, recipes, avoid and verify fields. Query words
match lexically (English catalogue); translate user terms when necessary.
All supplied tags are required, category is optional, and no unrelated
results are padded in. This is deterministic keyword retrieval, not semantic
ranking or a learned recommendation engine. Read the relevant JSON file
directly if shell/Python is unavailable; avoid loading all seven files.

| Category | Records | File | Typical token roles and concerns |
|---|---:|---|---|
| Screens | 100 | [screens](../patterns/screens.json) | Background/onBackground, heading/body, screenGap, state-specific status roles |
| Layouts | 50 | [layouts](../patterns/layouts.json) | Spacing scale, content width, insets, shapes only when grouping warrants |
| Components | 100 | [components](../patterns/components.json) | Semantic foreground/background, typography, shapes, touchTarget, focus and status roles |
| Interactions | 40 | [interactions](../patterns/interactions.json) | Focus, selection, error/success, state-owned events and recovery |
| Motion | 30 | [motion](../patterns/motion.json) | Motion duration/easing, stable hit targets, system scale and reduced motion |
| Navigation | 20 | [navigation](../patterns/navigation.json) | Selected/unselected roles, insets, destination labels, route ownership |
| Data | 30 | [data](../patterns/data.json) | Explicit units, series contrast, status roles, labels and accessible data alternatives |

## Contract

Each record has a stable category-prefixed ID, title, tags (purpose, context
or aesthetic), recipe (structure and/or suitable Compose primitives), avoid
(a specific misuse), and verify (a task-specific observable acceptance check).
Category token guidance above supplements every record. Tags are hints, not
style requirements. Token roles must map to existing project tokens; do not
hardcode new colors or dimensions unless intentional and documented.

For a substantial task:
1. Identify job, state, constraints and existing components; narrow to one or two categories.
2. Retrieve 3–6 candidates. Choose the smallest suitable set and explain trade-offs.
3. Combine complementary patterns rather than filling a screen with containers. E.g.,
   finance overview + metric-first hierarchy + accessible chart table.
4. Apply the chosen art direction and existing semantic tokens. For code tasks, adapt
   the current APIs; consult component, UX, motion and engineering references as needed.
5. Turn each selected verify statement into a reproducible check. Test applicable
   state paths, keyboard/focus, screen reader, contrast, touch targets, compact and
   expanded widths, large font and RTL. Record PASS/FAIL/NOT RUN/N/A with evidence.
6. In design-only mode specify behavior without unnecessary implementation;
   in audit-only mode cite pattern IDs as recommendations without editing source.

Example Kotlin building blocks: [components](../examples/AppComponents.kt),
[feedback](../examples/AppFeedback.kt), [motion](../examples/AppMotionExamples.kt), [engineering](../examples/AppEngineeringExamples.kt),
[theme](../examples/AppTheme.kt). These examples cover a subset; they are
not individual implementations for all IDs. Use the existing project system first.

## Task-specific lookup

For ordinary product work, [product options](../scripts/product_options.py) starts with the decision and narrows the catalogue by real facts. Follow [the selection process](product-alternatives.md). Add the relevant screen, navigation, data or motion pattern from the catalogue when the task benefits from it. Do not force a fixed count. A pattern suggestion does not overrule measured fit or the original brief.

## Maintenance

Add new patterns with unique sequential IDs per category; never repurpose an
existing ID. Keep the required fields distinct, concise and actionable.
Run catalogue and regression tests. A catalogue validation pass establishes
structure, uniqueness and retrieval behavior, not actual quality of every UI.
