## Why

Sweet Focus is close to launch, but product decisions are still mostly based on intuition. A lightweight analytics foundation will let us measure onboarding, engagement, retention, monetization, and account flows without adding privacy risk or scattered tracking code.

## What Changes

- Add a centralized analytics layer for launch-stage product event tracking.
- Define a consistent event taxonomy for acquisition, engagement, retention, monetization, and account flows.
- Standardize safe event parameters so future reporting stays consistent and privacy-conscious.
- Make analytics resilient so failures do not block UX or crash the app.
- Keep the implementation provider-agnostic enough to support a future analytics swap if needed.

## Capabilities

### New Capabilities
- `analytics-events-foundation`: A structured analytics event system for tracking core product behavior, conversion flows, and retention signals.

### Modified Capabilities
- 

## Impact

- Adds analytics infrastructure in the Android app.
- Affects onboarding, home, timer, reminders, paywall, account, and sync code paths where events are emitted.
- Introduces analytics provider dependencies and test fakes/mocks for event verification.
- May require optional privacy controls such as analytics opt-out, depending on the selected provider and launch policy.
