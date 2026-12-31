# Jetpack-UI

**A design and engineering skill for Codex.** Build native Android interfaces with their own visual identity, without defaulting to Material.

[Install](#installation) · [Workflow](#how-it-works) · [Capabilities](#capabilities) · [Documentation](#documentation)

[![Python CI](https://github.com/mixanoise/Jetpack-UI/actions/workflows/benchmark-python.yml/badge.svg?branch=buggs)](https://github.com/mixanoise/Jetpack-UI/actions/workflows/benchmark-python.yml?query=branch%3Abuggs)
[![Android CI](https://github.com/mixanoise/Jetpack-UI/actions/workflows/design-lab.yml/badge.svg?branch=buggs)](https://github.com/mixanoise/Jetpack-UI/actions/workflows/design-lab.yml?query=branch%3Abuggs)

Jetpack-UI is an Agent Skill, not an Android library. It gives Codex a structured way to make design decisions, work with your existing components, and implement UI in Kotlin using Compose Foundation, UI, Runtime and Animation. No Material 2 or Material 3.

## How it works

![Workflow: project context and brief, skill, design, native implementation or audit, quality checks and delivery](docs/images/workflow.svg)

Codex reads the existing project, checks the brief and preserves approved behavior and design decisions. Small changes stay with a single agent. For an open redesign, Codex explores distinct layouts, selects a direction for the product and checks it against the task. Faithful implementation keeps the supplied layout.

## Capabilities

| Area | What's included |
| :--- | :--- |
| **Design** | Art direction, composition, typography, color, reference interpretation and visual critique. |
| **Patterns** | 370 searchable specifications for screens, components, layouts, navigation, motion and data visualization. |
| **Design system** | Custom semantic tokens, reusable component contracts, light/dark themes and a Kotlin token compiler. |
| **UX** | User flows, navigation, state handling, accessibility, adaptive layouts and recovery paths. |
| **Interaction** | Press, cancellation, confirmation, reduced motion, accessible control states and Android haptics. |
| **Engineering** | Native Compose implementation, state ownership, performance and dependency checks. |
| **Product identity** | Eight Design DNA preferences, screen registry, token revisions and visual baseline records. |

The pattern library is implementation guidance, not a collection of 370 compiled widgets. The skill adapts to your product instead of imposing a single aesthetic.

### Specialist roles

![Optional multi-agent architecture: nine specialist roles and quality gate](docs/images/agents.svg)

Nine [role briefs](jetpack-ui/agents/roles.json) live inside the skill. For substantial design or audit work, the main session delegates relevant assignments to ordinary Codex subagents and reviews their evidence. Only an authorized implementation role edits assigned files. No global agent profiles are required. If delegation is unavailable, Codex reports which checks it performed locally and which independent reviews are missing.

[Architecture](jetpack-ui/references/multi-agent-architecture.md) · [Using subagents](jetpack-ui/adapters/SUBAGENTS.md)

### Design that survives a new session

The optional [Living Design System](jetpack-ui/references/living-design-system.md) stores the product's identity in its own repository. Codex reads these decisions from project files across sessions.

```text
design/
├── DESIGN-DNA.json
├── ART-DIRECTION.json
├── TOKENS.json
├── DESIGN-SYSTEM.md
├── COMPONENTS.md
├── PATTERNS.md
├── DESIGN-DECISIONS.md
├── SCREEN-REGISTRY.json
├── SCREENS/
├── REVISIONS/
└── VISUAL-BASELINES/
```

## Installation

Clone the repository and review the skill. The optional managed installer requires Python 3.9+. Use `python3` on macOS/Linux and `python` on Windows when `python3` is not on PATH.

```bash
git clone --branch buggs https://github.com/mixanoise/Jetpack-UI.git
cd Jetpack-UI
```

**Codex is the only supported client.** Run these commands from the repository root.

```bash
python3 tools/manage_skill.py plan /path/to/project
python3 tools/manage_skill.py install /path/to/project
```

Open the target project in Codex and invoke `$jetpack-ui`. The installer uses `.agents/skills/jetpack-ui/`. Existing commands with `--client codex` still work. For a managed update, review the new checkout and repeat the install command with `--update`. The installer preserves a backup and refuses locally modified or unmanaged installations.

[Manual installation and recovery](jetpack-ui/adapters/INSTALL.md)

## Usage

Ask naturally, with the constraints that matter to your app:

> Use Jetpack-UI to build a finance dashboard. Keep our existing tokens and components. Include empty, loading and error states.

> Recreate this reference in native Compose. Preserve the hierarchy, make the layout adaptive, and document any uncertain details.

> Audit this screen for hierarchy, accessibility and state handling. Don't edit files.

## Local tools

Optional Python utilities support pattern lookup, theme generation, contrast, palette extraction, component scaffolds, project inventory, dependency inspection, screenshot comparison and contract validation.

```bash
python3 jetpack-ui/scripts/find_patterns.py --query "finance dashboard" --limit 5
python3 jetpack-ui/scripts/ui_tools.py contrast '#17231B' '#F6FAF7'
python3 jetpack-ui/scripts/living_design.py check /path/to/project
```

[Tooling reference](jetpack-ui/references/tooling-automation.md)

## Status

[v3.0.0](https://github.com/mixanoise/Jetpack-UI/releases/tag/v3.0.0) is the stable release. This checkout includes subsequent work on product design, specialist reviews and interaction feedback. See the revision in [SKILL.md](jetpack-ui/SKILL.md) for the exact skill snapshot.

- [Design studies](docs/verification/studies/) cover Compose previews, independent comparisons and specialist audits.
- [Zerno](examples/zerno/) is an offline Compose app. The [Robolectric project](examples/interaction-tests/) exercises the app and skill examples. The [interaction report](docs/verification/interaction/) separates rendered frames from observations on a physical device.
- The earlier [Fieldnotes device report](docs/verification/2026-12-31/) covers 29 tests in two locales on one Android phone.

[CI results](https://github.com/mixanoise/Jetpack-UI/actions) · [Release notes](RELEASE-NOTES.md) · [Benchmark](benchmark/)

## Documentation

[Skill entry point](jetpack-ui/SKILL.md) · [Design and engineering references](jetpack-ui/references/) · [Kotlin examples](jetpack-ui/examples/) · [Design Lab](design-lab/) · [Release guide](RELEASE.md) · [Changelog](jetpack-ui/CHANGELOG.md) · [License](LICENSE)

---

*Build interfaces that feel like your product, not the tool that generated them.*
