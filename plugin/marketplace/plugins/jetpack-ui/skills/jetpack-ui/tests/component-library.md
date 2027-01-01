# Component Library acceptance scenarios (not executed on Android)

1. New project without Material: use Runtime/UI/Foundation only; no Material imports or added artifacts.
2. Existing project with Material: report conflict and plan targeted migration; do not silently remove unrelated dependencies.
3. Theme changes: all seven basic examples use the custom token API. Verify light and dark rendering.
4. Button: verify click, disabled, focus, pressed and caller-owned loading gate.
5. Toggle: verify checked/unchecked semantics, keyboard, touch and caller-owned state.
6. Field: verify editable text, label, error, focus, IME, selection, scaling and disabled behavior.
7. Card and empty state: verify passive card and actual optional recovery action.
8. Test compact/wide, RTL, large fonts, contrast, 48 dp targets and keyboard traversal.
9. Build against actual project dependencies and inspect dependency graph.
10. Missing Android toolchain: report unverified build, renders and accessibility rather than pass.
8. AppChoice distinguishes selection with a radio mark and semantics. Verify pressed feedback on selected and unselected rows, cancellation, keyboard, focus and disabled handling. Check secondary button feedback separately.
