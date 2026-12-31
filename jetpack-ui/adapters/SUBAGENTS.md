# Optional Codex agents

[Install Jetpack-UI](INSTALL.md) first. Review the nine optional templates in
`adapters/codex/agents/`. Copy only the roles you need into the project's
`.codex/agents/` directory. Preserve existing agent definitions.

Example for all nine roles from the repository root:

    mkdir -p /path/to/project/.codex/agents
    cp -n jetpack-ui/adapters/codex/agents/*.toml /path/to/project/.codex/agents/

Inspect existing names before copying: cp -n skips collisions, so update
intentionally if a previous template exists. Restart/reload as required.
No model ID is pinned. Use parent model/settings and supported tool access.
The role name is jetpack-ui-<role-id>. Main session coordinates; the
orchestrator template is for read-only planning, not recursive orchestration.

Ask the main session to use jetpack-ui, delegate relevant independent reviews
to named specialists, wait for results, and consolidate. The parent supplies
the installed skill path and handoff context. Codex templates describe read-only behavior but
inherit the parent sandbox; enforce permissions externally if required.
Do not use elevated approval modes. Do not change global configuration to
enable delegation without consent. If discovery/delegation is unavailable,
execute the role checklist sequentially in the main session.

Check template discovery, delegation and effective permissions in your own
Codex session. See [Codex subagents](https://developers.openai.com/codex/subagents/).
