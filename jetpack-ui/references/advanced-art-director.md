# Advanced Art Director

Use for substantial new visual directions, redesign or explicit style exploration. Read [base art direction](art-direction.md), [color/type](color-typography.md) and [pattern library](design-pattern-library.md) when relevant. The [12 directions](../art-direction/directions.json) are original operational interpretations for Android UI, not authoritative definitions of historical movements or fixed templates. They supplement the seven existing task-oriented directions. No direction requires Material or external fonts/assets.

## Choose and combine

1. Separate facts, assumptions, brand requirements, locked reference features, audience, content and task constraints. Define three observable attributes and two exclusions. For faithful reproduction, analyze the source, preserve the approved composition and state any required accessibility deviations; do not invent a style blend.
2. For an open brief compare two meaningfully different primary directions: layout and reading order, typographic voice, surface and contrast, imagery and motion. Reject any critical UX/accessibility conflict before selecting. Use evidence and rationale, not invented aesthetic scores.
3. Choose one primary direction and optionally one supporting influence. Primary owns composition, type hierarchy, surface grammar and interaction tone. Assign the supporting influence at most two explicit non-overlapping domains; resolve any tension in favor of the user task, brand and accessibility. Do not average palettes, font scales or corner radii. Each domain has exactly one owner.
4. Write repeatable signature decisions: one focal hierarchy, one alignment rhythm, a semantic accent strategy, a coherent shape treatment and purposeful interaction feedback. Define explicit exceptions for dense screens and approved references.
5. Retrieve a small set of patterns by task and tags; a style tag is a retrieval hint, not an eligibility gate. Use IDs and adapt them to actual content. A financial workflow may use an editorial visual identity without abandoning accessible numeric comparison.
6. Map direction decisions to existing token roles (color pairs and states, typography roles, spacing, shapes, motion). Do not invent fonts, license rights, assets or dependency versions. Use available fonts and record fallbacks. If building, inspect current project APIs and generate only native Foundation/UI/Runtime/Animation code.
7. Verify actual compact and wide layouts, large text, RTL where relevant, light/dark, focus, touch targets, contrast and reduced motion. Check the full state matrix. Use Visual Critic with real evidence; no readiness claim from a contract validator.

## Composition and typography controls

Design the content order first; decide which region deserves first-view emphasis. Use alignment, proximity, whitespace and contrast before cards. Choose a grid that can reflow at narrow width, short height and larger font scales. Avoid a rigid screenshot coordinate grid unless source fidelity requires measured bounds, and then adapt with explicit constraints. Data comparison requires consistent labels and units; editorial reading requires a sensible measure and paragraph rhythm. Display type may be distinctive, but essential controls and body copy must remain readable. Avoid shrinking type to fit. Respect script coverage, translations and available font licenses.

## Blend examples (illustrative, not templates)

| Product | Primary | Supporting domains | Resolve tension |
|---|---|---|---|
| Finance ledger | Swiss-inspired | Quiet luxury: surface | Numeric alignment wins over decorative spacing; contrast stays legible |
| Travel reading | Editorial | Japanese-minimalism-inspired: color | Photos and titles retain hierarchy; muted color must pass contrast |
| Music player | Retro-futurism-inspired | Industrial: type | Track identity, controls and accessible playback states precede effects |
| Focus workspace | Functionalism | Organic: surface, motion | Clear action boundaries and instant response precede softness |
| Creative gallery | Contemporary | Experimental: composition | Preserve predictable selection and Back; test unusual composition |

## Anti-template review

Do not mistake "premium" for low contrast, ubiquitous rounded cards, oversized headings, glass effects, gradients, neon, or unnecessary motion. Remove each container that has no grouping or interaction purpose. If replacing type and accent would make two directions identical, revise composition or reading order rather than adding decoration. Retain familiar interaction for risky or frequent tasks. Check visual identity across at least two distinct screen states when in scope.

## Handoff

Use the optional [advanced brief](../assets/advanced-art-direction-brief.md) or [JSON example](../examples/art-direction-contract.json). The local validator checks fields, ownership, direction IDs and pattern IDs; it does not assess taste, render pixels, measure contrast, verify user research or compile Android.

    python3 scripts/validate_art_direction.py examples/art-direction-contract.json

Without Python, review the same rules manually. Scope only the relevant directions; do not load every pattern or reference.
