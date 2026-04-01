## Why

The initial screen architecture refactor improved some parts of the Sweet Focus UI structure, but the result is still inconsistent across screens.

While some screens now have a clearer file layout, others still rely on overly generic files such as `CreateSessionComponents.kt`, `StatisticsComponents.kt`, and `TimerComponents.kt`. This keeps too much responsibility grouped together and weakens the intended benefits of the refactor.

The project now needs a second refinement pass to make the refactor more intentional, consistent, and maintainable.

---

## What Changes

This change refines the previous screen refactor by improving the structure and naming of extracted screen components.

### 1. Eliminate Generic `*Components.kt` Files

- Replace generic files like:
    - `CreateSessionComponents.kt`
    - `StatisticsComponents.kt`
    - `TimerComponents.kt`

- Split them into smaller, responsibility-based files with descriptive names

Examples:
- `SessionModeSelector.kt`
- `DurationStepper.kt`
- `StatisticsSummaryCard.kt`
- `TimerHeader.kt`

---

### 2. Improve Naming Clarity

- Ensure extracted files are named after their actual responsibility
- Avoid catch-all names like `Components`, `Parts`, or `Helpers` when they hide structure

---

### 3. Standardize Refactor Quality Across Screens

- Bring all screens to the same structural standard
- Preserve screens that were already refactored well
- Improve only the screens whose structure is still too coarse or generic

---

### 4. Preserve Existing Behavior and UI

- No visual redesign
- No behavior changes
- No navigation changes
- No business logic changes

This is a structural refinement only

---

## Capabilities

### Modified Capabilities

- `screen-architecture-standard`:
  Refines the previous screen organization standard by clarifying that generic catch-all component files are not acceptable when they hide multiple distinct responsibilities.

---

## Impact

### Affected Code

Primarily screen folders that still contain generic extracted files, including but not limited to:

- `ui/screens/create/`
- `ui/screens/statistics/`
- `ui/screens/timer/`

Potentially other screens if similar structural issues are found.

---

### APIs / Dependencies

- No changes to external APIs
- No new dependencies
- No domain/data layer changes

---

### Systems

- UI behavior must remain unchanged
- Existing tests may need minor updates due to file movement only

---

## Out of Scope

This change MUST NOT:

- introduce new features
- redesign UI
- change ViewModel behavior
- modify data/domain architecture
- create excessive file fragmentation
- refactor screens that are already in good structural shape without clear reason

---

## Expected Outcome

After this change:

- extracted screen files are responsibility-based instead of generic
- screen folder structure is more intentional and consistent
- the UI layer is easier to navigate and reason about
- future refactors and feature work can build on a cleaner foundation
