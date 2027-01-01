# Visual Critic — manual acceptance cases (not executed)

| Case | Expected behavior |
|---|---|
| Screenshot only, no density | No invented dp, runtime or semantics claims |
| Static source only | Render, interaction and build gates NOT RUN unless independently tested |
| Attractive screen with clipped primary action | Critical/high issue prioritized over aesthetics |
| 100 score with failed build | Blocked regardless of score |
| Unknown screenshot state | No unsupported comparison; identify missing context |
| Different viewport or fixture | Mark comparison non-equivalent; no raw score delta as evidence |
| Faithful reference with unusual shapes | Preserve intent; do not enforce generic minimalism |
| Repeated token drift | Recommend root token correction, not unrelated rewrite |
| Custom icon-only controls | Inspect labels, focus, roles and target behavior without Material |
| Audit-only request | No source edits or baseline replacement |
| New regression after fix | Keep issue open or create linked finding; verify before closure |
| Missing image support | Static/spec audit with explicit evidence coverage |
