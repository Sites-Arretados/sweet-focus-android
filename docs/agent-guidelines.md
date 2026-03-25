# Sweet Focus Agent Guidelines

This document defines the project rules and standards for AI agents working on the Sweet Focus Android project.

## Architecture & UI Structure

- **Global Reusable Components**: Store in `ui/components/`. These are components used across multiple screens (e.g., `PrimaryButton`, `ProgressRing`).
- **Screens**: Each screen should have its own package in `ui/screens/<screen-name>/` (e.g., `ui/screens/home/`, `ui/screens/timer/`).
- **Screen-Specific Composables**: Store within the same package as the screen.
- **File Organization**:
    - Avoid putting many screen-specific subcomponents in a single file.
    - Keep small, tightly-coupled composables as `private` inside the main screen file.
    - Extract larger or distinct screen-specific composables into separate files within the screen package (e.g., `ui/screens/home/FocusSessionCard.kt`).

## Design Implementation Rules (Pencil MCP)

### 1. General Principle

All UI must be based on official Pencil designs. **Do not invent UI in code.** 
Always inspect designs using the Pencil MCP before implementing or modifying UI.

### 2. Screens (Full Pages)

For full screens (Home, Timer, Create Session, etc):
- Follow the Pencil design as closely as possible.
- Match:
  - layout structure
  - spacing and padding
  - typography
  - colors
  - component hierarchy
- Avoid deviations unless strictly necessary for technical reasons.

### 3. Android Transient Surfaces

For dialogs, modals, bottom sheets, snackbars, and other transient UI:
- Follow the Pencil design language:
  - visual style
  - tone
  - spacing
  - typography
  - hierarchy
- **BUT adapt to Android and Jetpack Compose constraints**:
  - proper sizing for small screens
  - accessibility
  - expected Android interaction patterns
  - safe touch targets
  - platform-consistent behavior
- Do not force web-style or oversized modal layouts into Android dialogs.

### 4. Non-Negotiable Rules

- **Do NOT invent UI** that is not present in Pencil.
- **Do NOT ignore Pencil designs.**
- **Do NOT blindly replicate designs** that break Android usability.
- Always balance:
  - design fidelity
  - platform correctness

### 5. Implementation Workflow

For any new UI or UI change:
1. Check if a Pencil design exists.
2. Inspect it using Pencil MCP.
3. Implement UI in Compose based on it.
4. Adapt only when required by Android constraints.
5. Keep consistency with existing components.

### 6. Component Reuse

- Reuse global components when possible.
- Create local components under the correct screen when needed.
- Avoid duplication and avoid overengineering.

## Testing

- **Focus**: Tests should be simple, reliable, and behavior-focused.
- **Avoid Visual Testing**: Do NOT test visual styling details like exact colors, padding, corner radius, spacing, shadows, or pixel-perfect layout.
- **What to Test**:
    - Component rendering (presence of nodes).
    - Key text content.
    - Click behavior and interactions.
    - Navigation triggers.
- **Preparation**: Before adding new tests, inspect `app/src/androidTest/` to see what is already covered.

## Refactoring

- **Behavior Preservation**: Structural refactors must not change the app's behavior or visuals.
- **Organization**: Keep imports and packages clean and organized.
- **Minimalism**: Prefer small, surgical changes over large, sweeping updates.

## Code Cleanliness & Warnings

### 1. Zero-Warning Policy (Important)

All code must be free of avoidable warnings. These must be resolved before considering a task complete. This includes (but is not limited to):
- Unused imports
- Variables assigned but never read
- Unused parameters
- Dead code

### 2. Unused Imports

- Do not leave unused imports in the code.
- Always remove imports that are not used.
- Prefer automatic cleanup tools when available.

### 3. Assigned but Never Read

- Do not keep variables that are assigned but never used.
- If a value is not needed, remove it.
- If it is intended for future use, do NOT leave it commented or unused — implement it properly or remove it.

### 4. Unused Parameters

- Remove unused parameters when possible.
- If required by interface or override, use `_` naming or explicit suppression with a short justification.

### 5. Dead Code

- Remove:
  - Commented-out code blocks
  - Unused functions
  - Legacy logic not used anymore
- Do not keep "just in case" code.

### 6. Agent Responsibility

When modifying any file, the agent must:
1. Clean up unused imports.
2. Remove unused variables.
3. Ensure no new warnings are introduced.
4. Prefer leaving the file cleaner than before.

### 7. Exceptions

Warnings may only be ignored if required by framework constraints or interface compatibility. In such cases, add a short and clear justification comment.

### 8. Definition of Done Update

A task is **NOT** complete if:
- There are avoidable compiler or IDE warnings.
- The code introduces unnecessary clutter.

## Multilingual / Localization Rules

### General Rule
All new user-facing text must be localization-ready from the start.

### Required Rules
- **Do NOT hardcode user-visible strings** in Kotlin/Compose UI.
- **Always use Android string resources** (`strings.xml`).
- **Use semantic resource keys** (e.g., `settings_language_title` instead of `text1`).
- **Use format arguments** (e.g., `%1$s`) instead of string concatenation in code.
- **Use plurals** (`<plurals>`) where grammatically necessary (e.g., minute vs minutes).
- **Any new feature must update all supported locales**:
  - pt-BR (Portuguese - Brazil)
  - en-US (English - US)
  - es-ES (Spanish - Spain)
- If a translation is temporarily missing during development, clearly mark it and resolve it before considering the task complete.
- Snackbar, dialogs, empty states, and error messages must also be localized.

### Definition of Done Update
A task is **NOT** complete if:
- New hardcoded UI strings were introduced.
- Translations were only added for one language.
- Plural-sensitive text was implemented incorrectly.
- The code ignores current localization structure.

---
**Note**: Always read and follow these guidelines when performing tasks in this codebase.
