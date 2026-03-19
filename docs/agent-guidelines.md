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

## Design Workflow

- **Pencil MCP**: Always use the Pencil MCP tools to inspect designs before implementation.
- **Design System**: Strictly follow the Sweet Focus design system (colors, typography, spacing).
- **Reuse**: Check `ui/components/` for existing reusable components before creating new ones. Do not reinvent styles that already exist in the design.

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

---
**Note**: Always read and follow these guidelines when performing tasks in this codebase.
