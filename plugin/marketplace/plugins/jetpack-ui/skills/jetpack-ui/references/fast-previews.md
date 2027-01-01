# Fast local Compose screenshots

## Quick guidance

Batch viewports in review. Match density, scale, state and locale. Inspect the actual PNG and merged tree. Recheck after edits against the last accepted report.

Respect an explicit renderer choice. Layoutlib produces Android previews. Robolectric with native graphics can capture a ComposeView on the local JVM. Identify the renderer on comparisons and hold it constant. A Robolectric image is not a device run. Neither renderer establishes gesture handling, accessibility or performance.

## Independent A/B captures

Give both authors identical data, user goals, technical constraints, time and assets. Provide the skill to one author only. Keep other submissions outside each author's permitted inputs. When leakage is a concern, finish and freeze the skill entry before starting the control. Freeze both before the evaluator compares them. Mark any repairs and preserve the first results. Show the two variants of one screen at the same state and scale side by side. Check main content grouping, the decision made easier and any loss on return. Identical headers and required assets can coexist with a meaningful change in the working area.

## Turnaround

- Reuse a small compatible host with cached dependencies and an existing Gradle daemon. Keep the original app and approved baselines intact. Preview work needs Kotlin compilation, usually no APK or installation.
- Choose a single representative screen per concept for exploratory work when the user has not requested every state. For agreed matrices group all ready functions or fixtures into one renderer invocation. Avoid starting a build per frame, setting up fresh projects between variants or waiting for a report before sharing results.
- For Layoutlib pass the required fully qualified preview functions in one Android CLI preview render command when supported by the local installation. Use component trees for bounds checks. Confirm success, files and size. Daemon mode is optional. If output exists but the calling shell hangs, inspect logs and file timestamps separately.
- For Robolectric reuse a compatible test host and [the batch example](../examples/BatchPreviews.kt). Bind each case to a real composable. Make a new composition for every fixture and reuse the activity and bitmap. Use the host's Android resources in JVM tests, JUnit 4 and native graphics. The example requires a declared ComponentActivity, AndroidX Compose, and an SDK supported by the installed Robolectric version. Keep test-only dependencies out of production. Run the one screenshot class and avoid unrelated suites. Ensure a fresh run when test output may be cached.
- Match dimensions, density, font scale, theme and language. Use static fixtures, wait for content to settle and check visible text and drawn marks. Account for insets, dialogs, animated or asynchronous data separately. A view draw does not include other windows or compositor-only surfaces. Validate one representative pair before changing renderer.
- Check real layer effects before judging translucency or motion. A software `view.draw(Canvas(bitmap))` can omit an Android render effect even with native graphics. In a compatible Compose test host try `onRoot().captureToImage()` with the actual window attached. Check a known contrasting edge behind the layer against a no-blur control, record the capture path and keep a device check pending for native surfaces. A fake or offline map can verify spacing and attribution placement only. Do not present it as the live SDK.
- For a speed claim time the entire command and report setup, composition and PNG writing separately when possible. Keep count, pixel area and warm or cold conditions clear. Distinguish repeated identical shots from a new Kotlin compile. Exclude unrelated report work from renderer measurements.

## Deliver intact frames promptly

Each invocation of [BatchPreviews.kt](../examples/BatchPreviews.kt) prints a unique PREVIEW_DIR. It defaults to a 424 × 870 dp viewport, 440 dpi and font scale 1.0. The background is opaque white for the sample. Let a real UI draw its own expected root surface. Use the scale, theme and language agreed with the user.

- Collect only completed frames for the active run after a successful close and rename. Use a unique run directory. A visible file may still be incomplete. Check the PNG can be fully decoded and has the expected dimensions. Wait for its semantics or other paired evidence before submitting that state for review. Never pair an older render with a changed source. A source hash and fixture ID make this easy to verify.
- A screen state seeded by a parameter proves appearance only. For a workflow, mount once and capture before and after real actions in the same composition. Exercise return, cancellation and an alternative value. Use the real scroll behavior for compact or large-type cases.
- Compare steady-state operations separately from the cold process and compilation. If the same test resource contains multiple images, decode it once per fixture when practical and verify identical output. Keep identical assets and decode behavior across comparison arms.
- To check text using semantics, inspect the actual occupied lines, truncation, visible glyphs, node bounds and the screenshot. A maximum paragraph width in a scrolling container can be unbounded. Switch the input mode when testing keyboard focus. For an intentionally paused test clock, commit state changes and allow recomposition and layout before asserting the next frame.

## Inspect the changing region

Use the [interaction checks](interaction-feedback.md) for a runnable app. Preserve the production defaults and drive or settle the test clock in the renderer. Record ordinary, interrupted and reduced cases. Capture a first frame, intermediate frames and two frames at rest. Use the same renderer, input values and viewport. Note the input time, observed state and effect events. Advance one frame at a time around the change. If a recorded gesture has not committed yet, identify that from the semantic tree. Do not count the old screen as a moving frame. In instant mode compare the first committed frame and every subsequent frame with rest.

A Compose test rule can supply a recomposer that ignores the platform animation setting. Check the scale actually read in a composition effect with `coroutineContext[MotionDurationScale]?.scaleFactor`. When supported, pass a test-only `MotionDurationScale` via the rule's `effectContext` and log the observed 0× or 1×. Keep production animation defaults. Capture committed state, verify the outcome and confirm that later frames match. This verifies the Compose path at the injected scale. A device check still covers the real system switch and native views. A paused clock alone does not simulate reduced motion.

With Pillow installed, [inspect_motion_frames.py](../scripts/inspect_motion_frames.py) measures changes inside a chosen region. Supply 4 to 32 opaque 8-bit sRGB PNGs in time order. Use left, top, exclusive right, exclusive bottom in physical pixels. The area should isolate the action or its dedicated marker. Pin unrelated counters and timestamps. For example, with local captures in the working directory run

    python3 -B scripts/inspect_motion_frames.py --box 20 100 300 180 --min-pixels 12 before.png middle.png settled.png confirm.png
    python3 -B scripts/inspect_motion_frames.py --expect atomic --box 30 200 162 270 old.png commit.png settled.png confirm.png
    python3 -B scripts/inspect_motion_frames.py --expect still --box 20 100 300 180 ready.png next.png settled.png confirm.png

The motion case needs an interior frame different from both endpoints and a stable last pair. This can include a press that returns to its original state. The still case compares all frames against the first and requires a stable last pair. Default tolerance is zero. Use `--tolerance` only for measured channel noise. Exit 0 is an observed pixel pattern, exit 1 is an input error, and exit 2 calls for review. A flicker can satisfy a pixel pattern. Inspect the pictures in sequence. Check legibility, event timing, hit targets, cancellations and device behavior independently.

Use `--expect atomic` for a changing numeric readout against a fixed background. Include the full old and new widths. This checks one forward switch from the first appearance to the final one, without intermediate composites or a return to the old value. A camera pan, resizing parent or other unrelated change in the same area can trigger review. Read the actual glyphs and matching semantic text. The pixel check cannot establish the correct number.
