# What happens under the finger

## Quick guidance

Give each enabled target a distinct press state. Commit on release, cancel on drag or interruption, and expose role, enabled and selected states in semantics.

Use this for a runnable screen, a control or an interaction audit. Keep the user’s scope. A faithful still, a preview task and a product that will run on a phone can have different acceptance criteria.

## Decide how an action feels

Trace one primary task using real data. Include what is true before contact, during a hold, on release, on cancellation and on return. Decide which value is authoritative. Identify the one thing the user needs to notice when it changes. Find the smallest useful motion that connects the action to that change. Sometimes direct manipulation, an immediate check or a stable focus treatment is sufficient. Avoid assigning the same bounce or transition to every screen.

Start with an existing project convention. Otherwise use one repeated, useful form. A selected item can reuse the silhouette of a brand mark. A moving thumb can show how a choice changes. A stepper can preserve a stable well for the count while the amount changes in place. The finger must land on a dependable surface. Keep accessible hit areas at least 48 dp, disjoint and stable even if an inner symbol moves. Preserve a separate focus ring. Reserve room for the longest label, amount and marker.

| User action | What stays put | What should respond | Safety and recovery |
|---|---|---|---|
| Tap or hold | Outer target and readable label | Local depth, tone, inset edge or immediate focus | A scroll, release outside or cancellation clears contact and commits nothing |
| Choose a segment or radio | Label columns and next target | One marker or track moves to measured bounds, selection and dependent values update together | A second choice retargets from the current position. Selecting the same value has no extra effect |
| Edit a field | Caret, label, text selection, room for help | Stable focus outline, inline validation at a sensible point, keyboard action | Preserve input through errors and IME changes. Avoid shaking text and vibrating on every character |
| Adjust a number | Both hit centers and unit | Present the new reading as a unit. A separate marker may move while the value stays legible | Rapid steps all count within limits. Keep 9 → 10, 99 → 100 and RTL reachable. Never read stale state from an old lambda |
| Commit or submit | Point of regard and current data | A clear, persistent outcome, optionally shaped from the object just acted on | One accepted action, one result. Real pending and failure only. Recover or undo where appropriate |
| Open and go Back | Origin, previous selection and scroll | A short spatial link or change of emphasis helps orientation | Preserve system Back. A reversal during entry must not leave two actionable trees |

Apply only relevant rows. Prefer a specific change over a list of effects. For a settings switch a moving thumb and a persistent on state may be enough. A travel filter can carry the selected route through a list refresh. A receipt can keep the total anchored while showing what was added. Preserve original product grammar across those decisions.

## Implement once, interrupt freely

- Use Foundation `clickable`, `toggleable`, `selectable` or native input. Share the actual interaction source with the visual indication. Avoid disabling the indication without replacement. Support keyboard activation, accessibility actions and touch. Reserve pointer observers for information the high-level action cannot provide. They must not swallow scroll or replace semantics.
- The [Compose interaction guide](https://developer.android.com/develop/ui/compose/touch-input/user-interactions/handling-interactions) explains that a pressed Boolean can miss a press and release within one frame. When a visible contact response matters, collect paired events, track the matching press, cancel the old return and start the next response from the current value. An instant cue can decay briefly. Never delay the click for an animation. Keep a static held state with movement disabled.
- Commit domain state once from the accepted event. Drive totals, selected markers, count and accessible descriptions from that state. Do not emit effects in composition, on animation completion, from restored values or by observing arbitrary state changes. Cancelled, disabled and unchanged inputs stay silent. Avoid duplicate announcements of rapidly changing digits.
- Design for the next tap. If a new control appears where a finger just lifted, test a second tap at that **same coordinate** before settling. Prefer spatial separation. If necessary guard only a repeated touch that would trigger the replacement action. Preserve intentional steps, input elsewhere, keyboard and accessibility actions. Treat network idempotency separately.
- Keep the stable owner of motion mounted. Animate drawing or placement when possible. Reserve final space before changing text. Do not leave fading controls interactive, focusable or visible to accessibility. Avoid re-decoding images or creating large allocations as the state changes. Do not synchronize business state to a fixed delay.
- Use project timing and [motion guidance](motion-engine.md). As starting points, try a brief return near 100 ms, a local marker near 160 ms or a larger transformation near 240 ms. Test under interruption. Skip gratuitous entrance sequences, constant movement, sound and artificial waiting.
- Honor [system motion scaling](https://developer.android.com/reference/kotlin/androidx/compose/ui/MotionDurationScale). At scale zero a Compose animation finishes on the next frame callback. Do not scale twice. An additional app preference may choose final values directly. Preserve focus, static contact, current selection, error and confirmation independently. Test changing the preference during motion.

## Native tactile feedback

Use haptics sparingly where users benefit from feeling a detent or an accepted change. Some flows need none. Reuse an established system action or host feedback first. Avoid stacking a custom buzz on top of a component’s existing effect. Do not invent vibration sequences, force settings or request extra permissions for a simple control. Keep a visible alternative. Follow [Android haptic design](https://developer.android.com/develop/ui/views/haptics/haptics-principles).

For a custom action a single `View.performHapticFeedback` call without override flags honors [view and system preferences](https://developer.android.com/develop/ui/views/haptics/haptics-apis). Check the [available constants](https://developer.android.com/reference/android/view/HapticFeedbackConstants) against both compile and runtime SDKs. A selection can use `SEGMENT_TICK` on API 34+ and a compatible lighter tick on earlier versions. `CONFIRM` is available from API 30. Silence is valid if no suitable effect exists. A reduction in animation is independent from the user's haptic preference.

[AppFeedback.kt](../examples/AppFeedback.kt) contains an injectable event sink and a contact response. For a synchronous local selection, use the actual current owner of the value, for example inside its click handler with a sink remembered at screen scope.

```kotlin
val feedback = rememberAppFeedback()
AppChoice(label, selected = chosenId == id, onClick = {
    selectWithFeedback(id, feedback) { next ->
        if (next == chosenId) false
        else {
            chosenId = next
            true
        }
    }
})
```

A quantity step is a discrete choice, including reaching zero. On API 34+ prefer the ordinary segment tick for this kind of detent. Reserve finer texture effects for interactions that truly need them. For earlier APIs use an available, semantically appropriate option or remain silent. In the sample, both the stepper and a selection can request `AppCue.Selection` once. Keep success cues distinct.

### Check the result on hardware

For authorized device testing, distinguish four levels of evidence. The reducer accepted the event. The view received one intended constant. The OS recorded completion. The user actually felt it. No earlier level establishes a later one.

- When available, examine app-scoped vibrator service diagnostics for the exact test window. In a local ADB session filter `dumpsys vibrator_manager` in memory to this package and these timestamps. Diagnostic format and access vary. Keep only aggregate action, constant and status. Never disclose unrelated apps, user input or identifiers. Do not disturb a live user session or change phone settings. Missing logs mean unknown.
- Read all package-matched records in the action interval. Some devices append older history after recent events. Never take a fixed tail first. Use the local [diagnostic procedure](device-audit.md) when applicable.
- A `finished` entry supports OS completion. `ignored_unsupported` indicates that this request fell through on this device. If a discrete step maps to an unsupported texture, choose an appropriate standard tick that the same device completed for an equivalent interaction. Retest the affected actions and their silent paths. Do not retry on every click, use a second motor API, disable user preferences or special-case a device model.
- A suppressed effect due to policy, system settings or the view is a silent outcome to respect. The [Android haptics guide](https://developer.android.com/develop/ui/views/haptics/haptics-apis) distinguishes optimized effect support from a platform fallback. Hardware capability lists alone do not establish delivery. Treat a human report about strength or comfort separately.

For a server operation treat acceptance, success and failure separately. Provide progress only for real work. Preserve the input and retry path on failure. A test sink records event type and count. A successful return from an Android call still cannot certify motor strength, quality or user comfort.

## Check the frames between screenshots

For a speed, total, quantity or other actionable number, never show a hybrid of two readings. Render the whole current number and sign in one layout pass. Rolling independent digits can briefly turn 99 → 100 into 199. Avoid a crossfade between different labels in the same area. Use motion for the associated indicator, selected object or spatial relationship. Compare real pixels and the semantic value on 9 ↔ 10, 99 ↔ 100, missing ↔ available and estimated ↔ measured, where applicable. Include label changes, RTL and large text. A changing region can be wrong even when its endpoints pass.

During navigation, ensure only one set of controls owns input. Tap again the moment the destination appears ready. A nearly settled spring can keep a hidden overlay intercepting touch. Test a replacement control, an interrupted close, an invalid action after loss of access, and a failed write below the fold. Keep the error near its source, visible and announced.

At each stage examine the exact region that moves and its neighbors. Trace the path of a sliding outline across the text. Fade or mask intersecting strokes while preserving a clear selected state. Reveal secondary copy once its whole line fits. Keep a single visible selected marker while the next check draws. Avoid cropping content against a moving inner edge. Inspect reverse transitions separately. A shared photo must not cover an already interactive tab or focus ring. Try to operate that tab while the photo returns. Maintain contrast throughout the usable portion of the transition.

When the focused control is replaced, move keyboard focus to a logical next action only when appropriate. Do not steal focus during touch or restoration. Ensure a direct visit to the confirmation communicates what changed, how many, and the current result. Keep step actions separate and avoid a chain of duplicate accessibility announcements.

Use the motion catalogue for concrete mechanics. MOT-001 covers contact, MOT-003 through MOT-005 cover markers, MOT-008 handles counts, MOT-009 covers replacement, MOT-023 through MOT-025 cover navigation and measured tabs, MOT-029 covers success and MOT-030 covers motion reduction. Choose the relevant cases and run their checks.

## Where successful end states can hide a failure

- Check the active mark and the unchanged surrounding material separately on hover, down, hold, up, cancel and reversal. A generic full-column overlay can flash through a moving or translucent selection. Keep the full semantic and hit area. Localize feedback to the control, preserve a visible focus indication and verify the untouched background with a second crop. Include horizontal and stacked alternatives where applicable.
- Change a secondary value during an in-flight animation. Keep current data authoritative after the next frame and on completion. Cover alternate inputs under a modal and in a visible second pane. See [phone testing](device-audit.md) for paired device evidence.

- For replacement, fade, drawer and sheet transitions, pause immediately before the incoming command becomes visible. Try a coordinate tap where the hidden control would be. Check the active accessibility tree and keyboard focus. Raw unmerged descendants alone cannot establish that input is possible.
- On return, try a real pointer tap at the first moment a control looks usable. A semantics action bypasses hit testing. Verify its effect once, then reverse the gesture slowly across the boundary and check both focus and wasted work. Sample the frame and the actual event against the same test clock.
- Record the bounds of a fixed action during normal, longest, missing and estimated readings, including a line wrap at large text. A previous centre outside the new target is a reachability problem even when every individual target meets the size minimum.
- If a switch makes values hypothetical, retain useful comparison and explicitly label the condition in both the rendered and spoken UI. Check it after a failed write or a quick change of mind.

## Evidence for the primary path

1. Exercise actual controls with test input. Check held contact, a very fast tap, a cancelled hold, changing direction, repeated input and return. Verify the current amount and visible selection after every change. Inspect focus, semantics, the constrained width, large font and RTL.
2. For motion use a [controlled test clock](https://developer.android.com/develop/ui/compose/animation/testing). Disable auto advancement before the input, advance in frames, align the first composition and draw, and observe contact, at least one intermediate state and rest. Compare the relevant region or assert measured position. A changed frame somewhere else proves little. Inspect the sequence for jumps. With a paused clock, step individual frames and align the first committed frame to the matching semantics. A still from before the recomposition is not the beginning of an animation. Use [local frame inspection](fast-previews.md) where useful. Restore the clock in cleanup.
3. Repeat with reduced motion. Check the final value immediately, no delayed movement, and a visible nonmoving cue. Count accepted effects separately. Exercise silence after cancellation, duplicate, disabled input and restore. Keep an actual system-scale test separate from an app flag.
4. Report only observed evidence. A still validates a single moment. A clocked sequence shows temporal behavior under test. On-device frame timing requires an actual device measurement. A haptic event log proves invocation. Human judgment is needed for how the feedback feels in hand. Mark unavailable evidence NOT_RUN. Never claim a preview was installed.

For comparison shots settle the real component or capture a specified time with test-only controls. Keep production defaults live. Preserve any explicit no-motion rule in its stated scope. Keep prior comparison implementations frozen when evolving a separate runnable product.
