# Design Lab verification protocol

Record commit, tool versions, device, density, window bounds, font scale, theme,
build exit status, test logs, and screenshots. All checks below start NOT_RUN
until actual evidence exists. A static import check is not a dependency graph check.

| Gate | Procedure | Initial status |
|---|---|---|
| Build | assembleDebug; save APK and log | NOT_RUN |
| Dependency graph | verifyMaterialFree; retain task log | NOT_RUN |
| State logic | testDebugUnitTest | NOT_RUN |
| UI actions | connectedDebugAndroidTest on API 35 emulator | NOT_RUN |
| Compact | 360dp width; capture top and scrolled sections | NOT_RUN |
| Expanded | 840dp width; inspect both panels and focus order | NOT_RUN |
| Appearance | light/dark/system, contrast in actual render | NOT_RUN |
| Large text | 1.3x and 2.0x; no clipping or blocked actions | NOT_RUN |
| Accessibility | TalkBack, keyboard focus, 48dp targets, progress equivalent | NOT_RUN |
| IME and insets | add a task with keyboard shown, rotate, check bars | NOT_RUN |
| Restoration | rotate with edited text, selection and completed tasks | NOT_RUN |
| Motion | toggle reduced motion, check that progress still updates | NOT_RUN |

Evidence goes outside tracked source (local lab-evidence folder). Use screenshots
from actual Android renders only. Do not infer accessibility from a screenshot.
After a successful integration run, create a separate clean starter for the
benchmark pilot T01, T06, T11, T15, T22, T27. Do not expose the demo as a
reference solution to either arm unless the exact same input is given to both.
