# Motion Engine — Material-free

## Quick guidance

Explain the state change with motion. Handle interruptions, cancellation and reduced motion. Check the end state and avoid per-frame layout work.

Start with [interaction feedback](interaction-feedback.md) for all live controls. Choose a change that describes the task, then implement its physical response. An example timing or scale value is a starting point.

## Design intent and selection

Use movement to acknowledge input, reveal relationships, preserve spatial continuity, or explain a state change. If it has no identifiable purpose, omit it. Keep the primary action immediately usable; do not replay entrances on ordinary recomposition or block navigation behind a decorative animation. Start with existing brand tokens; defaults are examples, not universal UX standards.

| Intent | API candidate | Default |
|---|---|---|
| Press feedback | clickable + MutableInteractionSource + graphicsLayer | immediate contact cue, interruptible return, stable outer bounds |
| Expand/collapse | animateContentSize or AnimatedVisibility | normal, easing |
| State replacement | AnimatedContent or Crossfade | normal, avoid duplicate actionable nodes |
| Coordinated state | updateTransition | shared state, independent tracks |
| Direct manipulation | draggable/scrollable/anchoredDraggable and Animatable where necessary | track finger, then settle |
| Reorder | Lazy item keys + animateItem if supported | spring, bounded overshoot |
| Navigation | existing navigation transition hooks | normal/slow, reverse appropriately |
| Repeating status | finite or visible-only animation | static status alternative |

Check installed API signatures; anchoredDraggable, shared transitions and predictive back support are version-sensitive. Do not introduce Material or third-party animation dependencies by default. Preserve system navigation and back gesture handling.

## Timing and curves

Use AppTokens.motion.instant/fast/normal/slow (0/120/240/400 ms in the sample). Use fast-out-slow-in for general movement, ease-out for arrival, ease-in for departure. Prefer a non-overshooting spring for layout or precision; expressive overshoot may be used for nonessential decoration, not text/input targets. Suggested spring damping ratio 0.85–1.0, stiffness 300–700 as starting points, not duration guarantees. Never animate layout and drawing transformations for the same offset without a reason. Keep text stable and readable.

## Interaction and interruption

Prefer Foundation clickable, toggleable, selectable, scrollable and draggable for semantics and gesture coordination. Avoid raw pointer input for standard buttons. Gesture-driven content follows the finger, not a queued tween; release settles based on distance and velocity, cancel restores a consistent state. Use one authoritative state per animated property and cancel/retarget in-flight animations. Never queue obsolete targets. Do not use animation completion to perform irreversible business actions. Debounce submissions at the business-state layer, not by hiding controls. Handle competing scroll axes, pointer cancellation, multi-touch, RTL and keyboard alternatives. For destructive swipe actions provide an explicit alternative and confirmation/undo as appropriate.

## Accessibility and lifecycle

Respect platform duration scaling for Compose animations; verify actual behavior at system scale 0 and ordinary settings. Do not multiply duration by system scale yourself when the animation runtime already applies it. Support an explicit app-level reducedMotion policy where needed; replace large movement, bounce, parallax and repetition with instant changes or restrained feedback. Never remove information with motion disabled. Keep controls reachable and their touch bounds stable. Provide static press/focus/selected feedback when scale effects are absent. Do not use opacity alone to hide actionable content from semantics or pointer input. During exits disable obsolete controls or remove them immediately if necessary; coordinate focus and announcements. Pause repeating animations when hidden, backgrounded or unnecessary. Do not announce per-frame progress or values.

## Performance and QA

Use drawing-layer transforms for visual-only changes; use layout animation when siblings must move. Read frequently changing state as late as practical; profile before optimizing. Avoid allocating brushes, paths or large collections every frame; use drawWithCache when appropriate. Measure jank on actual representative hardware with existing profiling tools, not an assumed FPS. Test rapid retarget, cancel, disposal, screen rotation, back, RTL, large font, reduced motion, light/dark, and accessibility semantics. In Compose tests use controlled clock, advanceTimeBy and waitForIdle as appropriate; assert final state and intermediate state where deterministic. Screenshot at controlled time points. Never equate static validation with smooth runtime behavior.

## Integration

Use [AppMotionExamples.kt](../examples/AppMotionExamples.kt) with [AppFeedback.kt](../examples/AppFeedback.kt), the existing AppTheme and AppText. `reducedMotion` is a caller-supplied policy (not a system preference detector); system scale handling still needs runtime testing. Examples are starter code, not a full gesture/navigation library. Adapt package, dependencies, strings and project state. For complex work use [motion brief](../assets/motion-brief.md) and [motion contract](motion-contract-format.md). No Python is mandatory. For new animations specify trigger, property, target, timing/spring, interrupt behavior, reduced alternative, and acceptance test before implementation.

The sample motion contract and Kotlin examples are separate exercises. A drag entry in the JSON does not establish that a panel exists in Kotlin. Test reduced motion both before interaction and while returning to rest. The sample button applies a neutral layer scale immediately in reduced mode. Verify interruption, disabled-during-touch and cancellation separately.
