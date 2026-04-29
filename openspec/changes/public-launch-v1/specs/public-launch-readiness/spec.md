## ADDED Requirements

### Requirement: Production release build is ready
The system MUST support a production release build path with correct versioning, release signing, and Android App Bundle generation.

#### Scenario: Release artifacts can be built
- **WHEN** the release pipeline is executed
- **THEN** the system MUST produce a production-ready Android App Bundle

#### Scenario: Release identity is finalized
- **WHEN** the release build is prepared
- **THEN** the system MUST use the final versionCode, versionName, package identity, and signing configuration

### Requirement: Launch build excludes debug leftovers
The system MUST ensure the production build does not expose debug-only flags, test-only UI, or temporary development behavior.

#### Scenario: Debug controls are absent in release
- **WHEN** the app is installed from a production build
- **THEN** debug-only indicators and development flags MUST not be visible to users

#### Scenario: Temporary launch artifacts are removed
- **WHEN** the release build is validated
- **THEN** any temporary test hooks or development-only behavior MUST be absent

### Requirement: Core launch flows remain functional
The system MUST validate onboarding, session creation, timer and stopwatch execution, session completion, reminders, and localization switching in the public-launch build.

#### Scenario: Onboarding and session entry work
- **WHEN** a new user launches the app
- **THEN** onboarding and first session entry MUST remain usable

#### Scenario: Session completion remains stable
- **WHEN** a user completes a focus or stopwatch session
- **THEN** the completion flow MUST remain stable and return the app to a valid state

#### Scenario: Localization switching remains safe
- **WHEN** the user changes app language in the launch build
- **THEN** the app MUST continue to render correctly without stale or broken UI

### Requirement: Monetization flows remain functional
The system MUST validate paywall display, purchase flow, restore purchases, and premium entitlement state in the public-launch build.

#### Scenario: Premium upgrade flow works
- **WHEN** a user opens the paywall and starts a purchase
- **THEN** the purchase flow MUST remain available and update entitlement state on success

#### Scenario: Restore purchases works
- **WHEN** a returning user selects restore purchases
- **THEN** the app MUST complete restore handling and reflect the correct entitlement state

### Requirement: Account and cloud flows remain functional
The system MUST validate sign-in, sign-out, sync, and restore-progress behavior in the public-launch build.

#### Scenario: Sign-in and sign-out are stable
- **WHEN** a user signs in or signs out
- **THEN** the app MUST update account state without breaking the launch experience

#### Scenario: Cloud sync flows remain available
- **WHEN** a user triggers cloud sync or restore
- **THEN** the app MUST complete the operation or fail safely without losing local usability

### Requirement: Observability is production ready
The system MUST provide production-ready analytics and crash visibility for launch-critical events and app failures.

#### Scenario: Key analytics events are available
- **WHEN** production builds are running
- **THEN** the system MUST record launch-critical analytics events such as first open, onboarding completion, session events, paywall opens, and purchase completion

#### Scenario: Crashes are visible in production
- **WHEN** a production build encounters an unexpected failure
- **THEN** the system MUST route the failure through the configured crash monitoring solution

### Requirement: Release rollout is staged
The system MUST support a staged rollout strategy that starts with internal or closed testing before broader production availability.

#### Scenario: Rollout can start small
- **WHEN** the release is prepared for publication
- **THEN** the launch plan MUST allow an initial limited rollout

#### Scenario: Rollout can expand after validation
- **WHEN** launch metrics remain stable
- **THEN** the release plan MUST allow expanding availability to a broader audience

### Requirement: In-app review prompts are positive-moment gated
If in-app review prompting is implemented, the system MUST trigger review prompts only after positive user moments such as completed sessions or streak milestones and MUST avoid spammy repetition.

#### Scenario: Review prompt follows success
- **WHEN** a user completes a meaningful positive milestone
- **THEN** an in-app review prompt MAY be shown only if it is gated by the positive moment

#### Scenario: Review prompts are not spammed
- **WHEN** a user has recently been prompted or has not reached a positive milestone
- **THEN** the system MUST NOT repeatedly prompt for reviews

### Requirement: Play Store submission readiness is complete
The system MUST maintain launch readiness for Play Store submission, including branding, screenshots, privacy policy, billing disclosures, content rating, and subscription text compliance.

#### Scenario: Submission checklist is satisfied
- **WHEN** the team prepares to submit the app
- **THEN** the launch checklist MUST cover the required store-readiness items

#### Scenario: Store assets match the shipped product
- **WHEN** the listing is reviewed before submission
- **THEN** the icon, screenshots, and app name MUST remain consistent with the shipped product identity

### Requirement: Localization remains launch-safe
The system MUST preserve readable, localized UI and store-facing text for `pt-BR`, `en-US`, and `es-ES` in the public-launch build.

#### Scenario: Supported locales render correctly
- **WHEN** a user opens the app in any supported locale
- **THEN** the UI MUST render without untranslated or stale strings

#### Scenario: No truncation regressions are introduced
- **WHEN** localized text is displayed in launch-critical screens
- **THEN** the layout MUST remain usable and readable on mobile devices
