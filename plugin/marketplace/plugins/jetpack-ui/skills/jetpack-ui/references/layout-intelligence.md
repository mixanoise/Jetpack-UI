# Design Intelligence: layout, hierarchy and composition

## Quick guidance

Use available window constraints. Keep related values aligned and the main action reachable. Test expansion, scrolling and the longest content together.

## Compose a screen from meaning

Inventory content and interactions; classify each as primary task, supporting information, secondary action, navigation or feedback. Order by user need, not by available components. Identify one visual anchor for a focused screen; dense workflows can have multiple coordinated anchors. Define the reading order, scroll boundaries, and how each section leads to the next action. Use proximity/alignment/whitespace first; introduce a distinct surface when it communicates grouping, interaction, elevation or state.

Use [Product UI](product-ui.md). Distinguish logical reading order from placement. Use a single column, grid or combined regions according to the task and screen. Keep bars and sticky actions only if useful. Protect scroll and focus with IME visible.

## Layout recipes for familiar tasks

Use these as content checklists. Arrows indicate dependencies. A screen may express several dependencies at once in a shared spatial region.

| Screen | Prioritize | Structure | Compose starting point |
| --- | --- | --- | --- |
| Dashboard | Primary metric/task and timeframe | Summary -> meaningful comparison -> details | Custom screen layout if needed; LazyColumn for long content; rows for aligned metrics |
| List/search | Find and compare items | Search/filter -> result count/status -> scan-friendly rows | LazyColumn with stable keys; clear selected/empty/loading states |
| Detail | Identity and action | Summary -> key facts -> detail sections -> context action | Scrollable content or lazy list; adaptive detail pane when appropriate |
| Form | Completion and recovery | Clear labels -> logical groups -> validation -> submit | Column/scroll or LazyColumn as needed; proper keyboard types, IME and focus |
| Discovery | Useful choices and imagery | Meaningful category/search -> curated content -> list/grid | LazyVerticalGrid when items benefit from columns; maintain readable card content |
| Settings | Find/change preferences | Groups of labeled rows, current state, explicit destructive action | ListItem or equivalent semantic row; avoid cards for every toggle |

These are patterns, not mandatory APIs. Verify APIs and dependencies in the actual project. Keep layout primitives simple; do not use custom measurement or absolute coordinates to force a screenshot match when ordinary constraints work.

## Spacing and proportions

Start with a small scale, e.g. 4, 8, 12, 16, 24, 32, 48 dp. Choose compact outer margins around 16–24 dp where appropriate; inside groups use smaller gaps than between groups. Optical corrections can be explicit exceptions. Maintain alignment across adjacent sections and numeric columns. Prefer content-driven heights and widths constrained by the window. Avoid adding spacers solely to make a mockup fill one device. Visual dimensions are not touch target dimensions: preserve at least 48 dp interactive targets in Android touch UI, and avoid overlap.

## Adaptive transformation

- Compact windows need one clear reading path. Use a single column for sustained reading. Allow local side-by-side, interlocking or layered regions when the relationship benefits from them and labels fit. Reflow if space is insufficient.
- Wider: choose increased content width, centered readable max width, additional grid columns, list-detail or supporting pane only when task benefits. Do not simply stretch controls or duplicate navigation.
- Short height/landscape: prioritize scroll access; avoid fixed headers and bottom elements consuming all available space.
- Large text/long translations: allow wrapping and growth, reorder or stack actions as needed. Keep critical labels and numbers intact. Use start/end alignment and verify RTL if relevant.
- Preserve state and task continuity during resizing. Check content with IME, insets, font scaling and varying item counts.

## Diagnostic questions

1. Can the primary task be located in the first meaningful viewport without relying on color alone?
2. Does each container have a reason? Would alignment and spacing communicate the same thing more clearly?
3. Are related items visually closer than unrelated sections? Is the strongest visual weight assigned to the highest user priority?
4. Can a narrow, short, wide or large-font window still complete the task?
5. Does the screen remain coherent when data is empty, loading, long, erroneous or at extreme values?

Record concrete corrections: location, problem, change, expected benefit, verification. Do not claim an observed alignment, clipping or readability issue without source or render evidence.
