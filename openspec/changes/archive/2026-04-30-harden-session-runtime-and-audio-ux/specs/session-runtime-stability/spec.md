## ADDED Requirements

### Requirement: Active session survives in-app navigation
The app SHALL keep an active session alive when the user switches tabs, navigates to another screen, or returns to Focus within the same app session. The active session SHALL remain the single source of truth for the runtime state.

#### Scenario: User switches away and returns within the app
- **WHEN** the user leaves the Focus screen for another in-app destination and then returns
- **THEN** the app SHALL restore the existing active session
- **AND** the timer SHALL continue from the correct remaining time without restarting

#### Scenario: Focus screen is recreated
- **WHEN** the Focus screen is recreated because of navigation or configuration changes
- **THEN** the active session SHALL be restored from shared runtime state
- **AND** the session SHALL NOT reset to its initial values

### Requirement: Session runtime state is owned outside composable lifecycle
The app SHALL store the running session state outside the Focus screen composable lifecycle so the runtime can reconnect after the screen is disposed and recreated. The runtime state SHALL include the active configuration and the current phase timing needed to resume correctly.

#### Scenario: Focus screen is disposed
- **WHEN** the Focus composable leaves composition
- **THEN** the active session SHALL remain available in shared runtime state
- **AND** re-entering the screen SHALL reconnect to the same session

#### Scenario: App returns after navigation
- **WHEN** the user navigates back to Focus after using other app screens
- **THEN** the screen SHALL observe the existing runtime snapshot
- **AND** it SHALL NOT create a new session automatically

### Requirement: Background behavior is explicit and does not silently lose progress
If the app does not implement true background execution in this change, the app SHALL clearly preserve or restore the visible session state on return and SHALL NOT silently discard progress. If true background execution is added, it SHALL use standard Android foreground-service patterns with a user-visible notification.

#### Scenario: App is backgrounded without foreground service support
- **WHEN** the user backgrounds the app and later returns
- **THEN** the app SHALL present the current session according to persisted runtime state
- **AND** it SHALL NOT silently reset the session to idle

#### Scenario: Foreground service support is implemented
- **WHEN** true background execution is supported in a later implementation of this capability
- **THEN** it SHALL use a foreground service with a user-visible notification
- **AND** the notification SHALL indicate that a session is running
