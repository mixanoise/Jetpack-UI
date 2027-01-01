# Design System Engine

## Quick guidance

Trace project theme and token owners before changing styles. Reuse named primitives, resolve conflicting values in source and cover existing theme variants.

## Start with the project, not the generator

1. Inspect current theme, dependency versions, component wrappers, resources and token ownership. For an existing design system, reuse or extend it with minimal diffs. Never replace a theme or upgrade dependencies just to fit this engine.
2. Translate art direction into a short contract: brand character, contrast, density, hierarchy, device/window scope, accessibility, system appearance policy and component states.
3. Separate primitive values (palette, measurements), semantic roles (surface, action, spacing) and component contracts (button, field, row). Components consume semantic roles, not arbitrary hex values. If primitives or aliases are used in a source format, resolve them into the engine JSON first; detect cycles and missing aliases. The bundled schema is a portable, resolved format, not a claim of DTCG interchange compliance.
4. For a new custom theme, copy `../examples/design-tokens.json` to a user-owned location and adjust values and Kotlin package; see `../schemas/design-tokens.schema.json`. Use the generator only with confirmed project access and compatible APIs; without Python, follow its mapping manually.
5. Validate and inspect actual rendered components before delivery. Preserve the original token source, generated output, design rationale and migration notes.

## Token contract

| Group | Meaning | Compose mapping |
|---|---|---|
| colors.light/dark | Opaque sRGB hex roles | AppTokens.colors / AppColors |
| success/warning pairs | Domain status roles separate from error | AppTokens.status |
| typography | 15 named text styles (legacy role names retained); size, height, tracking in sp, weight | AppTypography / TextStyle |
| spacing | Scale and semantic screenGap/touchTarget in dp | AppTokens.spacing |
| shapes | Five ordered corner sizes in dp | AppShapes / RoundedCornerShape |
| elevation | Named levels in dp | AppTokens.elevation |
| motion | Ordered durations in milliseconds | AppTokens.motion |

Use a 4/8-based spacing scale as a starting point, not a fixed rule. Define typography for every role; keep system font scaling enabled and avoid fixed-height text containers. Shape roles describe size, not arbitrary decoration. Separate shadow and tonal elevation at use sites. Motion tokens describe duration only; choose easing, motion reduction and interactions in the consuming component. The touchTarget token is a policy value, not an enforcement mechanism.

The sample is an original green/neutral palette, not a required aesthetic. Generate both modes intentionally. On-colors are paired with the background role named in the token. Success and warning require labels or meaningful icons as well as color. `outlineVariant` can be decorative; do not assume it is sufficient for a required visible boundary. Scrims/opacity, dynamic colors, gradients, images, text on non-paired backgrounds, selection/focus/disabled states and non-text contrast must be checked in context. The script conservatively requires 4.5:1 for its 48 predefined opaque pairs; it does not certify WCAG compliance or validate every UI element.

## Integration

- The generated Kotlin defines its own immutable color, type and shape classes and uses CompositionLocalProvider. It requires only Compose Foundation, Runtime and UI. Existing role names remain compatible with schema 1.0; they are plain properties, not Material APIs. Do not blindly upgrade the BOM.
- Use `AppTokens.colors`, `AppTokens.typography` and `AppTokens.shapes` inside the app. Use `AppTokens.spacing`, `.elevation`, `.motion` and `.status` for extensions. The `AppTheme` composable must wrap all token consumers. Rename package and symbols to avoid collisions in existing code. Preserve existing font families, font resources and branded styles during integration; the generator uses default fonts only.
- Static light/dark mode is the default for exact brand fidelity. The caller can override `darkTheme`; dynamic color is intentionally not generated. If requested, use platform palette resources with API guards and static fallback, map them to custom roles and validate contrast. Do not import Material dynamic-color helpers.
- Example commands from the skill root:

```sh
python3 scripts/generate_theme.py examples/design-tokens.json --check
python3 scripts/generate_theme.py examples/design-tokens.json --out /path/to/new/AppTheme.kt
python3 -m unittest discover -s tests -p 'test_*.py'
```

The generator refuses existing output by default. Only use `--force` for a user-approved generated file, never to overwrite a hand-maintained theme. Review changes before copying into a project. Python 3.9+ and its standard library suffice; no network or third-party dependency. Do not execute scripts if tools or permissions are unavailable. The script validates exact fields, value bounds, scale ordering, package names, duplicate keys and predefined contrast pairs; JSON Schema describes structural checks, not all cross-field rules.

## Deliverables and review

Return token source, role map and rationale, generated/edited theme, component contracts and evidence of tests. For design-only work, provide the spec without code. For implementation, compile against actual dependencies, inspect previews at compact and expanded sizes, light/dark, font scale, long text and RTL; check actual focus/touch targets, semantic states and contrast. Note checks not run. Do not claim a generated theme is build-ready based only on Python validation.

The example generator validates 48 base text pairs plus 16 checks for the bundled controls. On both surface and surfaceContainer it checks the error and secondary text at 4.5 and the outline and primary focus indicator at 3 in each theme. Inspect actual adjacent colors, disabled states and overlays in the render. The generated token set is a starting point. Respect an existing type family, character widths and icon system. Product-specific typography and shapes may use a project-owned adapter when a generator cannot express them. Do not edit a generated file that a later regeneration would overwrite.
