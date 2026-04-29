## ADDED Requirements

### Requirement: Sweet Focus SHALL support optional Google Sign-In
Sweet Focus SHALL allow users to connect a Google account using the Android Credential Manager API.

#### Scenario: Successful Google Sign-In
- **WHEN** the user selects "Sign in with Google" and completes the credential picker
- **THEN** the app SHALL transition to the Signed In state and display user profile info

#### Scenario: Canceled Google Sign-In
- **WHEN** the user cancels the Google Sign-In flow
- **THEN** the app SHALL remain in Guest mode and show no intrusive error messages

#### Scenario: Network error during Sign-In
- **WHEN** a network error occurs during the authentication process
- **THEN** the app SHALL display a calm, localized error message and remain in Guest mode

### Requirement: Settings SHALL display account status and actions
The Settings screen SHALL include an Account section that reflects the current authentication state (Guest vs. Signed In).

#### Scenario: Account section in Guest state
- **WHEN** the user is in Guest mode
- **THEN** Settings SHALL show a "Using Sweet Focus as a guest" message and a "Sign in with Google" button

#### Scenario: Account section in Signed In state
- **WHEN** the user is signed in
- **THEN** Settings SHALL show the user's name, email, and avatar (if available), along with a "Sign out" action

### Requirement: Sign-out SHALL be safe and non-destructive
The sign-out process SHALL return the user to Guest mode without deleting their local progress or study history.

#### Scenario: User signs out
- **WHEN** the user selects "Sign out" and confirms
- **THEN** the app SHALL clear the authentication session, return to Guest mode, and keep all local study data intact

### Requirement: Authentication session SHALL persist across app restarts
The app SHALL remember the user's authentication state (Signed In or Guest) when it is closed and reopened.

#### Scenario: App restart while signed in
- **WHEN** the user is signed in and restarts the app
- **THEN** the app SHALL automatically restore the Signed In state without requiring re-authentication

### Requirement: All auth-related UI SHALL be localized
All text within the account section, sign-in dialogs, and error messages SHALL be localized for pt-BR, en-US, and es-ES.

#### Scenario: Auth UI in pt-BR
- **WHEN** the system locale is set to pt-BR
- **THEN** all account-related text in Settings SHALL appear in Portuguese
