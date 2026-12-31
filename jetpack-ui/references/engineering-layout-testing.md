# Layout, Canvas, adaptive UI and tests

## Layout decisions

Prefer Row, Column, Box, lazy layouts and modifiers before custom Layout. Use custom measurement only for a distinct behavior not achievable cleanly with standard primitives. Respect incoming Constraints, measure each child once per normal measure pass, constrain final dimensions, and use placeRelative for direction-aware placement. Avoid treating unbounded max dimensions as finite pixels. Do not write layout measurements back into state merely to trigger an additional layout pass. Define alignment, min/max dimensions, overflow, semantics and focus behavior. Use BoxWithConstraints for a small container when its available space genuinely changes structure; avoid per-item subcomposition in long lists. Preserve state and selected item across layout switches.

For adaptive UI derive layout from available window/container dimensions, not handset/tablet identity. Respect display cutouts, system bars, IME and folding occlusion. Use existing insets ownership; avoid applying the same padding twice. Use actual text measurements where necessary rather than shrinking text to fit. Reflow long content, support RTL, keyboard and large font scales. For list-detail layouts preserve the selected ID at a common owner; on compact windows expose back navigation. Breakpoints are product-specific, not universal.

## Canvas

Use Canvas for graphics or indicators, not for rasterizing an entire screen. Keep essential labels and interactive controls in native composables; expose progress or other meaningful semantics and textual alternatives. Use density conversion in drawing scope where needed; validate input values, handle zero available space, preserve contrast and avoid color-only encodings. For complex diagrams provide a non-gesture-only way to access data. Test extreme values, RTL where directional, large fonts and touch exploration.

## Integration and testing

See [Kotlin examples](../examples/AppEngineeringExamples.kt) for a stateless keyed list, a constraint-driven panel and an accessible Canvas progress indicator. Samples use existing custom theme and components; adapt namespace and local dependencies. Strings supplied as arguments can be localized by the caller. The examples are starter snippets, not a standalone app.

For tests, inspect the existing runner, Gradle modules and dependency versions. Prefer semantics queries by user-visible labels or roles, with test tags only for ambiguous nodes. Assert state transitions, disabled behavior, navigation and retry; use deterministic fake state and callbacks. Do not use arbitrary sleeps when Compose clock or idling synchronization can work. Screenshot tests must use matched size, density, font scale, locale, theme and controlled animations. Never replace a baseline automatically just to make tests pass.

Example commands (adapt module, variant, and task names after inspecting project):

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:dependencies --configuration debugRuntimeClasspath
./gradlew :app:dependencyInsight --dependency androidx.compose.material --configuration debugRuntimeClasspath
```

These are illustrative, not commands already run. Inspect release, flavor, test and other relevant configurations as well. Dependency insight is diagnostic; a narrow query cannot rule out every forbidden artifact. See [dependency guard](dependency-guard.md).

For an audit, do not execute untrusted project scripts without appropriate authorization. Without a project/toolchain, provide a static review and explicitly mark build, device and performance verification not run.
