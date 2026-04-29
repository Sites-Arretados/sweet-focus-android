## 1. Account State Foundation

- [x] 1.1 Add a minimal shared account state model with at least `Guest` and future-ready `SignedIn`, persisted locally with `Guest` as the default.
- [x] 1.2 Wire app startup and shared UI access to the account state source without adding login gates to onboarding, launch, or core focus flows.

## 2. Guest Account UX

- [x] 2.1 Add a guest/local-only account section in Settings with localized messaging and a truthful future Google sign-in CTA state.
- [x] 2.2 Implement a reusable account-required prompt component that explains why sign-in is needed, supports a future connect-account action, and allows dismissal with `Not now`.

## 3. Verification

- [x] 3.1 Add or update behavior-focused tests proving the app starts in guest mode and core features remain usable without login.
- [x] 3.2 Add or update tests for the Settings guest account section and the account-required prompt show/dismiss flow, including localized string coverage.
