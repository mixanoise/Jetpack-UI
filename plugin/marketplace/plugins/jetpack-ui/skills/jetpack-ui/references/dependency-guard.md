# Material-free dependency guard

## Quick guidance

Check imports and actual dependency reports separately. Reuse approved Foundation primitives. Report pre-existing Material separately from delivered UI.

The skill must not add or use Material 2, Material 3, Material icon packs, ripple artifacts or Material adaptive modules. Reject Kotlin package references in `androidx.compose.material` and `androidx.compose.material3` namespaces, and dependencies in those Maven groups or subgroups. Standalone `androidx.compose.foundation`, `androidx.compose.ui`, `androidx.compose.runtime`, `androidx.compose.animation` and non-Material AndroidX libraries are allowed when justified. The optional scanner also flags classic Android `com.google.android.material` dependencies as a conservative safeguard against introducing a Material UI stack. If the host app already uses them outside the target Compose UI, report the conflict; do not remove existing dependencies without authorization.

## Three separate checks

1. Inspect Kotlin sources, Gradle scripts and version catalogs (including aliases and convention plugins). The lexical scanner detects explicit coordinates and fully qualified names, not dynamically constructed strings or every possible alias. Comments and documentation in scanned files can yield conservative matches. Review findings; do not auto-delete.
2. Obtain Gradle `dependencies --configuration <actual configuration>` reports for every relevant module and compile/runtime variant. Review unresolved nodes and conflicts; inspect `dependencyInsight` for their origins. A single report or scanner success is not proof of project-wide absence. A report is trusted as input only if the user/agent knows its provenance and coverage.
3. Build and test the app with the selected configurations; inspect actual runtime and accessibility independently.

Run the read-only Python 3 scanner from the skill directory:

```sh
python3 scripts/check_material_free.py /path/to/project --report /path/to/debug-runtime.txt --report /path/to/release-runtime.txt
```

No Gradle tasks run automatically. No network, file writes or dependency changes. Exit 0 means the scanned scope contains no matching forbidden tokens and the supplied reports look like Gradle dependency trees with no recognized unresolved markers; it does not establish complete coverage. Exit 1 means forbidden text/coordinates were found. Exit 2 means incomplete scan, missing reports or invalid/unresolved reports (unless a forbidden match already gives exit 1). Without reports, source-only clean is explicitly incomplete. The CLI prints a JSON record with scanned files, findings and limitations. Skips hidden/build/cache directories and symlinks. Pass actual project root and reports; do not use a partial file or hand-written report as verification. On platforms without Python use the manual checklist.

The lexical guard recognizes spacing and backticks in common Kotlin paths and scans XML. An isolated Gradle group exclusion is ignored only when it occupies the whole statement line. A same-line declaration is still reviewed. For supplied Gradle text, color codes are stripped and unrecognized dependency branches or unresolved nodes leave the check incomplete. Use UTF-8 plain text and inspect the configuration names and actual output manually. A lexical result alone cannot certify coverage.
