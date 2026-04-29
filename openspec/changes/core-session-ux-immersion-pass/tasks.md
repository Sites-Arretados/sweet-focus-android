## 1. Session state and transition model

- [x] 1.1 Add a small session-immersion preference store for auto-advance, transition sound, vibration, ambient preset, and ambient volume.
- [x] 1.2 Update the timer/session flow to support confirm-first phase transitions by default while preserving an auto-advance path.
- [x] 1.3 Keep the active session state clear across pause/resume, phase completion, and app backgrounding without changing the reliable countdown core.

## 2. Ambient audio and completion feedback

- [x] 2.1 Add a lightweight ambient audio controller backed by bundled looped assets and scoped to the active session lifecycle.
- [x] 2.2 Wire ambient playback to start, stop, and release cleanly when the session changes, completes, or the user exits.
- [x] 2.3 Add subtle phase-end and session-completion feedback using the existing Android/UI primitives and optional vibration/sound toggles.

## 3. Session UI and settings

- [x] 3.1 Refresh the active session screen to present phase, remaining time, cycle progress, and controls in a calmer, more premium hierarchy.
- [x] 3.2 Add the session immersion settings surface for transition behavior and audio defaults without bloating the general settings screen.
- [x] 3.3 Add and localize all new strings for pt-BR, en-US, and es-ES, keeping the new copy readable on smaller screens.

## 4. Regression coverage and verification

- [x] 4.1 Add or update unit tests for transition selection, preference persistence, and timer completion behavior.
- [x] 4.2 Add or update instrumentation tests for confirm-first prompts, auto-advance, audio lifecycle handling, and session-completion states.
- [x] 4.3 Run the targeted test suite and fix any warnings, flaky assertions, or regressions uncovered by the immersion pass.
