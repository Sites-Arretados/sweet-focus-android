## ADDED Requirements

### Requirement: Centralized analytics gateway
The system MUST provide a single analytics gateway for emitting product events so feature code does not call provider SDKs directly.

#### Scenario: Feature code logs through gateway
- **WHEN** onboarding, session, paywall, account, or reminder code needs to record an event
- **THEN** it SHALL call the shared analytics gateway instead of a provider SDK

#### Scenario: Provider swap remains isolated
- **WHEN** the analytics provider changes
- **THEN** only the gateway adapter SHALL require provider-specific updates

### Requirement: Structured event taxonomy
The system MUST define a consistent analytics event taxonomy covering acquisition, engagement, retention, monetization, and account flows.

#### Scenario: Core funnel events are tracked
- **WHEN** the app records onboarding, session, reminder, paywall, or cloud account actions
- **THEN** the event SHALL map to a predefined event name in the shared taxonomy

#### Scenario: New tracking stays consistent
- **WHEN** a future feature adds analytics
- **THEN** it SHALL reuse the shared naming and parameter conventions

### Requirement: Safe parameter normalization
The system MUST attach only safe, normalized parameters to analytics events.

#### Scenario: Session metadata is normalized
- **WHEN** a session event is logged
- **THEN** session mode, source screen, focus minutes range, and streak bucket SHALL be reported using normalized values

#### Scenario: Sensitive values are excluded
- **WHEN** a user enters a name or other personal text anywhere in the app
- **THEN** analytics SHALL NOT log the raw text value

### Requirement: Analytics never blocks user flows
The system MUST emit analytics asynchronously and fail silently so analytics outages do not break the app.

#### Scenario: Provider failure is ignored
- **WHEN** the analytics provider throws an exception or is unavailable
- **THEN** the user flow SHALL continue without crashing

#### Scenario: Analytics stays off the critical path
- **WHEN** the user taps a button that triggers an analytics event
- **THEN** the UI response SHALL not wait for analytics completion

### Requirement: Privacy-conscious analytics control
The system MUST support an analytics-disabled mode or equivalent no-op behavior so usage tracking can be turned off without changing call sites.

#### Scenario: Disabled mode suppresses events
- **WHEN** analytics is disabled by policy or user preference
- **THEN** event emission SHALL be routed to a no-op implementation

#### Scenario: Disabled mode preserves behavior
- **WHEN** analytics is disabled
- **THEN** onboarding, session, paywall, account, and reminder features SHALL continue to work normally

### Requirement: Analytics events remain testable
The system MUST make analytics behavior verifiable with fakes or mocks at the gateway boundary.

#### Scenario: Event emission can be unit tested
- **WHEN** a feature emits an analytics event
- **THEN** a test double SHALL be able to observe the event without requiring the provider SDK

#### Scenario: Parameter mapping can be verified
- **WHEN** a test passes known input to the gateway
- **THEN** the resulting analytics payload SHALL be inspectable in tests
