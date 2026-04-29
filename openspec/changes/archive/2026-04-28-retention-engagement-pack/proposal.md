## Why

Sweet Focus already covers the core focus workflow, but Home can do more to support daily return usage with calm, useful feedback. This change adds low-pressure retention features that help users notice progress and maintain consistency without introducing noise, login dependency, or manipulative gamification.

## What Changes

- Refine the Home streak card using the existing stats card pattern so current streak state is clearer for zero, one-day, and multi-day cases.
- Add a compact weekly progress summary on Home using local session history to show focus minutes, sessions completed, and active days for the current local week.
- Add a gentle localized daily nudge on Home that adapts to whether the user has studied today, has a streak at risk, or is building momentum.
- Add lightweight streak milestone feedback for 3, 7, 14, and 30 day streaks with local persistence so each milestone is acknowledged once instead of repeating.
- Keep all behavior guest-first, local-first, and fully localized for pt-BR, en-US, and es-ES.

## Capabilities

### New Capabilities
- `retention-engagement`: Home-level streak, weekly progress, motivational nudge, and streak milestone behavior based on local study history and localized copy.

### Modified Capabilities

## Impact

- Affected code: Home screen UI, home-facing state or ViewModel logic, streak and weekly progress calculation utilities, local preference or persistence layer for seen milestones, and related tests.
- Data sources: existing local session history and current local date handling.
- UX constraints: UI must follow Pencil designs and existing Sweet Focus component patterns, especially the stats card language and any transient feedback surfaces.
- Non-goals: no backend, no login requirement, no push notifications, no premium gating, and no major Home redesign.
