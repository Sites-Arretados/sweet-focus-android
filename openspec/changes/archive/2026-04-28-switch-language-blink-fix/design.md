## Context

The app changes language through `AppCompatDelegate.setApplicationLocales(...)` from the Settings flow. That API persists the selected locale and triggers the normal activity recreation path, which is the correct Android mechanism for applying a new configuration.

The current implementation already avoids manual `recreate()` calls, but `MainActivity` is launched with `Theme.SweetFocus.Splash` from the manifest and conditionally skips `installSplashScreen()` on recreated instances. On a locale switch, the old activity is destroyed and a new one is created before Compose renders its first frame. During that window/theme handoff, the app can briefly expose the platform default black buffer instead of the app background, producing the visible blink.

Relevant current behavior:
- `MainActivity` uses the splash theme in the manifest for every launch path.
- `installSplashScreen()` is only called when `savedInstanceState == null`, and recreated instances manually call `setTheme(Theme.SweetFocus)`.
- Window background is also assigned imperatively in `onCreate`, which means stable visual coverage depends on activity startup timing instead of only on theme resources.
- Compose content renders a light background, but only after `setContent` completes, so it cannot cover gaps earlier in recreation.

## Goals / Non-Goals

**Goals:**
- Keep locale switching on the normal `AppCompatDelegate.setApplicationLocales(...)` path.
- Preserve persisted language selection across app restarts.
- Eliminate the visible black flash during locale-triggered activity recreation.
- Make splash, activity window, and first Compose frame present the same stable background color.
- Avoid introducing special-case UX that behaves differently from standard Android locale changes.

**Non-Goals:**
- Redesign the language selector dialog or settings screen.
- Add fake loading screens, overlays, or artificial delays.
- Remove multilingual support or replace the AppCompat locale API.
- Rework unrelated app theme architecture beyond what is required for stable recreation.

## Decisions

### 1. Treat locale switching as a normal activity recreation, and do not add manual recreation logic

The app should continue to use `AppCompatDelegate.setApplicationLocales(...)` as the single trigger for applying a new locale. AppCompat already persists locales through `autoStoreLocales` metadata and recreates the activity as needed.

Rationale:
- This keeps behavior aligned with platform expectations and avoids duplicate recreation paths.
- Additional `recreate()` calls or custom restart logic would increase the chance of double teardown and more visible flicker.

Alternatives considered:
- Manually calling `recreate()` after setting locales: rejected because it risks redundant recreation and does not address the visual gap.
- Custom process/app restart: rejected because it is heavier than needed and degrades normal Android UX.

### 2. Make the splash/theme handoff deterministic for both cold start and recreated activity instances

`MainActivity` should install the SplashScreen API unconditionally before `super.onCreate(...)`, and the activity should rely on `postSplashScreenTheme` to transition into `Theme.SweetFocus` instead of manually branching on `savedInstanceState`.

Rationale:
- The manifest always launches `MainActivity` with the splash theme, including after locale-triggered recreation.
- A single startup path removes the recreated-instance branch where theme assignment depends on runtime timing.
- Using the SplashScreen contract as intended keeps the platform responsible for swapping from splash theme to the post-splash theme consistently.

Alternatives considered:
- Keeping the conditional branch and only tuning window background values: rejected because the startup path remains inconsistent.
- Removing the splash theme from the activity entirely: rejected because it would change cold-start behavior instead of fixing the recreation handoff.

### 3. Move visual stability responsibility into theme resources, not only `onCreate`

The base theme and splash theme should share the same effective window background and system bar appearance so the window remains visually identical while the activity is recreated. Imperative window background assignment in `onCreate` can remain as a defensive reinforcement, but the primary guarantee should come from resources that exist before code executes.

Rationale:
- Theme resources apply before the first activity frame, while `onCreate` code runs after process and window setup has already begun.
- Matching splash and post-splash backgrounds prevents a flash even when Compose has not rendered yet.
- This keeps the fix robust across startup timing differences and device performance tiers.

Alternatives considered:
- Relying only on `window.setBackgroundDrawableResource(...)`: rejected because it is too late to cover the earliest frame during recreation.
- Adding an overlay/scrim while language changes: rejected because it masks the symptom instead of fixing the root cause.

### 4. Keep the first Compose frame visually aligned with the window background

The root Compose surface should continue to fill the entire screen with the same light background family used by the activity theme so that once `setContent` runs there is no color jump between window background, splash exit, and UI content.

Rationale:
- Even after fixing the early recreation gap, mismatched root colors would still produce a visible flash-like transition.
- Compose should be the continuation of the activity theme, not a visually distinct first frame.

Alternatives considered:
- Using a different content background and accepting a visible transition: rejected because the reported issue is specifically about polish during the locale update.

## Risks / Trade-offs

- [Splash screen behavior changes on recreation] -> Mitigation: keep the splash background identical to the main window background so even if the platform briefly reapplies splash mechanics, the user sees a seamless transition rather than a flash.
- [Theme-only fixes miss a second source of flicker] -> Mitigation: verify both the window theme path and the first Compose frame on a real locale change flow after implementation.
- [Device-specific startup timing differences] -> Mitigation: rely on resource-defined backgrounds and the standard SplashScreen API contract rather than timing-sensitive code branches.

## Migration Plan

1. Remove the recreated-instance special case in `MainActivity` and install splash handling through a single unconditional startup path.
2. Confirm the splash theme, post-splash theme, and root Compose background all resolve to the same intended surface color.
3. Validate that locale changes still persist correctly and that no manual recreation behavior remains.
4. Test language switching on device/emulator to confirm the black frame is gone and the transition remains native.

Rollback strategy:
- Revert the activity/theme startup changes together as a single unit if locale application regresses, restoring the previous startup path while preserving the proposal/spec artifacts for a revised fix.

## Open Questions

- None at design time. The remaining work is implementation validation on real locale switches to confirm the theme handoff diagnosis removes the blink.
