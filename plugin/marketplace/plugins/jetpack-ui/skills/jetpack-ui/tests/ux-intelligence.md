# Manual UX acceptance scenarios (not yet executed on agents/devices)

Use identical prompts, project versions, inputs and evaluation criteria when comparing releases. Record agent, evidence, PASS/FAIL/NOT RUN/N/A; do not fabricate results.

| ID | Task | Expected evidence |
| --- | --- | --- |
| UX01 | New task app with multiple top-level areas | Goal-led IA, rationale for navigation, selected semantics, no Material. |
| UX02 | Edit profile then press Back | Draft retained; discard/stay; clean Back not blocked. |
| UX03 | Save profile with a network failure | Retained draft, retry, duplicate-submit prevention, no false success. |
| UX04 | Open deep link to missing item while signed out | Auth boundary, safe missing-item fallback, validated destination. |
| UX05 | Search with filters, no results and offline | Query preserved, distinct states, recovery and filter reset. |
| UX06 | Switch tabs, resize to expanded list/detail, return | Selection/history/scroll retained where required; no restart. |
| UX07 | Rotate during form entry then recreate process | Explicit saved-state ownership and privacy-safe restoration checks. |
| UX08 | Deny optional permission | Contextual rationale, meaningful alternative, no repeated prompt trap. |
| UX09 | Delete high-impact item | Specific impact and confirmation or genuinely reversible undo. |
| UX10 | TalkBack, keyboard, large font, IME | Focus order, labels, reachable primary action, no color-only state. |
| UX11 | Existing custom navigation architecture | No unjustified replacement or Material dependency; callbacks and state hoisting. |
| UX12 | Graph with unreachable screen or terminal-free loop | Validator rejects; graph validity not claimed as real usability. |
