## Why

Sweet Focus currently drops new users straight into the app without any context or lightweight personalization, which misses an opportunity to build connection and clarify value on first use. A minimal onboarding flow is needed now to reduce first-use friction, personalize the experience quickly, and help more users reach meaningful product value without adding account or setup burden.

## What Changes

- Add a first-launch-only onboarding flow that appears once for new installs and is skipped on subsequent app opens after completion.
- Collect a preferred display name or nickname, store it locally on device, and use it in the Home greeting.
- Introduce Sweet Focus value in a brief, calm way after name entry, covering focus sessions, timer/stopwatch, streaks, and progress tracking without turning onboarding into a tutorial.
- Keep the onboarding guest-first with no required sign-up or login.
- Ensure all onboarding and greeting copy is localized for pt-BR, en-US, and es-ES using neutral language and no gender prompt.
- Define graceful Home greeting behavior when no stored name exists.

## Capabilities

### New Capabilities
- `lightweight-onboarding`: Covers first-launch onboarding, local onboarding completion persistence, local display name persistence, brief value introduction, and quick entry into the main app flow.

### Modified Capabilities

## Impact

- Affected areas will likely include app startup navigation, local persistence for onboarding state and display name, onboarding UI screens, and Home greeting behavior.
- No authentication, backend, or account system changes are required.
