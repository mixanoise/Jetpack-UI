# Jetpack UI for Codex · 0.7.1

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

A normal session exposes all 19 tools. For the three workflows only, use `.\.venv\Scripts\python.exe -B session.py --workflows` from this directory. The launcher only changes the current session. The server sends the core skill at startup. Read the full instructions at `jetpack-ui://skill/SKILL.md` or pass `--full-guide` to the launcher.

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
