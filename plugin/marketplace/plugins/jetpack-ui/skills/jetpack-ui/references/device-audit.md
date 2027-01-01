# Phone testing and device evidence

## Quick guidance

Check real focus, input cancellation, Back and restoration on an authorized device. Without a device mark those checks NOT_RUN. A preview cannot establish them.

Use this for an authorized Android run or a review of supplied device evidence. A request to review files alone supplies no authority to install software or operate a phone. Respect a screenshot-only brief. A specialist reads the scoped evidence. One parent operates the device and owns the input sequence.

## Establish the target before interaction

1. Identify the intended device and installed package. Check version, variant, signing compatibility, saved user choices, OS version, window and density, system text scale, rotation, input mode, motion and haptics when relevant. Check that the phone is unlocked and the intended app is in front before input. Pause if another person starts using it. Never dismiss a lock or press through another app.
2. Use the existing authorized installation path. Prefer a data-preserving update when requested. A signing mismatch is not permission to uninstall. Keep secrets outside the repository, screenshots, bundles and logs. Separate the package with test credentials from distributable artifacts.
3. Freeze the initial UI, source and available evidence. Include the tested application revision and the relevant build or fixture in the snapshot. Attach later measurements to that same build. Before updating or restoring, read the choices again. If a user has changed them since the baseline, preserve their latest choice. Verify restoration after testing. Do not alter actual driving conditions, global preferences, permissions or private data to manufacture a test.
4. Redact or crop identifying details locally. Keep the button, comparison and moving edges required to judge the issue. A map, a notification shade, coordinates and other apps' events rarely belong in a handoff. Collect only targeted diagnostics. Scope temporary files to the test and clean them up.

## Trace an action across surfaces

Start with the primary job. Use the same input, state and window for the baseline and the revision. Log the expected outcome and the observed outcome separately. A short set of transitions catches errors that settled screenshots miss.

| Probe | Check |
|---|---|
| Tap, hold, hover, keyboard focus, cancel, then fast A→B→A | Check the first visual response, accepted change, cue count, reversal and final persisted value separately. A cancelled or repeated selection must not trigger a second commit. |
| Moving selection over stable content | Compare the mark itself with a separate region that must stay still. Check the area outside the moving surface while the pointer is down and while it exits. A broad gray press veil, a second highlight or a trailing shadow can read as a flash. Keep the full hit area. Make the visible feedback local to the selected control. Keep an unmistakable keyboard indicator. |
| Modal, sheet or two-pane layout | Check taps, keyboard shortcuts, assistive actions and focus during entry, reversal, exit and the first available frame. A global shortcut must obey the actual action's availability. If the action remains visible beside the pane, test it there too. Use a control run without the shortcut. |
| New data while an animation is running | Deliver an update that changes only a secondary value, direction, precision or availability. Check subsequent frames and completion for an older animation writing over the new value. |
| Home, resume, notification, rotation and recreation | Check which task and activity returned. A second activity can imitate a lost selection. Compare the visible choice, actual side effect and recovery. Inspect exactly what a system-settings link or notification action will do. |
| Slow device, unavailable service or lost signal | Check truthful status, usable recovery and restoration. Prefer controlled fixtures for denial, errors and restricted capabilities. Keep simulated and physical results separate. |

Use [interaction feedback](interaction-feedback.md) for accepted actions and silent paths. For authorized haptic diagnostics filter to this package and interval. Separate a request, OS completion, suppression, unsupported effects and a person's report. Never retry with a second vibration on each tap or bypass preferences. A keyboard, touch or mouse event injected through ADB tests the path it reaches. It cannot establish physical comfort.

Inspect the entire authorized action window before slicing the results. Some phones place a historical summary after the most recent events, so taking the last lines can remove the very events under test. Mark the device clock immediately before and after the action, account for clock changes and filter to the exact app. The optional local helper reads text on standard input and returns only aggregate results.

    python3 -B scripts/device_haptics.py --package example.app --start "2027-01-01 09:00:02.000" --end "2027-01-01 09:00:03.000" --expected 1 < app-only.txt

Supply a recent package-only vibration excerpt. The example uses shell input redirection. In PowerShell pipe the filtered text into Python. The interval includes the first timestamp and excludes the last. The tool marks duplicates, unsupported effects, policy outcomes, ambiguous formats and count differences for review. Missing records do not prove silence. Verify the no-op path with an application-level event count as well. Do not infer causation when outside input occurs between the two timestamps. Repeat the action in isolation.

## Accessibility evidence

A flattened UI dump can separate a clickable parent from a labelled child. It can also omit state descriptions, action labels, focus or roles. Retain ancestry and bounds where available. Check merged Compose semantics and the platform accessibility node, including the current state. Verify the selected role, value, enabled state, action, focus and label in context. Record the spoken TalkBack result only if it was actually heard. A missing field in an export is an evidence gap, not proof of missing speech.

## Timing without false passes

When profiling is in scope, compare like builds, window sizes, content, device state and refresh conditions. Record temperature or thermal status and avoid stressing a hot phone. Separate first use, warm cycles, return and undisturbed rest. Preserve misses in the first frames even when a long transition has a low p95. A debug sample helps locate work, and needs a representative release measurement before a shipping claim.

From a host shell, capture two local dumps of the same package and process around one action. Substitute the intended device and package. Keep files private. Do not reset shared counters. Avoid recording a video, traversing the UI tree or injecting any other input inside the measured interval.

    adb -s DEVICE shell dumpsys gfxinfo PACKAGE framestats > start.txt
    # Perform the one intended action, then wait the agreed interval.
    adb -s DEVICE shell dumpsys gfxinfo PACKAGE framestats > end.txt
    python3 -B scripts/device_frames.py start.txt end.txt --package PACKAGE --window-ms 250

Add `--idle` only for an untouched interval. The local helper uses the new rows in a single rendering window. It compares Android's counters separately from sampled frame deadlines, computes durations from intended vsync to frame completion and isolates the first window from the first new timestamp. The first window does not measure touch-to-photon latency. Check sampling gaps, rollover, resets, excluded frames, nonzero input markers in a rest sample and discrepancies between totals. Input IDs are clues, not a reliable account of who interacted. Unsupported formats and multiple windows require separate evidence. Exit 2 asks for review or recapture. Exit 0 reports observations only.

Inspect the worst early frames as well as repeated totals. For a suspected remount, count actual composition lifetimes, observers and redraws across a slow reversal. Retaining geometry must not leave hidden work, pointers or accessibility actions active. Remeasure first entry, steady state and return after changing one bottleneck. Never present a low frame count alone as proof of smoothness.

## Close the review

For a substantial interactive phone audit use `agent_brief.py plan audit --device`. Add `--performance` for measured speed and `--fixed` to preserve approved layouts. Include `--device` on the relevant handoffs. A still-only device review uses `--static`. An ordinary interactive audit can use `--motion` without operating a phone. The plan lists required gates and proposes reviewers. Only real role reports count.

For a formal interactive ledger, copy the planned gates and validate them independently of the submitted ledger.

    python3 -B scripts/validate_agent_run.py review.json --require interaction --require motion
    python3 -B scripts/quality_runner.py --ledger review.json --require interaction --require motion --require performance

Use the last requirement only for a performance assignment. Include actual project and dependency reports for project checks. An audit remains read-only unless the user authorizes fixes. After a fix, repeat the failing path, adjacent cancellation and return paths, capture the new build, and have affected reviewers evaluate the new snapshot. Report residual failures, unrun cases and device limitations. No log or validator authenticates a review by itself.
