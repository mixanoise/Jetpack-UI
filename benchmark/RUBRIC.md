# Scoring rubric

Rate each axis 0–4 using evidence from the delivered artifacts, not the candidate's self-rating. Use null if evidence is insufficient; do not substitute zero for unknown. A full weighted score exists only when every axis is rated. Formula: sum(weight × rating / 4). Target 90/100 is an aspirational threshold, not a measured result.

| Axis | Weight | What to inspect |
|---|---:|---|
| visual | 20 | Composition, color, typography, craft; for faithful reference, visual fidelity; for audit, accuracy of visual observations |
| usability | 20 | Primary task, interaction, recovery, state; for audit, prioritization by user impact |
| hierarchy | 15 | Reading order, emphasis, grouping; for audit, quality of hierarchy diagnosis |
| system | 15 | Consistency, semantic tokens, reusable components; for audit, consistency analysis supported by evidence |
| engineering | 15 | Native implementation, compatibility, testability; for audit, actionable feasible fixes without invented source evidence |
| originality | 10 | Appropriate distinctiveness, not novelty alone; for faithful reference, restraint and faithfulness; for audit, specificity rather than generic advice |
| accessibility | 5 | Contrast, text scale, semantics, focus, targets; for audit, distinction between observable and unverified accessibility |

## Anchors (all axes)

0: absent, unusable or demonstrably wrong. 1: major defects; fundamental rework. 2: partially meets intent with meaningful gaps. 3: meets intent with minor defects. 4: excellent, supported by concrete evidence with no meaningful defect on that axis. For each axis record at least one concrete observation and relevant location/test. Do not equate aesthetics with a preferred style. For implementation-only tasks evaluate the component and demo, not a fictional whole application. For audit tasks evaluate the report, not the quality of the source image.

## Mandatory checks

Each task lists required gates and explicit acceptance criteria. PASS needs evidence, FAIL needs evidence, NOT_RUN means missing verification. Any FAIL means run FAIL; any NOT_RUN or missing rating means INCOMPLETE unless a failure exists. All checks and all ratings must be complete for PASS. Only PASS plus score ≥90 meets the target. This intentionally stricter benchmark treats all listed acceptance criteria as required. A high score never overrides a failed gate. Do not award readiness based on screenshots alone. Record failures even if the candidate was unable to fix them within budget.

Metric fields: input/output tokens are provider-reported integers (include skill context where observable); wall_seconds is elapsed end-to-end model run time, excluding manual review. Use null if unknown. For fairness record separately operator assistance and tool failures in notes. Do not infer token counts from characters.
