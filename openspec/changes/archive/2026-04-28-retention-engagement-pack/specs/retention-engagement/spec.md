## ADDED Requirements

### Requirement: Home SHALL present streak status with clear localized states
Sweet Focus SHALL show the user's current streak on Home using the existing stats-card design language, and the streak copy SHALL clearly distinguish zero streak, one-day streak, and multi-day streak states using localized plural-safe text.

#### Scenario: User has no active streak
- **WHEN** the current streak is `0`
- **THEN** Home SHALL show a zero-streak state that communicates the user can start building consistency without using gendered or high-pressure phrasing

#### Scenario: User has a one-day streak
- **WHEN** the current streak is `1`
- **THEN** Home SHALL show a one-day streak state using singular localized wording

#### Scenario: User has a multi-day streak
- **WHEN** the current streak is greater than `1`
- **THEN** Home SHALL show the streak length using plural localized wording

### Requirement: Home SHALL show a weekly progress summary from local session history
Sweet Focus SHALL show a compact weekly progress section on Home using existing local study session history and SHALL calculate the current week in the user's local time with Monday as the first day of the week.

#### Scenario: User has weekly study activity
- **WHEN** the current local week contains completed study sessions
- **THEN** Home SHALL show total focus minutes, completed sessions, and active study days for that week

#### Scenario: User has no weekly study activity
- **WHEN** the current local week contains no completed study sessions
- **THEN** Home SHALL show zero values for weekly progress metrics without requiring backend data

#### Scenario: Session falls outside the current week
- **WHEN** a stored study session was completed before the current local week's Monday
- **THEN** that session SHALL NOT be counted in the current week summary

### Requirement: Home SHALL select a gentle localized daily nudge
Sweet Focus SHALL show a subtle Home motivational message selected from the user's current local study state, and the message SHALL remain calm, local-first, and fully localized.

#### Scenario: User has not studied today
- **WHEN** the user has no completed session on the current local date
- **THEN** Home SHALL show a gentle nudge encouraging a small focus session

#### Scenario: User already studied today
- **WHEN** the user has completed at least one session on the current local date
- **THEN** Home SHALL show a subtle acknowledgement of today's progress

#### Scenario: User has a streak at risk
- **WHEN** the user has an existing streak and no completed session on the current local date
- **THEN** Home SHALL prefer a consistency-preserving nudge over a generic message

### Requirement: Sweet Focus SHALL acknowledge streak milestones once per milestone
Sweet Focus SHALL provide lightweight feedback when the user reaches streak milestones of `3`, `7`, `14`, and `30` days, and each milestone acknowledgement SHALL be persisted locally so it is not shown repeatedly.

#### Scenario: User reaches a supported milestone for the first time
- **WHEN** the current streak becomes `3`, `7`, `14`, or `30` and that milestone has not been acknowledged before
- **THEN** the app SHALL emit a calm milestone acknowledgement using the Pencil-approved lightweight feedback surface

#### Scenario: User reopens the app after a milestone was already shown
- **WHEN** a supported milestone was previously acknowledged and the user remains on or returns to that same streak value
- **THEN** the app SHALL NOT show the same milestone acknowledgement again

#### Scenario: User reaches an unsupported streak count
- **WHEN** the current streak becomes a value other than `3`, `7`, `14`, or `30`
- **THEN** the app SHALL NOT emit milestone feedback

### Requirement: Retention calculations SHALL use LocalDate-based day logic
Sweet Focus SHALL derive streak, today-state, and weekly summary logic from local calendar dates instead of raw timestamp comparison alone.

#### Scenario: Multiple sessions happen on the same local day
- **WHEN** the user completes more than one study session on the same local date
- **THEN** daily streak progression and active day counting SHALL treat them as a single active day

#### Scenario: Sessions cross midnight boundaries
- **WHEN** two sessions are completed on different local dates around midnight
- **THEN** streak and weekly calculations SHALL evaluate them according to their resolved local dates

### Requirement: Retention engagement copy SHALL support all supported locales
All new Home retention content, including streak text, weekly summary labels, nudge messages, and milestone feedback, SHALL be localized for pt-BR, en-US, and es-ES without hardcoded UI strings.

#### Scenario: User views Home in a supported locale
- **WHEN** the app is running in pt-BR, en-US, or es-ES
- **THEN** all retention engagement copy on Home SHALL appear in that locale

#### Scenario: Streak and count values require plural handling
- **WHEN** the app renders singular or plural streak or session-related text
- **THEN** it SHALL use localized plural resources instead of hardcoded string concatenation
