## Context

Sweet Focus already has a stable core timer/session flow, but the active-session experience is still mostly utilitarian. The timer screen, session completion path, and settings area need to feel calmer and more premium without changing the reliability of the existing countdown logic.

This change touches multiple parts of the app:
- the timer/session screen and its transition states
- settings/preferences for session behavior and audio defaults
- localized strings for prompts and labels
- launch-critical tests for transition and completion behavior

The main constraint is preserving the current timer model and avoiding a large media framework or a new state-management layer.

## Goals / Non-Goals

**Goals:**
- Make active sessions feel more intentional through clearer phase presentation and smoother transitions.
- Ship confirm-first phase changes by default, with an optional auto-advance preference.
- Add simple ambient audio presets with on/off, preset selection, and practical volume control.
- Improve completion feedback and session-end polish without introducing gimmicks.
- Keep all user-facing text localized and keep the architecture small and maintainable.

**Non-Goals:**
- Do not redesign the whole timer engine or replace the existing session lifecycle.
- Do not add a music catalog, streaming backend, or advanced audio mixing.
- Do not add a pre-session start ritual in this pass.
- Do not introduce a new dependency unless the existing Android APIs are insufficient.

## Decisions

1. **Use confirm-first phase transitions by default**
   - When a focus phase ends, show a lightweight prompt such as "Focus complete. Start break?"
   - When a break phase ends, show a similar prompt for the next focus block.
   - Keep auto-advance as an explicit opt-in setting.
   - Alternatives considered:
     - Auto-first default. Rejected because it reduces user control and makes the session feel more mechanical.
     - Manual-only without an auto-advance option. Rejected because some users will want uninterrupted flow.

2. **Store session immersion preferences locally with the existing preferences approach**
   - Add a small session-immersion preference store alongside the existing shared-preference-backed settings.
   - Keep the data model flat and local: auto-advance flag, transition sound flag, vibration flag, ambient sound preset, and ambient volume.
   - Alternatives considered:
     - DataStore. Rejected for this pass because the rest of the app already uses shared preferences and the migration cost is not justified.
     - ViewModel-only state. Rejected because these are persistent user preferences.

3. **Implement ambient audio as local looped assets with a small playback controller**
   - Use packaged audio assets and a thin controller to start, loop, adjust volume, and stop playback.
   - Keep the controller scoped to the active timer session so playback is released when the user leaves the session or the session ends.
   - Alternatives considered:
     - ExoPlayer. Rejected for this pass because the feature is simple looped playback and does not need a heavier dependency.
     - SoundPool only. Rejected as the primary solution because it is better suited to short effects than longer ambient loops.

4. **Use subtle transition feedback instead of always-on motion or heavy audio**
   - Phase-end feedback should be calm and lightweight: a short transition cue, optional vibration, and a small visual state change.
   - Completion feedback should be concise and satisfying, but not a celebratory animation sequence.
   - Alternatives considered:
     - Large animation choreography. Rejected because it would make the timer feel busier and less focused.
     - No feedback beyond text changes. Rejected because it leaves phase changes feeling abrupt.

5. **Keep the UI change localized to the session screen and nearby settings**
   - Improve the timer screen hierarchy, phase labels, and controls without splitting the app into a new session subsystem.
   - Add only the settings needed to support this pass so Settings does not become bloated.
   - Alternatives considered:
     - New dedicated immersion screen. Rejected because it would fragment the core session flow.
     - Broad settings expansion. Rejected because it would add too much surface area for one feature pass.

## Risks / Trade-offs

- [Ambient audio resources increase app size] → Use a small set of bundled presets and keep them reusable across sessions.
- [Local playback can conflict with navigation/backgrounding] → Scope the controller to the active session lifecycle and release resources on exit.
- [Confirm prompts can slow users down] → Keep prompts lightweight, visually compact, and paired with an opt-in auto-advance setting.
- [More settings can make the app feel busy] → Group immersion options into one focused section and avoid exposing unnecessary knobs.
- [Session completion timing can become flaky] → Keep the existing timer completion logic as the source of truth and layer UI/audio feedback on top of it.
