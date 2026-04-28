## Context

Sweet Focus already has a local-first onboarding and core app flow, and that experience must remain frictionless. This change does not introduce real authentication yet; instead, it establishes the product and technical foundation for a guest-first model so future Google Sign-In can be added only where account-backed features justify it.

Current constraints:
- App launch, onboarding, and core study flows already assume no login gate.
- The app needs a simple account concept that can be observed by UI and future feature gates.
- New user-facing copy must remain localized for pt-BR, en-US, and es-ES.
- Any UI added in Settings or shared prompts should fit the current Sweet Focus visual language rather than introducing a separate auth surface.

Stakeholders:
- Product wants low first-use friction and local-first retention.
- Engineering needs a clean seam for future Google Sign-In without retrofitting auth through unrelated flows.
- Users need clear messaging about local-only usage and when sign-in actually matters.

## Goals / Non-Goals

**Goals:**
- Preserve a guest-first default where onboarding and core app usage require no authentication.
- Introduce a simple account state model that distinguishes `Guest` from future-ready `SignedIn`.
- Add a Settings account section that explains local-only usage on the device and exposes a clear future sign-in CTA state.
- Define a reusable prompt pattern for future account-required features that can be shown without blocking unrelated app usage.
- Ensure the foundation is testable and localized.

**Non-Goals:**
- Implement real Google Sign-In, backend session management, or cloud sync.
- Add forced login gates to onboarding, app launch, or focus-related flows.
- Introduce premium entitlement logic or remote account recovery flows in this change.
- Build a full authentication architecture before account-backed features exist.

## Decisions

### 1. Use a minimal shared account state model with explicit guest default
The app will introduce a lightweight account state abstraction with at least two states: `Guest` and `SignedIn`. The persisted default will be `Guest`, and the app will boot into that state without any network dependency.

Why this approach:
- It gives Settings and future protected features a single source of truth.
- It keeps today’s implementation honest: no fake sign-in, no placeholder token storage, no backend assumptions.
- It makes future Google Sign-In additive instead of requiring a later refactor from boolean flags scattered through screens.

Alternatives considered:
- `Boolean isLoggedIn`: rejected because it does not model guest messaging cleanly and tends to accumulate ad hoc conditions.
- Full auth/session domain now: rejected as premature given there is no real sign-in scope yet.

### 2. Keep guest usage rules declarative and product-level, not screen-by-screen hacks
The design will treat guest access as the default permission model for onboarding, session creation, timer, stopwatch, history, statistics, streaks, and settings. Those flows should not query auth before rendering.

Why this approach:
- It aligns with the current product direction and prevents future regressions where auth checks leak into unrelated flows.
- It makes the later addition of account-required features explicit: only protected features invoke the reusable prompt pattern.

Alternatives considered:
- Guarding all navigation centrally with auth checks: rejected because it would overfit a launch/auth funnel the product does not want.
- Adding temporary exemptions for current features: rejected because “temporary” exceptions become long-term maintenance debt.

### 3. Add an account section in Settings as the primary auth surface for now
Settings will gain an account section that communicates:
- the user is currently using Sweet Focus as a guest
- data is stored locally on this device
- account connection is intended for future cloud and cross-device capabilities

The Google Sign-In CTA will remain future-ready but non-deceptive. Acceptable behaviors are disabled-with-explanation or a placeholder action that clearly says the feature is coming later.

Why this approach:
- It gives users context without interrupting core usage.
- It establishes a natural home for future auth entry without redesigning onboarding.
- It keeps the product honest by avoiding fake login flows.

Alternatives considered:
- Hiding all account UI until real sign-in exists: rejected because product explicitly wants the foundation and messaging prepared now.
- Adding auth entry to onboarding: rejected because it violates the guest-first direction.

### 4. Define a reusable account-required prompt component for future protected features
Future account-only features will use a shared prompt surface, likely dialog or bottom sheet, with:
- a concise title stating sign-in is needed
- a short reason tied to the attempted feature
- a primary CTA for future account connection
- a secondary dismissal action such as `Not now`

This prompt will be invoked only when the user actively enters an account-required feature, not proactively during app launch or normal local usage.

Why this approach:
- It creates one consistent pattern for future gating behavior.
- It avoids blocking unrelated flows or making the app feel paywalled/account-walled.
- It supports incremental rollout of cloud features without rewriting UX each time.

Alternatives considered:
- Full-screen login gate: rejected because it is too disruptive for a local-first app.
- Feature-specific one-off dialogs: rejected because it fragments UX and localization effort.

### 5. Keep persistence local and implementation thin until real sign-in exists
The initial implementation should persist only the account mode and any display metadata needed for UI. It should not introduce remote SDK state, token handling, or account recovery logic yet.

Why this approach:
- It keeps the change small and verifiable.
- It avoids security and lifecycle complexity before there is a real authentication provider.
- It still provides a stable API surface for future Google Sign-In integration.

Alternatives considered:
- Pulling in Google auth dependencies now “for later”: rejected because that adds dependency and configuration cost without user value in this change.

## Risks / Trade-offs

- [Future auth provider may need richer state than `Guest`/`SignedIn`] → Keep the state abstraction extensible so states like `SigningIn` or `Error` can be added later without changing guest-first defaults.
- [Placeholder sign-in CTA could confuse users] → Use explicit copy that account connection is for future cloud/device features and is not yet active.
- [Feature teams may add login checks in core flows later] → Capture guest-first rules in the spec and tests so regressions fail visibly.
- [Prompt pattern could drift across screens] → Centralize the account-required UI component and use shared localized strings.

## Migration Plan

1. Introduce the shared account state model and local persistence with `Guest` as the default for existing and new installs.
2. Add the Settings account section using the shared state and localized local-only messaging.
3. Add the reusable account-required prompt component and verify it can be shown and dismissed without affecting unrelated usage.
4. Add behavior-focused tests that prove guest-first startup, guest access to core flows, correct Settings messaging, and prompt dismissal.

Rollback strategy:
- Remove the Settings account section and prompt component.
- Keep the app in its existing implicit guest behavior.
- Since no real auth provider or remote migration is introduced, rollback risk is low and local data remains unaffected.

## Open Questions

- Should the future-ready CTA in Settings be visually disabled, or should it open a lightweight “coming later” explanation?
- Should the account-required prompt use a dialog or bottom sheet as the canonical shared pattern in the current design system?
- When Google Sign-In is introduced later, should cross-device sync and backup be the first gated capability, or should premium/account recovery messaging also be present from day one?
