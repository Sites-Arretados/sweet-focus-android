## Context

Sweet Focus is already guest-first with optional Google sign-in, local persistence, and a cloud backup foundation. The product now needs a respectful premium tier that adds monetization without breaking the free experience or spreading billing logic through the UI layer.

This change touches billing, entitlement state, persistence, settings UI, paywall presentation, and feature-gating hooks. It also needs to work cleanly for both guests and signed-in users, while keeping future premium features easy to add.

## Goals / Non-Goals

**Goals:**
- Add a subscription foundation built on Google Play Billing.
- Represent premium entitlement clearly in app state, including free, active, pending, and expired/canceled cases.
- Provide a dismissible paywall and a settings premium card that reflect current entitlement.
- Support purchase recovery and restore purchases.
- Keep billing and entitlement logic out of composables and screen code.
- Keep the free product strong and avoid locking core focus, streak, reminder, or backup features.

**Non-Goals:**
- Multi-tier pricing or multiple subscription levels.
- Hard paywall at app launch.
- Complex experimentation, offers, coupons, or server-driven merchandising.
- Locking core functionality just to drive conversion.
- A backend entitlement service in v1.

## Decisions

### 1. Use a small billing facade behind an entitlement controller

The app should talk to a dedicated billing facade rather than calling Google Play Billing directly from screens. That facade should expose product loading, purchase launch, purchase updates, restore/refresh, and acknowledged entitlement state.

Rationale: Google Play Billing APIs are lifecycle-sensitive and callback-heavy. A facade keeps the API surface small, makes it easier to test, and prevents billing concerns from leaking into Compose.

Alternatives considered:
- Calling billing APIs directly from settings and paywall composables: rejected because it mixes UI and purchase orchestration.
- A large product-management service with many tiers and campaign rules: rejected because this foundation only needs one simple subscription path.

### 2. Model entitlement as a persisted app state, not a UI flag

Premium should be represented as durable entitlement state with a simple status model:
- free
- active
- pending
- expired/canceled
- unavailable or error states when billing cannot be reached

The current entitlement should be persisted so the app can render consistently after process death and handle restore on relaunch.

Rationale: subscription state is not just a button state; it affects access control and restore flows. Persisting the entitlement view avoids flicker and makes the premium card and paywall consistent.

Alternatives considered:
- Recomputing premium state only from the current billing callback: rejected because it makes relaunch behavior noisy and harder to reason about.
- Spreading entitlement booleans through each feature: rejected because it makes future gating inconsistent.

### 3. Use the client as the source of truth for UI, with entitlement refresh on app start and purchase updates

The billing client should be queried on app start, after purchase updates, and on explicit restore/refresh actions. The UI should render from the latest entitlement state exposed by the controller.

Rationale: for a v1 foundation, this is enough to keep the app aligned with Google Play Billing without adding server-side verification infrastructure immediately.

Alternatives considered:
- A server-verified entitlement backend: rejected for this phase because it adds substantial backend and operational complexity.
- Manual-only restore: rejected because users need continuity when they reinstall or sign in again.

### 4. Keep restore purchases explicit and respectful

The paywall and settings premium section should include restore/manage actions, but the app should not force a purchase flow at launch. If the app detects pending or unknown billing state, it should surface a calm message and allow the user to retry.

Rationale: the app should monetize without creating dark patterns. A respectful restore flow builds trust and reduces support issues.

Alternatives considered:
- Automatic blocking interstitials on app start: rejected because it undermines the free experience.
- Hidden restore only in settings: rejected because users need an obvious recovery path.

### 5. Gate only clearly scoped premium features

Premium gating should be introduced through a small entitlement check boundary that can be reused by future features. The initial set should only cover clearly premium-capable surfaces, not core study functionality.

Rationale: the product must remain strong for free users. Feature gating should be narrow, explicit, and easy to remove or extend later.

Alternatives considered:
- Locking existing focus or streak functionality: rejected because it would damage core value.
- Shipping many premium gates at once: rejected because entitlement strategy should stay easy to validate in v1.

### 6. Keep settings and paywall UI state-driven

Settings premium content and the paywall should only consume controller state and invoke intents like upgrade, restore, manage, or dismiss. No billing logic should live inside composables.

Rationale: this matches the project’s screen architecture and keeps the UI simple to test.

Alternatives considered:
- Inline purchase handling in composables: rejected because it makes state transitions hard to trace and test.
- Rebuilding the settings screen around billing concerns: rejected because it would create a large regression surface.

### 7. Localize all premium and billing copy

All premium-related user-facing strings must be localized for pt-BR, en-US, and es-ES.

Rationale: pricing, restore, and error language must be clear in every supported locale, especially for trust-sensitive purchase flows.

Alternatives considered:
- Partial localization with English fallback only: rejected because billing copy should not feel incomplete or ambiguous.

## Risks / Trade-offs

- [Google Play Billing API changes or deprecations] -> Keep the billing facade small and isolated so future API updates stay localized.
- [Entitlement drift between app restarts] -> Persist entitlement state and refresh on startup and purchase updates.
- [Accidental core-feature lockout] -> Gate only explicitly premium-scoped features and keep core focus/streak/reminder flows free.
- [Pending purchases can confuse users] -> Show clear pending status and allow retry or dismiss rather than using technical terms.
- [No server verification in v1] -> Accept that this foundation is client-led for now and keep the entitlement interface swappable for a later backend.

## Migration Plan

1. Introduce the billing facade and entitlement state model.
2. Wire the premium controller to load products, restore state, and process purchase updates.
3. Add settings premium UI and dismissible paywall flows.
4. Add feature-gating hooks only for clearly premium-scoped surfaces.
5. Add localized copy and tests for free, active, pending, and restore states.
6. If a backend verification service is added later, replace the entitlement source behind the same controller boundary.

Rollback strategy:
- Disable purchase entry points and leave the free product untouched.
- Keep entitlement persistence compatible so removing the premium layer does not affect saved user progress or settings.

## Open Questions

- Which specific features should be premium in v1 beyond the entitlement foundation?
- Should canceled-but-still-active subscriptions be shown as premium active until renewal actually expires, or should the UI expose the exact billing state?
- Do we want pricing shown in settings, or only in the paywall?
- Should premium entitlement be restored automatically on sign-in refresh, or only through explicit restore actions?
