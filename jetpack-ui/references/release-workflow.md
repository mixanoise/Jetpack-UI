# Release and delivery workflow

Jetpack-UI 3.0 integrates all existing modules; it is a versioned skill package,
not certification of every generated Android app. Codex is the only supported client. Use Foundation/UI/Runtime/Animation, no Material 2/3,
Material icons, ripple, adaptive libraries or classic Android Material.

## Integration checks (skill root)

    python3 -m unittest discover -s tests -p 'test_*.py'
    python3 scripts/find_patterns.py --check
    python3 scripts/agent_brief.py check
    python3 scripts/quality_runner.py
    python3 scripts/living_design.py check /path/to/project
    python3 scripts/validate_agent_run.py examples/agent-run.json

Quality runner without project inputs is incomplete by design. The agent example
is a synthetic incomplete declaration. Both intentionally return 2. For actual project checks, supply real
dependency reports, build outputs, renders and device evidence separately.
Pillow is optional for image tools; missing capability must be disclosed.

## Required evidence before verified production use

- Skill package integrity, all required resources, regression tests and safe
  installation/update checks.
- Real build/test and resolved Material-free graphs for the target Android
  project; a demo build is not proof for another app.
- Actual equivalent renders, compact/expanded, themes, text scaling,
  localization, keyboard/IME, focus, TalkBack and relevant interactions.
- Real Codex discovery and activation, native agent permissions and
  delegation checks when used; no claim from templates alone.
- Blind paired benchmark with frozen model versions and inputs before claiming
  measurable design or productivity improvement.

The first two can be tested in repository CI; device/client evidence and actual
paired model results must be collected separately. Unrun mandatory gates stay
NOT_RUN. Use [workflow QA](workflow-qa.md) and relevant mode references. No
automatic permission widening or deployment.

## Maintenance

Keep SKILL.md concise; move specialized guidance into references and retrieve
only relevant pattern records. Preserve approved project identity and existing
components. Re-run tests and inspect the versioned diff before updating a local
installation. See [installation](../adapters/INSTALL.md) for supported routes.
