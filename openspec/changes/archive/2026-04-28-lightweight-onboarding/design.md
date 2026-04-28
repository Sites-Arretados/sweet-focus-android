## Context

Sweet Focus currently launches directly into the main app flow and the Home greeting uses a static name placeholder path. There is no first-launch gate, no local onboarding completion state, and no persisted display name that can personalize the experience for guest users.

This onboarding change cuts across startup behavior, local persistence, and Home screen presentation. It needs a small but explicit design because the user experience should stay low-friction: new users should see onboarding only once, provide only a preferred name, get a brief value introduction, and then land in the normal product flow without account creation.

Relevant current constraints:
- The app is guest-first and does not have an authentication requirement at startup.
- All new copy must be localized for pt-BR, en-US, and es-ES.
- UI changes should follow the Sweet Focus design language and remain minimal rather than tutorial-heavy.
- Home greeting already supports localized name interpolation, so personalization can build on existing greeting structure instead of inventing a separate profile system.

## Goals / Non-Goals

**Goals:**
- Show onboarding only on first launch for a new install.
- Collect and persist a preferred display name locally on device.
- Persist onboarding completion locally and bypass onboarding on all later launches.
- Present product value in a short, elegant way after name entry.
- Route users into the existing app flow immediately after onboarding without sign-up or login.
- Personalize the Home greeting with the stored display name and define a clean fallback when no name exists.

**Non-Goals:**
- Add authentication, cloud sync, or profile management.
- Build a long multi-slide tutorial or educational carousel.
- Ask for gender, age, goals, notification preferences, or other optional details during onboarding.
- Rework the full app navigation structure beyond what is required to gate first launch.
- Introduce backend dependencies or remote onboarding configuration.

## Decisions

### 1. Use a two-screen onboarding flow

The onboarding should have two intentional steps:
- a name entry screen for lightweight personalization
- a brief value-introduction screen that summarizes focus sessions, timer/stopwatch, streaks, and progress tracking

Rationale:
- One screen alone would either overload the user with value messaging or make the name prompt feel abrupt.
- More than two screens would violate the low-friction goal and feel like generic onboarding.
- Two short screens preserve momentum while still making the app feel welcoming and purposeful.

Alternatives considered:
- Single combined name/value screen: rejected because it compresses too much into one interaction and weakens clarity.
- Three or more slides: rejected because it slows entry and adds onboarding bloat.

### 2. Gate first launch through local persisted onboarding state

Startup routing should check a local onboarding completion flag before deciding whether to show onboarding or the main app flow. The gate should live at the app startup/navigation layer, not inside Home itself.

Rationale:
- First-launch-only behavior is a startup concern, not a Home screen concern.
- Routing before the main flow avoids showing Home briefly and then redirecting.
- Local persistence is sufficient because onboarding is guest-first and device-scoped.

Alternatives considered:
- Trigger onboarding from Home after initial render: rejected because it creates avoidable flicker and feels less polished.
- Use only in-memory session state: rejected because onboarding must stay completed across app restarts.

### 3. Store onboarding completion and display name together in local app preferences

The app should persist:
- whether onboarding is complete
- the chosen display name

This should use a simple local preferences mechanism suitable for startup reads and lightweight user profile state.

Rationale:
- Both pieces of state are tiny, local, and user-specific to the device.
- Keeping them in the same local preferences layer simplifies read/write logic for startup and Home personalization.
- This avoids introducing a database model or account dependency for a minimal onboarding feature.

Alternatives considered:
- Room/database storage: rejected as too heavy for two simple values.
- Separate storage mechanisms for flag and name: rejected because it increases complexity without benefit.

### 4. Treat name entry as lightweight but required for onboarding completion

The flow should ask for a preferred display name or nickname and require a non-empty entry before continuing. The copy should stay neutral and friendly, with no gender collection or inferred salutation behavior.

Rationale:
- The name is the only essential input needed for meaningful personalization.
- Requiring it keeps the onboarding coherent and ensures the Home greeting has real user value immediately.
- Neutral copy avoids the need for gender-specific language decisions across supported locales.

Alternatives considered:
- Make name optional and allow skipping: rejected because it weakens the main personalization benefit.
- Ask for gender to adjust greetings: rejected because it adds friction and conflicts with the stated product direction.

### 5. Home greeting should fall back gracefully when no stored name exists

Home should use the stored display name when present. If no name is available, it should use a localized neutral fallback greeting rather than relying on a placeholder or broken interpolation.

Rationale:
- Existing installs or reset states may still reach Home without a saved name.
- A fallback keeps Home resilient even if onboarding data is missing or cleared.
- This also protects preview/test paths and any future settings reset behavior.

Alternatives considered:
- Assume onboarding always provided a name: rejected because it makes Home brittle.
- Show an empty or hardcoded placeholder name: rejected because it degrades polish.

## Risks / Trade-offs

- [Startup routing adds complexity to app launch] → Mitigation: keep onboarding state minimal and isolate the gate to startup/navigation logic.
- [Required name entry may slightly slow conversion] → Mitigation: keep the input screen calm, brief, and single-purpose with friendly localized copy.
- [Existing users may not have stored onboarding data] → Mitigation: define a Home greeting fallback and default existing users to bypass onboarding unless explicitly treated as first-launch installs.
- [Localization quality affects tone] → Mitigation: add dedicated strings for each onboarding step and fallback greeting in all supported locales rather than reusing awkward generic copy.

## Migration Plan

1. Add local onboarding/profile preference storage for completion state and display name.
2. Introduce onboarding startup gating so new installs route into onboarding and existing completed users route into the current app flow.
3. Implement the two onboarding screens and completion action.
4. Update Home greeting to use the stored name with a localized fallback when missing.
5. Validate first-launch behavior, persistence across restart, and post-onboarding navigation.

Rollback strategy:
- Revert the startup gate and onboarding preferences together, returning startup directly to the current main flow while preserving unrelated Home functionality.

## Open Questions

- None. The product direction is specific enough to proceed with a two-screen, guest-first onboarding design and local persistence.
