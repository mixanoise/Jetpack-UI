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
