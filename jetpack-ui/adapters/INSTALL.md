# Installation / Установка

Supported clients: **Claude Code and Codex only**. Use the complete `jetpack-ui/` directory from the repository, not the repository root or an isolated SKILL.md. Review scripts and permissions before use.

| Client | Project installation directory | Invocation |
|---|---|---|
| Claude Code | `.claude/skills/jetpack-ui/` | `/jetpack-ui` or explicit natural-language request |
| Codex | `.agents/skills/jetpack-ui/` | `$jetpack-ui` or explicit natural-language request |

## Managed local installation (recommended)

From a reviewed checkout of the repository, Python 3.9+. Use `python3`, or `python` on Windows when `python3` is unavailable:

```sh
python3 tools/manage_skill.py plan /path/to/project --client codex
python3 tools/manage_skill.py install /path/to/project --client codex
# For Claude Code, use --client claude-code instead.
# After reviewing and checking out a new version:
python3 tools/manage_skill.py install /path/to/project --client codex --update
```

No download, model invocation or global configuration change is performed.
The manager refuses unmanaged or locally modified installs and downgrades;
updates require explicit consent and preserve a backup outside discovery paths.
Review paths and run with the client closed; do not run concurrently with other
writers. To restore, close the client, move the current managed directory to a
separate backup and move the recorded backup to the original discovery path.
Never delete local changes automatically. Existing manually copied skills need
manual migration: preserve the old copy outside discovery paths first.

## Manual installation

From the cloned Jetpack-UI repository (replace the target path; ensure destination does not already contain a skill of the same name):

```sh
# Claude Code
mkdir -p /path/to/project/.claude/skills
cp -R jetpack-ui /path/to/project/.claude/skills/

# Codex
mkdir -p /path/to/project/.agents/skills
cp -R jetpack-ui /path/to/project/.agents/skills/
```

Do not install duplicate copies in a client's discovery paths. Refresh the client as documented. The installed directory must contain SKILL.md, references, assets, schemas, examples, scripts and tests. Tests travel with the skill for integrity and maintainer checks; SKILL.md does not load the manual acceptance corpus unless a release or evaluation task asks for it. No Android Gradle changes are required to install the skill.

Optional native role templates: see [SUBAGENTS.md](SUBAGENTS.md). Installing the skill alone does not install subagents.

## Smoke check

1. Confirm discovery of `jetpack-ui` in the selected client.
2. Request a settings screen specification without code or Material.
3. Request implementation of a component and then a read-only audit.
4. Record which references were consulted and which checks actually ran.

The two routes are supported targets, not claims of successful live installation. Android compilation and device behavior require separate evidence.

## Official references

- Agent Skills: https://agentskills.io/specification
- Claude Code: https://code.claude.com/docs/en/skills
- Codex: https://developers.openai.com/codex/skills
