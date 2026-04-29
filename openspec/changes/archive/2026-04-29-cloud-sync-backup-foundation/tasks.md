## 1. Backup Domain and Persistence

- [x] 1.1 Confirm the backup snapshot model, metadata, and controller contract cover sessions, streaks, essential preferences, profile/onboarding identity, sync status, and restore prompts.
- [x] 1.2 Implement or update the backup store and serializer so snapshots persist reliably across restarts.
- [x] 1.3 Ensure the data source exports and restores only the intended durable app state and leaves transient UI state untouched.

## 2. Sync Orchestration

- [x] 2.1 Wire manual sync, automatic sync on meaningful data changes, and startup/account refresh into the backup coordinator.
- [x] 2.2 Apply the chosen conflict rule so the newest completed snapshot wins for backup updates and local data is never overwritten silently.
- [x] 2.3 Persist last sync time and restore-prompt state so backup status survives process death and app relaunch.
- [x] 2.4 Handle network, auth, and cloud service failures without corrupting local data and with a retry path.

## 3. Settings and Restore UX

- [x] 3.1 Update the Settings cloud backup section for signed-in and guest states, including sync status, manual sync, and restore actions.
- [x] 3.2 Implement the restore prompt flow for fresh installs or empty local state so users can choose restore or keep local data.
- [x] 3.3 Keep backup-related UI logic out of composables by using the existing controller/state boundary.

## 4. Localization and Verification

- [x] 4.1 Add or verify all cloud backup strings in pt-BR, en-US, and es-ES.
- [x] 4.2 Add unit or integration tests for signed-in backup, restore, conflict handling, sync timestamp updates, and repeated sync stability.
- [x] 4.3 Verify guest users still see the upgrade prompt and cannot trigger backup-only actions without sign-in.
