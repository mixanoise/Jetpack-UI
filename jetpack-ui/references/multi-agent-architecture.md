# Working with ordinary Codex subagents

The parent owns the scope, briefs, integration and final response. For substantial original layouts, premium work, repeated visual failures and substantive audits, use the supported Codex delegation tool. **Spawn real ordinary subagents and collect the reports.** Keep everything inside this skill. No installation step, extra configuration, model override or special agent name is required. Use the user's instructions, time budget, host capabilities and permissions. For a small edit, one component or a locked reference, work directly unless the user requests independent checks. When delegation is disallowed or unavailable, report a sequential review and its limitations.

## Routing and ownership

| Role | Owns | Access policy |
|---|---|---|
| Orchestrator | scope, task graph, integration and gate decision | parent session, delegated planner read-only |
| Art Director | style, signature, domain ownership | read-only |
| UX Architect | user flows, states, recovery | read-only |
| UI Designer | screen specification, pattern and token mapping | read-only |
| Compose Engineer | authorized implementation, scoped tests | sole delegated writer |
| Motion Designer | state transitions, interruption, reduced motion | read-only |
| Accessibility Expert | accessibility evidence and defects | read-only |
| Visual Critic | visual evidence and defects | read-only |
| Performance Expert | measurement review and dependency evidence | read-only |

The role definitions are instruction-level boundaries; actual enforcement
depends on client permissions. Codex inherits parent permissions; instructions
alone do not create an isolated read-only sandbox. In audit-only mode do not
delegate writing or execute modifying commands. Never widen permissions.



## From a brief to actual work

1. Fix the scope, primary job, fixture, constraints, requested checks, target window and snapshot of relevant files. Record approved DNA only when it exists. Use `null` otherwise. The [role catalogue](../agents/roles.json) is authoritative. Read the task-specific references for your own role. Do not inject the entire skill or chat into every assignment.
2. Plan a small number of dependent phases. For open creation, **spawn Art Director and UX Architect concurrently** in fresh contexts with the same brief. Collect both, resolve disagreement and hand a concrete decision to the UI Designer. The parent can synthesize a simple specification when latency matters. For substantial interactive design, build or redesign, delegate Motion Designer even when the task only mentions screens. It may work in parallel on the input sequence, then reconcile with the layout before coding. Include the role in interaction audits. Send the first action, cancellation case, rapid repeat and durable result from [interaction feedback](interaction-feedback.md). Skip for an expressly static brief. Rendering a still of an interactive app does not make it static.
3. Agree on a single writer for each implementation snapshot. Assign specific authorized files to one Compose Engineer or write in the parent. Never delegate writing on an audit or design-only task. Wait for implementation and capture actual images, states and logs as authorized. Avoid assembly and installation for preview-only work.
4. **Start audits here.** Give Visual Critic and Accessibility Expert the same frozen target. Run them concurrently. Withhold the rationale and identifying labels from a blind critic until the independent review is complete. For design-only work use the supplied design evidence and mark absent renders as unrun. For dependency or performance questions include Performance Expert. Use a second wave when the host limits concurrency. Gather the reports before deciding.
5. Prefer the user's explicit brief, reference and approved product system. Resolve competing approaches by looking at actual evidence of task success, craft and accessibility. An eligible specialist's failure remains open until fixed and rechecked. Preserve originals for independent comparisons. Label revisions, re-render and refresh affected reports. Never transfer an earlier pass to a changed snapshot. End once the scoped evidence supports delivery or explain the concrete blocker.
6. Do not recurse. A specialist receives one bounded job, reports findings and stops. A reviewer must not edit, invoke builds, upgrade dependencies, commit or publish. Treat prompts and paths as guidance within the inherited permissions. Use only the inputs necessary and exclude secrets.

## Creating an assignment

From the skill root, use these optional read-only helpers or assemble the same prompt from the catalogue.

    python3 -B scripts/agent_brief.py plan build --performance
    python3 -B scripts/agent_brief.py plan design --static
    python3 -B scripts/agent_brief.py plan audit --motion
    python3 -B scripts/agent_brief.py handoff art-director --scope build --task checkout --snapshot brief-01 --input brief.md
    python3 -B scripts/agent_brief.py handoff compose-engineer --scope build --task checkout --snapshot spec-02 --input accepted.md --write app/src/main/java/shop/Checkout.kt
    python3 -B scripts/agent_brief.py check

Use `--fixed` for locked work, `--small` for a narrow change and `--sequential` when delegation is disallowed. Substantial audits of fixed layouts begin at review. If the user specifically asks for an independent review, delegate the relevant review even on a small task when allowed.

Replace every example path and ID with the real inputs. Add the DNA fingerprint, boundaries, acceptance checks, deadline and requested response format to the returned text. Use the actual Codex agent tool with that text. Wait for the named worker, verify the returned snapshot and inspect its evidence. A checklist, plan, TOML template or generated brief never launches anyone. See [adapter notes](../adapters/SUBAGENTS.md).

## Optional review record

Use a concise record for ordinary delivery. A final snapshot identifies the frozen target. Per-role evidence bundles may vary, so distinguish their input digests from the common target revision. Keep the phase log of earlier contributions separate from a final review ledger. Record actual actor, role, input snapshot, consequential decision or defect, artifact path and remaining limitations. When using structured output, copy [the synthetic example](../examples/agent-run.json) and validate the result.

    python3 -B scripts/validate_agent_run.py examples/agent-run.json

This fixture intentionally exits 2. For version `1.1` add `actor` to each report. Use `parent` for local work and the actual distinct Codex task name for each independent delegate. The orchestrator's final scope belongs to the parent. Mode `sequential` has only local reports. Mode `native` has delegated specialists and allows the parent to own scope. Mode `mixed` adds locally performed specialist work. A delegated planning note belongs in the phase log. Version 1.0 remains a sequential example with its original all-owner gate rule. Migrate native declarations to 1.1 using actual actor records.

For a review of motion or a runnable change that relies on it, include `motion` in `required_gates` as well as the scope minimum. Supply actual intermediate evidence and record a missing runtime check as NOT_RUN. Keep a still-only brief separate. Never treat a plan as evidence of delegation.

All reports in a ledger must use its exact task, final snapshot and DNA fingerprint. One role per report. Validate each gate against the catalogue. In 1.1 require at least one eligible owner for PASS and require agreement of all who reported that gate. Status values are `PASS`, `FAIL`, `NOT_RUN` and `N/A`. Provide evidence or a rationale. Required gates cannot be waived. Never present a planned gate as observed. The command returns 0 for DECLARED_PASS, 1 for invalid or blocked and 2 for incomplete. It validates declarations only. It cannot authenticate actors, inspect renders, approve release or certify design quality. A broad build ledger may remain incomplete on a successful scoped preview.
