## Why

Sweet Focus is moving toward a local-first, low-friction experience where users should reach value before ever being asked to create an account. The product now needs an explicit guest-first authentication foundation so future cloud and premium features can introduce sign-in intentionally without disrupting onboarding or core focus flows.

## What Changes

- Define a guest-first account model with explicit app states for `Guest` and future-ready `SignedIn`.
- Establish product rules that onboarding, app launch, and core focus features remain fully usable without authentication.
- Add a Settings account section that communicates local-only usage, device-local storage, and a future-ready Google sign-in entry point without faking login.
- Define a reusable account-required prompt pattern for future protected features, including rationale copy and a dismiss path such as `Not now`.
- Require multilingual support and verification for guest state UI, account-required prompts, and no-login core usage behavior.

## Capabilities

### New Capabilities
- `guest-first-authentication`: Defines guest-mode defaults, future-ready account state handling, Settings account messaging, and the reusable prompt pattern for account-required features.

### Modified Capabilities
<!-- Existing capabilities whose REQUIREMENTS are changing (not just implementation).
     Only list here if spec-level behavior changes. Each needs a delta spec file.
     Use existing spec names from openspec/specs/. Leave empty if no requirement changes. -->

## Impact

- Affected code: onboarding/app startup flow rules, settings UI, shared account state/persistence layer, and future gating hooks for account-only features.
- Affected UX: first-use and core app flows remain guest-first; Settings gains account-state messaging and a sign-in placeholder path.
- Affected tests: startup/guest-mode verification, Settings guest-state coverage, and dismissible account-required prompt behavior.
