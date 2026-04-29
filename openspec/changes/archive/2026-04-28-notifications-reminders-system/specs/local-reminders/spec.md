## ADDED Requirements

### Requirement: Sweet Focus SHALL provide a configurable daily reminder
Sweet Focus SHALL allow the user to enable or disable one local daily reminder, choose the reminder time, and update that reminder time later from within the app.

#### Scenario: User enables the daily reminder
- **WHEN** the user enables reminders and notification permission is available
- **THEN** the app SHALL persist the reminder as enabled and schedule one daily local notification at the configured time

#### Scenario: User disables the daily reminder
- **WHEN** the user disables reminders
- **THEN** the app SHALL persist the reminder as disabled and cancel the scheduled daily notification

#### Scenario: User changes the reminder time
- **WHEN** the user updates the configured reminder time
- **THEN** the app SHALL persist the new time and reschedule the daily notification for that new time

### Requirement: Settings SHALL expose reminder controls with calm guidance
Sweet Focus SHALL expose reminder controls in Settings using a simple and localized UX that includes a daily reminder toggle, reminder time selection, and concise helper messaging aligned with the approved Pencil design.

#### Scenario: User opens Settings with reminders disabled
- **WHEN** the user opens Settings and reminders are disabled
- **THEN** Settings SHALL show the reminder toggle in the off state and any related helper content in a calm, non-manipulative tone

#### Scenario: User opens Settings with reminders enabled
- **WHEN** the user opens Settings and reminders are enabled
- **THEN** Settings SHALL show the reminder toggle in the on state and the currently configured reminder time

#### Scenario: User retries after permission denial
- **WHEN** notification permission was previously denied and the user returns to reminder controls in Settings
- **THEN** Settings SHALL provide a graceful retry path instead of requesting permission automatically on screen open

### Requirement: Reminder permission SHALL be requested only on explicit user intent
Sweet Focus SHALL explain the value of reminders before requesting Android notification permission, SHALL only request permission when the user explicitly enables reminders, and SHALL handle denial gracefully.

#### Scenario: User enables reminders on a platform version that requires permission
- **WHEN** the user explicitly enables the daily reminder and notification permission has not yet been granted
- **THEN** the app SHALL first present a concise explanation and then request notification permission

#### Scenario: User denies notification permission
- **WHEN** the user denies the notification permission request
- **THEN** the app SHALL keep reminders disabled and SHALL show a respectful way to try again later from Settings

#### Scenario: App launches without reminder interaction
- **WHEN** the user opens Sweet Focus without interacting with reminder controls
- **THEN** the app SHALL NOT request notification permission on launch

### Requirement: Daily reminders SHALL use respectful local notification content
Sweet Focus SHALL send the configured daily reminder as a local Android notification using calm, localized, non-guilt-based copy intended to support consistency and return usage.

#### Scenario: Scheduled reminder time is reached
- **WHEN** the configured reminder time occurs
- **THEN** the app SHALL post one localized daily reminder notification

#### Scenario: Reminder content is shown in a supported locale
- **WHEN** the user receives a daily reminder while using pt-BR, en-US, or es-ES
- **THEN** the notification title and body SHALL appear in that locale

#### Scenario: Reminder system is disabled
- **WHEN** reminders are disabled
- **THEN** the app SHALL NOT post daily reminder notifications

### Requirement: Reminder scheduling SHALL remain practical when the app is not running
Sweet Focus SHALL use Android local scheduling APIs that keep the daily reminder working when the app is closed, and SHALL pragmatically recover scheduling after device reboot and practical system time changes.

#### Scenario: App process is not running
- **WHEN** the daily reminder time occurs while the app process is closed
- **THEN** the scheduled local reminder SHALL still be deliverable by Android

#### Scenario: Device reboots with reminders enabled
- **WHEN** the device restarts and the user previously had reminders enabled
- **THEN** the app SHALL restore the daily reminder schedule from persisted local settings

#### Scenario: Reminder time is affected by a practical system time change
- **WHEN** a relevant clock or timezone change occurs and reminders are enabled
- **THEN** the app SHALL reschedule the daily reminder based on the persisted local reminder time

### Requirement: Session completion notifications MAY be deferred without blocking daily reminders
Sweet Focus MAY omit session completion notifications from the first implementation if doing so keeps the reminder system simpler, provided the daily reminder flow remains complete and stable.

#### Scenario: Session completion notifications are not implemented
- **WHEN** the first release of this change does not include session completion notifications
- **THEN** the daily reminder system SHALL still satisfy the reminder feature requirements without degraded stability or misleading Settings UI

### Requirement: Reminder-related copy SHALL support all supported locales
All reminder controls, permission explanation content, helper text, retry messaging, and notification copy SHALL be localized for pt-BR, en-US, and es-ES with no hardcoded user-facing strings.

#### Scenario: User interacts with reminder controls in a supported locale
- **WHEN** the app is shown in pt-BR, en-US, or es-ES
- **THEN** all reminder-related Settings and permission text SHALL appear in that locale

#### Scenario: Reminder strings require dynamic values
- **WHEN** the app displays reminder time or similar reminder-specific state
- **THEN** the displayed text SHALL use localized resources rather than hardcoded string concatenation
