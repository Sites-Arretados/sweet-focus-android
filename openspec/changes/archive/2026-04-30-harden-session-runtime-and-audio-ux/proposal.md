## Why

The current session experience is fragile: active timers can reset when the user navigates around the app, ambient audio is not pleasant enough for long sessions, and timer updates appear to interfere with slider interaction and overall screen responsiveness. This change is needed to make the core focus session flow reliable, smooth, and launch-ready.

## What Changes

- Keep an active session alive across internal app navigation so it does not reset or stop when the user switches tabs or revisits the Focus screen.
- Move the active session source of truth out of composable screen lifecycle state so the runtime can reconnect cleanly when the screen reopens.
- Define and implement clear behavior for backgrounding the app, including a foreground-service-based approach if true background execution is supported in this change.
- Curate the ambient audio experience down to a small set of distinct, pleasant loops and remove or replace low-quality sounds.
- Make timer screen updates less intrusive so high-frequency timer progress does not degrade ambient volume controls or other interactive UI.
- Preserve correct session completion behavior for both timer and stopwatch modes.
- Avoid silent progress loss by making session persistence and lifecycle behavior explicit.

## Capabilities

### New Capabilities
- `session-runtime-stability`: Active sessions persist across screen and tab changes, reconnect on return, and do not silently reset or stop during normal in-app navigation.
- `ambient-audio-catalog`: The app exposes a curated, pleasant set of ambient sounds with smooth looping and an explicit Off option.
- `timer-screen-performance`: Timer progress updates are isolated so countdown rendering does not force broad recomposition or make audio controls feel janky.

### Modified Capabilities
- None

## Impact

- Session state management and lifecycle handling for focus/timer flows.
- Timer and stopwatch UI composition structure, especially the Focus screen.
- Ambient audio assets and playback behavior.
- Potential Android foreground service, notification, and background-execution support if implemented in scope.
- Tests covering navigation persistence, completion behavior, and slider responsiveness.
