# Tooling manual acceptance (NOT RUN)

| Case | Scenario | Expected outcome |
|---|---|---|
| TL01 | Existing custom theme | Generator uses compatible host primitives, no unrelated dependency change |
| TL02 | Transparent reference | Palette refuses until explicitly normalized |
| TL03 | Low-contrast pair | Ratio fails specified threshold; no UI certification |
| TL04 | Existing Kotlin file | Generator refuses overwrite |
| TL05 | Native preview | Build generated wrapper and inspect actual device render |
| TL06 | Project with dependency aliases | Inventory does not claim a resolved graph |
| TL07 | Legitimate effect | Lexical warning reviewed in context |
| TL08 | Material transitive artifact | Real graph gate fails, no blanket exclusions |
| TL09 | Missing Gradle report | Quality runner remains incomplete |
| TL10 | All bundled contracts valid | Android/render/accessibility remain NOT_RUN |

Repeat in both supported clients using real project evidence.
