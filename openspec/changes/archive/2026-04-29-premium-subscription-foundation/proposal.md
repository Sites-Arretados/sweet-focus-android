## Why

Sweet Focus has enough core value to support a respectful premium tier, but it currently lacks a clean monetization foundation. A lightweight subscription system now gives the app a durable upgrade path without weakening the free experience.

## What Changes

- Add a premium subscription foundation built on Google Play Billing.
- Add entitlement-aware product states for free, premium active, canceled/expired, and pending purchase cases.
- Add a dismissible paywall flow for upgrade entry points and premium feature prompts.
- Add a settings premium card that shows upgrade, active premium, and subscription management actions as appropriate.
- Add restore purchases support so reinstalls and device changes can recover entitlement.
- Add clean gating hooks for clearly scoped premium features without locking core functionality.
- Add localized billing, paywall, and premium-state messaging for pt-BR, en-US, and es-ES.

## Capabilities

### New Capabilities
- `premium-subscription`: billing, entitlement, paywall, restore, and premium-state handling for optional subscriptions.

### Modified Capabilities
- None.

## Impact

Affected areas include billing integration, entitlement persistence, settings UI, paywall UI, feature gating checks, localization resources, and tests for premium state and purchase recovery.
