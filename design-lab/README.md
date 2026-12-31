# Jetpack-UI Design Lab 0.1.0

Focus Lab is the first integration sandbox for the Jetpack-UI skill. It demonstrates
a custom design system and real interactions without a dependency on Material 2/3.
It is a hand-authored smoke-test app, not a scored benchmark or evidence of skill uplift.

## Run
Open this directory in Android Studio (keep the sibling jetpack-ui directory).
Pinned initial environment: JDK 17, Android SDK 35, AGP 8.7.3, Gradle 8.9,
Kotlin 2.0.21 and Compose BOM 2024.12.01. These are chosen reproducibility
pins, not claims of latest versions. Use the bundled Gradle Wrapper and
Android SDK platform 35.

```sh
cd design-lab
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:verifyMaterialFree
# Windows: gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:verifyMaterialFree
# With an emulator/device attached:
./gradlew :app:connectedDebugAndroidTest
```

The app compiles four source examples directly from the sibling skill via a Sync
task. The UI uses the existing theme and component implementation. The motion and
engineering examples are compiled as integration coverage, not all rendered.
The lab has local fixture data only; no network, account, or permanent storage.

## Verification
See [QA.md](QA.md). CI (if available) checks compilation, unit tests and resolved
dependency graphs; connected tests and visual inspection remain separate.
Do not treat this lab as the frozen starter for a blind trial: make a clean
separate starter and record its commit before running the benchmark.

## Strict Material-free tooling

Full `ui-tooling` 1.7.6 pulls Material transitively and is intentionally omitted.
`ui-tooling-preview` annotations remain, but interactive IDE Preview rendering
is not promised in this configuration. Use actual emulator/device rendering.
No dependency exclusions or weakened verification rules are used. Recheck the
resolved graph on every dependency change.

## Living design context

The [design directory](design/) records a retrospective draft of Focus Lab, not an approved visual baseline. From repository root, run `python3 jetpack-ui/scripts/living_design.py check design-lab`. Expect REVIEW_REQUIRED until the profile and real visual evidence are reviewed. The token snapshot must match the shared skill token source.
