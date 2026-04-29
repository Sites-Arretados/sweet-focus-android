## Context

Sweet Focus already has a billing-backed premium tier, entitlement persistence, and a basic paywall sheet in Settings. The current flow is functional, but the upgrade experience is mostly static and centered on generic upgrade messaging rather than contextual value, timing, and trust.

This change touches multiple existing surfaces: settings, premium card entry points, feature-gated screens such as statistics, billing coordination, and localized strings. It also needs to preserve the free experience and avoid repeated or aggressive interruption patterns.

## Goals / Non-Goals

**Goals:**
- Improve premium conversion through clearer messaging, better timing, and transparent pricing.
- Keep the free experience usable without dark patterns or excessive interruption.
- Reuse the existing billing and entitlement stack instead of introducing a new monetization backend.
- Support contextual triggers from feature access, engagement milestones, and natural value moments.
- Update premium purchase success handling so entitlement state and UI settle quickly and predictably.
- Prepare a clean event model for paywall analytics without hard-coupling the app to a specific analytics provider.

**Non-Goals:**
- Do not redesign the subscription backend or billing integration model.
- Do not add fake scarcity, countdown timers, or deceptive pricing mechanics.
- Do not block core free functionality behind repeated paywalls.
- Do not build a bespoke analytics pipeline as part of this change.

## Decisions

1. **Keep `PremiumSubscriptionCoordinator` as the source of truth for billing and entitlement state.**
   - Rationale: the coordinator already owns product loading, purchase updates, restore flows, and entitlement persistence. Extending it preserves a single flow for purchase state and minimizes duplication.
   - Alternatives considered:
     - Push billing logic into individual screens: rejected because it fragments purchase state and makes success handling harder to reason about.
     - Add a new standalone purchase service: rejected because it would duplicate existing coordinator behavior.

2. **Represent paywall timing as contextual entry points rather than a monolithic global trigger.**
   - Rationale: feature taps, milestone prompts, and settings entry all have different user intent. Using the existing paywall entry-point concept keeps the UI copy and analytics source clear without coupling all triggers together.
   - Alternatives considered:
     - A single global paywall flag: rejected because it cannot distinguish feature-based versus milestone-based prompts.
     - Multiple independent paywall dialogs: rejected because it increases consistency risk and complicates frequency control.

3. **Keep the paywall UI as a reusable bottom sheet / modal surface with shared content.**
   - Rationale: the app already uses a modal bottom sheet for premium upsell. Refining that component is lower risk than replacing it with a full-screen purchase flow, and it fits Android's expectation for lightweight interruption.
   - Alternatives considered:
     - Full-screen dedicated paywall page: rejected for this pass because it adds navigation complexity and heavier interruption.
     - Inline purchase widgets embedded throughout the app: rejected because they reduce clarity and are harder to keep consistent.

4. **Derive monthly/yearly presentation from Play Billing product details, with fallback behavior when only one sellable plan is available.**
   - Rationale: the purchase UI should stay truthful to the billing catalog. If a yearly plan exists, it can be highlighted as best value; if not, the UI should still function with the active plan only.
   - Alternatives considered:
     - Hardcode monthly/yearly claims in UI: rejected because pricing and base plans come from billing, not static copy.
     - Hide pricing until purchase: rejected because transparent pricing is required for trust.

5. **Introduce a thin paywall analytics event contract with optional sinks.**
   - Rationale: the app needs structured events for opener, trigger source, plan selection, purchase lifecycle, and dismissal, but the monetization code should not depend on a specific analytics SDK being present.
   - Alternatives considered:
     - Log events directly from UI: rejected because it scatters instrumentation and makes testing harder.
     - Build analytics into the billing coordinator itself: rejected because it couples entitlement logic to reporting.

6. **Treat purchase success as an immediate entitlement transition, not a delayed refresh-only flow.**
   - Rationale: users should return to the app with premium state already reflected, reducing confusion after checkout. The coordinator can still validate through billing updates, but the UI should settle as soon as the purchase callback is accepted.
   - Alternatives considered:
     - Wait for a later refresh cycle: rejected because it increases uncertainty right after purchase.
     - Require manual “refresh status” after purchase: rejected because it weakens the perceived success path.

## Risks / Trade-offs

- [Risk] Triggering paywalls too often could feel spammy and reduce trust → Mitigation: centralize trigger policy, add cooldowns/frequency guards, and only show milestone prompts after meaningful engagement.
- [Risk] Billing catalog changes could break monthly/yearly presentation → Mitigation: rely on product details as the source of truth and degrade gracefully to a single-plan display.
- [Risk] Purchase success may still be delayed by billing callbacks on some devices → Mitigation: optimistic UI state changes after confirmed purchase launch, followed by entitlement reconciliation from purchase updates.
- [Risk] A new analytics contract could become tightly coupled to a specific provider later → Mitigation: keep analytics as an interface/event stream with a no-op or logging implementation by default.
- [Risk] Adding more paywall surfaces could clutter the app → Mitigation: reuse one content model and keep triggers narrow and contextual.

## Migration Plan

1. Refine the existing premium paywall sheet into a reusable premium conversion surface.
2. Add or extend trigger evaluation at the existing premium entry points and milestone-aware surfaces.
3. Add structured paywall event emission around open, select, purchase start, purchase result, restore, and dismiss.
4. Update purchase success handling so entitlement state and navigation return smoothly to the app.
5. Localize all new strings for pt-BR, en-US, and es-ES.
6. Validate with tests for trigger routing, pricing display, purchase flow, restore flow, and dismissal behavior.

Rollback strategy:
- If the new trigger policy causes trust issues or regressions, disable contextual triggers first and keep the settings paywall available.
- If purchase success handling introduces instability, revert to the previous entitlement refresh path while keeping the UI copy changes.

## Open Questions

- Which analytics sink will consume the paywall event contract first: local logging, existing analytics infrastructure, or a future provider?
- Should yearly-plan highlighting be purely visual, or should it also surface a precise savings message when billing data supports it?
- Which contextual triggers should be enabled by default at launch versus behind a conservative rollout gate?
