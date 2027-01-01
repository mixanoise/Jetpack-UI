# UX Intelligence — Material-free interaction design

## Quick guidance

Map entry, validation, errors, retry and Back. Keep user input on return, clear invalid choices with an explanation and disable unsafe actions.

Use for multi-screen design, navigation, forms, search, onboarding, screen states or UX audits. For a small visual edit, preserve existing flows. Do not invent research findings or product capabilities. Treat proposed user journeys as hypotheses until tested.

## Workflow and deliverables

1. Define the user, job, entry context, desired outcome and failure costs. Identify product constraints and known facts versus assumptions.
2. Map information architecture by user goals, not backend entities. Separate top-level destinations, detail destinations and temporary overlays. Choose recognizable labels; use card sorting or usability evidence when available.
3. Map the shortest reasonable happy path, alternative entries, cancellations, errors and recovery. Avoid mandatory onboarding or sign-in before value unless required. Preserve draft input when leaving temporarily.
4. Define each screen's primary task, secondary actions, state owner, events, guard conditions and restoration behavior. Use [UX flow brief](../assets/ux-flow-brief.md).
5. For complex flows, encode finite representative states in [flow format](ux-flow-format.md). Run the optional validator or apply the same checks manually. The graph describes UX behavior, not a mandate to replace application routing.
6. Choose layout and components only after clarifying behavior; apply art direction, tokens and Foundation component contracts. For implementation, use existing project state/navigation conventions. Review actual task completion, then visual quality.

## Navigation and information architecture

- Use a small number of stable top-level destinations when tasks genuinely recur. For a single-purpose app, a linear or hierarchical flow may be simpler. Do not force tab bars onto every app.
- Choose custom bottom navigation for compact windows and a side rail/panel for expanded layouts when content and destinations justify it. Keep destination identity, selection and state independent of the visual shell. Use Foundation selection semantics and an accessible selected indicator, not color alone.
- Prefer the installed navigation stack. Jetpack Navigation or a project-owned router are options; neither justifies adding Material. Verify installed APIs and dependency graph before changes. No automatic dependency upgrades.
- Model route arguments as stable identifiers, not entire mutable objects or secrets. Validate deep links, missing or stale entities, auth requirements and unauthorized destinations. Define a safe fallback and a path to the intended task after auth when appropriate.
- Distinguish system Back (history) and in-app Up (hierarchy). Respect predictive Back where supported by the existing stack. Overlays close first; unsaved edits may need an explicit save/discard/stay choice. Do not intercept root Back indiscriminately. After completed auth/one-time setup, remove obsolete destinations from history where appropriate.
- Define tab reselection, restoration of tab history and scroll, repeated taps and duplicate navigation. Resizing must not restart a flow or discard input. For list/detail, compact mode can show one pane and expanded mode both; keep selected ID and history consistent.

## Screen-state contracts

| State | Required interaction |
| --- | --- |
| Initial loading | Show progress or meaningful placeholder; maintain layout; offer cancellation if supported and useful. |
| Content | Primary task available; clear feedback and expected actions. |
| Empty | Explain why empty; provide a relevant next action (not always creation). |
| No search results | Preserve query/filters; offer clear or edit filters. |
| Refreshing | Keep existing content where safe; indicate refresh separately. |
| Offline/stale | Identify stale data; retain useful cached content; do not pretend a write succeeded. |
| Recoverable error | Specific message, retry or safe alternative; preserve input. |
| Unavailable/permission denied | Explain restriction and route to meaningful fallback; no permission loops. |
| Submitting | Prevent accidental duplicates; preserve draft; report actual outcome. |
| Success | Confirm result and next action; avoid ambiguous or repeated navigation. |

Treat these as a selection, not ten compulsory states per screen. Separate orthogonal flags (e.g. content + refresh) from mutually exclusive load states. Explicitly model concurrent requests, cancellation, stale responses and duplicate submission. Distinguish backend-confirmed success from optimistic updates; reconcile or undo failed optimistic writes.

## Interaction recipes

- Forms: persistent labels, appropriate keyboard/action, focus order, inline errors with recovery, preserve draft, scroll focused fields above IME. Validate when actionable, not every keystroke by default. Never erase input on failure. Mark required fields, support paste and accessibility.
- Search: clear affordance, cancel stale requests, retain query and filters, empty-query vs no-results vs offline distinctions. Show active filter count and clear/apply behavior; do not hide essential actions behind gestures.
- Destructive actions: identify the object and impact. Use explicit confirmation for irreversible/high-impact changes or undo for genuinely reversible ones. Avoid misleading defaults and ambiguous confirm labels.
- Permission requests: explain the feature at point of need; use system permission flow when available. Handle deny, revoke, and alternate paths; never simulate OS prompts.
- Onboarding: show benefit early; allow skip if not required; ask only necessary questions; persist completion appropriately. Auth gates must not drop the user's intended destination or expose private content.
- Feedback: show progress for operations with perceptible latency; announce important changes appropriately without repeated interruptions. Do not rely on color, haptics, or animation alone. Use user-visible localized text, meaningful semantic roles and state descriptions; verify TalkBack and keyboard behavior.

## Compose mapping (no Material)

Route boundary owns screen state, lifecycle and navigation side effects. Screen receives immutable state plus event callbacks. Components receive values and callbacks, not NavController, network clients or ViewModels. Use BasicTextField, clickable, selectable, toggleable, LazyColumn, Dialog, Box/Row/Column, custom theme and custom semantics as appropriate. Use Android system back integration or existing navigation facilities, not a gesture-only substitute. Verify focus restoration, insets, keyboard and overlay dismissal. Keep sensitive values out of logs and navigation arguments; save only minimal non-sensitive transient state with appropriate saved-state APIs. Durable drafts need explicit data-layer storage where product requirements permit. Do not assume remember survives process death. Derive durable outcomes from state; ensure navigation and feedback are not repeated on recomposition or recreation.

## Review gates

For each critical task, trace normal, alternative, failed, retry, cancellation and back paths from realistic entries. Inspect restored state after rotation, resizing and process recreation; test rapid taps, offline transitions and slow requests. Verify screen reader order, labels, focus, keyboard, font scaling, and that primary actions remain reachable. Test with real tasks and representative content; record actual observations rather than made-up completion rates. Unreachable required states, false success, unrecoverable traps, destructive ambiguity and critical accessibility issues block acceptance. A graph PASS is a static check only, never proof of usability, runtime behavior or accessibility.
