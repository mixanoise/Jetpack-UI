# Everyday Android product UI

## Quick guidance

Make the main decision and next action visible together. Distinguish exceptional states in words. Use real content to test the most constrained state.

Design the interface someone would use for the twentieth time. Apply to everyday applications, mockups, new concepts, high-end UI and product redesigns. Approved designs, faithful references and scoped product requirements take priority.

For substantial original layouts with design freedom, use [Independent product layouts](product-alternatives.md) before implementation. Preserve approved structure for faithful references, narrow fixes and component-only work. Use the job table below as a checklist of user needs. In substantial open work, test a different way to group, compare or act on the content before settling on a familiar arrangement.

## Start with real work

- Identify what a person came to find, compare, edit or confirm. Define where they came from, the next decision and what happens on return. Preserve relevant selection, filters, navigation and scroll context.
- Use familiar placement for back, titles, search, selection and primary actions. Use bottom navigation for real peer destinations only. Omit fake tabs, signal bars, home handles, ornamental menus and decorative phone frames. Inherit real insets from the host.
- Use the content of a believable day. Show varied record lengths, relevant timestamps, meaningful names, amounts and states. Dates, counts, units, totals, time windows and parent summaries must reconcile. Use fictional demo data. Keep design rationale, debug labels, placeholder copy and marketing slogans off operational surfaces.
- Check the scope of a number on return. If a row starts showing a selected option, pair it with its actual value. For example, keep the starting price for an unconfigured item, show the unit price for one variant, distinguish quantity from subtotal, and restore the starting price after removing the last item. Reconcile rows and totals across changes.
- Match density to the task. A working list should expose enough records to compare before scrolling. A form should show the current choice and how to correct it. A focused decision can have generous space. Avoid arbitrary item counts and dashboard templates.

## Select the structure from the job

| Job | Useful structure | Detail that matters |
|---|---|---|
| Triage records | Aligned list with relevant search and filters | Distinguish sender, preview, time and unread state. Retain context on return. |
| Choose availability | Calendar or time matrix with explicit confirmation | Distinguish unavailable from selected times. Update the original schedule. |
| Check an account | Primary number, period and grouped history | Align amounts, use consistent precision and explain changes without depending on color. |
| Compare inventory | Real products, relevant attributes, prices and availability | Use actual content photos when they inform the choice. Avoid invented stock or substitute artwork. |
| Edit a record | Current values, native input, constraints and save | Show a keyboard-safe action. Preserve changes on failure and make cancellation clear. |

Use other patterns when appropriate. A chart needs a question, accurate labels, units and an accessible equivalent. Maps, photos and document previews can be primary content. Avoid illustrating the domain noun. A financial app does not need drawings of bank cards. Use Canvas when geometry communicates or operates something, including crisp icons, charts and specialist controls. Preserve real text and interactive components.

## Craft at phone scale

1. **Hierarchy.** Set a few type roles with coherent line heights. Start around 15–17 sp for body, 12–14 sp for metadata and 20–28 sp for an ordinary page title where appropriate. Use emphasis sparingly. Support scripts, font scale and real translations. Keep decisive amounts, actions and labels intact. Truncate previews deliberately.
2. **Alignment.** Align text starts, repeated baselines, values, dividers and leading controls. Use stable trailing columns and account for the widest amount or state. Try 16–24 dp screen gutters with tighter internal spacing. Prefer a clear rhythm over filler. Check optical centering of icons and badges.
3. **Surfaces.** Distinguish content, grouped areas and transient overlays through tonal steps, fine dividers, restrained elevation or a scrim where functional. Use depth for real layering. Avoid putting every row in a card. Avoid arbitrary gradients, glossy badges, rows of pastel icon tiles, chip clutter and stacked floating panels.
4. **Controls.** Prefer familiar Foundation behavior and existing components. Use a coherent icon family, typically 20–24 dp icons with at least 48 dp hit areas. Avoid emoji buttons and Unicode imitations of icons. Provide descriptions, selection semantics, focus order and press feedback. A chevron implies navigation. Remove unsupported actions.
5. **Identity.** Express personality through type, spacing, density, icon geometry, usable interactions and a deliberate accent strategy. Keep this system across the flow. Reuse strong conventions. For variants, change information priority or interaction when it helps the task. Never randomize a product to prove novelty.

## Acceptance

- At phone size check what can be done immediately and what can be compared without opening every item. Inspect long rows and the most constrained state. Verify active, disabled, selected and actionable areas.
- In prototypes wire visible affordances to local actions or navigation, or explicitly disable them with a meaningful reason. In production preserve real state and cover applicable loading, empty, error, offline, retry, cancel, restoration and confirmation paths. Do not invent backend success.
- Check default text scale, the requested viewport, reflow, contrast, keyboard and accessibility as available. Distinguish code review, preview, interaction and device evidence. A polished screenshot cannot prove usability or production readiness.
- If the content is hard to scan, fix ordering, spacing, text alignment or control behavior first. Judge differences by their benefit to a user. Do not award points for novelty alone.

## Check a change of priority

Test the state immediately after the primary action and after returning. A result should retain its object, distinguishing details and current amount or deadline. When both a time and an interval matter, derive them from the same fixture and identify which one is an estimate. Distinguish a hold deadline from an expected completion time. In groups of status rows include the item's own status in its accessible reading order, even on direct focus.

Where cancellation is destructive or reverses a commitment, avoid replacing the original action with its opposite in exactly the same hit region. Verify that a second quick tap does not silently undo the first. Keep cancellation reachable and clearly named. Do not invent a confirmation step when the brief requires direct action.
