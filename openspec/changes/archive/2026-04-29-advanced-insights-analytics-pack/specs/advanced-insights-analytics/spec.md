## ADDED Requirements

### Requirement: Premium analytics SHALL derive truthful insights from local study history
Sweet Focus SHALL generate advanced analytics from local `StudySession` history and SHALL surface only data-backed insights about trends, habit patterns, long-term progress, and distribution.

#### Scenario: User has weekly and monthly history
- **WHEN** the user has enough local study sessions to compare multiple periods
- **THEN** the system SHALL calculate trend direction and period-over-period change from the stored session history

#### Scenario: User has repeated weekly behavior
- **WHEN** the user studies on consistent weekdays or time ranges
- **THEN** the system SHALL derive habit-pattern insights from the observed local history

#### Scenario: User has subject distribution data
- **WHEN** sessions contain subject or category values
- **THEN** the system SHALL summarize focus-time distribution by subject or category

### Requirement: Premium analytics SHALL respect free and premium access states
Sweet Focus SHALL keep basic statistics available to free users and SHALL gate advanced analytics behind the existing premium entitlement state with tasteful preview surfaces.

#### Scenario: Free user opens statistics
- **WHEN** the user is not entitled to premium access
- **THEN** the system SHALL show basic statistics and SHALL present locked premium insight previews with an upgrade CTA

#### Scenario: Premium user opens statistics
- **WHEN** the user has active premium access
- **THEN** the system SHALL show full analytics content without locked preview states

#### Scenario: User taps a locked premium insight
- **WHEN** a free user interacts with a premium analytics feature
- **THEN** the system SHALL route the user to the existing premium upgrade flow for the advanced analytics feature

### Requirement: Premium analytics SHALL present mobile-friendly visualizations
Sweet Focus SHALL render advanced analytics using compact, readable charts that fit mobile screens and do not overwhelm the statistics layout.

#### Scenario: User views trend analytics
- **WHEN** the analytics include period-over-period focus changes
- **THEN** the system SHALL present the data with a simple line-based visualization or equivalent compact trend chart

#### Scenario: User views distribution analytics
- **WHEN** the analytics summarize weekday, time-range, or subject distribution
- **THEN** the system SHALL present the data with a readable bar, donut, or similar lightweight chart

#### Scenario: Screen has limited vertical space
- **WHEN** the statistics screen is rendered on a small device
- **THEN** the chart layout SHALL remain scrollable and legible without overlapping content

### Requirement: Premium analytics SHALL handle low-data states gracefully
Sweet Focus SHALL detect when there is not enough session history for a strong insight and SHALL show partial results plus clear guidance that insights improve with more sessions.

#### Scenario: User has too few sessions for comparison
- **WHEN** the session history is insufficient for weekly or monthly comparison
- **THEN** the system SHALL avoid claiming a confident trend and SHALL show a low-data explanation

#### Scenario: User has partial data for a metric
- **WHEN** a metric can be computed from the available data but confidence is limited
- **THEN** the system SHALL still show the partial statistic and label it as limited by history depth

#### Scenario: User has no usable analytics history
- **WHEN** the user has no sessions or no usable distribution data
- **THEN** the system SHALL show a calm empty state rather than a broken chart or misleading zero-claim

### Requirement: Premium analytics SHALL use local date and time boundaries consistently
Sweet Focus SHALL calculate analytics from local timestamps using local day, week, and month boundaries and SHALL avoid duplicate counting when multiple sessions fall on the same local date.

#### Scenario: Sessions cross midnight
- **WHEN** study sessions are completed around midnight in the user's local time
- **THEN** the system SHALL bucket them according to their resolved local dates

#### Scenario: User compares weekly periods
- **WHEN** the system calculates weekly trends
- **THEN** it SHALL use Monday as the first day of the week and compare complete local weeks

#### Scenario: Multiple sessions happen on one day
- **WHEN** more than one session occurs on the same local date
- **THEN** the system SHALL avoid double counting that date in daily activity-based calculations

### Requirement: Premium analytics copy SHALL be fully localized
Sweet Focus SHALL provide all advanced analytics titles, labels, insight text, gating copy, and empty-state messages in pt-BR, en-US, and es-ES without hardcoded user-visible strings.

#### Scenario: User views analytics in a supported locale
- **WHEN** the app is running in pt-BR, en-US, or es-ES
- **THEN** all advanced analytics copy SHALL render in the active locale

#### Scenario: Insight text requires count-sensitive wording
- **WHEN** an insight or label depends on singular or plural values
- **THEN** the system SHALL use localized string resources and plural forms instead of concatenated text
