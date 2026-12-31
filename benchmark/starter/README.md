# Compose benchmark starter

Neutral empty Android project. No skill, custom theme, design tokens, example UI,
reference solutions or task-specific code. Use the same snapshot for both arms.
Requires JDK 17, the bundled Gradle Wrapper 8.9 and SDK 35; the pinned Gradle
dependencies are identical to the Design Lab where applicable.

    ./gradlew :app:assembleDebug :app:verifyMaterialFree
    # Windows: gradlew.bat :app:assembleDebug :app:verifyMaterialFree

After the task, add the requested tests; capture actual emulator output. Audit-only
tasks do not need an Android project. This starter is not a completed task.

The evaluator, not the model, must independently inspect the resulting dependency
graph and build output. Do not accept a modified guard task as evidence of compliance.

## Strict Material-free tooling

Full `ui-tooling` 1.7.6 pulls Material transitively and is intentionally omitted.
`ui-tooling-preview` annotations remain, but interactive IDE Preview rendering
is not promised in this configuration. Use actual emulator/device rendering.
No dependency exclusions or weakened verification rules are used. Recheck the
resolved graph on every dependency change.
