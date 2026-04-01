## 1. Refactor Home Screen

- [x] 1.1 Extract `QuickPresetsSection` and `PresetChip` from `HomeScreen.kt` to `QuickPresetsSection.kt` in the `ui/screens/home/` directory.
- [x] 1.2 Update imports in `HomeScreen.kt` to reflect the new file locations.
- [x] 1.3 Verify `HomeScreen` UI and behavior remains unchanged.

## 2. Refactor Settings Screen

- [x] 2.1 Identify and extract logical sections (e.g., Theme Selector, Language Selector, Notification Toggle) from `SettingsScreen.kt` into separate files in `ui/screens/settings/`.
- [x] 2.2 Standardize the `SettingsScreen` entry point by delegating UI sections to the extracted components.
- [x] 2.3 Verify `SettingsScreen` UI and behavior remains unchanged.

## 3. Refactor Summary Screen

- [x] 3.1 Review `SummaryScreen.kt` and ensure consistent use of `SessionSummaryCard` and `SummaryRow`.
- [x] 3.2 Verify `SummaryScreen` UI and behavior remains unchanged.

## 4. Global UI Consolidation

- [x] 4.1 Identify candidates for shared UI components (e.g., specialized cards or section headers used in multiple screens).
- [x] 4.2 Move identified shared components to `ui/components/` and update all project-wide references.
- [x] 4.3 Verify that all affected screens maintain their original design and functionality.
