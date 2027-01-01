# Check a Compose user journey

## Quick guidance

Pass scenario or scenario_path to review for live UI. Check a cancelled press, a meaningful state change and return. Verify the first failure before editing.

Use live `review` on authorized, trusted Kotlin. The offline Android host executes local code outside a sandbox. Each viewport starts at the entry point and runs the same steps. Saved `snapshots` cannot replay input.

## Review and recheck

Example arguments for `review` on the reading shelf fixture, with local paths adjusted to your project.

```json
{
  "source_path": "C:/work/tests/fixtures/reading/ReadingShelf.kt",
  "composable": "ReadingShelf",
  "primary_label": "Tide Almanac",
  "scenario": {
    "steps": [
      {"action": "cancel", "target": "Tide Almanac", "unchanged": true},
      {"action": "tap", "target": "Tide Almanac", "expect": ["Mark as read", "Back"]},
      {"action": "tap", "target": "Mark as read", "expect": ["Finished", "Mark as unread"]},
      {"action": "back", "target": "Back", "expect": ["My shelf", "2 finished"], "selected": "Tide Almanac"}
    ]
  }
}
```

For reuse, save the inner object containing `steps` as UTF-8 JSON. Replace the entire `scenario` field with `"scenario_path": "C:/work/shelf.json"`. Supply only one form. Keep it within 64 KiB and 1–16 steps.

After an edit, call `recheck` with the previous response's exact `report_path` as `baseline_path`. The contract, state and viewports carry over. Repeat `fixture_path` if used. Start a fresh review when changing the journey.

```json
{
  "source_path": "C:/work/tests/fixtures/reading/ReadingShelf.kt",
  "composable": "ReadingShelf",
  "baseline_path": "C:/work/check-123/review-0123456789abcdef01234567.json"
}
```

## Steps and evidence

- `tap` and `back` touch a displayed, enabled control. Give `back` the label of the screen's return control. System Back remains untested. `cancel` holds, captures and cancels a touch. By default it checks that merged state and offsets return to their pre-press values.
- `target` must identify one clickable node by text, description or click label. Use a literal phrase with word boundaries, ignoring case and repeated spaces. Missing or ambiguous targets fail. Write explicit checks for the result of each tap.
- `assert` takes no target and needs a check. On any step, `expect` and `absent` take 1–12 phrases per field, each up to 180 characters. `selected` and `unselected` each take a control label and require explicit Compose selection semantics. `unchanged` compares merged state and scroll offsets.
- `scroll_to` reveals an existing clickable target in a scroll container. For a return check, record the step index after scrolling and use e.g. `"same_scroll_as": 2` on the later step. Steps start at 1 and 0 is the initial view. Compare published offsets and verify that the original offset was nonzero before claiming restoration after scrolling.
- Inspect the first failed step, its PNG and merged semantics. Subsequent steps in that viewport are skipped. Look in the saved report for step captures and hold frames. Text checks can see off-screen composed nodes and miss uncomposed lazy items. Check actual visibility in PNGs. Use a single in-place window. Dialogs, popups, TalkBack output and physical feedback need separate checks.

## Render host

`host_mode` defaults to `warm` for repeated work. The host can reuse build resources while each invocation captures fresh evidence. For a diagnostic comparison, set `"host_mode": "cold"` to use a disposable project. Shared Gradle caches may still be populated. Measure first and repeated renders separately with identical inputs.
