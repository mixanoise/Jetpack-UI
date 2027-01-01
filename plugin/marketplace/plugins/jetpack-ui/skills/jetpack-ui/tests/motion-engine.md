# Manual motion acceptance cases (not executed)

1. Rapid tap and release: no obsolete target queue; action dispatch remains correct.
2. Disabled button: no click, no press animation, distinct visual feedback.
3. Keyboard focus and activation: visible focus, correct semantics and stable bounds.
4. Toggle app reducedMotion mid-transition: settle without spatial motion; preserve content.
5. System animator duration scale 0 and nonzero: verify final state and no artificial delays.
6. Drag release/cancel/new drag: position continuity, valid final state and no stale event.
7. Nested scroll and RTL: correct gesture arbitration and direction.
8. Navigation/back interruption: correct back stack, no duplicate controls or delayed actions.
9. Visibility exit: no obsolete focus or click target; status remains accessible.
10. Background/dispose/resize: no unnecessary repeating work or lost logical state.
11. Controlled-clock UI test: assert intermediate and final states with deterministic time.
12. Runtime performance: compare jank/frame timing on representative device and document results.

## Live product regressions

- Trigger down and up in one frame. Verify the actual value changes once and the local contact response is detectable if specified. Hold, cancel by scroll and release outside. All cancellation paths must leave no lingering contact or confirmation.
- Inspect the selected marker at rest, halfway and after retargeting. Labels and tap centers remain in place. Confirm only one currently selected node, including the reduced alternative.
- Replace an action with another control. Repeat the touch at the old center and both edges before settling. Then press the new targets intentionally twice. Check for accidental inverse actions, lost repeats and duplicate accessible controls.
- Cross 9 to 10 and 99 to 100 in both directions. Under large font and RTL, check reachability and the displayed total. Reopen from Back and rotate. Values must persist as specified with no replayed cue.
- Inject a recorder for haptic requests. Verify a single event on an accepted detent or confirmation, zero on restore, duplicate choice, scroll, cancellation and disabled input. Repeat with a disabled sink. Separate system policy, motor and human checks from event counts.
- Compare a settled preview and a live session using the same component. A screen that meets screenshot criteria alone has unverified runtime quality.
- On an authorized phone compare per-action request counts with app-specific OS completion, unsupported or policy-suppressed statuses when available. Exercise both directions and the last step. Reconcile an unsupported effect with a compatible semantic choice and recheck. Never add a second pulse to compensate.
