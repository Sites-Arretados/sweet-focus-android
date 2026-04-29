## Context

Sweet Focus already has a Settings screen, local preference storage patterns, guest-first flows, and calm localization rules, but it does not currently schedule or deliver any user-configurable notifications. The current Settings notifications row appears to be local UI state only, which means there is no persisted reminder preference, no Android permission flow, and no scheduling logic that survives app closure.

This change crosses UI, local persistence, Android platform APIs, manifest wiring, and test strategy. It also needs to follow the project rule that UI changes come from Pencil, so any reminder toggle, helper copy, permission explanation surface, and time-picker entry point should be aligned to the approved Settings design before implementation.

Constraints:
- Reminders must be local-only and optional.
- Notification permission must not be requested on first launch.
- Copy must stay calm and non-manipulative.
- Android-specific code should remain organized and scoped, not spread across screens.
- Reliability should be pragmatic for a daily reminder while avoiding a large architecture rewrite.

## Goals / Non-Goals

**Goals:**
- Add a persisted daily reminder that users can enable, disable, and reschedule from Settings.
- Request Android notification permission only when the user explicitly enables reminders.
- Use a scheduling approach that still works when the app is closed and can reasonably recover from reboot or clock changes.
- Keep the Settings UX simple, low-friction, and easy to reverse.
- Localize all reminder, permission, and notification copy for pt-BR, en-US, and es-ES.

**Non-Goals:**
- Add backend push notifications or account-linked reminder sync.
- Introduce a complex multi-reminder or habit campaign system.
- Prompt for notification permission at onboarding or app launch.
- Build a large new architecture layer beyond what is needed for one daily reminder flow.
- Expand session-end notifications unless they fall out naturally with minimal additional scope.

## Decisions

### 1. Model reminders as one persisted local configuration object
Store a small reminder configuration with:
- `enabled`
- local reminder hour and minute
- optional derived permission state or last-known denial flag if needed for UX messaging

Use the existing local preferences approach instead of introducing a new database table.

Rationale:
- Reminder settings are device-local preferences, not relational data.
- This keeps the feature aligned with the existing lightweight preference classes already used in the app.
- It supports easy restore of Settings state and easy cancellation or rescheduling.

Alternatives considered:
- Room-backed reminder entity: rejected because it adds unnecessary schema and migration weight for one simple setting.
- In-memory Settings-only state: rejected because reminders must survive app restarts and device conditions.

### 2. Use `AlarmManager` plus a `BroadcastReceiver` for the daily reminder
Schedule the daily reminder with `AlarmManager` and handle delivery in a dedicated `BroadcastReceiver` that posts a local notification through `NotificationManager`.

Rationale:
- A daily reminder at an exact user-selected time maps well to alarm scheduling semantics.
- This approach works when the app process is gone and keeps Android-specific behavior outside UI code.
- It is a more direct fit for one recurring reminder than introducing WorkManager for wall-clock delivery.

Alternatives considered:
- WorkManager periodic work: rejected because periodic windows are inexact and less appropriate for a user-chosen exact reminder time.
- Foreground service or always-on process: rejected as disproportionate and user-hostile for this scope.

### 3. Reschedule reminders on boot and relevant system time changes
Register receivers for reboot and practical time-change events so the daily reminder can be rescheduled from persisted settings after device restart or major clock changes.

Rationale:
- The requirements call out app-closed reliability and reboot or timezone resilience where practical.
- Rescheduling from stored preferences is a low-complexity way to recover recurring alarms.

Alternatives considered:
- Ignore reboot and time changes: rejected because it would make the feature feel unreliable.
- Attempt exhaustive handling for every edge case: rejected because the goal is pragmatic reliability, not a giant scheduling subsystem.

### 4. Keep permission orchestration in a small reminder coordinator, not inside Settings composables
Introduce a reminder-specific coordinator or manager layer that:
- reads and writes reminder preferences
- decides whether enabling reminders should request permission
- schedules or cancels alarms
- reports a small UI-facing state back to Settings

The composable should render state and invoke intents, but not directly own Android permission and scheduling rules.

Rationale:
- The Settings screen should stay focused on presentation and simple interaction.
- Permission branching and scheduling side effects are easier to test outside Compose.
- This matches the project preference for small, focused modules rather than bloated screen files.

Alternatives considered:
- Put all logic directly in `SettingsScreen`: rejected because Android permission and alarm flows would bloat the screen and reduce testability.
- Push all logic into navigation: rejected because reminder behavior belongs to the feature domain, not the navigation host.

### 5. Ask permission only on reminder enable, with a pre-permission explanation state
When the user turns on the daily reminder:
1. show a concise explanation aligned to Pencil
2. request `POST_NOTIFICATIONS` on Android versions that require it
3. if granted, persist enabled state and schedule the reminder
4. if denied, keep reminders disabled and surface a calm retry path from Settings

Rationale:
- This directly follows the requirement to ask only on explicit user intent.
- It prevents accidental scheduling without consent.
- It preserves a respectful UX when permission is denied.

Alternatives considered:
- Request at app launch: rejected by requirement and poor UX.
- Enable reminders even if permission is denied: rejected because the reminder would not actually deliver and would mislead the user.

### 6. Keep session completion notifications out of the first implementation unless they are nearly free
The primary implementation target is the daily reminder system. Session completion notifications should be documented as optional scope and only added if they do not meaningfully expand architecture, UI, or testing burden.

Rationale:
- Daily reminders already satisfy the main product goal.
- Session-end notifications interact with timer lifecycle and could widen scope into active-session behavior, channels, and more edge cases.
- The proposal explicitly allows deferring this if it becomes too expensive.

Alternatives considered:
- Require session completion notifications in the same pass: rejected because it risks ballooning scope and delaying the core reminder feature.

### 7. Add one dedicated notification channel with calm copy
Create a reminder-specific notification channel and use a small set of calm, localized daily reminder messages. If the app later adds session notifications, those can use a separate channel or be explicitly documented as deferred.

Rationale:
- Android notification channels are the platform-native way to give users control.
- One channel keeps the first version simple and understandable.
- Calm copy supports the product tone and reduces spam risk.

Alternatives considered:
- Reuse a generic channel for everything: rejected because reminder behavior deserves clear user-facing categorization.

## Risks / Trade-offs

- [Risk] Exact daily delivery can vary across OEM battery restrictions. → Mitigation: use the most appropriate alarm API for a user-selected reminder time and keep the UX honest rather than promising perfect precision.
- [Risk] Permission denial could make the toggle feel broken. → Mitigation: keep reminders disabled on denial, show clear helper state, and expose a retry path from Settings.
- [Risk] Time-picker and permission flows could bloat `SettingsScreen`. → Mitigation: isolate state and scheduling behavior in a reminder coordinator and small Settings-local components.
- [Risk] Reboot and timezone handling can add manifest and receiver complexity. → Mitigation: keep receivers focused on reloading persisted configuration and rescheduling one daily alarm only.
- [Risk] Session completion notifications can destabilize scope. → Mitigation: treat them as explicitly optional and defer unless implementation stays trivial.

## Migration Plan

No data migration is required because reminder settings will be introduced as additive local preferences.

Rollout steps:
1. Add persisted reminder configuration and scheduling infrastructure.
2. Add the notification channel and reminder receiver wiring.
3. Add Settings UI and permission flow after Pencil inspection.
4. Add tests for scheduling, cancellation, denial handling, and Settings state reflection.

Rollback strategy:
- Disable or remove the Settings entry points.
- Cancel any scheduled alarms on startup if the feature is removed.
- Leave stored reminder preferences unused if rolled back.

## Open Questions

- Which Pencil surface should explain notification value before the runtime permission request: inline helper state, a small dialog, or a bottom sheet?
- Should the first reminder version use one fixed daily reminder message or rotate among a small localized set of calm variants?
- Is reboot recovery alone sufficient for the first release, or should the implementation also explicitly reschedule on timezone and manual time changes in the initial scope?
