## Context

The Sweet Focus Android app uses Jetpack Compose for its UI. As the number of screens and their complexity have increased, some screen files (like `SettingsScreen.kt`) have grown excessively large, containing many internal sub-composables.

This monolithic approach reduces readability, increases cognitive load, and makes UI evolution slower and riskier.

---

## Goals / Non-Goals

### Goals

- **Decomposition**: Break down large screen files into smaller, focused composables
- **Organization**: Co-locate screen-specific components with their parent screen
- **Reusability**: Extract only truly reusable components to a shared location
- **Standardization**: Define a consistent structure for all screens

---

### Non-Goals

- UI redesign
- Behavior changes
- Navigation changes
- Business logic refactoring
- ViewModel changes
- Introduction of new frameworks or architectural patterns

---

## Decisions

### 1. Screen Responsibility Definition

**Decision**:
Each `<ScreenName>Screen.kt` must act as an orchestration layer only.

It should:
- collect and observe state (ViewModel)
- handle navigation callbacks
- compose high-level layout sections

It must NOT:
- contain large UI implementations
- define many internal subcomponents
- contain business logic

**Rationale**:
Prevents screen files from becoming monolithic and enforces separation of concerns.

---

### 2. Screen-Specific Component Extraction

**Decision**:
Sub-composables used only within a single screen must be extracted into separate files inside:

```

ui/screens/<screen-name>/

```

**Guidelines**:
- Extract when:
    - composable has meaningful structure or complexity
    - improves readability of the screen
- Do NOT extract:
    - trivial one-liners
    - extremely small UI elements with no reuse or structure

**Rationale**:
Balances readability with avoiding over-fragmentation.

---

### 3. Standardized File Naming

**Decision**:
- Main entry: `<ScreenName>Screen.kt`
- Supporting files: descriptive names based on responsibility

Examples:
- `QuickPresetsSection.kt`
- `SessionStepper.kt`
- `LanguageSelector.kt`

**Rationale**:
Improves discoverability and clarity.

---

### 4. Shared UI Consolidation

**Decision**:
Components should be moved to `ui/components/` ONLY if:

- used in 2+ screens OR
- clearly intended as a reusable design-system component

**Do NOT promote prematurely.**

**Rationale**:
Avoids polluting the global component space and keeps ownership clear.

---

### 5. File Structure Simplicity

**Decision**:
Keep a flat structure within each screen directory.

Only introduce a nested `components/` folder if:
- the number of files becomes large (e.g., > 10)
- grouping becomes necessary

**Rationale**:
Avoids premature complexity.

---

### 6. No Logic Movement

**Decision**:
This refactor MUST NOT:
- move logic between layers
- introduce new abstractions
- modify ViewModel responsibilities

Only UI structure may change.

**Rationale**:
Keeps the refactor safe and focused.

---

## Risks / Trade-offs

### Risk: Over-fragmentation of files
**Mitigation**:
Follow extraction guidelines strictly (no trivial components extracted).

---

### Risk: UI regressions
**Mitigation**:
- verify with existing tests
- ensure visual parity with Pencil

---

### Risk: Inconsistent application across screens
**Mitigation**:
Apply the same rules uniformly across all screens.
