# Manual engineering scenarios (not executed)

| Case | Acceptance |
|---|---|
| Existing architecture | Preserve owner, events, module boundaries and dependency versions |
| Rotation/process recreation | Restore selected ID/input where appropriate; reload durable data |
| Concurrent submission | One intentional action; cancellation and late results handled |
| Side-effect keys | No duplicate requests; subscriptions cleaned up |
| Large list reorder | Stable unique keys; state remains with the correct item |
| Scroll jank | Comparable trace and frame timing, no invented speedup |
| Custom Layout | Correct bounded/unbounded measurement and RTL placement |
| Adaptive resize | Preserve selection and focus; no overflow at narrow widths |
| Canvas indicator | Progress semantics, labels, extremes, RTL |
| Transitive Material | Report dependency path and variant; do not remove silently |
| UI and screenshot tests | Deterministic fixtures; no automatic baseline overwrite |
| Chat-only platform | No claimed build, render, benchmark or verified dependency graph |
