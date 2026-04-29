## Context

Sweet Focus currently calculates only basic totals in `StatisticsCalculator` and renders them in a single statistics screen. The app already stores complete local study session history in Room, plus daily streak state and a premium entitlement model, so advanced analytics can be derived without adding a new backend or data sync path.

The main constraint is to keep the free experience intact while adding clear value for premium users. The design also needs to stay consistent with the existing architecture: domain logic in `domain/logic`, reusable UI in `ui/components`, and screen-specific UI under `ui/screens/statistics`.

## Goals / Non-Goals

**Goals:**
- Derive truthful premium analytics from existing local study sessions.
- Keep basic stats available to free users.
- Separate analytics calculation from UI rendering so the logic is unit-testable.
- Use mobile-friendly, readable charts and keep the statistics screen from becoming a dense dashboard.
- Reuse the current premium gating model and localization structure.
- Handle low-data scenarios and boundary logic correctly using local dates and times.

**Non-Goals:**
- Add an AI or ML layer for insight generation.
- Introduce a remote analytics service or new sync backend.
- Store precomputed analytics in the database unless a later requirement proves it is necessary.
- Rework the entire statistics navigation or replace the existing statistics entry point.

## Decisions

### 1. Keep analytics derived from existing local sessions
Analytics will be computed on demand from `StudySession` history rather than persisted in a separate table. The current data model already includes the fields needed for trends, weekday/hour aggregations, category totals, and streak-like rollups.

Alternatives considered:
- Persist precomputed analytics snapshots. Rejected because it adds migration, invalidation, and versioning overhead without clear benefit for the current data volume.
- Fetch analytics from a server. Rejected because the feature must work offline and the app already treats study history as local-first.

### 2. Add a dedicated analytics domain layer
Create a new analytics-focused calculator or set of calculators in `domain/logic` that produces immutable data models for:
- trend deltas over weekly and monthly windows
- weekday and time-of-day aggregates
- milestone and streak-related progress metrics
- category distribution and session-type split when the data supports it
- low-data flags and insight-ready summaries

This keeps the existing `StatisticsCalculator` small and preserves the separation between calculations and rendering.

Alternatives considered:
- Extend `StatisticsCalculator` directly. Rejected because it would turn a simple totals calculator into a mixed responsibility object.
- Compute all analytics in Compose. Rejected because that makes the UI harder to test and mixes presentation with business rules.

### 3. Use LocalDate and zone-aware timestamp handling as the source of truth
All period calculations should convert `completedAt` into local calendar dates using the user’s current zone when the calculation runs. Weekly boundaries should use Monday as the start of the week to stay consistent with the existing retention logic.

This avoids duplicate counting around midnight, reduces ambiguity during timezone changes, and keeps trend comparisons stable across month boundaries.

Alternatives considered:
- Compare raw epoch values only. Rejected because it breaks day-based analytics around midnight and timezone changes.
- Store normalized local dates in the entity. Rejected because the timestamp already exists and the feature does not need another persisted field.

### 4. Reuse the existing premium entitlement gate for access control
Premium analytics should use the current `PremiumSubscriptionUiState` / `PremiumFeature` flow, gated by `PremiumFeature.ADVANCED_ANALYTICS`. The screen can then render either:
- a free preview with locked premium cards and an upgrade CTA
- or the full insight experience for active subscribers

This keeps entitlement logic centralized and consistent with the existing paywall behavior in Settings.

Alternatives considered:
- Add a separate analytics-specific paywall system. Rejected because entitlement checks already exist and should stay unified.
- Hide the analytics section entirely for free users. Rejected because the product goal is tasteful gating, not removal of value signals.

### 5. Build charts with native Compose primitives
Use small chart components in `ui/components` or `ui/screens/statistics` that rely on Material 3, layout primitives, and `Canvas` when needed. Keep the chart types limited to the minimum useful set:
- line chart for weekly/monthly trend
- bar chart for weekday or category distribution
- compact donut or ring visualization only when it adds clarity

The implementation should favor readability, accessibility, and fast rendering over feature-rich charting.

Alternatives considered:
- Add a third-party chart library. Rejected because it adds dependency risk and may create inconsistent styling or unnecessary API surface.
- Use only text cards with no visualization. Rejected because the feature’s premium value depends on quickly readable pattern recognition.

### 6. Keep low-data handling explicit
The analytics layer should emit flags for insufficient history so the UI can show partial statistics, confidence-limited insights, and a clear explanation that the feature improves with more sessions. Empty states should not look broken or imply failure.

Alternatives considered:
- Show full analytics with zeros everywhere. Rejected because it looks authoritative when it is not.
- Hide the section completely until enough data exists. Rejected because users should still see the feature and understand what it will become.

### 7. Localize all copy through string resources
All new titles, labels, chart captions, insight text, gating copy, and low-data messaging should be added to `values`, `values-en-rUS`, `values-es-rES`, and `values-pt-rBR`. Insight copy should be template-driven and avoid hardcoded concatenation so plural and count-sensitive messages remain correct.

Alternatives considered:
- Hardcode dynamic labels in the UI. Rejected because it violates the project localization rules and would be brittle for plural-sensitive text.

## Risks / Trade-offs

- [Risk] Derived analytics can become expensive if every recomposition recalculates from a large session list. → Mitigation: compute in the domain layer, memoize per input list where appropriate, and keep the data models small.
- [Risk] Date-boundary mistakes could produce misleading weekly or monthly trends. → Mitigation: centralize timezone and period helpers, and cover them with unit tests around midnight and month-end cases.
- [Risk] Premium gating could feel abrupt if the locked view is too sparse. → Mitigation: show a meaningful preview, not just a lock message, and keep the upgrade CTA calm and contextual.
- [Risk] Overloading the statistics screen with too many sections. → Mitigation: limit the first release to a small set of high-value analytics blocks and keep the layout vertically scannable.
- [Risk] Insight wording could sound speculative. → Mitigation: generate only data-backed statements with conservative thresholds and avoid AI-style phrasing.

## Migration Plan

No database migration is expected because the feature derives from existing `study_sessions` data and the current premium entitlement state.

Implementation should proceed in this order:
1. Add the analytics domain models and calculators.
2. Add unit tests for trend, streak-adjacent, weekday/hour, and low-data behavior.
3. Introduce the statistics UI sections and reusable chart components.
4. Wire premium gating to the existing entitlement controller.
5. Add localized strings in all supported locales.
6. Add Android tests for gating states and the main statistics screen behavior.

Rollback is straightforward: remove the new analytics UI and domain layer additions while leaving the existing statistics totals and premium system intact.

## Open Questions

- How much historical depth should the UI show by default for monthly trend history, especially on small screens?
- Should the first release include a session-type split if there is not enough semantic data to make that split meaningful?
- What minimum session count should qualify an insight as "confident" versus "preview only"?
- Should the upgrade CTA live inside the statistics screen only, or also appear in other premium entry points once analytics is added?
