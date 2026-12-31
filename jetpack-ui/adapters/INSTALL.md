# Installation / Установка

Use the entire `jetpack-ui` directory, not an isolated SKILL.md, where the host supports Agent Skills. The standalone skill ZIP includes exactly one top-level skill directory. In the GitHub monorepo, use the `jetpack-ui/` subdirectory, not the repository root. Review scripts and permission prompts before use. Do not install duplicate copies in discovery paths. Native activation depends on the client, version, plan, workspace permissions, and available tools; the following documented routes were reviewed but not executed against live clients.

| Host | Installation route | Invocation |
|---|---|---|
| ChatGPT with Skills enabled | Skills → Add → Upload from your computer; choose the release ZIP if the UI accepts it. Otherwise attach files in a chat and use the fallback prompt. | Ask to use `jetpack-ui`. |
| Codex | Copy skill directory to repository `.agents/skills/` | Explicitly name the skill or use `$jetpack-ui` where supported. |
| Claude Code | Copy to `.claude/skills/` in project or `~/.claude/skills/` for personal use | `/jetpack-ui` or natural language. |
| Claude web | Use the skill upload feature where available; select the packaged folder ZIP. | Explicitly name the skill. |
| Cursor | Copy to repository `.cursor/skills/` | Select from the skill command menu or name it. |
| Gemini CLI (versions supporting skills) | Copy to `.gemini/skills/` or `.agents/skills/` | `/skills list` to check discovery; name skill and approve activation if prompted. |
| GitHub Copilot (supported clients) | Copy to `.github/skills/` or supported shared path `.agents/skills/` | Name skill in the request. |
| Windsurf, Gemini chat, other agents or local LLM | Use their documented skills support if available; otherwise use `UNIVERSAL-PROMPT.md` as system/project instructions or first user message. Attach relevant references if supported. | Describe the task and explicitly request the Material-free workflow. |

Example layout for Codex: `.agents/skills/jetpack-ui/SKILL.md`. No need to alter Android Gradle files just to install this AI skill. Reopen or refresh the client as documented if the skill does not appear. If using a chat-only host, do not assume it can access relative links or execute scripts. The standalone prompt needs no files; it is a condensed fallback, not the entire knowledge base.

## Smoke check after installation

1. Ask: «Используй jetpack-ui. Спроектируй экран настроек без кода и без Material».
2. Check that the answer remains a design specification, with custom tokens, accessible interactions and no Material dependencies.
3. Ask for implementation of one component, then audit-only review. Check scope and evidence honesty.
4. If working in a real repository, run its supported build/test tasks and inspect actual dependency reports. A skill discovery success is not Android compatibility.

## Official references

- Agent Skills specification: https://agentskills.io/specification
- ChatGPT: https://help.openai.com/en/articles/20001066-skills-in-chatgpt
- ChatGPT and Codex: https://learn.chatgpt.com/docs/build-skills
- Claude Code: https://code.claude.com/docs/en/skills
- Cursor: https://cursor.com/blog/typescript-sdk
- Gemini CLI: https://geminicli.com/docs/cli/skills/
- GitHub Copilot: https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-skills
