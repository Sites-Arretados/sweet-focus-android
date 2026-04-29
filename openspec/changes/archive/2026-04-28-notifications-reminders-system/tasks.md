## 1. Design Alignment

- [x] 1.1 Inspect the Pencil Settings design and approved reminder permission explanation surface before changing reminder UI.
- [x] 1.2 Map the approved Pencil reminder controls to the existing Settings structure and identify the smallest Settings-local composables needed for toggle, helper copy, and time selection.

## 2. Reminder Data and Scheduling Infrastructure

- [x] 2.1 Add persisted local reminder configuration for enabled state and selected daily reminder time.
- [x] 2.2 Implement a reminder scheduler using Android alarm APIs plus a dedicated receiver that posts the daily local notification.
- [x] 2.3 Add notification channel creation and localized calm reminder notification content.
- [x] 2.4 Add pragmatic rescheduling support for reboot and practical time-change events using persisted reminder settings.

## 3. Permission and Feature Coordination

- [x] 3.1 Implement a reminder coordinator or manager that owns reminder preferences, scheduling, cancellation, and current reminder UI state.
- [x] 3.2 Implement the Android notification permission flow so permission is only requested when the user explicitly enables reminders.
- [x] 3.3 Handle denied permission gracefully by keeping reminders disabled and exposing a retry path from Settings without aggressive prompting.
- [x] 3.4 Decide whether session completion notifications stay deferred for this change and document or enforce that scope in implementation.

## 4. Settings UI and Localization

- [x] 4.1 Add the daily reminder toggle, current reminder time display, and helper text to Settings using the approved Pencil layout.
- [x] 4.2 Add reminder time selection flow and ensure changing the time reschedules the daily reminder.
- [x] 4.3 Wire the Settings reminder controls to persisted reminder state so enable, disable, denial, and retry states are reflected correctly.
- [x] 4.4 Add all reminder, permission, helper, and notification strings for pt-BR, en-US, and es-ES with no hardcoded user-facing copy.

## 5. Verification

- [x] 5.1 Add unit or integration tests for enabling reminders, disabling reminders, and changing reminder time so scheduling behavior is verified.
- [x] 5.2 Add tests for denied permission handling and reminder state recovery after persisted settings are read.
- [x] 5.3 Update Settings tests and any relevant Android-side verification so reminder controls reflect current state and the app remains stable.
