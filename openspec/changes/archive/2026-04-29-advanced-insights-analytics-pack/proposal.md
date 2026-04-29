## Why

Sweet Focus already gives users basic progress signals, but premium subscribers need a stronger reason to return over time. Advanced analytics can turn existing local history into truthful, motivating insights that help users understand patterns, measure consistency, and see progress beyond simple totals.

## What Changes

- Add a premium analytics experience that surfaces trends, habit patterns, long-term progress, and time/category distribution from local session history.
- Keep existing basic statistics available for free users, including totals and other foundational summaries already used in the app.
- Generate lightweight, data-based insight statements from real usage history instead of AI-generated or speculative wording.
- Add mobile-friendly visualizations for the most useful analytics views without turning the statistics area into a noisy dashboard.
- Add tasteful premium gating with preview states, locked insight cards, and upgrade prompts for free users.
- Handle low-data situations gracefully by showing partial results and explaining that insights improve as more sessions are recorded.
- Ensure analytics calculations use reliable local date and time logic for week and month boundaries, timezone shifts, and duplicate-session protection.

## Capabilities

### New Capabilities
- `advanced-insights-analytics`: Premium analytics, insight generation, chart data, and gating for deeper focus-history analysis.

### Modified Capabilities
- `retention-engagement`: Extend the existing retention-related experience only if the new analytics surfaces change any established requirement around progress summaries, streak feedback, or milestone behavior.

## Impact

- Affects analytics and statistics logic that derives values from local session history.
- Likely adds or updates UI in the statistics and premium surfaces, plus shared chart components.
- Requires new or updated localized strings in pt-BR, en-US, and es-ES.
- Adds unit-test coverage for trend calculations, streak and time-based aggregations, premium gating, and low-data handling.
