# Portable visual audit report format (1 and 2)

See `../schemas/visual-audit.schema.json` and `../examples/visual-audit.json`. The optional Python validator uses only the standard library and never analyzes images or Kotlin. Agent must gather and verify evidence separately. Run from skill root:

```
python3 scripts/validate_visual_audit.py examples/visual-audit.json
```

This synthetic example intentionally returns 2. The default CLI returns 0 for REVIEW_COMPLETE, 1 for invalid or blocked and 2 for incomplete. Use `--structure-only` only to test a fixture's format. It prints the report status even when a valid incomplete fixture exits 0.

Context also accepts optional nonempty text fields `density`, `insets`, `keyboard`, `revision`, `input_mode`, `screen_class`, `direction` and `capture_method`. Include them when recording real renders. Use `unknown` for missing facts. JSON uses `NA` here and `N/A` in the separate role ledger.

The report includes `version` (1), `scope` (`design` or `build`), `subject`, `context` (screen/state, viewport, theme, font_scale, locale, fixture, renderer; unknown values can be the string `unknown`), `criteria`, `gates`, `findings`.

Criteria use the fixed seven IDs/weights in the schema. Status is `RATED`, `NOT_RUN`, or `NA`; rated criteria use integer `rating` 0–4 and basis `spec`, `static`, `render`, or `test`. Unrated criteria have null rating and basis `none`. Every criterion needs nonempty evidence/reason. NA is not a synonym for missing tools. Gates use `PASS`, `FAIL`, `NOT_RUN`, `NA` and the same evidence bases; PASS/FAIL require observed evidence, not merely intent. For build scope all five gates apply; design scope requires visual, UX and accessibility review, with build and Material-free checks NA. The material-free gate in build scope requires dependency graph evidence (a static import scan alone does not suffice). In build scope, visual requires render/test, UX and accessibility require test, build and material_free require test (actual command/check outcome). A failed gate can be supported by static/spec evidence if it proves a defect. In design scope a design review may rely on spec/static/render/test. Use more detailed checks from `workflow-qa.md` and roll them up conservatively.

Findings require stable ID, severity (`critical`, `high`, `medium`, `low`), status (`observed`, `suspected`, `resolved`), location, evidence, impact, fix and verification. `resolved` requires actual recheck evidence; suspected critical blocks readiness until resolved or ruled out. High unresolved findings are conservatively held for review in the automated summary, even if an owner may separately accept an exception. No automatic acceptance of an exception.

Score is the sum of weight × rating / 4 divided by rated weight, expressed as a percentage. Coverage is rated weight divided by applicable weight, also expressed as a percentage. Rounding occurs only for display. Readiness is a **report-based** status: BLOCKED for failed gates or unresolved critical findings, INCOMPLETE for pending checks, unrated applicable criteria or unresolved high findings, otherwise REVIEW_COMPLETE. It never certifies the software. No image comparison or actual runtime test is performed by this script.

For an open identity review use integer version 2. The [unreviewed example](../examples/visual-audit-open.json) is intentionally incomplete. Add `gates.identity` using the same fields as the visual gate. It is required, never NA, and a PASS requires basis `render`. Identify the screen, state, relative capture and the recognizable action or consequence. Use NOT_RUN with basis none for missing evidence. The score cannot compensate for a failed gate. Version 1 remains for ordinary audits and fixed layouts. For an independent rendered comparison also use the [1.2 specialist record](multi-agent-architecture.md).
