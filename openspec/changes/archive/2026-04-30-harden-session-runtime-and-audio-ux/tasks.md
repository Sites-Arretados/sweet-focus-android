## 1. Session Runtime Foundation

- [x] 1.1 Add a shared session runtime owner that persists the active session config plus timestamp-based phase state outside `TimerScreen` lifecycle state.
- [x] 1.2 Update `StudySessionViewModel` and/or the repository boundary so Focus can reconnect to the same active runtime after navigation without recreating the session.
- [x] 1.3 Define the explicit non-foreground-service background behavior and ensure returning to the app reconstructs the visible session state instead of silently resetting it.

## 2. Focus Screen and Timer Refactor

- [x] 2.1 Refactor `FocusScreen` into a stable shell plus a runtime-driven timer/progress subtree so the high-frequency countdown state is isolated.
- [x] 2.2 Replace the local decrementing timer loop in `TimerScreen` with derived remaining-time and progress calculations based on durable runtime timestamps.
- [x] 2.3 Preserve existing completion, stop, and stopwatch behavior while reconnecting the screen to the shared runtime state.
- [x] 2.4 Add a clear leave-active-session confirmation path wherever internal navigation would otherwise stop or lose the session.

## 3. Ambient Audio Cleanup

- [x] 3.1 Reduce `AmbientSoundPreset` and the ambient picker UI to the curated set required by the new spec, including Off, Rain, Forest, and Brown Noise.
- [x] 3.2 Update `SessionAmbientSoundSheet` and related labels/resources so removed presets are no longer shown in the session UX.
- [x] 3.3 Make `AndroidSessionAmbientAudioPlayer` support smooth in-place volume updates without restarting playback on every slider movement.
- [x] 3.4 Replace or remove low-quality ambient assets so the remaining loops are distinct and pleasant for long sessions.

## 4. Verification and Cleanup

- [x] 4.1 Add or update behavior-focused tests for active-session persistence across navigation, Focus screen re-entry, and session completion.
- [x] 4.2 Add or update tests for ambient volume responsiveness while the timer is running and for the curated ambient catalog.
- [x] 4.3 Add or update stopwatch-mode coverage to confirm timer and stopwatch modes remain stable under the new runtime model.
- [x] 4.4 Clean up any warnings, unused imports, and dead code introduced by the refactor before finishing the change.
