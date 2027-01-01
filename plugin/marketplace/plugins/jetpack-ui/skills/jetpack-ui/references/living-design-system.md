# Living Design System

## Quick guidance

Check project-owned design records and their revision before reusing an identity. Keep approved components and screen conventions consistent.

Codex reuses project-owned files across sessions. This is local versioned documentation and declared
contracts, not a background service, automatic memory or source-code analyzer.

## Layout

    project/design/
      DESIGN-DNA.json
      ART-DIRECTION.json
      TOKENS.json
      DESIGN-SYSTEM.md
      COMPONENTS.md
      PATTERNS.md
      DESIGN-DECISIONS.md
      SCREEN-REGISTRY.json
      SCREENS/<screen-id>.json
      REVISIONS/<eight-digit-revision>.json
      VISUAL-BASELINES/<screen-id>/<capture>.png

Read the project-owned files first, then only relevant skill references.
Existing approved identity and code are authoritative within user scope;
do not replace a project system with skill examples. The bundled validator
supports the existing Jetpack-UI contract/token schema. For other token formats,
keep the real source and document a manual mapping instead of claiming success.

## Initialize and restore

Create a project-specific draft profile, art contract and resolved token file
using the existing [Design DNA](design-dna-engine.md) workflow. Run only with
permission to create the directory. From the skill root:

    python3 scripts/living_design.py init /path/to/project --profile /path/to/profile.json --art /path/to/art.json --tokens /path/to/tokens.json
    python3 scripts/living_design.py check /path/to/project

Initialization copies explicit inputs, requires revision 1 and refuses any
existing design path. It creates documentation stubs, empty registry and initial
revision. It does not invent an approved identity or overwrite source files.
If initialization is interrupted, inspect and recover the incomplete directory
manually; never delete existing data automatically. A new session reads the
current identity, relevant component/pattern records, decisions and screen
declarations. Do not put secrets or user data in these files.

## Register screens and baselines

A registry screen row has id, declaration (SCREENS/<id>.json), and baselines.
Create a screen declaration conforming to the [screen identity schema](../schemas/screen-identity.schema.json)
and register it using the same ID. See [registry example](../examples/screen-registry.json)
and [registry schema](../schemas/screen-registry.schema.json). Empty baselines
mean missing visual evidence. Each baseline entry contains relative PNG path
under VISUAL-BASELINES/<screen-id>/, SHA-256 of file bytes, current identity
fingerprint from check, and capture_context (strings recording actual device,
window, density, font scale, locale, theme, state, source commit and capture method).
Do not fabricate screenshots. The check validates file identity and PNG
signature, not decodability, content or capture conditions. Compare real
equivalent images using the separate pixel tool, and review visually.
Baseline drift requires explicit review, not automatic replacement.

## Change lifecycle

For identity/token changes, record rationale, impacted screens/components,
locked-role changes and explicit user/owner approval in DESIGN-DECISIONS.md.
Do not approve or increment revision for routine screen edits. When an identity
change is authorized, update the profile/art/tokens coherently and increment
the revision by exactly one. Then:

    python3 scripts/living_design.py plan /path/to/project
    python3 scripts/living_design.py record /path/to/project --reason "Decision ID and actual approved rationale"
    python3 scripts/living_design.py check /path/to/project

Plan is read-only and reports changed/unlocked previously locked roles.
Record is explicit, creates only a new revision snapshot and never rewrites
history or approves a draft. It accepts a supplied reason; it does not verify
human approval. Review before running; serialize changes with the single-writer
policy. Migrate screen declarations and review old baselines against actual
renders. Git history is the external integrity anchor; local chained hashes
detect accidental edits but cannot prove authenticity against intentional rewrites.

CONFLICT blocks acceptance (unrecorded drift, stale declaration, changed bytes).
REVIEW_REQUIRED flags draft identity, missing/stale visual baselines or justified
exceptions. CONTEXT_MATCH means declared files agree, not design or production
approval. CLI exits 1 for conflict/invalid input, 2 for review, 0 for successful
operation or match. A plan's READY_TO_RECORD is not permission to record.

Markdown is human-maintained: validator checks presence/nonempty only; it does
not verify component APIs, actual Kotlin token usage, completeness of the screen
inventory or decision history. Baseline metadata and approval are declarations.
Real builds, device checks, accessibility and visual review remain mandatory
when applicable. Audit-only means do not initialize or record. Codex can read these files without a separate memory service.

The identity fingerprint covers the profile, art direction and tokens. The revision reason, screen declaration and capture notes are separate declarations. The tool checks the PNG signature and recorded byte digest. It cannot prove that a screenshot corresponds to the declaration or that the pixels are usable. Inspect the actual render and its capture conditions before approving it.
