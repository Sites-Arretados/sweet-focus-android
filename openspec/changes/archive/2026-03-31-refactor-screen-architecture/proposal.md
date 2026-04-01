## Why

The Sweet Focus screen architecture is accumulating structural debt as the app grows.

Symptoms already observed:
- Very large screen files (e.g., `SettingsScreen.kt` with 700+ lines)
- Screen-specific subcomponents being declared inside screen files
- Inconsistent component organization across screens
- Increasing difficulty in maintaining and evolving UI code

If not addressed now, future feature development will become slower, riskier, and harder to reason about.

---

## What Changes

This change introduces a structural refactor of the UI screen architecture, focusing on organization, clarity, and maintainability.

### 1. Component Extraction

- Move screen-specific subcomponents out of main screen files
- Place them in their respective screen folders:

```

ui/screens/<screen-name>/

```

- Each screen file should focus on orchestration, not implementation details

---

### 2. Screen-Level Organization Standard

Establish a consistent structure for all screens:

- `<ScreenName>Screen.kt` → entry point (state + layout orchestration)
- Supporting composables split into separate files within the same folder

Examples:
- `HomeScreen.kt`
- `QuickPresetsSection.kt`
- `PresetChip.kt`

---

### 3. Global UI Consolidation

- Identify components that are reused across multiple screens
- Move ONLY truly reusable components to:

```

ui/components/

```

- Do NOT prematurely promote screen-specific components to global

---

### 4. File Size Reduction

- Break down large files into smaller, focused composables
- Target: each file should have a clear, single responsibility
- Avoid “god files” like current Settings implementation

---

### 5. Design Fidelity Preservation

- All refactoring must preserve:
- existing UI behavior
- layout
- spacing
- interaction
- Pencil remains the source of truth for UI

---

## Capabilities

### New Capabilities

- `screen-architecture-standard`:
  Defines how UI screens and their components must be structured across the app.

---

### Modified Capabilities

- None (this is the first formal definition of screen architecture rules)

---

## Impact

### Affected Code

- All screen-related files under:

```

app/src/main/java/com/xiloapps/sweetfocus/ui/screens/

```

- Potentially:

```

ui/components/

```

---

### APIs / Dependencies

- No changes to external APIs
- No changes to domain or data layers
- No new dependencies introduced

---

### Systems

- Behavior must remain unchanged
- Navigation must remain unchanged
- Existing tests may require minor updates due to file restructuring

---

## Out of Scope

To prevent scope creep, this change MUST NOT:

- Introduce new features
- Redesign UI
- Change navigation behavior
- Modify business logic
- Introduce new architectural patterns (DI, MVI, etc.)
- Overengineer component abstractions
- Refactor unrelated layers (data/domain)

---

## Expected Outcome

After this change:

- Screen files are smaller, clearer, and easier to reason about
- Component organization is consistent across the app
- UI code is easier to extend safely
- Future features can be built faster with less risk of regressions
