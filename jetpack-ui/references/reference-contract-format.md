# Portable reference contract v1.0

Optional JSON handoff for visual analysis. See `../schemas/reference-contract.schema.json` and `../examples/reference-contract.json`. Validate using `python3 scripts/validate_reference.py examples/reference-contract.json` from skill root. Python standard library only. A valid contract is not proof that measurements or evidence are true.

- `mode`: faithful, inspiration or redesign.
- `source`: image dimensions in original pixels, app `contentBounds` as half-open [left,top,right,bottom], `densityDpi` and `exportScale` (both nullable; dp conversion requires both), `fontScale` (nullable), `theme`, `locale`, `state` and `notes`. Unknown string fields use `unknown`; notes identify provenance and uncertainty. Density and scale are supplied/verified metadata, not image-derived guesses.
- `elements`: stable unique IDs, optional parent (`null` for root), role, visual bounds within app content or `null` if unavailable, evidence and confidence (`observed`, `inferred`, `unknown`). Unknown confidence requires null bounds. Inferred bounds are provisional. Elements form one rooted tree; root must describe the content, cover content bounds and have role `container`. Parent containment is not enforced because overlays may extend past parents. Bounds do not encode interaction targets. 
- `colors`: unique semantic names, opaque `#RRGGBB` or null, confidence and evidence. Unknown confidence requires null color.
- `assets`: unique IDs, status (`provided`, `project`, `approximate`, `missing`), notes describing provenance and rights/limitations. Do not store private paths or screenshot bytes unnecessarily.
- `deviations`: list of planned or observed changes with a reason. Empty is allowed; it does not prove perfect fidelity.

For pixel comparison, run `python3 scripts/compare_reference_images.py reference.png candidate.png --tolerance 8`. Optional Pillow installed separately by user or already available. Both images must be aligned, same dimensions, opaque RGB/RGBA, normalized sRGB with no embedded ICC profile, and free of orientation transforms. No automatic resize, rotation, mask, crop or threshold acceptance. Report metrics and input conditions, not a percentage of overall design fidelity. Use separate manually documented crops only if justified. The comparator never writes files.
