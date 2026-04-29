## 1. Analytics Foundation

- [x] 1.1 Add the central analytics gateway abstraction and no-op implementation.
- [x] 1.2 Integrate the chosen analytics provider adapter behind the gateway.
- [x] 1.3 Define typed event names and shared safe parameter helpers.
- [x] 1.4 Add opt-out or disabled-mode support if required by the selected provider or product policy.

## 2. Event Integration

- [x] 2.1 Emit acquisition events from onboarding and first-open flows.
- [x] 2.2 Emit engagement events from session, timer, stopwatch, and ambient-audio flows.
- [x] 2.3 Emit retention events from reminders and streak milestone flows.
- [x] 2.4 Emit monetization events from paywall, pricing, purchase, and restore flows.
- [x] 2.5 Emit account and cloud events from sign-in, sign-out, sync, and restore flows.

## 3. Verification

- [x] 3.1 Add unit tests for event mapping and safe parameter normalization.
- [x] 3.2 Add tests for disabled-mode or no-op analytics behavior.
- [x] 3.3 Add tests to confirm duplicate or spam events are not emitted by the same trigger.
- [x] 3.4 Run the relevant build and test commands to verify analytics integration does not break launch flows.
