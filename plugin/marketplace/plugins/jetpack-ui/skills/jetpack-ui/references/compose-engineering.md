# Compose engineering

## Quick guidance

Preserve approved geometry and behavior outside the requested scope. Hoist changing state, expose Modifier and use stable keys. Check the edited state in Compose.

## Project compatibility first

Inspect the module Gradle files, version catalog, BOM, Kotlin/Compose compiler setup, minSdk, targetSdk, existing theme and navigation. Use the project's actual versions. Prefer stable APIs; use experimental APIs only for a specific benefit, with necessary opt-in and disclosure. The BOM coordinates supported Compose libraries, not every AndroidX dependency. If no project is available, state the assumed Foundation/UI/Runtime Compose setup without inventing current versions. Use only dependencies that are present or explicitly proposed.

## Architecture and state

- When useful, separate `FeatureRoute` (state collection, navigation, external effects) from `FeatureScreen` (rendered UI state and callbacks).
- Follow existing architecture; avoid adding ViewModels, repositories, DI or navigation frameworks just to implement a visual component. Screen-level business state may come from a ViewModel; transient visual state can remain local. Hoist shared state to the lowest common owner. Use lifecycle-aware collection on Android when the appropriate dependency exists.
- Use `remember` for composition-scoped values and `rememberSaveable` for appropriate restorable UI state; not as a replacement for durable storage. Store small, saveable state only.
- Keep side effects in the relevant effect APIs with correct keys; do not perform network calls, navigation or expensive computation unconditionally during composition.
- Use `LazyColumn`, `LazyRow` or lazy grids for sizeable content. Supply stable unique keys where meaningful. Avoid unbounded same-axis nested scrolling and avoid unnecessary recomposition work; measure performance before speculative optimization.
- Pass `Modifier` as an optional parameter to reusable UI elements and apply it to the root. Order modifier operations deliberately: size, padding, clipping, drawing and interaction order affects rendering and touch behavior.
- Prefer Foundation clickable, selectable, toggleable, scrollable and built-in interaction semantics over custom pointer handling. Use Canvas or custom layouts for justified visuals, with accessible alternatives where needed.

## Themes and resources

Use `AppTokens.colors`, `AppTokens.typography`, `AppTokens.shapes` and project-specific semantic tokens. Avoid scattering colors and styles through screen files. Use Android resources for user-visible production strings and pluralization; support formatted numbers, dates and currencies. Define assets and resource identifiers only when actually supplied or created. Use existing image loading tools if remote images are required; avoid pulling in new libraries casually.

## Structure example (illustrative, adapt to repository)

```
ui/theme/          # semantic tokens and theme
ui/components/     # genuinely shared components
ui/feature/        # route, screen, feature-specific elements
res/values/        # production strings and other resources
androidTest/       # behavior and semantics tests, if supported
```

## Screen contract example

Use the [Material-free engineering examples](../examples/AppEngineeringExamples.kt), including a keyed list of stable IDs and event callbacks. Use existing AppText/AppButton rather than Material APIs. For deeper guidance read [performance and state](engineering-performance.md), [layout and testing](engineering-layout-testing.md), and [dependency guard](dependency-guard.md).

## Preview and interaction

Create representative `@Preview` cases using deterministic sample data, without a ViewModel, network or real permissions. Include dark theme and large text when relevant. Provide previews for loading, empty, error and important interaction states. Previews do not prove actual device behavior; use instrumentation or device testing where available.

## Kotlin-only preview requests

Keep the real screen composable shared between previews and the host. Inject deterministic data and initial route and state values, and keep user changes local or hoisted. Use small parameterless @Preview wrappers, one per required frame. Use real text and controls over Canvas when precision or accessibility matters. Fit the illustration within a measured box and isolate drawing transforms from text and hit areas. Capture theme colors and localized labels before entering DrawScope. Use stable seeds and cache heavy geometry instead of allocating thousands of marks per frame.

Before handing off Kotlin, check constructor scope, drawing receivers, numeric overloads, imports and references to resources. A constructor parameter read from a member function must be stored in a property or passed explicitly. For example, use `class Texture(private val density: Int)` when a method reads density. Check RowScope, ColumnScope and BoxWithConstraintsScope boundaries. Keep preview-only tooling out of the delivered runtime. A static source check cannot establish compilation.
