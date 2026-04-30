## ADDED Requirements

### Requirement: Timer progress is derived from durable runtime state
The app SHALL derive timer countdown and progress from durable runtime state such as timestamps or phase boundaries rather than using a screen-local decrementing counter as the source of truth.

#### Scenario: Timer screen is recreated while running
- **WHEN** the timer screen is recreated during an active session
- **THEN** the timer display SHALL reconstruct the correct remaining time from runtime state
- **AND** it SHALL NOT restart from the initial duration

#### Scenario: User returns after a brief navigation away
- **WHEN** the user leaves the timer screen and returns while the session is still active
- **THEN** the visible countdown SHALL match the actual session progress
- **AND** the progress ring SHALL reflect the same runtime state

### Requirement: High-frequency timer updates do not force broad recomposition
The app SHALL isolate high-frequency timer updates so that only the countdown/progress display updates on each tick. Low-frequency controls such as ambient sound selection and volume SHALL remain responsive while the timer is running.

#### Scenario: Timer is running and user adjusts ambient volume
- **WHEN** the timer is actively updating and the user drags the ambient volume slider
- **THEN** the slider interaction SHALL remain smooth
- **AND** the app SHALL NOT recompose the entire Focus screen on every tick

#### Scenario: Timer is running and user opens ambient controls
- **WHEN** the user opens the ambient sound sheet during an active session
- **THEN** the sheet SHALL respond immediately
- **AND** timer updates SHALL NOT block interaction with the control surface

### Requirement: Session completion behavior remains stable
The app SHALL preserve completion behavior for both timer and stopwatch modes while using the new runtime model.

#### Scenario: Timer mode completes
- **WHEN** a timer session reaches completion
- **THEN** the app SHALL still complete the session, trigger the expected completion flow, and preserve the correct final session state

#### Scenario: Stopwatch mode runs and stops
- **WHEN** a stopwatch session is started and later stopped
- **THEN** the elapsed time SHALL remain stable until the user stops the session
- **AND** stopping the stopwatch SHALL reset only the stopwatch session state
