# Visual design playbook

## Art direction

Start from the product's use case, not a component library. For example, an analytics app may need a compact, aligned, number-first composition; a reading app may need restrained typography and generous line spacing; a consumer discovery app may benefit from expressive imagery. These are options, not mandatory styles. Choose one cohesive direction and describe what it changes in layout, type, color and interaction. For a redesign, identify what already works and preserve it.

## Hierarchy and layout

- Put the highest-value content or primary task in the first meaningful viewport; do not fill it with ornamental headings.
- Use alignment, whitespace, typography, contrast and size before adding outlines or backgrounds.
- Choose a spacing system such as 4/8 dp increments with purposeful exceptions. Common starting points: 16–24 dp outer gutters on compact windows, 8–16 dp related content gaps, 24–32 dp section breaks. Adapt to density, target and brand; these are not platform mandates.
- Prefer flat groups for homogeneous content; cards are useful for distinct, actionable or semantically grouped items. Avoid a card inside a card without a clear reason.
- Use text styles from the theme, a deliberate scale and sufficient line height. Use tabular numerals where comparison is important and the font supports them. Avoid truncating critical values or labels.
- Establish one semantic primary accent and reserve strong contrast for meaningful actions or data. Differentiate status through text/icon/shape as well as color. Use gradients only when they support the brand, image or hierarchy.
- Use icons consistently in weight and optical size; pair unfamiliar icons with text. Use licensed, available assets; do not invent asset paths or assume an icon artifact is installed.

## Design-system contract

Document roles rather than raw values: primary/onPrimary, surface/onSurface, error/onError, outline, success, warning, chart series, etc. Define additional semantic roles only when needed; provide light and dark mappings. Typography specifies family, weight, size, line height and intended purpose. Spacing and shape should use a bounded scale with documented exceptions. Elevation, motion, interaction and disabled/focused/pressed/selected states should be coherent. Decide whether dynamic color is appropriate; if supporting it, test custom role contrast against it. Keep theme values in one source of truth.

## Common patterns

| Task | Useful starting pattern | Avoid |
| --- | --- | --- |
| Dashboard | Key metric, meaningful comparison, grouped secondary data | Decorative charts without units or timeframe |
| Feed/list | Scan-friendly rows, stable item identity, filtering if justified | Identical floating cards for every row |
| Detail | Summary, relevant sections, contextual action | Repeating the same primary CTA throughout |
| Form | Clear labels, input types, inline validation, accessible errors | Placeholder-only labels, disabled actions with no explanation |
| Settings | Familiar grouping, state feedback, clear destructive actions | Unnecessary custom navigation or ornate settings cards |
| Onboarding | Explain value, minimize steps, allow skipping optional steps | Unnecessary permissions, deceptive progress or forced consent |

Navigation should reflect the information architecture. Use a navigation bar for a small number of peer top-level destinations if appropriate, a rail or other suitable adaptive navigation on wider windows, and back navigation for hierarchy. Do not use tabs as a substitute for a clear information architecture.

## Microcopy and data

Use realistic but clearly fictional sample content. No lorem ipsum in final UI unless requested. Show units, currency, time range, timezone or status where needed. Localize labels and formats rather than concatenating strings. Error messages should be actionable, and empty states should explain the next useful action rather than merely decorate the screen.

## Extended guidance (v1.1)

For substantial new visual work, use [Art direction](art-direction.md), [Layout intelligence](layout-intelligence.md), [Color and typography](color-typography.md), and [Design critique](design-critique.md) for explicit decision rules and pre-delivery review. These extend, rather than replace, the basic playbook.
