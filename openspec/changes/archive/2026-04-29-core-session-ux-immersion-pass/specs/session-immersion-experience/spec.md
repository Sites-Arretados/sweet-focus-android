## ADDED Requirements

### Requirement: Active sessions shall present clear phase and progress state
The system SHALL make the current session phase, remaining time, session progress, cycle number, and primary controls easy to understand during an active focus session.

#### Scenario: Focus session is active
- **WHEN** the user starts or resumes a focus session
- **THEN** the session screen SHALL show the current phase, remaining time, cycle progress, and pause/stop controls in a clear hierarchy

#### Scenario: Session is paused
- **WHEN** the user pauses an active session
- **THEN** the screen SHALL preserve the current phase and progress state and SHALL present a resume action

### Requirement: Phase transitions shall default to user confirmation
The system SHALL prompt the user before advancing to the next session phase when a focus or break phase ends, unless the user has enabled auto advance.

#### Scenario: Focus phase ends
- **WHEN** a focus phase completes and auto advance is disabled
- **THEN** the system SHALL prompt the user with a lightweight break-start confirmation before beginning the break phase

#### Scenario: Break phase ends
- **WHEN** a break phase completes and auto advance is disabled
- **THEN** the system SHALL prompt the user with a lightweight next-focus confirmation before beginning the next focus phase

#### Scenario: Auto advance is enabled
- **WHEN** a phase completes and the user has enabled auto advance
- **THEN** the next phase SHALL start automatically without showing a confirmation prompt

### Requirement: The system shall support optional ambient audio during sessions
The system SHALL allow the user to enable ambient audio during active sessions, choose from supported presets, and adjust playback volume within a practical range.

#### Scenario: Ambient audio is enabled
- **WHEN** the user starts an active session with an ambient sound preset selected
- **THEN** the chosen sound SHALL play continuously during the session until the session ends or the user disables it

#### Scenario: Ambient audio is disabled
- **WHEN** the user disables ambient audio
- **THEN** the system SHALL stop playback and SHALL not resume it until the user enables it again

#### Scenario: Session ends while audio is playing
- **WHEN** the session ends or the user exits the session flow
- **THEN** the ambient audio SHALL stop cleanly and SHALL release playback resources

### Requirement: Session completion shall provide concise, satisfying feedback
The system SHALL present a calm completion state when the final focus block ends, including a brief summary and a clear next step back into the app.

#### Scenario: Final focus block completes
- **WHEN** the user completes the last focus block in a session
- **THEN** the system SHALL show a completion state with a concise summary and an encouragement to continue or return later

#### Scenario: Completion feedback is shown
- **WHEN** completion feedback appears
- **THEN** it SHALL remain subtle and SHALL not block the user behind a long or noisy celebration sequence

### Requirement: Immersion preferences shall persist across sessions
The system SHALL persist the user's session immersion preferences so the next session uses the same configured behavior unless the user changes it.

#### Scenario: User changes immersion settings
- **WHEN** the user updates auto advance, transition sound, vibration, or ambient audio defaults
- **THEN** the system SHALL store the new preferences and apply them to future sessions

#### Scenario: App is restarted
- **WHEN** the user reopens the app after changing immersion settings
- **THEN** the system SHALL restore the saved session immersion preferences

### Requirement: Session immersion strings and layouts shall remain localized and usable
The system SHALL localize all new session immersion text for pt-BR, en-US, and es-ES and SHALL keep the active-session and settings layouts usable with the translated copy.

#### Scenario: User views session immersion controls in another locale
- **WHEN** the app is displayed in pt-BR, en-US, or es-ES
- **THEN** all session immersion labels, prompts, and actions SHALL use localized strings

#### Scenario: Localized copy is longer than English
- **WHEN** translated session immersion text is longer than the English equivalent
- **THEN** the layout SHALL remain readable and SHALL keep the primary controls accessible
