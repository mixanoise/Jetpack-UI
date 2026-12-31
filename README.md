# Jetpack-UI

AI design skill for Claude Code and Codex for native Android interfaces with Kotlin and Jetpack Compose. **No Material 2 or Material 3.**

AI-скилл для Claude Code и Codex для дизайна и реализации нативных Android-интерфейсов на Compose Foundation, UI, Runtime и Animation.

## Repository layout

| Directory | Purpose | Version |
|---|---|---|
| [jetpack-ui/](jetpack-ui/) | Agent Skills package, custom design system, 370 pattern specifications, UX, components, motion, audit, engineering | 3.0.0 |
| [benchmark/](benchmark/) | 30 evaluation tasks, 5 fixtures, blind review protocol and scoring CLI | 1.0.0 |
| [design-lab/](design-lab/) | Android integration sandbox, Focus Lab demo and device test plan | 0.1.0 |

## Installation

Recommended managed local installation from a reviewed checkout: `python3 tools/manage_skill.py install /path/to/project --client codex` (or `--client claude-code`). Use `plan` first and `--update` for an explicit managed update. See [release guide](RELEASE.md). Manual copy is only for a fresh destination.


Clone this repository and install the entire `jetpack-ui/` directory using the target client's skill discovery path. See [installation](jetpack-ui/adapters/INSTALL.md) and [SKILL.md](jetpack-ui/SKILL.md). Only Claude Code and Codex are supported targets; live acceptance is pending.

```sh
git clone https://github.com/mixanoise/Jetpack-UI.git
cd Jetpack-UI
# Example for Codex in a target project:
mkdir -p /path/to/project/.agents/skills
cp -R jetpack-ui /path/to/project/.agents/skills/
# Or Claude Code:
mkdir -p /path/to/project/.claude/skills
cp -R jetpack-ui /path/to/project/.claude/skills/
```

## Tests

```sh
python3 -m unittest discover -s jetpack-ui/tests -p 'test_*.py'
python3 -m unittest discover -s benchmark/tests -p 'test_*.py'
```

Some image comparison tests require Pillow. See [benchmark instructions](benchmark/README.md). Android compilation, device testing and cross-platform model benchmarking remain separate validation tasks. No completed comparative model runs are claimed.

## Android Design Lab

Open [design-lab/](design-lab/) as a Gradle project in Android Studio. It is a hand-built integration smoke test, not a blind benchmark result. See its README for pinned tools and commands.

## Claude Code and Codex pilot

See [benchmark/cross-platform/](benchmark/cross-platform/) for the isolated six-task paired pilot and [benchmark/starter/](benchmark/starter/) for the neutral Android starter. Real model runs remain NOT_RUN.

## Design Pattern Library

See [pattern guidance](jetpack-ui/references/design-pattern-library.md). The seven catalogues contain concise specifications, not a compiled library. Search locally with `python3 jetpack-ui/scripts/find_patterns.py --query "finance dashboard" --limit 5`.

## Advanced Art Director

See [advanced art direction](jetpack-ui/references/advanced-art-director.md) for 12 additional artistic directions, controlled blends and task-first selection of patterns. Contracts are planning artefacts, not visual validation.

## Design DNA

See [Design DNA Engine](jetpack-ui/references/design-dna-engine.md) for persistent versioned identity, token-role mapping, and read-only screen declaration checks. The supplied profile is illustrative and draft, not visual approval.

## Multi-agent architecture

Optional nine-role workflow and native templates for Claude Code and Codex: [architecture](jetpack-ui/references/multi-agent-architecture.md), [installation](jetpack-ui/adapters/SUBAGENTS.md). Live delegation is not yet verified.

## Tooling & Automation

[Local tooling](jetpack-ui/references/tooling-automation.md): contrast, palette, project inventory, lexical Compose review, component/preview scaffolds and a bundled quality runner. Real Android and device checks remain separate.

## Living Design System

[Project-owned design context](jetpack-ui/references/living-design-system.md) provides explicit initialization, revision planning/recording, screen declarations and baseline hash checks. Both supported clients read the same local files. No autonomous memory or visual certification is implied.

## Version 3.0 release

See [release guide](RELEASE.md) and [release notes](RELEASE-NOTES.md). Version 3.0 is the integrated package; live client, device and comparative benchmark acceptance remain separate.
