## ADDED Requirements

### Requirement: The app SHALL default to guest mode
Sweet Focus SHALL start in `Guest` mode unless a real signed-in account state has been established by a future authentication flow, and guest mode SHALL require no network dependency or account creation.

#### Scenario: App starts on a new or existing local-only install
- **WHEN** the user launches Sweet Focus without a stored signed-in account
- **THEN** the app SHALL initialize in `Guest` mode

#### Scenario: Guest mode is active
- **WHEN** the app is running in `Guest` mode
- **THEN** the user SHALL be able to continue using local app features without being forced to sign in

### Requirement: Core app usage SHALL remain available without login
Sweet Focus SHALL not require authentication for onboarding, app launch, session creation, timer, stopwatch, history, statistics, streaks, or settings, and local data SHALL remain accessible in guest mode.

#### Scenario: User completes onboarding
- **WHEN** a new user proceeds through onboarding
- **THEN** the app SHALL enter the main app flow without requiring login

#### Scenario: Guest uses core focus features
- **WHEN** the user creates sessions, runs timers or stopwatch sessions, views history, views statistics, checks streaks, or opens settings
- **THEN** the app SHALL allow those actions without an authentication gate

#### Scenario: Guest revisits local data
- **WHEN** the user returns to Sweet Focus in guest mode
- **THEN** locally stored study data SHALL remain available on that device without requiring account connection

### Requirement: The app SHALL expose a future-ready account state model
Sweet Focus SHALL define an account state model with at least `Guest` and `SignedIn` states so UI and future protected features can respond consistently without faking authentication in this change.

#### Scenario: No real sign-in is implemented in this change
- **WHEN** the app has not established a real account session
- **THEN** the exposed account state SHALL remain `Guest`

#### Scenario: Future signed-in support is added later
- **WHEN** a future authentication provider establishes a valid account session
- **THEN** the shared account state model SHALL be able to represent `SignedIn`

### Requirement: Settings SHALL communicate guest and local-only account status
Settings SHALL include an account section that explains the user is using Sweet Focus as a guest, that data is stored locally on the current device, and that account connection is intended for future cloud or cross-device capabilities.

#### Scenario: Guest opens Settings
- **WHEN** the app is in `Guest` mode and the user views Settings
- **THEN** Settings SHALL show guest/local-only account messaging

#### Scenario: Sign-in is not yet available
- **WHEN** the account section presents a Google sign-in or connect-account CTA before real authentication exists
- **THEN** the CTA SHALL be clearly disabled or routed to a truthful placeholder state such as coming later, without simulating login

### Requirement: Account-required features SHALL use a reusable dismissible prompt
Future account-only functionality SHALL use a shared prompt pattern that explains why sign-in is needed, offers a future account-connection action, and allows the user to dismiss the prompt with an option such as `Not now`.

#### Scenario: User opens an account-only feature
- **WHEN** the user attempts to access a feature that requires an account
- **THEN** the app SHALL show a reusable account-required prompt instead of blocking unrelated app usage globally

#### Scenario: User dismisses the account-required prompt
- **WHEN** the user chooses `Not now` or dismisses the account-required prompt
- **THEN** the prompt SHALL close and the user SHALL remain able to use unrelated guest-supported features

### Requirement: Account-related copy SHALL be localized and neutral
All guest account state messaging, account-required prompt content, and future-ready sign-in placeholder copy SHALL be localized for pt-BR, en-US, and es-ES without requiring gender-based variants.

#### Scenario: App runs in a supported locale
- **WHEN** the user views guest account UI or an account-required prompt in any supported locale
- **THEN** the displayed copy SHALL appear in that locale using neutral language
