## MODIFIED Requirements

### Requirement: The app SHALL expose a future-ready account state model
Sweet Focus SHALL define an account state model with at least `Guest` and `SignedIn` states so UI and protected features can respond consistently.

#### Scenario: App has not established a real account session
- **WHEN** the app has not established a real account session
- **THEN** the exposed account state SHALL be `Guest`

#### Scenario: User successfully signs in
- **WHEN** a valid authentication provider establishes an account session
- **THEN** the shared account state model SHALL represent `SignedIn` and provide user profile information

### Requirement: Settings SHALL communicate guest and local-only account status
Settings SHALL include an account section that reflects the user's current authentication state.

#### Scenario: Guest opens Settings
- **WHEN** the app is in `Guest` mode and the user views Settings
- **THEN** Settings SHALL show guest/local-only account messaging and a "Sign in with Google" action

#### Scenario: Signed-in user opens Settings
- **WHEN** the app is in `SignedIn` mode and the user views Settings
- **THEN** Settings SHALL show the user's profile information and a "Sign out" action
