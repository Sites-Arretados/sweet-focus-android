## ADDED Requirements

### Requirement: Cloud backup covers user progress data
The system SHALL back up signed-in user data that is required to restore the Sweet Focus experience on a new device or after reinstall. This SHALL include session history, streak data, essential preferences, and profile or onboarding identity when available. The system SHALL NOT include transient UI state or other short-lived data that does not need to survive device changes.

#### Scenario: Backup snapshot contains durable data only
- **WHEN** a signed-in user creates a backup
- **THEN** the backup SHALL include sessions, streak data, essential preferences, and profile or onboarding identity when available
- **AND THEN** the backup SHALL exclude transient UI-only state

### Requirement: Signed-in users can sync and restore cloud data
The system SHALL provide signed-in users with a manual sync action and a restore action. When cloud data exists and the local device is empty or freshly reset, the system SHALL offer a restore flow before overwriting local data. The user SHALL be able to keep local data instead of restoring.

#### Scenario: Restore is offered after sign-in on a new device
- **WHEN** a signed-in user opens the app on a new device or after reinstall and cloud backup data exists
- **THEN** the system SHALL prompt the user to restore the cloud backup
- **AND THEN** the system SHALL allow the user to keep local data without restoring

#### Scenario: Manual sync remains available
- **WHEN** a signed-in user opens Settings
- **THEN** the system SHALL provide a sync action for backing up the latest local progress

### Requirement: Backup conflicts use a simple newest-snapshot rule
When both local data and cloud data exist, the system SHALL use the newest completed snapshot as the source of truth for backup updates. The system SHALL only replace local data during an explicit restore action initiated by the user.

#### Scenario: Latest completed backup wins for ordinary sync
- **WHEN** the system completes a backup while both local and cloud data exist
- **THEN** the system SHALL keep the newest completed snapshot as the active backup state

#### Scenario: Local data is not overwritten silently
- **WHEN** cloud data exists and the user has not chosen restore
- **THEN** the system SHALL NOT replace local data without an explicit restore action

### Requirement: Backup state survives restart and supports retry
The system SHALL persist backup status across app restarts, including whether cloud backup exists, whether the user is signed in, the last successful sync time, and whether a restore prompt is pending. If sync fails because of network, authentication, or cloud service issues, the system SHALL preserve local data and SHALL allow the user to retry later.

#### Scenario: Sync metadata survives process death
- **WHEN** the app is restarted after a successful sync
- **THEN** the system SHALL still know that a backup exists and SHALL expose the last successful sync time

#### Scenario: Failed sync does not corrupt local data
- **WHEN** a sync attempt fails
- **THEN** the system SHALL keep the local data intact
- **AND THEN** the system SHALL allow another sync attempt later

### Requirement: Backup settings and prompts are localized
All user-facing cloud backup strings, settings content, restore prompts, and error messages SHALL be localized for pt-BR, en-US, and es-ES.

#### Scenario: Locale-specific backup text is available
- **WHEN** the app displays cloud backup settings or a restore prompt
- **THEN** the text SHALL be available in pt-BR, en-US, and es-ES
