## Context

Sweet Focus is approaching launch and needs reliable product analytics to replace guesswork with real usage data. The app already spans onboarding, sessions, reminders, cloud sync, premium monetization, and account flows, so analytics must work across multiple modules without turning into scattered ad hoc logging calls.

The main constraints are privacy, launch readiness, and maintainability. Analytics must not block UI, must fail safely, and must remain easy to swap if the team changes providers later.

## Goals / Non-Goals

**Goals:**
- Define a centralized analytics layer for the app.
- Track the core event taxonomy for acquisition, engagement, retention, monetization, and account flows.
- Keep analytics privacy-conscious by avoiding personal or sensitive fields.
- Make event emission resilient, typed, and easy to test.
- Keep provider-specific code isolated behind a small interface.

**Non-Goals:**
- Building a full warehouse, BI pipeline, or server-side attribution system.
- Logging exhaustive UI interactions or cosmetic events.
- Tracking raw user-entered names, free-form text, or other sensitive content.
- Reworking product screens solely for analytics coverage.

## Decisions

### Use Firebase Analytics as the primary launch-stage provider
Firebase Analytics is a pragmatic fit for an Android app at launch: it is widely supported, low overhead, and gives the team enough event visibility without building a custom ingestion stack. It also keeps implementation effort small while still supporting the core retention and conversion questions Sweet Focus needs to answer.

Alternatives considered:
- Custom HTTP analytics endpoint: more flexible, but too much operational overhead for launch.
- Other third-party mobile analytics SDKs: possible, but Firebase is the most straightforward Android-first default and integrates cleanly with a lightweight wrapper.

### Add a centralized analytics gateway instead of direct SDK calls
All analytics events should flow through a single app-facing analytics interface. UI and feature code should call typed event functions or a small event logger, and the provider adapter should translate those events to Firebase calls.

Alternatives considered:
- Calling Firebase directly from screens and view models: faster initially, but creates scattered coupling and makes provider swaps painful.
- Event bus or background analytics service: unnecessary complexity for the launch phase.

### Model events as typed definitions with safe parameters
Events should be represented as structured types with known names and a small parameter set. Shared parameters such as `source_screen`, `trigger_context`, `plan_type`, `session_mode`, `focus_minutes_range`, and `streak_bucket` should be normalized centrally so reporting remains consistent.

Alternatives considered:
- Free-form string logging: too inconsistent and hard to query.
- Large untyped maps everywhere: flexible, but too easy to misuse and hard to maintain.

### Keep analytics fully non-blocking
Event logging should be fire-and-forget from the UI perspective. If the provider throws, is unavailable, or is disabled, the app should continue normally and the event should be dropped or cached according to the provider behavior.

Alternatives considered:
- Blocking UI until analytics completes: unacceptable UX risk.
- Hard failures for analytics errors: too fragile for launch.

### Support an opt-out-ready privacy stance
The foundation should be compatible with anonymous usage tracking only and should not require personal data. If product policy adds an opt-out setting later, the analytics gateway should be able to disable collection without changing call sites.

Alternatives considered:
- Always-on tracking with no disable path: simpler, but weaker for trust and policy flexibility.
- Collecting richer identity data: out of scope and not aligned with privacy goals.

### Keep event emission close to business boundaries
Events should be emitted from view models, coordinators, and repository-adjacent orchestration points rather than from deeply nested composables. UI components can still trigger user actions, but the actual event decision should live near the business logic that already knows the context.

Alternatives considered:
- Emitting analytics directly in every composable callback: too noisy and difficult to govern.
- Collecting all analytics in navigation only: too limited for session and monetization events.

## Risks / Trade-offs

- [Provider lock-in] → Keep Firebase behind a minimal interface so the provider can be swapped later with limited code churn.
- [Event spam or duplication] → Centralize event definitions and gate repeated triggers with helper logic where needed.
- [Privacy drift over time] → Constrain the parameter schema and avoid raw text or identity fields from the start.
- [Test fragility] → Use fake analytics sinks and verify event emission at the policy or coordinator layer instead of asserting SDK internals.
- [Feature scatter] → Keep the analytics surface small and require new event types to be added through the shared foundation rather than ad hoc calls.

## Migration Plan

1. Add the analytics abstraction and provider adapter.
2. Wire the foundation into the main app entry points and key feature flows.
3. Replace any ad hoc or temporary analytics code with the centralized event logger.
4. Add unit tests for event mapping, parameter normalization, and disabled/failure cases.
5. Validate the launch event set against the dashboard questions the team wants to answer.

Rollback strategy:
- Disable the provider adapter or route the analytics gateway to a no-op implementation if issues appear.
- Because analytics is isolated behind a wrapper, the product flow can remain intact while tracking is paused or replaced.

## Open Questions

- Should analytics be enabled by default for all users, or should there be an explicit opt-out toggle in Settings at launch?
- Which events are essential for the first release versus which can wait for a later iteration?
- Do we need separate event names for purchase intent versus paywall view, or is the current taxonomy sufficient for reporting?
