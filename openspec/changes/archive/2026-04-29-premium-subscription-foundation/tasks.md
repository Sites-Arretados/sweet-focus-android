## 1. Billing and Entitlement Foundation

- [x] 1.1 Add the premium subscription model, entitlement state, and billing result types for free, active, pending, expired/canceled, and error states.
- [x] 1.2 Implement the billing facade and controller boundary for loading products, launching purchases, acknowledging purchases, and restoring purchases.
- [x] 1.3 Persist the latest known entitlement and billing metadata so premium state survives process death and app relaunch.

## 2. Restore and Gating Logic

- [x] 2.1 Wire app-start and purchase-update refresh flows so the controller updates entitlement from billing state on launch and after restore.
- [x] 2.2 Add reusable entitlement checks for premium-only surfaces without affecting core focus, streak, reminder, account, or backup flows.
- [x] 2.3 Handle pending, canceled, unavailable, and restore-failure states with calm retryable behavior and without corrupting local state.

## 3. Premium UI

- [x] 3.1 Add the settings premium card for free and premium states, including upgrade, manage subscription, and status display.
- [x] 3.2 Implement the dismissible paywall screen and connect upgrade and premium-feature entry points to it.
- [x] 3.3 Keep premium-related purchase and entitlement logic out of composables by using controller/state boundaries.

## 4. Localization and Verification

- [x] 4.1 Add or verify premium subscription strings in pt-BR, en-US, and es-ES.
- [x] 4.2 Add unit or integration tests for free state rendering, premium unlock, restore purchases, canceled purchase handling, and paywall open/close behavior.
- [x] 4.3 Verify the free experience remains intact and premium gating only affects explicitly scoped premium surfaces.
