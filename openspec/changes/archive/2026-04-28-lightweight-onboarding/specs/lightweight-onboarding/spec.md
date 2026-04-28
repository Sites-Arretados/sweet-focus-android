## ADDED Requirements

### Requirement: First launch SHALL route new users through onboarding once
The app SHALL show onboarding on first launch for a new install and SHALL skip onboarding on subsequent launches after onboarding is completed on that device.

#### Scenario: New install opens the app for the first time
- **WHEN** the user launches Sweet Focus with no stored onboarding completion state
- **THEN** the app SHALL open the onboarding flow before the normal main app flow

#### Scenario: Returning user reopens the app after onboarding completion
- **WHEN** the user launches Sweet Focus after previously completing onboarding on that device
- **THEN** the app SHALL bypass onboarding and enter the normal app flow directly

### Requirement: Onboarding SHALL collect and persist a preferred display name locally
The onboarding flow SHALL ask the user for a preferred display name or nickname, SHALL require a non-empty value before onboarding can continue, and SHALL persist that value locally on device.

#### Scenario: User enters a valid display name
- **WHEN** the user provides a non-empty preferred display name during onboarding
- **THEN** the app SHALL save that display name locally for later personalization

#### Scenario: User tries to continue without a display name
- **WHEN** the display name field is empty or only whitespace
- **THEN** the onboarding flow SHALL prevent completion of that step

### Requirement: Onboarding SHALL remain guest-first and low friction
The onboarding flow SHALL not require account creation, sign-up, login, gender selection, or other non-essential personal details before the user can enter the app.

#### Scenario: User completes onboarding
- **WHEN** the user finishes the onboarding flow
- **THEN** the app SHALL enter the normal app experience without requiring authentication

### Requirement: Onboarding SHALL introduce product value briefly
After name entry, the onboarding flow SHALL present a short value introduction that explains Sweet Focus through focus sessions, timer or stopwatch use, consistency or streaks, and progress tracking without becoming a long tutorial.

#### Scenario: User proceeds after name entry
- **WHEN** the user completes the display name step
- **THEN** the app SHALL show a brief localized introduction to Sweet Focus value before entering the main app flow

### Requirement: Home greeting SHALL use the stored display name with a localized fallback
The Home greeting SHALL use the locally stored display name when available and SHALL use a localized neutral fallback when no display name exists.

#### Scenario: Stored display name exists
- **WHEN** the user opens the Home screen and a display name is stored locally
- **THEN** the Home greeting SHALL address the user with that stored name

#### Scenario: No stored display name exists
- **WHEN** the user opens the Home screen and no local display name is available
- **THEN** the Home greeting SHALL render a localized neutral fallback instead of a missing or placeholder name

### Requirement: Onboarding and greeting copy SHALL support all supported locales
All onboarding screens, validation messages, and Home greeting fallback text SHALL be localized for pt-BR, en-US, and es-ES using neutral language without requiring gender-based copy selection.

#### Scenario: User switches app locale before or after onboarding
- **WHEN** the app is shown in any supported locale
- **THEN** onboarding copy and Home greeting fallback text SHALL appear in that locale using neutral wording
