## ADDED Requirements

### Requirement: Locale changes apply through the standard app locale mechanism
The app SHALL apply user-selected languages through `AppCompatDelegate.setApplicationLocales(...)` and SHALL preserve the selected locale across subsequent app launches.

#### Scenario: User selects a different language
- **WHEN** the user chooses a different language from Settings
- **THEN** the app SHALL update to the selected locale using the standard app locale API
- **AND** the newly selected locale SHALL remain active after the activity recreation completes

#### Scenario: App is launched after a prior language change
- **WHEN** the user relaunches the app after previously selecting a language
- **THEN** the app SHALL start in the previously selected locale without requiring the user to reselect it

### Requirement: Locale-triggered recreation must not introduce redundant restart behavior
The app SHALL rely on the activity recreation already triggered by the app locale framework and SHALL NOT perform an additional manual `recreate()` or equivalent restart solely to apply the same locale change.

#### Scenario: Locale change is requested
- **WHEN** the app applies a new locale
- **THEN** it SHALL use only the framework-driven recreation needed for that locale update
- **AND** it SHALL NOT trigger a second explicit recreation for the same user action

### Requirement: Locale transitions maintain a stable non-black visual background
During locale-triggered activity recreation, the app SHALL maintain a consistent application background between splash theme, post-splash theme, activity window, and the first Compose frame so the user does not see a black flash.

#### Scenario: Activity recreates for a locale change
- **WHEN** the current activity is destroyed and recreated because the app locale changed
- **THEN** the visible transition SHALL remain covered by the app's intended background colors
- **AND** the user SHALL NOT observe a black frame between the old and new localized UI

#### Scenario: First frame renders after locale change
- **WHEN** the recreated activity displays its first Compose frame after a language switch
- **THEN** that frame SHALL visually match the configured window background closely enough that no flash-like color jump is perceived
