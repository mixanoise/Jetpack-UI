# Ordinary Codex subagents

Keep [the role catalogue](../agents/roles.json), role instructions and examples in Jetpack-UI. The main Codex session sends scoped prompts to ordinary subagents. See [routing and handoffs](../references/multi-agent-architecture.md). The helper prints instructions and checks consistency. Only the parent session invokes Codex workers.

The nine TOML files in `adapters/codex/agents` are reference copies for compatibility. They do not register themselves. Leave them here. Do not copy them to a shared directory or change any Codex configuration. The task ID and snapshot identify the assignment. A role label never proves that an agent ran.

If tools or policy prevent delegation, run the relevant checks locally, identify the missing independent evidence and continue within scope. Each delegate inherits applicable permissions. A read-only prompt does not create a separate operating system sandbox.

See [Codex subagents](https://developers.openai.com/codex/subagents/).
