# Installation / Установка

Supported clients: **Claude Code and Codex only**. Use the complete `jetpack-ui/` directory from the repository, not the repository root or an isolated SKILL.md. Review scripts and permissions before use.

| Client | Project installation directory | Invocation |
|---|---|---|
| Claude Code | `.claude/skills/jetpack-ui/` | `/jetpack-ui` or explicit natural-language request |
| Codex | `.agents/skills/jetpack-ui/` | `$jetpack-ui` or explicit natural-language request |

From the cloned Jetpack-UI repository (replace the target path):

```sh
# Claude Code
mkdir -p /path/to/project/.claude/skills
cp -R jetpack-ui /path/to/project/.claude/skills/

# Codex
mkdir -p /path/to/project/.agents/skills
cp -R jetpack-ui /path/to/project/.agents/skills/
```

Do not install duplicate copies in a client's discovery paths. Refresh the client as documented. The installed directory must contain SKILL.md, references, assets, schemas, examples, scripts and tests. No Android Gradle changes are required to install the skill.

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
