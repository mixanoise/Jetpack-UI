# Design Intelligence: art direction and style selection

Read for new visual design, redesign, style exploration and cross-screen consistency. A style is a coordinated set of decisions, not a list of fashionable effects. Explicit brand/reference requirements take precedence over inferred aesthetics; usability and accessibility are non-negotiable. For faithful reproduction, analyze the given direction instead of inventing alternatives.

## Decision process

1. Record the task, audience, frequency of use, context (one-handed, outdoors, hurried, focused), data density, trust requirements, existing assets and constraints. Label uncertain facts as assumptions, not research.
2. Set three useful attributes with behavioral implications (e.g. calm, precise, efficient -> quiet surfaces, aligned figures, immediately visible controls). Add two anti-attributes (e.g. playful, ornamental). Do not use vague terms such as premium without specifying observable consequences.
3. For open-ended briefs consider two genuinely different directions, varying layout, typography, surfaces and visual focal point rather than just colors. Select the better fit using the matrix below. For a constrained or small task choose one without unnecessary ceremony. If user asks for options, present them rather than silently choosing.
4. Produce an art-direction contract: purpose, focal point, reading order, surface treatment, semantic palette strategy, type voice, spacing density, shape family, imagery/icon approach, interaction tone, dark/adaptive treatment, deliberate exclusions. Use the template in `../assets/art-direction-brief.md`.
5. Apply this contract to all screens in scope. Reuse stable landmarks, typography, spacing, components and icon grammar; let different tasks vary hierarchy/density. For redesign identify features to preserve, remove, or change with a reason. Do not break existing behavior for visual novelty.

## Style library (starting points, not recipes)

| Direction | Suitable when | Composition and type | Surface and imagery | Main risk / mitigation |
| --- | --- | --- | --- | --- |
| Quiet premium / minimal | Trust, focused tools, high-value services | Strong headline or value, disciplined alignment, generous but useful whitespace | Restrained accent, matte surfaces, few borders | Low contrast or hidden actions; retain visible labels and clear focus |
| Editorial | Reading, travel, discovery, culture | Typographic hierarchy, occasional asymmetric anchor, deliberate rhythm | Authentic image crops, flat content sections | Oversized hero crowding content; show next task early |
| Expressive Shapes | Social, lifestyle, creative tools | Distinct section rhythm, meaningful expressive scale, familiar navigation | Coordinated semantic colors, shapes and motion | Shape/color noise; reserve expression for key moments, verify project API support |
| Precision / data-first | Finance, operations, analytics | Aligned units and numbers, comparison-friendly rows, concise labels | Quiet neutral foundation, strong data marks | Excess density; offer grouping, detail on demand, accessible targets |
| Warm / human | Learning, wellness, community | Approachable text, legible rhythm, supportive microcopy | Soft tone, authentic illustration when useful | Infantilizing or over-soft controls; preserve contrast and adult agency |
| Technical / dark | Monitoring, media, specialist workflows | Compact structured rows, clear status, readable metrics | Layered dark tones, sparse accents | Neon overload or assumed dark-only; honor theme scope and test contrast |
| Utility-first | Settings, forms, repeated transactions | Familiar alignment, obvious actions, minimal navigation overhead | Flat groups, separators when needed | Generic appearance; build identity with type, spacing and one coherent accent |

For substantial art direction use [Advanced Art Director](advanced-art-director.md): one primary direction and optionally one supporting influence with one or two explicit domains. No blend for faithful references. Brand constraints may override every style suggestion. Do not imitate another product's protected assets or imply affiliation; use references as appropriate and label unavailable assets.

## Selection matrix

Rate each candidate 0 (conflicts), 1 (adequate), 2 (strong fit) for task clarity, audience/context fit, brand fit, content/state coverage, and native implementation feasibility. Mark unknowns, reject any candidate with a critical accessibility or task conflict, prefer the simpler reversible direction in a tie. These are reasoned judgments, not user testing or measured quality. Avoid generating numbers if a short rationale is sufficient.

## Design signature

Choose a small set of repeatable decisions that carry identity across screens: a distinctive typographic hierarchy, one accent strategy, consistent shape grammar, a predictable layout rhythm or a purposeful visualization style. A signature should not require adding decorative elements to every screen. Use available real assets; specify placeholders as placeholders. No fake charts or fictional data presented as real.
