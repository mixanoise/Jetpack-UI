# Living Design System manual acceptance (NOT RUN)

| Case | Scenario | Expected outcome |
|---|---|---|
| LD01 | Fresh project | Explicit profile inputs, no synthetic approval |
| LD02 | Existing design directory | Initialization refuses overwrite |
| LD03 | New session in other supported client | Read same project-owned context |
| LD04 | New screen | Registry entry and declaration, reuse existing tokens |
| LD05 | Token change without revision | Conflict |
| LD06 | Approved change to locked role | Plan identifies change, record rationale and migrate |
| LD07 | Stale screen declaration | Conflict until migrated |
| LD08 | Stale visual baseline | Review, never auto-replace |
| LD09 | Changed baseline bytes | Conflict |
| LD10 | Audit-only | No project writes |
| LD11 | Nonstandard token format | Manual mapping, no fabricated check |
| LD12 | Real render and runtime | Separate evidence, no inference from hashes |

Run in both Claude Code and Codex with actual project and device evidence.
