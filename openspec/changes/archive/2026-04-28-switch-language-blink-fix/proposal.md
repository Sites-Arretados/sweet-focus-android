## Why

Changing the app language currently triggers a visible black flash, which makes a normal locale update feel broken and low quality. This needs to be corrected now because language switching is a core settings action and the transition should match standard Android behavior without visual instability.

## What Changes

- Investigate and fix the root cause of the black blink that appears during app language changes.
- Define expected behavior for locale switching so the selected language persists and the activity transition remains visually stable.
- Align locale-switch handling across activity recreation, theme backgrounds, splash-to-main theme handoff, and Compose rendering so the update feels native instead of disruptive.
- Preserve the existing multilingual feature set and settings flow while removing unnecessary recreation or theme gaps that cause the flash.

## Capabilities

### New Capabilities
- `language-switch-stability`: Defines the required behavior for applying a new app language without a visible black flash during the configuration update.

### Modified Capabilities

## Impact

- Affected code will likely include locale switching in Settings, app/activity lifecycle handling, AppCompat locale application, and Android themes used during splash and main content rendering.
- This change may touch Compose activity startup behavior, theme resources, and configuration-change flow, but should not require API removals or changes to the language selector UX.
