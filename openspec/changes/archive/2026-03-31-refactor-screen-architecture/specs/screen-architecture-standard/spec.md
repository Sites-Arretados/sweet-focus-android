## ADDED Requirements

### Requirement: Screen File Decomposition
Large screen files SHALL be decomposed into smaller, focused sub-composables.
- Any composable that exceeds 100 lines of code or performs a distinct UI sub-task SHOULD be considered for extraction.
- Sub-composables SHALL be placed in separate files within the same directory as the parent screen file.

#### Scenario: Settings Screen Refactor
- **WHEN** the developer identifies a large composable like `LanguageSelector` within `SettingsScreen.kt`
- **THEN** the developer SHALL create `LanguageSelector.kt` in the `ui/screens/settings/` directory and move the composable there.

### Requirement: Standardized File Naming
All screen files and their components SHALL follow a consistent naming convention.
- The main entry point for a screen SHALL be named `<ScreenName>Screen.kt`.
- Sub-component files SHALL be named descriptively based on their function (e.g., `FocusSessionCard.kt`, `SectionHeader.kt`).

#### Scenario: New Screen Creation
- **WHEN** a developer creates a new "Profile" screen
- **THEN** the main file SHALL be named `ProfileScreen.kt` and any screen-specific sub-components SHALL be named accordingly (e.g., `ProfileAvatar.kt`).

### Requirement: Global UI Component Migration
Components that are used by more than one screen SHALL be moved to the global `ui/components/` directory.
- This promotes reusability and ensures UI consistency across the application.

#### Scenario: Shared Button Component
- **WHEN** a developer notices that a specific button style is used in both `HomeScreen` and `SettingsScreen`
- **THEN** the developer SHALL move that button's composable to `app/src/main/java/com/xiloapps/sweetfocus/ui/components/` and update all references.

### Requirement: Behavior and Design Preservation
All architectural refactoring SHALL preserve the existing UI design and application behavior.
- No functional changes or visual modifications are allowed as part of this refactor.

#### Scenario: Verifying UI After Refactor
- **WHEN** a screen's architecture has been refactored
- **THEN** the screen SHALL look and behave exactly as it did before the refactor, as verified by existing tests or manual comparison with the original design.
