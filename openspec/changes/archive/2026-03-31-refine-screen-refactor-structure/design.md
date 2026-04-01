## Context

A first-pass refactor was already applied to the Sweet Focus screen architecture. It reduced some oversized screen files and extracted UI into screen folders.

However, the result is uneven. Some screens now have a good structure, while others still contain overly broad files such as `CreateSessionComponents.kt`, `StatisticsComponents.kt`, and `TimerComponents.kt`.

These files still act as mini “god files”, only shifted out of the main screen file rather than properly decomposed by responsibility.

This change focuses on refining that result into a cleaner, more consistent structural standard.

---

## Goals / Non-Goals

### Goals

- Replace generic `*Components.kt` files with responsibility-based files
- Improve naming clarity and discoverability
- Standardize structural quality across screens
- Preserve behavior and visual fidelity
- Keep the refactor practical and incremental

### Non-Goals

- UI redesign
- behavior changes
- navigation changes
- ViewModel refactoring
- business logic changes
- large-scale architectural rewrite

---

## Decisions

### 1. Generic Catch-All Component Files Are Not Acceptable

**Decision**:
Files named in a generic catch-all way (such as `*Components.kt`) should be treated as transitional only, not as final structure.

They must be replaced when they still group multiple distinct responsibilities.

**Rationale**:
A generic extracted file may reduce the size of `Screen.kt`, but it does not truly improve maintainability if it simply relocates complexity.

---

### 2. File Names Must Reflect Responsibility

**Decision**:
Extracted files must be named after the composable or responsibility they contain.

Examples:
- `SessionModeSelector.kt`
- `FocusDurationStepper.kt`
- `BreakDurationStepper.kt`
- `StatisticsHeader.kt`
- `TimerTopSection.kt`

Avoid:
- `CreateSessionComponents.kt`
- `TimerParts.kt`
- `StatisticsHelpers.kt`

**Rationale**:
Responsibility-based naming improves discoverability and reduces ambiguity.

---

### 3. Group by Cohesion, Not by File Count Alone

**Decision**:
Do not split files mechanically just to create more files.

A file may contain multiple composables only when they are tightly related and form a coherent unit.

Examples of acceptable grouping:
- a main card composable and its small private row composables
- a section composable and one or two highly local helpers

Examples of unacceptable grouping:
- unrelated UI sections for the same screen bundled into one generic file

**Rationale**:
The goal is cohesion, not fragmentation.

---

### 4. Preserve Good Existing Refactor Results

**Decision**:
Screens that already have a good structure should be left mostly untouched.

Examples of signs that a screen is already in good shape:
- descriptive file names
- clear screen orchestration file
- low ambiguity in ownership/responsibility

**Rationale**:
This avoids churn and keeps the change focused.

---

### 5. Main Screen Files Must Remain Orchestration Layers

**Decision**:
`<ScreenName>Screen.kt` must continue to act primarily as:
- state collection
- callback wiring
- high-level composition

It must not re-absorb large UI sections just because some extracted files are being reorganized.

**Rationale**:
This preserves the architectural direction established in the first refactor.

---

### 6. Flat Structure First

**Decision**:
Keep screen folders flat unless a screen accumulates enough files to justify an internal `components/` subfolder.

Use a nested subfolder only when:
- file count becomes difficult to scan
- grouping by category becomes clearly useful

This should be the exception, not the default.

**Rationale**:
Flat structure remains easier to navigate for the current project size.

---

### 7. No Logic Movement

**Decision**:
This refinement must remain purely structural.

It must NOT:
- move business logic into composables
- move ViewModel logic around
- introduce new abstractions
- alter state ownership

**Rationale**:
Keeps the change safe and focused.

---

## Target Areas

### Primary Targets

The first pass suggests the following folders should be reviewed first:

- `ui/screens/create/`
- `ui/screens/statistics/`
- `ui/screens/timer/`

These contain generic component files and are likely the main beneficiaries of this change.

### Secondary Review

Other screen folders may be lightly reviewed to ensure consistency, but should only be changed if there is clear structural value.

---

## Risks / Trade-offs

### Risk: Over-fragmentation
**Mitigation**:
Only split when responsibility boundaries are real and useful.

### Risk: Cosmetic churn without real improvement
**Mitigation**:
Every moved/extracted file must improve naming clarity, cohesion, or maintainability.

### Risk: Regressions during file movement
**Mitigation**:
Preserve behavior, keep tests updated only as needed, and verify visual parity with Pencil.

---

## Quality Criteria

This change is considered successful only if:

1. Generic `*Components.kt` files are removed or significantly reduced where they hide multiple responsibilities
2. File names clearly communicate ownership and purpose
3. Main screen files remain orchestration layers
4. No behavior or visual regressions are introduced
5. The resulting folder structure is easier to scan than before

---

## Implementation Notes

This change should be applied incrementally, prioritizing the screens with the weakest current structure first.

Recommended order:
1. Create
2. Timer
3. Statistics
4. Any remaining screens only if necessary

Pencil remains the source of truth for visual fidelity throughout the refactor.
