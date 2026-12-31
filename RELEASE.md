# Release guide

## Managed installation

Use a reviewed local checkout (private repository authentication is handled by
your Git client, not the installer):

    git clone https://github.com/mixanoise/Jetpack-UI.git
    cd Jetpack-UI
    python3 tools/manage_skill.py plan /path/to/project --client codex
    python3 tools/manage_skill.py install /path/to/project --client codex

Use `--client claude-code` for Claude Code. For an explicit update, review a
new checkout and add `--update`. Local modifications and unmanaged installs
are refused; backups are retained in project/.jetpack-ui-backups/. The manager
does not fetch updates, edit global config or install optional subagents.
Do not use concurrent writers; close clients during updates. See
[installation](jetpack-ui/adapters/INSTALL.md) and [subagents](jetpack-ui/adapters/SUBAGENTS.md).

## Package and verify

    python3 -m unittest discover -s tools/tests -p 'test_*.py'
    mkdir -p dist
    python3 tools/package_skill.py dist
    cd dist
    sha256sum -c jetpack-ui-v3.0.0.zip.sha256

ZIP determinism is tested for identical inputs on the same Python/zlib runtime.
Checksums detect corruption, not publisher authenticity. The archive contains
the skill directory only, not benchmark, Android lab or repository installer.
The checkout is required for managed installation; manual ZIP extraction must
use a new destination. Inspect all scripts before use.

## Publish

The [release candidate workflow](.github/workflows/release-candidate.yml)
runs on manual dispatch. It requires Python suites and both Android project
build/graph checks on the exact dispatched commit before creating a GitHub
prerelease and attaching the ZIP and checksum. Select main with version 3.0.0,
review the workflow, and run it explicitly. Existing tags/releases are never
overwritten. This workflow does not certify runtime visuals or client acceptance.
Do not promote to stable until the evidence in
[release workflow](jetpack-ui/references/release-workflow.md) has been reviewed.
See [release notes](RELEASE-NOTES.md).
