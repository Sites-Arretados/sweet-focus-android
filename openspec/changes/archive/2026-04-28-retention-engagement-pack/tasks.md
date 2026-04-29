## 1. Design Alignment

- [x] 1.1 Inspect the Pencil Home design and approved transient feedback surface for retention engagement before changing Home UI.
- [x] 1.2 Map the approved Pencil patterns to the existing Home card structure and identify the smallest Home-local composables needed for streak, weekly summary, nudge, and milestone feedback.

## 2. Retention Data and Logic

- [x] 2.1 Add LocalDate-based helpers to resolve session completion timestamps into local calendar dates and define the Monday-start current week window.
- [x] 2.2 Implement weekly progress calculation logic for total focus minutes, completed sessions, and active study days from local session history.
- [x] 2.3 Implement nudge selection logic for no-session-today, session-completed-today, and streak-at-risk states.
- [x] 2.4 Implement milestone evaluation logic for 3, 7, 14, and 30 day streaks so only first-time supported milestones emit feedback.

## 3. Persistence and State Wiring

- [x] 3.1 Add lightweight local persistence for acknowledged streak milestones with empty-default behavior for existing installs.
- [x] 3.2 Extend the Home-facing ViewModel state to expose streak presentation, weekly summary, nudge content, and one-shot milestone feedback events.
- [x] 3.3 Replace placeholder Home progress values with real repository-driven retention state while preserving existing guest-first behavior.

## 4. Home UI and Localization

- [x] 4.1 Refine the Home streak card using the existing stats-card pattern and localized zero, singular, and plural streak states.
- [x] 4.2 Add the compact weekly progress section and gentle daily nudge section to Home using the approved Pencil layout and existing local design language.
- [x] 4.3 Hook milestone feedback into the Pencil-approved lightweight surface and ensure acknowledged milestones do not repeat.
- [x] 4.4 Add all new strings and plural resources for pt-BR, en-US, and es-ES with neutral phrasing and no hardcoded UI text.

## 5. Verification

- [x] 5.1 Add unit tests for weekly progress calculations, Monday-start week boundaries, and LocalDate day resolution behavior.
- [x] 5.2 Add unit or ViewModel tests for streak display state selection, nudge selection logic, milestone trigger-once behavior, and no-repeat persistence behavior.
- [x] 5.3 Update Home screen tests to verify retention sections render correctly with localized content and expected Home states.
