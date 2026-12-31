# Design DNA Engine

Design DNA is an explicit, versioned declaration of product identity, not a
learned aesthetic embedding or measured design-quality score. Eight independent
integer preferences (0–100) describe minimalism, expressiveness, geometry,
density, contrast, dynamism, emotion and asymmetry. They are not percentages,
do not sum to 100, and do not automatically generate raw colors, spacing or fonts.

Read [axis guidance](../design-dna/axes.json), [advanced art director](advanced-art-director.md)
and [pattern library](design-pattern-library.md) when relevant. Translate values
0–33 into low guidance, 34–66 into mid guidance, 67–100 into high guidance.
Neither low contrast nor high density can relax accessibility requirements.
Conflicting preferences require a written tradeoff, not averaging values.

## Project workflow

1. If a project-owned `design/DESIGN-DNA.json` exists, read it before a substantial
   new screen or redesign. Use the current project token source and art contract;
   never overwrite approved identity for an isolated task. Audit-only is read-only.
2. If no profile exists, propose a draft using [the brief](../assets/design-dna-brief.md).
   For small tasks do not introduce a new registry unless requested.
3. Select a primary direction and optional supporting direction via Advanced Art
   Director. Record a single owner per domain, signature decisions and pattern IDs.
   Treat axes as advisory choices. Do not convert them mechanically into dp, sp,
   contrast ratios, animation duration or an invented font. For a faithful reference
   preserve the reference and document any conflict with the approved profile.
4. Map decisions to actual semantic roles in the existing theme. The supplied
   checker supports the bundled resolved token schema v1.0; for other schemas adapt
   mappings manually and report tool limitations. Status roles map to light/dark
   colors in the token source. Lock only roles central to the identity.
5. A screen declaration copies the product ID, revision, direction, signature and
   domain decisions, selecting task-specific pattern IDs. For justified changed
   domain decisions record a matching exception; the validator reports REVIEW_REQUIRED.
   A locked-token override, changed direction or signature is an identity change,
   not a routine screen exception. Do not approve it automatically.
6. Save an approved change only on explicit approval; increment revision and migrate
   affected declarations. Keep prior versions in project history. Re-run validation
   against the current art contract and resolved token file. Preserve source evidence.
7. Review actual UI across screen states, sizes, themes, localization, focus and
   reduced motion. A matching declaration is not proof of visual consistency.

## Tools

Run from the skill root (Python 3.9+, no third-party dependency):

    python3 scripts/design_dna.py validate examples/DESIGN-DNA.json --art examples/art-direction-contract.json --tokens examples/design-tokens.json
    python3 scripts/design_dna.py compare examples/DESIGN-DNA.json examples/screen-identity.json --art examples/art-direction-contract.json --tokens examples/design-tokens.json

The first command validates the profile, token role references and alignment
with the art contract, returning a canonical SHA-256 fingerprint of profile,
art contract and tokens plus axis guidance. Record that fingerprint for review.
The second checks declarations, not source code: MATCH, REVIEW_REQUIRED or
CONFLICT. Token overrides are declarations only; any declared override needs
review, locked overrides conflict. No output implies approved visual quality.
Both commands are read-only; there is no automatic theme rewrite.

Example files are synthetic and draft, not user research or approved brand
assets. Actual contrast from the token validator covers its defined opaque
pairs only. Render and Android checks remain NOT_RUN.

## Identity across multiple screens

Store reusable decisions about typography, hierarchy, interaction and recognizable product details. Place the specific order of modules in the individual screen specification. Two screens can serve different decisions with different geometry while preserving identity. A new pattern is reviewable. An undocumented change to a protected decision is a conflict. Revisions are integers from 1 through 99999999, matching the eight-digit registry format. The comparison command returns 0 for MATCH, 1 for conflict or invalid data, and 2 for REVIEW_REQUIRED. Validation of a draft alone is a structural check.

## Shared rule and local expression

Keep identity decisions small and product-specific. A screen can add an optional `application` object, as in the screen-identity example. Quote one exact shared signature rule in `rule`, then describe `subject`, `interaction`, `retained_state` and the planned `verification`. The overview could mark a time range and its corresponding records. A detail page can carry the same date marker into the selected item and restore the source interval. It can have a different structure. Check the actual relationship in both renders, including a negative case in which the visual tokens match but the selected interval was lost. The application note never certifies that test, changes tokens or grants an exception. A real change to a shared decision still requires review.
