# Jetpack-UI device results · 31 December 2026

**29 tests passed in Russian and the same 29 passed in English.** Both runs used one physical RMX5056 running Android 16 (API 36). The 58 executions cover 29 distinct tests.

[Machine-readable results](results.json) · [Initial log](initial.txt) · [Russian log](ru-RU.txt) · [English log](en-US.txt)

## What was tested

Codex used Jetpack-UI 3.0.0 to generate screens for Fieldnotes, a temporary Android integration project. All 139 files in the installed skill matched [the source snapshot](https://github.com/mixanoise/Jetpack-UI/tree/ab55e757d2658dd3644f96f86b4a7c174f8c1874/jetpack-ui) after normalizing line endings. The final phone runs include corrections to that project's code and tests. They do not cover the Design Lab app, the neutral benchmark starter or subsequent skill changes.

The project used Java 21, Gradle 8.11.1, Android Gradle Plugin 8.9.2, Kotlin 2.1.20 and Compose Foundation 1.8.2. The corrected project also used Jetpack WindowManager 1.5.0. AndroidJUnitRunner ran through ADB. The normal Gradle connected-test task lacked a cached test-platform plugin.

## Run history

| Stage | Passed | Runner time | Observation |
| --- | ---: | ---: | --- |
| Smoke | 10/10 | 11.130 s | Settings, workout and writing prompts |
| Extended | 20/21 | 32.766 s | A habit test queried the Compose tree before it existed |
| After synchronization | 21/21 | 33.189 s | Waited for the root before querying habit rows |
| Initial complete suite | 22/22 | 32.800 s | Added the screen reconstructed from a screenshot |
| Expanded · ru-RU | 28/29 | 48.158 s | Focus request in touch mode failed |
| Expanded · en-US | 28/29 | 46.959 s | Same keyboard setup failure |
| **Final · ru-RU** | **29/29** | **48.402 s** | All tests passed |
| **Final · en-US** | **29/29** | **52.856 s** | All tests passed |

The keyboard test now enters keyboard mode, requests focus on the first switch, presses Tab, checks focus on the second switch and presses Enter. It verifies both resulting switch states. Each final run includes all 22 earlier cases and seven additions covering locale selection, keyboard interaction, two simulated hinge positions, large text with RTL layout, a short window and reloading persisted data.

## Device captures

| Settings · en-US | Settings · ru-RU | Habit check-in · ru-RU | Workout · ru-RU |
| --- | --- | --- | --- |
| ![Settings in English](settings-en.png) | ![Settings in Russian](settings-ru.png) | ![Saved habit](habits-ru.png) | ![Active workout](workout-ru.png) |

The initial reconstruction differed from the saved English settings capture at 13,838 pixels using an 8/255 per-channel tolerance. After applying the project's typography and components, the English PNG matched that saved reference byte for byte. The Russian PNG matched the Russian project screen from the same run. This comparison applies only to the initial light settings state at 1080 × 2392 px, 408 dpi and 0.9 font scale. Image hashes are in [results.json](results.json).

The lowest contrast between the specified text color and nine sampled gradient points was 12.55∶1 in light mode and 8.45∶1 in dark mode. Both card buttons responded to touch.

## Other checks and limits

- **215/215** installed-skill Python tests passed. Quality Runner moved from 9/10 with one review item to **10/10** after the habit loader was scoped to the database context. Explicit SQL argument types removed two Kotlin warnings. The source scan and four debug compile/runtime graphs for the app and instrumentation tests found no Material dependencies.
- **10/10** [behavioral prompts](../../../jetpack-ui/tests/scenarios.md) met the manual rubric in separate Codex contexts. S03b repeats S03 with the supplied PNG. The six rating positions are mode, design, Compose, accessibility, behavior and truthful validation. A dash marks an inapplicable criterion. The main session scored the responses. There was no blind baseline comparison.
- The screen-size and hinge cases used simulated constraints on the phone. Physical tablets, foldable hardware, TalkBack, an external keyboard, process death and performance were outside this run. The two temporary packages were removed after testing.
