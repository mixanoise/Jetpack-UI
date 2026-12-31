# Component contract template

- Name and purpose / when not to use:
- Anatomy and slots (content, leading/trailing, label, icon):
- Variants and priority (primary/secondary/etc.):
- Semantic tokens per variant (container, content, border, typography, shape, spacing, elevation):
- States: default, pressed, focused, selected, disabled, loading, error where applicable; distinguish disabled from read-only:
- Interaction contract: callback, semantics/role, touch area, keyboard/focus, destructive confirmation if applicable:
- Adaptive rules: width, wrapping, density, localization, RTL, font scaling:
- Motion and reduced-motion behavior:
- Preview and test cases; contrast and non-color cues:
- Dependencies and implementation owner:

Example: a primary action uses primary/onPrimary, labelLarge, large shape, md horizontal spacing, touchTarget minimum interaction area, no unnecessary shadow. Loading preserves layout and exposes a meaningful state; do not fire duplicate actions. Check actual button behavior and contrast in both modes. A component wrapper should forward Modifier and callbacks and preserve accessibility and interaction semantics. This is a contract, a specification, not a rendered preview.
