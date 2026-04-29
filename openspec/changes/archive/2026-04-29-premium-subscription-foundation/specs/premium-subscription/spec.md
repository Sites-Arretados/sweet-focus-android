## ADDED Requirements

### Requirement: Premium subscription state is represented explicitly
The system SHALL represent subscription entitlement with explicit app states for free, active premium, pending purchase, expired or canceled premium, and billing unavailable or error conditions. The system SHALL persist the latest known entitlement state so the UI can render consistently after process death or app relaunch.

#### Scenario: Free user has no active entitlement
- **WHEN** a user has not purchased premium
- **THEN** the system SHALL expose a free entitlement state
- **AND THEN** the UI SHALL not show premium active controls

#### Scenario: Pending purchase is visible
- **WHEN** a purchase is pending in Google Play Billing
- **THEN** the system SHALL expose a pending entitlement state
- **AND THEN** the UI SHALL show a calm pending message instead of an error

#### Scenario: Expired or canceled premium is distinguishable
- **WHEN** a subscription is no longer active
- **THEN** the system SHALL expose an expired or canceled entitlement state
- **AND THEN** the UI SHALL allow the user to re-subscribe

### Requirement: The system can load, purchase, acknowledge, and restore premium entitlement
The system SHALL integrate with Google Play Billing to load subscription products, start a purchase flow, acknowledge successful purchases, and refresh entitlement from restored purchases. The system SHALL treat the billing client as the source of truth for purchase updates and SHALL persist the latest known entitlement after updates are processed.

#### Scenario: Purchase unlocks entitlement
- **WHEN** a user completes a subscription purchase successfully
- **THEN** the system SHALL acknowledge the purchase when required
- **AND THEN** the system SHALL update entitlement to active premium

#### Scenario: Restore refreshes entitlement
- **WHEN** a user restores purchases on the same account
- **THEN** the system SHALL refresh billing state
- **AND THEN** the system SHALL update entitlement based on the restored purchase

#### Scenario: Purchase cancellation is handled gracefully
- **WHEN** the user cancels the purchase flow before completion
- **THEN** the system SHALL leave entitlement unchanged
- **AND THEN** the UI SHALL return to a non-error free or pending state

### Requirement: Premium UI exposes upgrade, active, and manage states
The system SHALL show a settings premium card that reflects the current entitlement state. Free users SHALL see an upgrade call to action. Active premium users SHALL see premium active status and a subscription management entry point. The system SHALL also provide a dismissible paywall for upgrade entry points and premium feature prompts.

#### Scenario: Free settings view shows upgrade entry
- **WHEN** a free user opens Settings
- **THEN** the system SHALL show an upgrade call to action in the premium card

#### Scenario: Premium settings view shows active status
- **WHEN** a premium user opens Settings
- **THEN** the system SHALL show active premium status
- **AND THEN** the system SHALL show a manage subscription action

#### Scenario: Paywall can be dismissed
- **WHEN** a user opens the paywall
- **THEN** the system SHALL allow the user to dismiss it without purchasing

### Requirement: Premium gating only affects clearly scoped premium features
The system SHALL gate only explicitly premium-scoped features and SHALL keep core focus, streak, reminder, account, and backup functionality available to free users. The system SHALL expose a reusable entitlement check boundary for premium-only surfaces.

#### Scenario: Core free functionality remains available
- **WHEN** a free user uses focus sessions, streaks, reminders, account support, or cloud backup
- **THEN** the system SHALL allow those core features without requiring premium

#### Scenario: Premium surface is blocked when entitlement is missing
- **WHEN** a user opens a premium-only feature without active entitlement
- **THEN** the system SHALL show the paywall or upgrade entry
- **AND THEN** the system SHALL not silently lock unrelated core features

### Requirement: Restore flow is explicit and safe
The system SHALL offer a restore flow for reinstalls or account recovery and SHALL not silently replace local state without user action. If the device is empty or newly reset and a premium entitlement exists, the system SHALL allow the user to restore purchases or keep the local state path intact.

#### Scenario: Restore is available after reinstall
- **WHEN** a signed-in user reinstalls the app and the account has a known premium purchase
- **THEN** the system SHALL offer a restore action

#### Scenario: Local state is not silently overwritten
- **WHEN** premium or restore data is available and local state exists
- **THEN** the system SHALL not replace local state without an explicit user action

### Requirement: Billing failures are calm and localized
The system SHALL handle canceled purchases, billing unavailable states, network failures, pending purchases, and restore failures without using technical or alarming language. The system SHALL keep local state intact and SHALL allow retry paths where appropriate.

#### Scenario: Billing unavailable is non-destructive
- **WHEN** Google Play Billing is unavailable
- **THEN** the system SHALL keep local free features available
- **AND THEN** the system SHALL show a calm retryable error state

#### Scenario: Restore failure does not corrupt entitlement
- **WHEN** a restore attempt fails
- **THEN** the system SHALL preserve the last known local entitlement state
- **AND THEN** the system SHALL allow another restore attempt later

### Requirement: Premium strings are localized
The system SHALL localize all premium subscription user-facing text, including settings copy, paywall copy, manage subscription copy, restore text, and billing error messages, for pt-BR, en-US, and es-ES.

#### Scenario: Premium UI text is localized
- **WHEN** the app renders premium UI in pt-BR, en-US, or es-ES
- **THEN** the system SHALL use localized strings for all premium subscription text
