## Context

The current Focus experience is split across navigation, a repository-backed active session config, and screen-local timer state. `StudySessionViewModel` already stores the active session config, but `TimerScreen` still owns the running clock, phase, and completion state with `rememberSaveable`, which makes the session vulnerable to screen recreation and lifecycle changes.

Ambient audio is handled by `SessionImmersionCoordinator` and `AndroidSessionAmbientAudioPlayer`, but the current control path restarts playback for volume updates and exposes a larger set of presets than the app needs. The result is a session flow that can feel fragile, noisy, and janky.

This change targets the core session runtime only. It does not try to build a full media stack or solve every possible background execution case in one pass.

## Goals / Non-Goals

**Goals:**
- Make an active session survive internal navigation and Focus screen re-entry.
- Move the session runtime out of composable-only state.
- Compute timer progress from durable timestamps instead of decrementing mutable UI state.
- Keep ambient volume and preset changes responsive while the timer is running.
- Reduce the ambient audio catalog to a small, pleasant set of loops.
- Make the current background behavior explicit so progress is not silently lost.

**Non-Goals:**
- Build a full foreground-service playback system in this change.
- Add a new audio engine unless the existing player abstraction proves insufficient.
- Redesign the Focus screen visuals beyond the changes needed for state splitting and clearer runtime status.
- Change the session creation flow or analytics semantics beyond what the runtime needs.

## Decisions

### 1. Introduce an app-scoped session runtime coordinator

Create a dedicated runtime owner, separate from `TimerScreen`, that holds the active session snapshot, current phase, start timestamps, and completion boundaries. The screen should observe this state, not own it.

Why:
- `rememberSaveable` is not a session store.
- A runtime coordinator survives navigation and can rehydrate the screen on return.
- Keeping session metadata and runtime clock together avoids the current split between repository state and local screen state.

Alternatives considered:
- Keep the runtime inside `StudySessionViewModel`: simpler, but still too close to the screen/navigation boundary and awkward if more than one surface needs the runtime.
- Move everything into the repository: durable, but it mixes persistence with live session orchestration.

### 2. Drive timer progress from timestamps, not decrementing counters

Store a session start time and phase boundary timestamps, then derive `remainingSeconds`, `elapsedSeconds`, and progress from `System.currentTimeMillis()` or an injected clock. Use a small ticker only to refresh the display, not as the source of truth.

Why:
- A wall-clock model is resilient to recomposition, screen recreation, and brief process interruptions.
- The screen can reconnect to the same session without resetting or “catching up” from a stale local countdown.
- The app can show the correct remaining time after returning from another tab or screen.

Alternatives considered:
- Continue decrementing a mutable second counter in Compose: easy, but fragile and the root cause of the current bug.
- Use a background coroutine as the source of truth: better than Compose-local state, but still more complex than deriving from timestamps.

### 3. Split the Focus screen into static shell and high-frequency runtime subviews

Refactor the screen so the countdown/progress display consumes the fast-changing runtime state, while the rest of the screen subscribes to slower UI state. Ambient controls should read and write through stable callbacks and avoid being rebuilt every tick.

Why:
- This isolates recomposition pressure.
- The slider should stay responsive while the timer updates.
- The composition structure becomes easier to reason about and test.

Alternatives considered:
- Keep one large screen state object: easy to pass around, but it causes broad recomposition and slider jank.
- Memoize more aggressively in the current screen: less invasive, but still leaves the state model too coupled.

### 4. Make ambient playback idempotent and volume-updatable in place

Keep the ambient audio player abstraction, but change its interaction pattern so volume updates adjust the currently playing instance instead of restarting playback for every change. Preset switches may restart, but volume drag should not.

Why:
- Restarting playback during slider movement is a likely source of lag and audible discontinuity.
- In-place volume updates are the right behavior for a live ambient loop.
- The existing `SessionImmersionController` already provides a single integration point for this behavior.

Alternatives considered:
- Replace the current player with a new media engine: possible, but not necessary if the existing player can support stable looping and live volume updates.

### 5. Curate ambient sounds to a small, high-quality set

Keep a narrow catalog with `Off` plus a few clearly distinct loops such as Rain, Forest, and Brown Noise. Remove low-quality or redundant presets from the user-facing sheet.

Why:
- Fewer, better sounds are more important than a long list of mediocre options.
- A smaller catalog simplifies the UI and reduces decision friction.
- It also limits the amount of asset work needed to make the experience sound good.

Alternatives considered:
- Keep all existing presets: provides more choice, but the current catalog already includes sounds that do not feel distinct or pleasant enough.

### 6. Do not add full background execution in this change

This change will make the session runtime survive app navigation and screen re-entry, and it will recompute progress from durable timestamps when the app returns. It will not introduce a foreground service or claim uninterrupted audio playback while the app is backgrounded.

Why:
- The main launch blocker is runtime correctness and responsiveness, not a full media-service architecture.
- A foreground service introduces notification, lifecycle, and testing complexity that should be deliberate rather than incidental.
- Explicitly scoping this avoids a “fake fix” that only works while the screen stays mounted.

User-visible behavior:
- Navigating within the app does not reset an active session.
- Returning to Focus reconnects to the existing runtime.
- If the app is backgrounded or recreated, the next visible session state is derived from persisted timestamps rather than silently starting over.
- Ambient audio is only guaranteed while the app runtime is active in the foreground scope of this change.

## Risks / Trade-offs

- [Clock drift or bad restores] -> Persist session phase timestamps and validate them against the current config before reconnecting.
- [Stale runtime after process death] -> Treat the persisted runtime snapshot as authoritative only when it matches a valid active session; otherwise fall back to idle state with an explicit stop/recover path.
- [Audio player state bugs] -> Keep audio lifecycle encapsulated behind the immersion controller and make play/stop/volume updates idempotent.
- [Broad refactor risk] -> Move runtime logic in small steps so the screen can be swapped over without breaking session completion semantics.
- [No foreground service] -> Document the foreground-only behavior now so users do not assume uninterrupted background playback.

## Migration Plan

1. Add the new runtime coordinator and persisted snapshot model.
2. Update `FocusScreen` and `TimerScreen` to observe runtime state instead of owning the countdown locally.
3. Refactor ambient playback so volume changes update the current player instance.
4. Trim the ambient sound catalog and update the picker UI.
5. Add or update tests for navigation persistence, slider responsiveness, completion, and stopwatch/timer stability.
6. Keep a rollback path by preserving the existing repository-backed active session config until the new runtime has proven stable.

## Open Questions

- Should a foreground service be added as a follow-up if launch requirements extend to background audio playback?
- Should stale active-session snapshots recover automatically on app relaunch, or should the user explicitly resume/stop them?
- Do we want to keep the removed audio assets in the project for future reuse, or delete them once the new catalog is verified?
