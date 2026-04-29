## Why

Sweet Focus currently relies on in-app habit building, but it has no respectful way to help users return when they drift away. This change adds a calm, configurable local reminder system so users can opt into gentle Android-native notifications without backend complexity or aggressive permission prompts.

## What Changes

- Add a configurable daily reminder system that lets users enable or disable reminders and choose or update a reminder time later.
- Add Settings controls for reminders using Pencil-approved UI, including a daily reminder toggle, time selection, and concise helper messaging.
- Add Android notification permission handling that explains the value first, only requests permission when the user enables reminders, handles denial gracefully, and allows retry from Settings later.
- Implement local notification scheduling for the daily reminder using Android scheduling APIs that remain practical when the app is closed and, where feasible in scope, across reboot and time changes.
- Evaluate session completion notifications as optional scope and only include them if they fit cleanly without expanding the change too much.
- Localize all reminder and permission-related copy for pt-BR, en-US, and es-ES.

## Capabilities

### New Capabilities
- `local-reminders`: Local Android reminder configuration, permission flow, respectful reminder delivery, and Settings management for daily reminders.

### Modified Capabilities

## Impact

- Affected code: Settings screen UI, Android notification and alarm scheduling code, reminder preference persistence, permission handling flow, broadcast or receiver wiring, and related tests.
- Platform concerns: Android 13+ notification permission handling, scheduling reliability while app is closed, and pragmatic handling of reboot or timezone changes.
- UX constraints: UI must follow Pencil designs and remain simple, calm, and easy to disable.
- Non-goals: no backend push notifications, no first-launch permission prompt, no manipulative reminder copy, and no large architecture rewrite.
