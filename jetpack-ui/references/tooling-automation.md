# Tooling & Automation

Tools are optional, local, explicit and read-only by default. Use Python 3.9+
for scripts; Pillow is optional for pixel operations. Do not install packages,
run Gradle, overwrite files, modify repositories or expand permissions without
authorization. Scripts are diagnostics and generators, not autonomous agents.

## Tools and commands

From the skill directory:

| Capability | Command/script | Scope |
|---|---|---|
| Token compiler | generate_theme.py | Existing resolved-token validation and theme generation |
| Contrast analyzer | ui_tools.py contrast | Opaque sRGB pair only |
| Palette extractor | ui_tools.py palette | Approximate dominant RGB bins; not semantic colors |
| Component generator | ui_tools.py component | Three wrappers using existing AppButton/AppField/AppToggleRow |
| Preview generator | component --preview | Compact light and expanded dark annotation scaffolds |
| Project analyzer | ui_tools.py project | File inventory; not a Gradle graph |
| Compose linter | ui_tools.py lint | Forbidden imports plus heuristic review prompts |
| Dependency inspector | check_material_free.py | Existing lexical scan plus supplied reports |
| Screenshot comparator | compare_reference_images.py | Existing aligned-pixel diagnostics |
| Quality runner | quality_runner.py | Fixed bundled examples plus optional lexical project checks |

Examples:

    python3 scripts/ui_tools.py contrast '#17231B' '#F6FAF7'
    python3 scripts/ui_tools.py palette /path/to/reference.png --limit 6
    python3 scripts/ui_tools.py project /path/to/android-project
    python3 scripts/ui_tools.py lint /path/to/android-project
    python3 scripts/ui_tools.py component --kind button --package app.demo.ui --theme-package app.demo.theme --name SubmitButton --preview
    python3 scripts/quality_runner.py --project /path/to/project --report /path/to/actual-report.txt

The component command prints Kotlin by default; --out writes a new .kt file
only and refuses an existing path. It requires the bundled component API or
a compatible host implementation; inspect before use. Preview callbacks are
demo-only, and generated wrappers are uncompiled. Full ui-tooling 1.7.6 has
a Material dependency: do not add it merely to render these annotations.
Use a real emulator/device for evidence. Do not use a generated preview as
production interaction.

The palette uses a 16-level-per-channel RGB histogram; each bin reports an
actual representative pixel and its approximate population. It rejects
transparent, profiled, animated or rotated images until normalized explicitly.
Never infer brand colors or accessibility from frequencies.

The project inventory skips hidden/generated/build directories, symlinks and
oversized source files; report incomplete coverage. Linter rules are lexical
heuristics, not semantic analysis. A LaunchedEffect(Unit) may be appropriate;
review context. No matches is not proof of correctness. The dependency scanner
can flag literal guard strings or BOM constraints: inspect the actual graph
and provenance; never suppress a true Material dependency.

Quality runner executes only eight fixed bundled contract examples and
optional project scans; it does not validate arbitrary project contracts or
invoke models, Gradle, emulator, screenshots or accessibility services.
Without project inputs its overall status is INCOMPLETE even when all examples
pass. Exit 0 means only the listed checks passed; exit 1 indicates a failed
check, exit 2 incomplete/review. Neither a zero exit nor generated code
certifies production readiness. For the agent ledger and actual model trials
use their separate tools/protocols.

## Real verification

For repository-owned test projects, run the Gradle build, unit tests,
verifyMaterialFree and connected tests separately; preserve resolved reports and
logs. Do not weaken the graph gate or hide Material with broad exclusions.
Use the same neutral starter and independent environment for both Benchmark
arms. The benchmark scripts remain in the repository's benchmark directory,
not inside the installed skill.
