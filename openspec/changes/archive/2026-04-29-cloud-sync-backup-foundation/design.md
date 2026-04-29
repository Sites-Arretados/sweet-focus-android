## Context

Sweet Focus is already guest-first, with optional Google sign-in and local persistence for sessions, streaks, onboarding/profile data, and preferences. The missing piece is durable account value: signed-in users need a simple way to back up important app state and restore it on a new device or after reinstall.

This change sits across storage, account state, settings UI, and restore flows. The design must stay pragmatic, keep sync logic out of Compose, and preserve the app’s local-first behavior for guests.

## Goals / Non-Goals

**Goals:**
- Back up the user data that matters most: session history, streak state, essential preferences, and profile/onboarding identity when relevant.
- Support explicit restore on a new install or new device after sign-in.
- Provide a simple sync model with manual sync and lightweight automatic sync when meaningful data changes.
- Keep sync state available across restarts.
- Present calm, localized settings UI for signed-in and guest users.
- Handle failures without risking local data loss.

**Non-Goals:**
- Real-time multi-device synchronization.
- Fine-grained merge resolution across multiple records.
- Syncing transient UI state or other short-lived session-only data.
- Replacing the existing account or local persistence architecture.

## Decisions

### 1. Use a snapshot-based backup model

The backup system stores a single logical snapshot of the signed-in user’s important app state instead of syncing each entity independently.

Included in the snapshot:
- session history
- daily streak state
- reminder and other essential preferences
- profile/onboarding identity where it helps restore the user experience

Excluded from the snapshot:
- transient UI state
- ephemeral view state
- data that can be recomputed locally without user impact

Rationale: a snapshot keeps the first version simple, makes restore deterministic, and avoids entity-by-entity merge complexity.

Alternatives considered:
- Per-entity sync with merge rules: rejected because it increases conflict handling and data shape complexity without adding much value for v1.
- Only syncing a minimal profile record: rejected because it would not protect the core user experience that signed-in users care about.

### 2. Keep backup orchestration behind a controller boundary

UI should read backup state from a controller/state holder and issue intents such as `sync now`, `restore`, or `dismiss prompt`. Exporting, restoring, and persisting backup snapshots belong in the data layer.

Rationale: this preserves the project’s architecture standards and keeps Compose screens free of sync logic.

Alternatives considered:
- Putting sync decisions directly in settings composables: rejected because it mixes UI and domain behavior.
- A large all-in-one service: rejected because it makes the feature harder to test and evolve.

### 3. Use simple last-write-wins conflict handling

The pragmatic conflict rule for v1 is:
- the newest completed snapshot wins for ordinary backup updates
- restore is explicit when the app detects cloud data and the user is starting from an empty or reset local state

Rationale: this is predictable, easy to explain, and avoids destructive silent overwrites.

Alternatives considered:
- Asking the user on every conflict: rejected because it creates too much friction for a routine backup feature.
- Merging fields automatically: rejected because it is easy to get wrong and hard to explain when data diverges.

### 4. Make restore explicit and reversible in intent, not silent

If cloud data exists on sign-in and the local device looks empty or newly installed, the app should surface a restore prompt. The app must not overwrite local data without a user action.

Rationale: restore is the moment where data loss risk is highest. Clear consent is more important than reducing one tap.

Alternatives considered:
- Auto-restore on sign-in: rejected because it can unexpectedly replace local progress.
- Always prefer local data: rejected because it defeats the purpose of account-backed recovery.

### 5. Persist sync metadata separately from the user data snapshot

The system should keep enough persisted metadata to survive restarts:
- whether a backup exists
- whether the user is signed in
- last sync timestamp
- whether a restore prompt is pending

Rationale: the app needs stable settings state and clear feedback even after process death or app restart.

Alternatives considered:
- Recomputing everything from live local data every launch: rejected because restore availability and sync status would be less reliable.

### 6. Trigger sync from important data changes, plus manual sync

Sync should happen in a pragmatic order:
- manual `Sync now`
- automatic sync after meaningful data changes when the user is signed in
- refresh on app start and whenever the account state becomes available

Rationale: this protects data without adding a heavy background sync system.

Alternatives considered:
- Only manual sync: rejected because signed-in users would not reliably get backup protection.
- Full background worker scheduling and polling: rejected because it is too heavy for the first version.

### 7. Keep cloud implementation swappable

The design should remain behind a storage abstraction so the current snapshot store can later be replaced with a real remote cloud backend without rewriting the UI or restore logic.

Rationale: this lets the foundation ship now while preserving a path to a backend-backed implementation later.

Alternatives considered:
- Hard-coding the storage implementation into settings or auth code: rejected because it would make a future cloud backend swap expensive.

## Risks / Trade-offs

- [Snapshot payload may grow over time] -> Keep the included data set intentionally small and review new fields before adding them to backup.
- [Last-write-wins can discard a newer local change if restore is chosen manually] -> Keep restore explicit, label it clearly, and avoid silent replacement.
- [Automatic sync on frequent edits may create noisy writes] -> Throttle or coalesce sync triggers in the coordinator rather than pushing that complexity into UI.
- [Authentication or service failures can block backup] -> Surface a calm error state, preserve local data, and allow retry later.
- [A local snapshot store is not a true remote cloud backend] -> Treat it as the current foundation layer behind a swappable abstraction, and move the actual remote persistence behind the same interface when the backend is ready.

## Migration Plan

1. Introduce the backup snapshot model and coordinator boundary.
2. Wire settings UI to the controller state and actions.
3. Persist backup metadata and restore prompts so state survives restarts.
4. Add restore flow for fresh installs/new devices after sign-in.
5. Add or update tests for backup, restore, guest prompts, sync timestamps, and repeated sync stability.
6. When a remote backend is ready, swap the backing store implementation without changing the UI contract or the snapshot schema.

Rollback strategy:
- Disable sync triggers and restore entry points while leaving local app data untouched.
- Keep the local persistence schema compatible so users do not lose sessions, streaks, or preferences if the backup path is turned off.

## Open Questions

- Which remote backend will host the real cloud snapshot when the foundation is connected to production storage?
- Should reminder preferences remain in backup indefinitely, or should only the subset directly tied to the focus experience be synced?
- Should restore be offered only when the local device appears empty, or also when the local data is clearly older than the cloud snapshot?
- What retry window, if any, should the coordinator use for repeated sync failures?
