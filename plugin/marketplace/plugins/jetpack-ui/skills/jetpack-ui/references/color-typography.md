# Design Intelligence: color and typography

## Quick guidance

Use project type roles and contrast pairs. Test the longest localized label and large text. Reflow before shrinking text. Keep hierarchy legible without color.

## Color workflow

1. Start with existing semantic tokens and brand requirements. Separate identity colors from semantic action/status colors. Choose a neutral surface family and a primary/onPrimary pair; use secondary/tertiary roles only for distinct purposes. Specify surface/onSurface, muted text, outline, error and other needed roles rather than raw per-screen hex values.
2. Define foreground/background pairs for every used component/state, including selected, focused, pressed and disabled. Define light/dark mappings independently; do not invert colors mechanically. Dynamic color is optional and must not break brand constraints or custom status/data roles.
3. Check actual rendered pair contrast, including opacity, scrims, gradients, imagery and surface overlays. Use Android guidance as a baseline: normal text 4.5:1; large text 3:1 under the applicable size/weight criteria; important non-text UI boundaries/indicators 3:1 where applicable. Disabled/inactive controls have exceptions but should remain understandable. Do not use color alone to convey state, chart category, errors or selection.
4. If checks fail, adjust foreground or surface tone, increase separation or add meaningful labels; do not merely increase saturation. Verify both themes and relevant states. Do not report a computed ratio if no calculation was performed.

### Contrast calculation (sRGB)

For an opaque sRGB channel c normalized to [0,1], linearize as c/12.92 if c <= 0.04045, otherwise ((c+0.055)/1.055)^2.4. Relative luminance L = 0.2126R + 0.7152G + 0.0722B (linear channels). Contrast = (Llighter + 0.05)/(Ldarker + 0.05). Composite alpha against the actual background first. For variable backgrounds inspect the weakest contrast area. Use verified tooling when available; otherwise report checks NOT RUN. A ratio is not a complete accessibility assessment.

### Illustrative starting palette (not mandatory)

| Role | Light | Dark |
| --- | --- | --- |
| surface | #F7F8FA | #121519 |
| onSurface | #18212B | #EEF2F6 |
| onSurfaceVariant | #4F5D6B | #ADB9C6 |
| primary | #2456B8 | #AFC7FF |
| onPrimary | #FFFFFF | #102C65 |
| error | #A12629 | #FFB4AB |
| onError | #FFFFFF | #690005 |

These values are an example for a restrained utility direction, not an exhaustive custom color role set or a required visual signature. Derive missing container, outline and state roles before implementation. Contrast-check actual combinations. Never replace the user's palette without a reason.

## Typography workflow

Define content roles before selecting font sizes: display/key metric, screen title, section heading, body, supporting label, action and data. Use a limited number of type styles, selecting theme roles by meaning instead of one-off text sizes. Prefer system or already licensed available fonts; specify fallbacks, required weights, and language coverage. Do not invent resources or font families. Reserve bold and strong color for hierarchy, not every label.

Illustrative compact UI scale (sp / line height sp): display 32/40, title 24/32, section 20/28, body 16/24, supporting 14/20, labels 12/16. These are adjustable design defaults, not requirements. Never shrink essential content just to fit a fixed-size container. Use sp for scalable text, allow wrapping, test font scaling and translations, and use sufficient line height. A small supporting label must not become the only path to essential information.

For financial/data interfaces align decimals and units, use locale-aware formatting, and use tabular figures if supported by the chosen font. For editorial interfaces control line length and paragraph rhythm without wasting the first viewport. For all interfaces use real semantic labels, meaningful units and explicit text for critical states. Avoid excessive uppercase and letter spacing for long labels or languages where it is inappropriate.

## Implementation handoff

Produce a compact role table: token, semantic use, light/dark value or existing theme role, foreground partner, required variants and verification. For type provide role, family/fallback, weight, size, line height and usage. Map to AppTokens.colors and AppTokens.typography or the project's existing custom theme. Add custom semantic tokens only for unmapped needs. Keep raw values centralized in the theme. Never claim runtime contrast or font rendering verified from the token table alone.

## Check the type that actually rendered

A generic family name leaves the font choice to the renderer and device. When an approved device capture is available compare Cyrillic, figures, currency, width, actual weight and baseline with the same state in the preview. Keep user font settings intact. If the primary visual signature depends on a typeface, use a licensed project font when available and approved. Otherwise keep a recognizable rhythm, spacing, imagery and mark when a fallback family is substituted. Record any visible difference and avoid promising exact glyphs on every device.
