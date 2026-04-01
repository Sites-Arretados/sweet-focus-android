## MODIFIED Requirements

### Requirement: Screen File Decomposition
Large screen files SHALL be decomposed into smaller, focused sub-composables.
- Any composable that exceeds 100 lines of code or performs a distinct UI sub-task SHOULD be considered for extraction.
- Sub-composables SHALL be placed in separate files within the same directory as the parent screen file.
- **Generic catch-all files (e.g., `*Components.kt`, `*Parts.kt`) SHALL NOT be used for grouping extracted components unless they are extremely tightly related and form a single cohesive unit.**

#### Scenario: Settings Screen Refactor
- **WHEN** the developer identifies a large composable like `LanguageSelector` within `SettingsScreen.kt`
- **THEN** the developer SHALL create `LanguageSelector.kt` in the `ui/screens/settings/` directory and move the composable there.

#### Scenario: Avoiding Generic Component Files
- **WHEN** a developer extracts multiple unrelated UI sections from a screen (e.g., a header, a list, and a footer)
- **THEN** they SHALL create separate files for each (e.g., `ScreenHeader.kt`, `ScreenList.kt`, `ScreenFooter.kt`) instead of a single `ScreenComponents.kt`.

### Requirement: Standardized File Naming
All screen files and their components SHALL follow a consistent naming convention.
- The main entry point for a screen SHALL be named `<ScreenName>Screen.kt`.
- Sub-component files SHALL be named descriptively based on their function (e.g., `FocusSessionCard.kt`, `SectionHeader.kt`).
- **Names like `Components`, `Parts`, `Helpers`, or `Utils` SHALL be avoided in screen-specific UI file names if they hide multiple distinct responsibilities.**

#### Scenario: New Screen Creation
- **WHEN** a developer creates a new "Profile" screen
- **THEN** the main file SHALL be named `ProfileScreen.kt` and any screen-specific sub-components SHALL be named accordingly (e.g., `ProfileAvatar.kt`).

#### Scenario: Descriptive Naming for Extracted UI
- **WHEN** a developer extracts a session mode selector from `CreateSessionScreen.kt`
- **THEN** they SHALL name the new file `SessionModeSelector.kt` instead of `CreateSessionComponents.kt`.
