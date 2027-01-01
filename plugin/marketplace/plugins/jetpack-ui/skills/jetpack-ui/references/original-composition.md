# Original screen composition

Opt in only for a user-requested illustration, a poster or an art-led direction study. For everyday apps, premium product design, ordinary prototypes, faithful work and scoped changes use [Product UI](product-ui.md) or the approved reference. Creative choices stay inside the requested region. The following exercises are optional in creative work.

## 1. Separate content from placement

Lock requested copy, facts, units, relationships, actions, statuses, navigation and brand. Keep the same fixture across competing designs. A subject, an illustration, a named art movement or an ordered feature list still leaves placement open. Treat an inspiration image as a source of qualities. Do not trace its regions or reproduce its grouping by inertia. Read approved design context when present.

## 2. Make a spatial choice before code

For each distinct task, identify the obvious arrangement that comes to mind. A common one is a top strip, rectangular picture, full-width facts and bottom action. Treat that as a control. If a comparable prior design is available, use its actual regions instead. In an independent experiment stay within the supplied brief and use the implicit control.

Explore two other small, unstyled arrangements for that task. Use the actual subject and a user decision to generate them. In one, let a relationship in the content determine the geometry. In the other, start from where and how a person acts on that information. Keep the task legible without the illustration. Compare these properties:

| Property | Observable difference |
|---|---|
| Dominant form and position | Which meaningful region owns the largest connected area, and where is its visual weight? |
| Partition and reading path | Where do the main regions meet, share an axis, span other regions or change direction? |
| Grouping | Which two facts or objects become directly comparable or jointly readable? |
| Action placement | Does a real control operate at its object, beside a comparison, within a tool, or at the end of a sequence? |

Choose a usable alternative that changes at least two independent properties relative to the control, including partition or grouping. A moved button alone, a new image inside the same rectangle, a different label, a new color or radius, a changed status and a slightly larger panel count as zero. A single edit cannot count twice. Require a task benefit such as eliminating a lookup between a diagram and a key. A layout that hides required content loses. If the brief, accessibility or established behavior prevents a useful change, preserve it and state that limitation if relevant. Never move familiar navigation for novelty.

At least one structural change must involve the main content, visible before reading any caption. If the first half is still a centered illustration followed by a centered title and the only new grouping is a two-part footer, the control still owns the screen. Reconsider the dominant region. Make the main content and a key decision share space or geometry when appropriate. Preserve the subject's visual quality and enough room to read. Apply the same test to the second screen, relative to the default for that task.

## 3. Use the library selectively

Read the [art director](advanced-art-director.md) and use the actual [directions](../art-direction/directions.json) and [pattern library](design-pattern-library.md). Pick a direction for its spatial and typographic behavior. Keep a named style, even when it has no exact catalogue entry. Borrow a compatible principle. Select a layout and a complementary data, component or interaction pattern. Compare a different spatial pattern. Apply their useful mechanics, risks and checks to the chosen geometry. Avoid building an entire stock screen from the first search result.

Choose by the relationship. These are independent starting points, not screen specifications.

| Relationship | Questions to try | Relevant records to sample |
|---|---|---|
| Position or scale | Can a measurement, address or selection live along the object's own edge? Can a local enlargement share its coordinates? | LAY-031, LAY-004, LAY-023, CMP-008 |
| Sequence or duration | Can one axis join milestones to their values? Would intervals or aligned events answer the question faster? | DAT-028, LAY-048, CMP-061, LAY-018 |
| Parts and whole | Can spatial extent show contribution at the same time as identity? Is a common baseline more informative? | DAT-010, DAT-008, LAY-012, DAT-027 |
| Progress or adjustment | Which part of a tool can show the value and the remaining work? Where can the user change it? | DAT-020, DAT-021, CMP-018, LAY-023 |
| Discovery or inspection | What would a close crop expose? Can type and negative space form a distinct outline around the subject? | LAY-005, LAY-004, LAY-014, LAY-031 |
| Choice or review | Which context must stay visible at the moment of choice? Does a shared comparison or a direct target help? | LAY-027, CMP-013, CMP-100, LAY-023 |

Read selected JSON records directly, or use one local lookup from the skill root. Supply the actual direction and IDs for the current design. Available directions include swiss, bauhaus, editorial, japanese-minimal, neo-brutalism, functionalism, organic, luxury, industrial, retro-futurism, experimental and contemporary.

    python3 scripts/find_patterns.py --study DIRECTION_ID PATTERN_ID PATTERN_ID ...

If the catalogue is unavailable, use the questions above. Do not add dependencies, produce process files, or ask the user to choose unless required by the task.

## 4. Build the chosen geometry

Put the defining relationship in the **layout of live elements**. Give it a named region in Compose. Use shared measured bounds for an object and its anchored text or control. Use weighted Row, Box with aligned children, a grid or custom Layout when intrinsic measurement calls for it. One accessible reading sequence can cross several visual regions. Keep text native, hit areas clear and large enough, and visual and semantic order coherent. Preserve aspect and provide a reflow for smaller widths or larger text. Avoid rotated body text and decorative rails, tiny columns or overlap without a task purpose.

Let visual craft carry the idea. Choose the subject's viewpoint, type scale and alignment in relation to the controls. Carry two recognizable design choices to the next screen. Recompose for its different job. Keep positions stable across states of the same screen. Let the changed object show the consequence, while preserving supporting facts. Do not cycle the same split, full-bleed illustration, ring, diagram, card stack or dock across unrelated briefs. Compare to recent work only when it is available within scope.

Before drawing at a specified viewport, reserve the measured or conservatively estimated space for the longest state of the functional areas, including line heights and every margin. Size flexible artwork from the space left. Intrinsic sizing with fillMaxHeight inside a scrollable Column can consume unexpected space. Prefer a bounded arrangement for known preview sizes with a separate scroll or reflow fallback for larger text. A scrollable screen still fails a requirement to see a specific action in the initial viewport if that action is cut off.

## 5. Check the silhouette

For Android CLI previews with a component tree, check the accompanying JSON in each state. This optional local command reports distinct BasicText and Text rectangles outside the viewport or with zero area.

    python3 scripts/preview_bounds.py first.json second.json

CHECK prompts inspection of the reported bounds and the actual screenshot. Scrolled content may be intentionally off screen. IN_BOUNDS only describes the reported rectangles. NO_TEXT_BOUNDS means no supported evidence was found. Inspect hit areas, clipping by parents, truncation, drawings and contrast independently. A full-height layout can still hide essential actions.

Inspect the actual compact preview if available, otherwise inspect layout bounds in code and mark visual verification pending. Ignore words, button states, colors and internal artwork. Trace large boundaries and where the user acts. Compare each screen to the control and to the other screen. If the chosen changes disappeared during implementation, change the parent layout or ownership of information and inspect again. If controls, labels or values became harder to use, simplify and restore them. Recheck exact text, facts, states, reachability and available space with all details visible. For comparisons report specific differences and costs, including any screen that still converged. Avoid claims based on pixel differences or pattern counts.
