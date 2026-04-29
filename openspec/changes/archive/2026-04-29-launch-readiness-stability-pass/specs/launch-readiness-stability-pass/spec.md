## ADDED Requirements

### Requirement: Core session flow shall preserve valid timer and stopwatch state across lifecycle changes
Sweet Focus SHALL keep an in-progress study session in a valid state when the app backgrounds, resumes, or switches between timer and stopwatch modes, and SHALL not lose completion data or create duplicate session completion events.

#### Scenario: Session resumes after backgrounding
- **WHEN** a user backgrounds the app during an active session and later returns
- **THEN** the session state SHALL resume from the last valid state without resetting progress

#### Scenario: Session completes exactly once
- **WHEN** a user finishes a session while the app is foregrounded or after a resume
- **THEN** the system SHALL record the completion once and SHALL not emit duplicate completion records

#### Scenario: Invalid transition is requested
- **WHEN** the UI or controller attempts to move a session into an unsupported state
- **THEN** the system SHALL reject the transition and preserve the last valid session state

### Requirement: Navigation and transient surfaces shall not leave stale UI state behind
Sweet Focus SHALL keep navigation, back stack behavior, dialogs, and sheets consistent so that leaving a screen does not leave ghost UI, stale modal state, or broken navigation history behind.

#### Scenario: User dismisses a modal and navigates away
- **WHEN** the user closes a dialog or sheet and then leaves the screen
- **THEN** the transient surface state SHALL be cleared and SHALL not reappear unexpectedly

#### Scenario: Back navigation returns to the expected screen
- **WHEN** the user presses back from a launch-critical flow
- **THEN** the app SHALL return to the previous logical destination without skipping or duplicating screens

#### Scenario: Onboarding first-run flow is revisited
- **WHEN** a first-run path is revisited after an interrupted launch
- **THEN** the onboarding state SHALL remain internally consistent and SHALL not show completed steps as unfinished or vice versa

### Requirement: Locale switching shall update visible content without stale strings or blank transitions
Sweet Focus SHALL render pt-BR, en-US, and es-ES strings from the active locale immediately after a language change, and SHALL keep layouts readable without truncated or stale translated text.

#### Scenario: User switches app language
- **WHEN** the user changes the app language between supported locales
- **THEN** the visible strings SHALL refresh to the selected locale without mixing old and new translations

#### Scenario: Locale change triggers a screen redraw
- **WHEN** the UI redraws during a locale transition
- **THEN** the app SHALL avoid showing a blank intermediate state that appears as a black blink or empty flash

#### Scenario: Localized text is longer than English
- **WHEN** pt-BR or es-ES text is longer than the English equivalent
- **THEN** the layout SHALL remain usable without clipped primary actions or hidden essential labels

### Requirement: Premium, restore, and cloud/account flows shall fail gracefully and remain trustworthy
Sweet Focus SHALL keep premium entitlement state, restore purchases, sign-in, sign-out, and cloud sync flows consistent so users always see the latest known status and a calm recovery path when an async operation fails.

#### Scenario: Premium entitlement refresh is delayed
- **WHEN** premium status is still being resolved
- **THEN** the UI SHALL show a loading or cached state that does not claim the wrong entitlement

#### Scenario: Restore purchases returns no active entitlement
- **WHEN** a restore attempt completes without an active purchase
- **THEN** the system SHALL keep the user in a usable state and SHALL present a clear recovery or retry path

#### Scenario: Cloud sync or account action fails
- **WHEN** sign-in, sign-out, or sync fails due to connectivity or account issues
- **THEN** the app SHALL preserve local data access and SHALL surface a recoverable error state instead of a broken screen

### Requirement: Launch-critical screens shall remain responsive under normal data loads
Sweet Focus SHALL keep the primary launch flows responsive enough for public use and SHALL avoid visible lag caused by unnecessary recomposition, redundant work, or oversized composables on the hottest screens.

#### Scenario: User opens a launch-critical screen
- **WHEN** the user opens a core screen such as session, home, history, statistics, or settings
- **THEN** the screen SHALL render its primary content without obvious blocking delays from avoidable work

#### Scenario: Screen state changes without data changes
- **WHEN** the visible state changes but the underlying data remains the same
- **THEN** the app SHALL avoid repeating expensive work that does not change user-visible output

#### Scenario: Screen contains more content than fits vertically
- **WHEN** a launch-critical screen exceeds the viewport height
- **THEN** the content SHALL remain scrollable and accessible without clipping essential controls

### Requirement: Critical launch flows shall retain automated regression coverage
Sweet Focus SHALL keep automated tests for the highest-risk launch behaviors so regressions in session continuity, navigation, localization, premium access, and cloud/account states are detected before release.

#### Scenario: Session or navigation logic changes
- **WHEN** code changes affect timer state, navigation, or modal state
- **THEN** the affected behavior SHALL have unit or instrumentation coverage that verifies the user-visible result

#### Scenario: Locale or entitlement behavior changes
- **WHEN** code changes affect language switching or premium gating
- **THEN** the affected behavior SHALL have regression coverage in the supported locales and entitlement states

#### Scenario: A launch-critical bug is fixed
- **WHEN** a bug affects one of the launch-critical flows
- **THEN** a regression test SHALL be added or updated to cover the observed failure mode
