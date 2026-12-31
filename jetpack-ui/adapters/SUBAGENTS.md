# Optional native subagents

Install the full skill first using [INSTALL.md](INSTALL.md). Only Claude Code
and Codex are supported. Copy the nine templates for the chosen client to the
target project root, without replacing existing agent definitions. Inspect each
file and review permissions before use. Do not copy both sets unnecessarily.

| Client | Template directory in skill | Target project |
|---|---|---|
| Claude Code | adapters/claude-code/agents/ | .claude/agents/ |
| Codex | adapters/codex/agents/ | .codex/agents/ |

Example from the cloned repository (replace the path):

    mkdir -p /path/to/project/.claude/agents
    cp -n jetpack-ui/adapters/claude-code/agents/*.md /path/to/project/.claude/agents/

    mkdir -p /path/to/project/.codex/agents
    cp -n jetpack-ui/adapters/codex/agents/*.toml /path/to/project/.codex/agents/

Inspect existing names before copying: cp -n skips collisions, so update
intentionally if a previous template exists. Restart/reload as required.
No model ID is pinned. Use parent model/settings and supported tool access.
The role name is jetpack-ui-<role-id>. Main session coordinates; the
orchestrator template is for read-only planning, not recursive orchestration.

Ask the main session to use jetpack-ui, delegate relevant independent reviews
to named specialists, wait for results, and consolidate. The parent supplies
the installed skill path and handoff context. Claude Code templates restrict
reviewers to Read/Grep/Glob. Codex templates describe read-only behavior but
inherit the parent sandbox; enforce permissions externally if required.
Do not use elevated approval modes. Do not change global configuration to
enable delegation without consent. If discovery/delegation is unavailable,
execute the role checklist sequentially in the main session.

Native configuration formats were checked against official documentation;
live discovery, delegation and permission behavior have not been tested here.

- Claude Code: https://code.claude.com/docs/en/sub-agents
- Codex: https://developers.openai.com/codex/subagents
