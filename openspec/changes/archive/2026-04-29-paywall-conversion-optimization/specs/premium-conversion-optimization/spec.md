## ADDED Requirements

### Requirement: Contextual premium paywall presentation
The system MUST present a premium paywall that clearly explains premium outcomes, transparent pricing, restore purchases, and trust signals without using deceptive urgency or dark patterns.

#### Scenario: Free user opens the paywall
- **WHEN** a free user opens the premium paywall from Settings or a premium entry point
- **THEN** the paywall SHALL show premium value, pricing, restore purchases, and a clear primary purchase action

#### Scenario: Premium user opens the premium card
- **WHEN** an active premium user opens the premium surface
- **THEN** the system SHALL show manage-subscription actions instead of an upgrade prompt

### Requirement: Contextual paywall triggers
The system MUST support premium paywall triggers from premium-only feature taps, meaningful usage milestones, and other natural value moments, while preserving the free experience.

#### Scenario: User taps a premium-only feature
- **WHEN** a free user taps a premium-only feature
- **THEN** the system SHALL record the trigger source and open the premium paywall

#### Scenario: User reaches a usage milestone
- **WHEN** a user reaches a defined engagement milestone such as repeated completed sessions or a streak milestone
- **THEN** the system SHALL allow the app to surface a premium prompt if the user has not been recently prompted

### Requirement: Transparent pricing presentation
The system MUST present available subscription plans with transparent pricing and MUST highlight the yearly plan as best value only when the billing catalog supports that plan.

#### Scenario: Monthly and yearly plans are available
- **WHEN** the billing catalog includes both monthly and yearly options
- **THEN** the paywall SHALL show both plans and MAY emphasize the yearly plan as best value

#### Scenario: Only one plan is available
- **WHEN** the billing catalog exposes only one purchasable plan
- **THEN** the paywall SHALL display that plan without inventing unavailable pricing

### Requirement: Purchase and restore success handling
The system MUST update premium entitlement state immediately after a successful purchase or restore flow and MUST return the user smoothly to the app experience.

#### Scenario: Purchase completes successfully
- **WHEN** a purchase is completed successfully
- **THEN** the entitlement state SHALL become active without requiring a manual refresh

#### Scenario: Restore purchases succeeds
- **WHEN** restore purchases completes successfully
- **THEN** the entitlement state SHALL reflect the restored premium access and dismiss the restore flow

### Requirement: Free experience protection
The system MUST protect the free experience by limiting paywall interruptions and by keeping core functionality available without premium access.

#### Scenario: User continues using free features
- **WHEN** a free user uses core session, reminder, or history functionality
- **THEN** the system SHALL not require premium access to continue those flows

#### Scenario: User dismisses the paywall
- **WHEN** a user dismisses the premium paywall
- **THEN** the system SHALL return to the previous experience without repeatedly reopening the paywall immediately

### Requirement: Localized premium messaging and analytics events
The system MUST localize all premium-facing strings for pt-BR, en-US, and es-ES and MUST expose structured paywall events for open, trigger source, plan selection, purchase lifecycle, restore, and dismissal.

#### Scenario: Paywall content renders in supported locales
- **WHEN** the application locale is pt-BR, en-US, or es-ES
- **THEN** the paywall and premium messages SHALL use localized strings only

#### Scenario: Paywall event is emitted
- **WHEN** the paywall opens, a plan is selected, a purchase starts, or the paywall is dismissed
- **THEN** the system SHALL emit a structured event containing the trigger or action source
