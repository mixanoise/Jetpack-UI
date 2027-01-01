# Jetpack UI for Codex · 0.8.1

This directory contains the Jetpack UI plugin, its [bundled skill](marketplace/plugins/jetpack-ui/skills/jetpack-ui/SKILL.md), a Python MCP server and an offline Compose preview host. The [standalone skill](../jetpack-ui/) at the repository root has its own release history. Installing the plugin requires no separate skill installation.

## Install in the current Codex profile

Use a trusted checkout, a current Codex CLI with local marketplace support and Python 3.10 or newer. From the repository root, run the following commands in PowerShell. The example creates an isolated Python environment.

```powershell
cd plugin
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install Pillow numpy
.\.venv\Scripts\python.exe -B install.py
codex mcp get jetpack-ui-tools --json
```

If you already have the Android dependencies below, pass `--host "D:\path\to\android"` to the installer. Choose the host on the first installation. The installer registers `jetpack-ui@jetpack-ui-local` in the active Codex profile and checks its installed files. The tracked MCP manifest is a template. The installer writes machine-specific paths to an ignored copy in `.local/marketplace`. Keep the checkout and the Python environment in place. A local marketplace of the same name should have a single source location.

Open a new Codex session. Verify that `jetpack-ui-tools` is enabled. Try asking Codex to use Jetpack UI to inspect a local Android project and report its reusable components. If an older standalone Jetpack UI skill is also installed, you can disable that copy in Codex to avoid duplicate guidance.

## Workflows

| Command | Use it to |
| --- | --- |
| `prepare` | Inspect project tokens, identify components and find relevant layout patterns. |
| `review` | Render trusted Kotlin or inspect existing snapshots, check layout and data, and optionally replay a [user journey](marketplace/plugins/jetpack-ui/skills/jetpack-ui/references/interaction-scenarios.md). |
| `recheck` | Compare edits with the previous review and report regressions or missing evidence. |

By default Codex sees just these three workflows. Start Codex normally. The MCP manifest allows all 19 tools so diagnostics can be enabled for a single session. The server filters both discovery and calls, including legacy names.

### How the agent gets instructions

The server sends the short [core skill](marketplace/plugins/jetpack-ui/skills/jetpack-ui/SKILL.md) at startup. Call `prepare` once. Use a short action and target in `query`, such as “audit the checkout for text clipping”, and pass the relevant `jobs`, `facts` and window constraints. The optional fields still use the existing schema.

The `guidance` object contains one to three short instructions, up to 540 characters of advice in total. For example, a booking form with a quantity and price gets guidance on validation, totals and interaction checks. Local rules match English and Russian task wording first, then use viewport, product mechanics and project evidence. Generic requests get a fallback. Topic names and advice come from bundled references. Project text cannot supply instructions.

Follow those instructions directly. If a detail is missing, read just the selected topic at `jetpack-ui://skill/references/{topic}.md`. The core is available at `jetpack-ui://skill/SKILL.md` and the [detailed guide](marketplace/plugins/jetpack-ui/skills/jetpack-ui/GUIDE.md) at `jetpack-ui://skill/GUIDE.md`.

### Optional session settings

From this directory, run `.\.venv\Scripts\python.exe -B session.py --all-tools` for all 19 tools, or use `--full-guide` to send the detailed guide at startup. These options can be combined. The previous `--workflows` flag still explicitly selects the compact set. For other MCP clients the equivalent server environment settings are `JETPACK_UI_TOOLS=all` and `JETPACK_UI_GUIDE=full`.

## Optional Android rendering

Project inspection, pattern lookup and analysis of saved images work without the Android toolchain. Live rendering executes the supplied Kotlin locally outside a sandbox. Use only code you trust and are authorized to run.

The preview host needs JDK 17, Android SDK 35, Gradle 8.11.1 in the Gradle wrapper distribution cache, and the offline dependencies declared in [build.gradle](marketplace/plugins/jetpack-ui/tools/host/build.gradle). Set `JAVA_HOME` and `ANDROID_HOME` if needed. The host directory contains a local Maven repository in `maven/` and an instrumented Robolectric API 35 JAR in `sdks/`. Without an explicit host, the default directory is `~/.codex/jetpack-ui/android`. Android binaries, Gradle caches and generated evidence are excluded from this repository.

Each live review produces fresh screenshots and merged semantics. The default host reuses the JVM for consecutive calls. Set `host_mode` to `cold` for a separate test process. A successful preview does not verify physical device behavior or TalkBack.

## Test

From this directory, use the same Python environment as the installer.

```powershell
.\.venv\Scripts\python.exe -B -m unittest discover -s tests
.\.venv\Scripts\python.exe -B -m unittest discover -s marketplace/plugins/jetpack-ui/skills/jetpack-ui/tests
```
