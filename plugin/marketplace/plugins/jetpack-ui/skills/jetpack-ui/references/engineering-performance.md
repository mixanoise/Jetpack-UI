# Performance, state and lifecycle

## Quick guidance

Measure the slow interaction first. Check stable keys, recomposition scope and work during layout or draw. Compare the same release workload after a fix.

Use for substantial implementations and performance reviews. The priority is correct behavior and readable code, then measured optimization. Keep all UI Material-free.

## State and effects

- Model mutually exclusive screen states explicitly; keep refreshing existing content distinct from first loading. Keep state immutable in practice, not merely annotated. Expose events, not mutable collections or ViewModels, to leaf components. Route handles lifecycle-aware collection when supported; the screen consumes values and callbacks. Preserve existing data and navigation architecture.
- Local focus, expansion and scroll may live in composition; hoist only to the common owner. Store small restorable values via rememberSaveable, durable data in the existing persistence layer. Never store credentials or huge payloads in saved instance state. Recover after process death by stable IDs and reload.
- Use LaunchedEffect with meaningful identity keys for composition-scoped suspend work; DisposableEffect for subscriptions with cleanup, rememberUpdatedState for changing callbacks that should not restart a long-lived effect. Trigger explicit user commands from event handlers. No network, state mutation or navigation as an unconditional composition side effect. Handle cancellation and duplicate submissions.
- Avoid redundant derived state. Use derivedStateOf only when an observable input changes more frequently than the output needs to change; verify API availability for newer alternatives. Use remember when a calculation is expensive or object identity matters, with correct keys. Never use annotations to disguise mutable data.

## Performance workflow

1. Define the journey and symptom: launch, scroll, gesture or transition. Record device, OS, refresh rate, build type, dataset and exact steps. Prefer representative release-like/profileable builds for metrics; debug inspectors are diagnostic only.
2. Collect baseline evidence: traces, frame timing distributions, jank, startup or allocations as appropriate. Record tool and configuration; no invented FPS or speedup. Compose recomposition counts alone do not prove latency.
3. Localize work: composition (structure), measure/place (geometry), draw (pixels). Use stable unique lazy item keys and content types where useful. Avoid expensive transformations on every composition, unnecessary nested lazy layouts, unstable identity, unbounded same-axis nesting and reading rapidly changing values at a high scope.
4. For placement-only updates consider lambda offset; for visual-only transforms consider graphicsLayer lambda. Read at the latest phase consistent with correct semantics, clipping, hit testing and geometry. Never blindly move state reads.
5. For drawing use drawWithCache only for genuinely reusable objects; avoid per-frame allocation and unbounded loops; supply alternative semantics for meaningful Canvas content. For image-heavy UI use existing image loading/caching with appropriate decode sizes, placeholders and failure behavior.
6. Change one plausible bottleneck at a time, rerun equivalent tests, inspect regressions. Report before/after values only from comparable measurements. Use Macrobenchmark and Baseline Profiles if already supported or explicitly approved; do not force tooling changes.

## Measure transitions on a phone

Use [device evidence](device-audit.md) to separate the first visit, warm cycles, return and rest. Report early outliers alongside percentiles. Use paired local framestats with `scripts/device_frames.py` for Android counter deltas and the first transition window. Check sample overlap, input contamination, thermal conditions and differing totals. A suspected remount needs a lifetime or subscription count. Measure the cost of the first visit and hidden work again after caching.

## Verification matrix

- State: initial, content, refresh, empty, failure, retry, cancellation, recreation; test late and duplicate events.
- Behavior: semantic roles, enabled/disabled, click, focus, keyboard, back, scroll and gestures; include accessibility alternatives.
- Visual: light/dark, compact/expanded, large font, RTL, long text, edge-to-edge/IME; use deterministic preview fixtures.
- Performance: representative release build and realistic data; capture environment and measurement commands.
- Record each check as pass, fail, not run or not applicable (with reason). A successful Python check is not evidence of Kotlin compilation, Android accessibility or frame performance.
