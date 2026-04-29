## Why

Sweet Focus already gives value to guest users, but signed-in users still lack a durable reason to connect an account. Cloud backup and restore adds that value by protecting progress across reinstall, device loss, and device changes.

## What Changes

- Add cloud backup for signed-in users so important app data can be restored later.
- Add a restore flow for fresh installs or new devices when cloud data exists.
- Add sync status and account controls in settings, including last sync time and manual sync actions.
- Define a simple conflict rule for local versus cloud data so restore behavior is predictable.
- Add calm error handling for network, auth, and cloud service failures.
- Localize all user-facing sync and restore text for pt-BR, en-US, and es-ES.

## Capabilities

### New Capabilities
- `cloud-sync-backup`: backup, restore, sync status, conflict handling, and error recovery for signed-in user data.

### Modified Capabilities

- None.

## Impact

Affected areas include account and sync storage, settings UI, restore entry points, localization resources, and tests for sync behavior and data recovery.
