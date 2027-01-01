# Component Library — Foundation only

## Quick guidance

Reuse public components when their contracts fit. Accept Modifier, hoist state, expose events and test enabled, disabled and long-label cases.

Reuse the host design system first. Do not import Material 2/3, their icons, ripples or adaptive libraries. Use Foundation interaction primitives and custom visual states. The bundled `../examples/AppComponents.kt` contains seven starter implementations, not a complete production kit. Copy together with the generated `AppTheme.kt` or adapt token access to the project. No pinned dependency versions; use compatible Runtime, UI, Animation and Foundation versions in the host. The optional Android haptic helper uses compileSdk 34+ with guarded runtime constants. For an older compile SDK use an available semantic equivalent or omit that optional helper.

Use [AppFeedback.kt](../examples/AppFeedback.kt) alongside the sample components. Check [interaction feedback](interaction-feedback.md) for the mechanics of each stateful component. Adapt the shape of the selected marker, track or changing value to the task. A large target does not require a large decorative surface.

## Catalog and contracts

| Component | Foundation primitive | Required behavior |
|---|---|---|
| Text | BasicText | semantic styles, scaling, overflow by context |
| Button | clickable, Box | enabled, disabled, pressed, focus, loading gate, role |
| Choice | selectable, Box | selected state, RadioButton role, pressed, focus |
| Card | Column/Box | passive by default; explicit action if interactive |
| Toggle | toggleable | state hoisted, Switch role, visible selected state |
| Field | BasicTextField | label, error, focus, IME, selection, enabled, accessibility |
| Empty state | Column | explanation and optional actual recovery action |
| Checkbox / radio | toggleable / selectable | role, selected state, group behavior |
| Navigation | Row/Column, selectableGroup/selectable | selected destination, back behavior, adaptive layout |
| Dialog | androidx.compose.ui.window.Dialog | dismissal policy, focus, accessible title and actions |
| Lists | LazyColumn / LazyRow | stable keys, scrolling, loading and error |
| Progress | Canvas / layout | determinate range semantics or indeterminate state |
| Charts | Canvas / layout | textual data alternative, labels, units and contrast |
| Sheet / snackbar | custom layout or Popup | dismissal, focus, insets, timeout and recovery |

The first seven have code examples; remaining rows are implementation contracts only. Extend when requested. Use resource strings in a real project, make controls at least 48 dp where constraints permit and avoid competing click targets. Never use color alone for status. Implement pressed, focused and disabled feedback deliberately if using `indication = null`. Do not add fake loading states or assume button feedback prevents duplicate network actions: enforce event gating in the state owner.

## Integration and QA

- Wrap screen in AppTheme; keep state outside reusable components. Theme does not draw a background automatically; set root background and content color deliberately.
- Use AppTokens.colors, typography, shapes, spacing, motion, elevation, status. Preserve sample token schema for compatibility; product-specific roles are allowed when schema and generator are migrated together.
- AppField is a simple single-line starting point, not a password manager or full input component; add appropriate keyboard options, supporting text and semantics testing. Test actual visual and spoken labels on target devices. AppButton's loading variant and additional controls are not supplied yet.
- Check the Gradle dependency graph (e.g. `:app:dependencies` using the real module name) and changed imports for both Material generations, including transitive artifacts. Report conflicts instead of silently removing existing dependencies.
- Verify dark/light, text scaling, RTL, focus, keyboard, touch targets, selected/disabled/error/pressed states, actual contrast, and screen reader behavior. Compile and render in the host project; source inspection is not a substitute.
