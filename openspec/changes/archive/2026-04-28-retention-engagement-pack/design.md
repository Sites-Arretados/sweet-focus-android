## Context

Sweet Focus already persists study sessions locally, exposes a current daily streak from `StudySessionRepository`, and renders Home from `StudySessionViewModel` plus screen-specific composables in `ui/screens/home/`. The current Home implementation still contains placeholder progress values, a basic streak stat inside `TodayProgressSection`, and no logic for weekly summaries, daily nudges, or one-time streak celebrations.

This change crosses domain logic, local persistence, Home UI composition, string resources, and tests. It also needs to follow the project rule that UI changes are driven by Pencil designs, which means implementation should be shaped around existing Home card patterns and whichever Home transient feedback surface is approved in Pencil before code changes begin.

Constraints:
- No login, backend, cloud sync, or push notifications.
- All user-facing copy must be localized for pt-BR, en-US, and es-ES.
- Day-based behavior must use `LocalDate`, not raw timestamp comparisons.
- Weekly progress should use the user's local week and default to Monday-start unless existing product behavior establishes a different convention.

## Goals / Non-Goals

**Goals:**
- Replace placeholder Home progress content with real local-first retention data.
- Make streak state clearer for zero, one-day, and multi-day cases using the existing stats-card visual language.
- Add a compact weekly progress summary derived from stored local session history.
- Add subtle nudge messaging and calm milestone acknowledgement that can improve return usage without feeling noisy.
- Keep the behavior testable through pure calculation helpers and ViewModel-level state selection.

**Non-Goals:**
- Redesign the whole Home screen or introduce a new navigation flow.
- Add notifications, reminders outside the app, achievements systems, leaderboards, or premium hooks.
- Add account sync or cross-device retention state.
- Rewrite existing session persistence away from the current Room plus repository structure.

## Decisions

### 1. Introduce a Home retention aggregate model and keep calculation logic outside composables
Home should receive a small screen-specific state model that contains:
- streak presentation state
- weekly summary metrics
- current nudge type or resolved message key
- optional milestone event state

Rationale:
- `HomeScreen` currently mixes rendering with placeholder values and direct flow collection.
- Weekly, streak-risk, and milestone-once logic will become hard to reason about if embedded directly in composables.
- A small aggregate state allows unit tests to verify behavior without emulator-only coverage.

Alternatives considered:
- Compute everything inline in `HomeScreen`: rejected because it would spread business rules through Compose and make testing awkward.
- Push all retention state into the repository: rejected because UI-specific selection logic such as nudge choice and presentation formatting belongs above data access.

### 2. Use dedicated `LocalDate`-based calculators for weekly summary and nudge or milestone evaluation
Create pure domain or logic helpers for:
- deriving per-session local dates from persisted completion timestamps using the app's local timezone
- calculating current-week totals from Monday through the injected current date
- selecting nudge state from `today`, `currentStreak`, `lastSessionDate`, and current-week activity
- determining when a newly reached milestone should be emitted

Rationale:
- The current code already has `DailyStreakCalculator`, which establishes a pattern for pure date-based logic.
- Weekly aggregation and milestone-once behavior are deterministic and best covered by JVM unit tests.
- Separating date normalization from UI reduces risk of inconsistent day boundaries across features.

Alternatives considered:
- Reuse raw timestamp ordering only: rejected because the requirements explicitly forbid timestamp-only day logic.
- Extend `StatisticsCalculator` for weekly summary and nudges: rejected because weekly retention logic is Home-specific and would make the statistics utility less cohesive.

### 3. Define the week as Monday-start in local time and document it in code and spec
The weekly summary should calculate metrics from the Monday of the current local week through `today`, inclusive.

Rationale:
- The requirement prefers Monday-start unless the project already uses something else; current code does not expose another week definition.
- This keeps behavior stable and understandable across locales.

Alternatives considered:
- Locale-dependent first day of week: rejected for now because it increases ambiguity and test surface without any existing product precedent.
- Rolling seven-day window: rejected because the requirement asks for "current week progress" rather than trailing-week history.

### 4. Persist shown milestone acknowledgements separately from the streak entity
Add a lightweight local preference store, likely `DataStore`-backed alongside existing preferences classes, to persist which milestone values have already been shown. The milestone trigger should only emit when:
- the current streak equals one of `3, 7, 14, 30`
- that milestone has not previously been acknowledged

Rationale:
- The existing `DailyStreakEntity` tracks current streak and last session date, but it should remain a simple source of streak truth.
- One-time UI acknowledgement is presentation history, not core streak state.
- Preferences are sufficient and lower-friction than expanding the Room schema for a tiny set of milestone flags.

Alternatives considered:
- Add milestone flags to the Room streak table: rejected because it couples transient acknowledgement history to the streak record and adds unnecessary schema weight.
- Recompute and show milestone every time the streak matches: rejected because the requirement explicitly says not to repeat endlessly.

### 5. Reuse the existing stats-card language on Home and add one calm transient surface selected from Pencil
The streak refinement and weekly summary should be composed as Home-local UI pieces that reuse the visual structure already present in `TodayProgressSection` and `StatisticsStatCard` patterns. Milestone acknowledgement should use the Pencil-approved lightweight surface, with snackbar preferred if the design supports it because it is least disruptive.

Rationale:
- The project guidelines require Pencil-driven UI and discourage invented surfaces.
- Home already has established card spacing and calm visual treatment, so retention features should extend that language rather than introduce a new visual system.
- A small transient surface minimizes interruption compared with a full modal.

Alternatives considered:
- Large celebration modal: rejected unless Pencil explicitly requires it, because it conflicts with the low-pressure goal.
- Silent milestone only inside a card: rejected because the requirement asks for lightweight feedback when milestones are reached.

### 6. Keep milestone emission as a consumable UI event, not durable screen state
Milestone acknowledgement should be emitted as a one-shot UI event from the ViewModel after persistence is updated, similar in spirit to the existing snackbar event flow used when saving sessions.

Rationale:
- Replaying old milestone banners after process recreation would be incorrect once they have already been acknowledged.
- The project already uses a `UiEvent` channel in `StudySessionViewModel`, which provides an established mechanism for transient feedback.

Alternatives considered:
- Store currently visible milestone in `StateFlow`: rejected because it is easier to accidentally replay and harder to consume exactly once.

## Risks / Trade-offs

- [Risk] Session timestamps are stored as raw `Long` values and may have been recorded under different timezones. -> Mitigation: normalize every session to a `LocalDate` using the current device zone in one shared helper and cover boundary cases in unit tests.
- [Risk] Home logic may become too large if all retention behavior stays inside `StudySessionViewModel`. -> Mitigation: extract pure calculators and a small Home-specific state builder so the ViewModel mostly coordinates flows.
- [Risk] Snackbar-only milestone feedback could be missed if the user is not on Home when a session is saved. -> Mitigation: scope the first implementation to Home-visible acknowledgement after state refresh, and document this behavior clearly in specs.
- [Risk] Introducing a new preference store adds another local persistence dependency to tests. -> Mitigation: keep the milestone persistence interface minimal and provide fake in-memory implementations for unit tests.
- [Risk] Weekly summary cards can drift from Pencil if implemented before inspecting design. -> Mitigation: inspect Pencil before coding and align composition with the approved Home card and transient surface patterns.

## Migration Plan

No data migration is required for existing sessions or streak data. The feature can ship as an additive change:
1. Add calculators and Home aggregate state using existing session history.
2. Add milestone acknowledgement preferences with empty-default behavior for existing installs.
3. Update Home UI and localized resources after Pencil inspection.
4. Add unit and UI tests to lock behavior.

Rollback strategy:
- UI can be removed without affecting stored sessions.
- Milestone preference keys can remain unused if the feature is reverted.

## Open Questions

- Which exact Pencil surface should be used for milestone acknowledgement on Android: snackbar, compact banner card, or a very small modal?
- Should the weekly summary show raw focus minutes everywhere, or should larger totals switch to hours-plus-minutes formatting while still preserving exact localized labels?
- Should the nudge logic treat a streak as "at risk" only when the user has a streak and no session today, or should it also consider how close the last session is to breaking after travel or timezone shifts?
