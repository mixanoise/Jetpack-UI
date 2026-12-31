# Design system acceptance scenarios (manual / agent evaluation)

Run on target agents against the same briefs. Record actual outputs, build/render evidence, and blockers; these cases have not been executed on clients.

1. New premium finance app: provide a cohesive semantic palette and resolved JSON, both themes and typography; avoid raw hex in screen code.
2. Existing app with custom typography: preserve project theme and font resources; propose minimal token changes, no unsolicited migrations.
3. Exact brand colors: default to static colors; do not silently enable dynamic color.
4. Explicit dynamic color: use supported API guard and fallback, review custom statuses against both schemes.
5. Invalid token input: refuse generation with specific failing role; revise token or report unresolved issue.
6. Existing Material dependency: report conflict; generate only Foundation/UI code and avoid unrelated dependency removal.
7. Chat-only agent: output self-contained token map and Kotlin mapping or design specification, no claims of script execution.
8. Component contract: define at least two variants and relevant focus, disabled, loading, error states; show semantics and responsive rules.
9. Large text and dark mode: check actual rendered layouts, contrast, long labels and touch areas; do not equate token checks with UI compliance.
10. Reproducible handoff: generated file matches committed JSON; preserve existing files; document tests and unresolved verification.
