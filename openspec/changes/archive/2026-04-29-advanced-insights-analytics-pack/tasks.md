## 1. Analytics Domain

- [x] 1.1 Add an advanced analytics domain model and calculator that derives weekly and monthly trends, habit-pattern summaries, long-term progress metrics, and subject/category distribution from `StudySession` history.
- [x] 1.2 Add local-date and timezone helper logic for period bucketing so analytics use consistent day, week, and month boundaries.
- [x] 1.3 Add low-data flags and confidence-aware insight outputs so the UI can distinguish confident insights from partial or preview-only results.

## 2. Statistics UI

- [x] 2.1 Update the statistics screen to present a premium analytics section while keeping the existing free statistics visible.
- [x] 2.2 Add premium gating states for locked previews, upgrade CTAs, and full-access rendering using the existing entitlement controller.
- [x] 2.3 Create reusable chart and insight components for trend, distribution, and summary cards using mobile-friendly Compose primitives.

## 3. Localization

- [x] 3.1 Add new analytics strings, labels, empty states, and upgrade copy to `values`, `values-en-rUS`, `values-es-rES`, and `values-pt-rBR`.
- [x] 3.2 Replace any user-visible analytics text with string-resource-driven copy, including plural-sensitive labels and insight phrasing.

## 4. Tests

- [x] 4.1 Add unit tests for trend calculations, weekday/hour aggregations, subject distribution, and low-data handling in the analytics domain.
- [x] 4.2 Add unit tests for premium gating logic and chart data integrity where the data model feeds the UI.
- [x] 4.3 Add Android tests for the statistics screen to verify free preview states, premium access states, and low-data empty states.

## 5. Verification

- [x] 5.1 Run the targeted unit and instrumentation tests for statistics and premium analytics.
- [x] 5.2 Fix any warnings, unused code, or localization gaps introduced by the new analytics flow.
