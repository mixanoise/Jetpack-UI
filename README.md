# Jetpack-UI

**A design and engineering skill for Codex.** Build native Android interfaces with their own visual identity, without defaulting to Material.

[Install](#installation) · [Workflow](#how-it-works) · [Capabilities](#capabilities) · [Documentation](#documentation)

[![Python CI](https://github.com/mixanoise/Jetpack-UI/actions/workflows/benchmark-python.yml/badge.svg?branch=main)](https://github.com/mixanoise/Jetpack-UI/actions/workflows/benchmark-python.yml)
[![Android CI](https://github.com/mixanoise/Jetpack-UI/actions/workflows/design-lab.yml/badge.svg?branch=main)](https://github.com/mixanoise/Jetpack-UI/actions/workflows/design-lab.yml)

Jetpack-UI is an Agent Skill, not an Android library. It gives Codex a structured way to make design decisions, work with your existing components, and implement UI in Kotlin using Compose Foundation, UI, Runtime and Animation. No Material 2 or Material 3.

## Codex plugin

This branch also includes the [Jetpack UI 0.7.1 plugin](plugin/README.md).
It bundles a versioned copy of the skill, a local MCP server and an offline
Android preview host. Use the [plugin installer](plugin/install.py) to enable it
in your Codex profile. The standalone skill remains available separately below.

## How it works

![Workflow: project context and brief, skill, design, native implementation or audit, quality checks and delivery](docs/images/workflow.svg)

The agent reads your project before proposing changes. It retrieves only the guidance it needs, respects existing behavior and design decisions, and checks the result against the task. Small changes stay with a single agent; larger tasks may use specialist reviews.

## Capabilities

| Area | What's included |
| :--- | :--- |
| **Design** | Art direction, composition, typography, color, reference interpretation and visual critique. |
| **Patterns** | 370 searchable specifications for screens, components, layouts, navigation, motion and data visualization. |
| **Design system** | Custom semantic tokens, reusable component contracts, light/dark themes and a Kotlin token compiler. |
| **UX** | User flows, navigation, state handling, accessibility, adaptive layouts and recovery paths. |
| **Engineering** | Native Compose implementation, motion, state ownership, performance and dependency checks. |
| **Product identity** | Eight Design DNA preferences, screen registry, token revisions and visual baseline records. |

The pattern library is implementation guidance, not a collection of 370 compiled widgets. The skill adapts to your product instead of imposing a single aesthetic.

### Specialist roles

![Optional multi-agent architecture: nine specialist roles and quality gate](docs/images/agents.svg)

Nine optional Codex agent templates cover design, implementation and review. The main session owns the task and final acceptance; only an authorized implementation role edits assigned files. When delegation is unavailable, the same workflow runs sequentially.

[Architecture](jetpack-ui/references/multi-agent-architecture.md) · [Install subagents](jetpack-ui/adapters/SUBAGENTS.md)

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
git clone https://github.com/mixanoise/Jetpack-UI.git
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

Version 3.0.0 integrates the planned skill modules. Python regressions, the Design Lab and the neutral starter are checked in GitHub Actions. The [Fieldnotes device report](docs/verification/2026-12-31/) covers 29 tests in two locales on one Android phone before the Codex-only change. Native specialist discovery, hardware coverage and paired model benchmarks still require separate verification. The source package is a release candidate.

[CI results](https://github.com/mixanoise/Jetpack-UI/actions/runs/52904065508) · [Release notes](RELEASE-NOTES.md) · [Benchmark](benchmark/)

## Documentation

[Skill entry point](jetpack-ui/SKILL.md) · [Design and engineering references](jetpack-ui/references/) · [Kotlin examples](jetpack-ui/examples/) · [Design Lab](design-lab/) · [Release guide](RELEASE.md) · [Changelog](jetpack-ui/CHANGELOG.md) · [License](LICENSE)

---

*Build interfaces that feel like your product, not the tool that generated them.*
