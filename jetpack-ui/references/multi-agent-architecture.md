# Multi-Agent Architecture

The main session is the Design Orchestrator. Use role-based workflow only
for substantial tasks; a small change should stay single-agent. Native
delegation is optional and depends on the installed client and permission
settings. Nine role definitions are in [roles.json](../agents/roles.json).
The same roles can be executed sequentially by the main agent; record
execution_mode honestly. Do not claim independence for sequential self-review.

## Routing and ownership

| Role | Owns | Access policy |
|---|---|---|
| Orchestrator | scope, task graph, integration and gate decision | parent session; delegated planner read-only |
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

## Default execution

1. Main session identifies scope, constraints, existing design system, approved
   DNA, required gates, exact snapshot (commit/diff/content hash), and relevant
   files. If no DNA exists, record null rather than inventing approval. Capture
   the current DNA fingerprint from the existing validator when applicable.
2. For complex work, delegate at most three independent read-only specialists
   per wave by default. Art and UX may run concurrently; UI depends on their
   accepted decisions. Motion may review the accepted UX/UI specification.
3. Main session resolves conflicts before implementation: explicit user scope
   and locked brand/reference requirements, Material-free and accessibility
   constraints, existing behavior, then evidence-backed proposals. Ask the
   user before changing approved identity or material product decisions.
4. Only one Compose Engineer or the main session edits shared files at a time.
   Delegate explicit file ownership and never allow overlapping writers.
   No automatic commits, pushes or dependency upgrades.
5. Capture a new review snapshot after implementation. Run appropriate
   independent read-only reviews against that exact snapshot; gather actual
   logs/renders using authorized parent/engineer tools. Reviewers cannot claim
   runtime evidence they did not receive. Reject stale findings for final gates.
6. Main session consolidates findings and runs/records required checks. Fix
   critical issues within scope, then refresh the snapshot and re-review.
   Bound automatic refinements to two rounds; unresolved blockers remain.
7. Return deliverables, evidence, limitations and ledger. No majority vote or
   agent count can override a failed gate. If native agents are unavailable,
   use sequential roles and disclose the lack of independent review.

## Handoff

Send only the needed brief, task ID, user constraints, snapshot identifier,
DNA fingerprint or null, relevant files, expected deliverable, access policy,
and explicit acceptance checks. Do not pass secrets or entire histories.
Each report names its role, task, input snapshot, evidence, findings, proposed
changes, actual gate results and blockers. Parent records the final ledger in
the [handoff example](../examples/agent-run.json). Snapshot IDs and evidence
strings are operator declarations, not independently authenticated by the tool.

Validate the ledger from the skill root:

    python3 scripts/validate_agent_run.py examples/agent-run.json

The validator checks role authorization, report freshness, completeness and
gate evidence declarations. It never starts agents, authenticates logs, runs
Android or verifies visual quality. A PASS ledger is not a release approval.
See [native setup](../adapters/SUBAGENTS.md) for optional configurations.
