# Jetpack-UI

**A design and engineering skill for native Android UI.**

For Claude Code and Codex · Kotlin / Jetpack Compose · Material-free

[Get started](#getting-started) · [How it works](#how-it-works) · [Capabilities](#capabilities) · [Documentation](#documentation)

[![CI](https://github.com/mixanoise/Jetpack-UI/actions/workflows/benchmark-python.yml/badge.svg?branch=main)](https://github.com/mixanoise/Jetpack-UI/actions/workflows/benchmark-python.yml)
[![Android](https://github.com/mixanoise/Jetpack-UI/actions/workflows/design-lab.yml/badge.svg?branch=main)](https://github.com/mixanoise/Jetpack-UI/actions/workflows/design-lab.yml)

---

Jetpack-UI is for people who want AI-assisted Android development without
giving every app the same look. It helps an agent reason about the product,
establish a visual direction, design the interactions, and implement the result
in Compose.

It works with the design system you already have. If you're starting from
scratch, it can help you build one. The underlying approach is deliberately
native: Compose Foundation, UI, Runtime and Animation, with custom components
and semantic tokens instead of Material 2 or Material 3.

Jetpack-UI is an **Agent Skill**, not an Android library or a Gradle plugin.
Install it in your coding agent, not in your app's dependencies.

## How it works

The skill reads the task and the existing project first. It then loads the
relevant design and engineering references rather than putting the entire
knowledge base into every conversation.

```mermaid
flowchart TD
    A["Claude Code / Codex"] --> B["Jetpack-UI · SKILL.md"]
    P["Project code, tokens and Design DNA"] --> B
    B --> C["Understand the task and choose a mode"]
    C --> D["UX, art direction and pattern selection"]
    D --> E["Design specification and component states"]
    E --> F{"Implementation requested?"}
    F -->|Yes| G["Native Kotlin / Compose"]
    F -->|No| H["Design proposal or read-only audit"]
    G --> I["Quality checks"]
    H --> I
    I --> J{"Blocking issues?"}
    J -->|Yes| K{"Can fix within scope and budget?"}
    K -->|Yes| R["Refine"]
    R --> I
    K -->|No| L["Deliver result and verification ledger"]
    J -->|No| L
    L -.->|"Authorized design changes"| P
```

Small changes stay with a single agent. Larger tasks can use specialist
subagents to review the design and implementation. Unavailable tools, missing
renders and unrun tests are reported explicitly, not treated as successful checks.
An audit never modifies the project, and a design-only request doesn't require code.

## Capabilities

| Area | What Jetpack-UI brings to a project |
| :--- | :--- |
| [Visual design](jetpack-ui/references/visual-design.md) | Screen hierarchy, composition, responsive layouts, typography and color. |
| [Art direction](jetpack-ui/references/advanced-art-director.md) | Distinct visual directions, controlled style blending and coherent product identity. |
| [Pattern library](jetpack-ui/references/design-pattern-library.md) | 370 searchable specifications for screens, layouts, components, interactions, motion, navigation and charts. |
| [Design system](jetpack-ui/references/design-system-engine.md) | Custom light/dark tokens, reusable component contracts and Kotlin theme generation. |
| [UX architecture](jetpack-ui/references/ux-intelligence.md) | Navigation, forms, loading and empty states, errors, recovery and state restoration. |
| [Compose engineering](jetpack-ui/references/compose-engineering.md) | Native Kotlin implementation, state ownership, adaptive layouts, insets, IME and performance review. |
| [Motion](jetpack-ui/references/motion-engine.md) | Meaningful transitions, gestures, interruption and reduced-motion behavior. |
| [Reference to code](jetpack-ui/references/reference-intelligence.md) | Analyze a screenshot or design reference and translate it into native UI without flattening it into an image. |
| [Visual review](jetpack-ui/references/visual-critic.md) | Evidence-based critique, accessibility review and prioritized fixes. |
| [Living design system](jetpack-ui/references/living-design-system.md) | Persistent identity, token revisions, screen registry and visual baseline records. |

The pattern catalog contains implementation guidance and acceptance criteria,
not 370 prebuilt widgets. The Kotlin examples are starting points for your
own design system.

### A consistent visual identity

Design DNA records eight independent design preferences: minimalism,
expressiveness, geometry, information density, contrast, dynamism, emotion and
asymmetry. Together with art direction and semantic tokens, these preferences
help the agent make consistent decisions across screens without locking every
screen into the same layout.

For projects that opt in, the [Living Design System](jetpack-ui/references/living-design-system.md)
keeps that context in ordinary version-controlled files:

```text
your-android-project/
└── design/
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

A new session can pick up the same decisions whether you open the project in
Claude Code or Codex. Approved identity changes require review; the tools
detect inconsistencies in the saved declarations rather than silently rewriting
your theme.

### Optional specialist agents

```mermaid
flowchart TD
    O["Design Orchestrator"]
    O --> AD["Art Director"]
    O --> UX["UX Architect"]
    AD --> UI["UI Designer"]
    UX --> UI
    UI --> M["Motion Designer"]
    UI --> E["Compose Engineer"]
    M --> E
    E --> V["Visual Critic"]
    E --> A["Accessibility Expert"]
    E --> P["Performance Expert"]
    V --> Q["Quality Gate · Orchestrator"]
    A --> Q
    P --> Q
```

The main session remains responsible for scope and acceptance. Only the
authorized implementation role edits assigned files. Reviews use the same
project snapshot and Design DNA. If native delegation is unavailable, the
main agent can follow the same workflow sequentially.

See [multi-agent architecture](jetpack-ui/references/multi-agent-architecture.md)
and [subagent installation](jetpack-ui/adapters/SUBAGENTS.md). Installing the
skill does not automatically install the optional agents.

## Getting started

You'll need Claude Code or Codex and a local Android project. Python 3.9+
is required for the managed installer and optional scripts, but not for the
core skill instructions.

Clone the repository and review its contents:

```bash
git clone https://github.com/mixanoise/Jetpack-UI.git
cd Jetpack-UI
```

Run the appropriate command from the repository root:

**Claude Code**

```bash
python3 tools/manage_skill.py install /path/to/project --client claude-code
```

**Codex**

```bash
python3 tools/manage_skill.py install /path/to/project --client codex
```

| Client | Project skill path | Invoke |
| :--- | :--- | :--- |
| Claude Code | `.claude/skills/jetpack-ui/` | `/jetpack-ui` |
| Codex | `.agents/skills/jetpack-ui/` | `$jetpack-ui` |

Open the target project in your client and confirm that the skill is discovered.
You can also ask the agent to use Jetpack-UI by name.

<details>
<summary>Updating an existing installation</summary>

Review the new checkout first, then use the same command with `--update`:

```bash
python3 tools/manage_skill.py install /path/to/project --client codex --update
```

Use `--client claude-code` for Claude Code. The installer refuses unmanaged or
locally modified copies and preserves a backup when updating a managed install.
Use `plan` instead of `install` to inspect the proposed operation without
writing files. There is no automatic network update.

For manual installation, recovery or optional agents, read the
[installation guide](jetpack-ui/adapters/INSTALL.md).

</details>

## What to ask

You don't need a special prompt format. Describe the outcome and the constraints
that matter to your app. A few useful starting points:

> Design a personal finance dashboard in Compose. Use our existing colors and
> typography, with a restrained editorial layout. Plan the loading, empty and
> error states before implementing it.

> Recreate this reference as native Compose UI. Keep the layout faithful, make
> it responsive, and tell me which details cannot be determined from the image.

> Audit the current settings screen for hierarchy, accessibility and state
> handling. Don't modify any files. Prioritize the issues that affect real users.

> Read our Design DNA and add a new screen that feels like part of the existing
> product. Reuse the current components and explain any necessary exceptions.

## Local toolkit

The Python tools are optional. They operate locally and are useful both for
agent-assisted work and ordinary development.

| Tool | Purpose |
| :--- | :--- |
| `generate_theme.py` | Validate design tokens and generate Kotlin theme code. |
| `find_patterns.py` | Retrieve a small set of relevant patterns by ID, keyword or tag. |
| `ui_tools.py` | Contrast, palette extraction, project inventory, heuristic lint and component/Preview scaffolds. |
| `check_material_free.py` | Inspect source and supplied dependency reports for forbidden Material references. |
| `compare_reference_images.py` | Compare aligned captures using pixel diagnostics. |
| `design_dna.py` / `living_design.py` | Validate identity and review declared design changes. |
| `quality_runner.py` / `validate_agent_run.py` | Run contract checks and validate the agent review ledger. |

For example, from the repository root:

```bash
python3 jetpack-ui/scripts/find_patterns.py --query "finance dashboard" --limit 5
python3 jetpack-ui/scripts/ui_tools.py contrast '#17231B' '#F6FAF7'
python3 jetpack-ui/scripts/living_design.py check /path/to/project
```

See the [tooling reference](jetpack-ui/references/tooling-automation.md) for
the full commands and their limitations. Image operations optionally use Pillow.
Static checks and pixel metrics are not substitutes for a real Android build
or an accessibility review.

## Project status

The 3.0.0 source package integrates the planned architecture. The repository
includes a real Android smoke-test app (Focus Lab), a neutral benchmark starter,
and a 30-task evaluation suite.

| Validation | Status |
| :--- | :--- |
| Python regressions, installer and packaging | [245 tests passed on the 3.0.0 integration commit](https://github.com/mixanoise/Jetpack-UI/actions/runs/52904065508) |
| Design Lab Android build and resolved Material-free graph | [Passed on 2.6.0](https://github.com/mixanoise/Jetpack-UI/actions/runs/52903379230) |
| Neutral Benchmark Starter build and dependency graph | [Passed on 2.5.0](https://github.com/mixanoise/Jetpack-UI/actions/runs/52902128278) |
| Live client activation and native delegation | Not yet verified |
| Device visuals and accessibility acceptance | Not yet verified |
| Blind Claude Code / Codex benchmark | Not yet run |

The 3.0.0 integration build is available as a
[CI artifact](https://github.com/mixanoise/Jetpack-UI/actions/runs/52904065508).
A separate [prerelease workflow](.github/workflows/release-candidate.yml)
rechecks the exact release commit before publication. See [release notes](RELEASE-NOTES.md)
for current limitations.

## Documentation

| Start here | Contents |
| :--- | :--- |
| [SKILL.md](jetpack-ui/SKILL.md) | Entry point and core workflow |
| [Installation](jetpack-ui/adapters/INSTALL.md) | Managed and manual setup |
| [References](jetpack-ui/references/) | Design and engineering guidance |
| [Examples](jetpack-ui/examples/) | Kotlin starters and example contracts |
| [Design Lab](design-lab/) | Android smoke-test app and device QA plan |
| [Benchmark](benchmark/) | Tasks, evaluation protocol and paired pilot |
| [Release guide](RELEASE.md) | Packaging, checksums and publication |
| [Changelog](jetpack-ui/CHANGELOG.md) | Version history |

---

Jetpack-UI is built around a simple idea: the interface should feel like your
product, not like the tool that generated it.
