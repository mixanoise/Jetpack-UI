# Adaptive and accessible design

## Quick guidance

Reflow at compact widths and large fonts. Check wrapping, focus order, roles, labels and 48 dp targets. Show status without relying on color.

## Window adaptation

Use available window dimensions, not device identity or orientation alone. Use Foundation constraints and project-defined width breakpoints, or non-Material window metrics APIs when available. On compact widths, prioritize one focused pane; on wider layouts, consider list-detail, supporting panes, rails, grids or a bounded readable content width. Preserve selection and navigation state across window resizing. Account for multi-window, landscape, foldable hinges/postures when in scope. Avoid merely stretching phone layouts across tablets. Verify current adaptive API signatures before implementation.

## Insets and input

Respect edge-to-edge system bars, cutouts, gestures and IME. Apply root/content padding and window insets at the correct ownership boundary; avoid double-applying insets. Keep focused fields and actions reachable when the keyboard opens. Use proper IME actions and input types. Handle scrolling and content overflow, not fixed heights chosen from a screenshot. Test with compact height, long text, landscape and large font settings.

## Accessibility

A [device export](device-audit.md) may omit state descriptions or separate a clickable parent from its label. Retain ancestry. Check merged semantics, platform nodes and observed speech as distinct evidence. Exercise shortcuts under a modal and beside a panel. Check the former focus target after a cancelled drag and the opener after dismissal.

- Aim for at least 48 x 48 dp touch targets for interactive elements on Android, including small visual icons. Avoid overlapping targets.
- Use semantic labels and roles for actions and controls, selected/toggle states and relevant error feedback. Decorative images/icons should not add redundant announcements; meaningful icons need appropriate descriptions.
- Avoid encoding status only through color. As a baseline, aim for WCAG AA contrast of 4.5:1 for normal text and 3:1 for large text and relevant non-text control indicators; verify against actual rendered backgrounds. Use stronger contrast where appropriate. Disabled controls have different contrast considerations; do not make essential information unreadable.
- Support system font scaling, multiline content, RTL and localization. Prefer start/end alignment over left/right. Do not force text to fit through arbitrary tiny font sizes or clipping.
- Ensure logical focus order, visible focus, keyboard/D-pad accessibility where relevant, and TalkBack reading order. Use existing semantics and state descriptions before introducing custom semantics; avoid hiding descendants or duplicating announcements accidentally.
- Respect reduced-motion preferences and system animation behavior where supported. Motion must not be the only way information is conveyed.

## Test matrix (adapt to scope)

Compact/medium/expanded widths; light/dark; large font; long localized strings; RTL; keyboard open; empty/loading/error/success; screen reader and keyboard; rotate/resize preserving state; relevant system bars and cutouts. Record which checks were actually run. Do not equate previews with accessibility certification.

For a grouped list, move focus directly to an item without first reading the section heading. Include the item's essential state exactly once in its semantics if the heading carries meaning on its own. Check focus on items that are already selected. A selection outline and a focus outline must remain distinguishable. Mirror directional glyphs according to layout direction.
