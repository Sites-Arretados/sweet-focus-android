## 1. Refactor Create Session Screen

- [x] 1.1 Split `CreateSessionComponents.kt` into responsibility-based files: `CreateSessionBackground.kt`, `CreateSessionHeader.kt`, `SessionCard.kt`, `SubjectInput.kt`, `ModeSelector.kt`, `StepperControl.kt`, `SessionStepper.kt`, `SessionSummaryBar.kt`, and `StopwatchTipBar.kt`.
- [x] 1.2 Update `CreateSessionScreen.kt` imports to reflect new file structure.
- [x] 1.3 Delete `CreateSessionComponents.kt`.

## 2. Refactor Timer Screen

- [x] 2.1 Split `TimerComponents.kt` into `SessionDot.kt`, `TimerButton.kt`, and `TimerFormatUtils.kt`.
- [x] 2.2 Update `TimerScreen.kt` imports to reflect new file structure.
- [x] 2.3 Delete `TimerComponents.kt`.

## 3. Refactor Statistics Screen

- [x] 3.1 Split `StatisticsComponents.kt` into `StatisticsOverview.kt` (containing `OverviewSection` and `StatCard`) and `SubjectDistributionCard.kt` (containing `SubjectDistributionCard` and `SubjectRow`).
- [x] 3.2 Update `StatisticsScreen.kt` imports to reflect new file structure.
- [x] 3.3 Delete `StatisticsComponents.kt`.

## 4. Verification

- [x] 4.1 Verify all refactored screens maintain visual parity with Pencil designs.
- [x] 4.2 Verify all refactored screens preserve original behavior and functionality.
- [x] 4.3 Run unit tests to ensure no regressions.
