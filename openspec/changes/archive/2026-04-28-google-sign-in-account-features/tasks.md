## 1. Design and Infrastructure

- [x] 1.1 Inspect the Pencil design for the Signed-In account section in Settings.
- [x] 1.2 Add the Credential Manager and Google Auth dependencies to `app/build.gradle.kts`.
- [x] 1.3 Create the `AuthUiState` and `UserProfile` data models to represent user account information.
- [x] 1.4 Implement the `AuthStore` interface and `SharedPreferences`-backed implementation to persist the `UserProfile`.

## 2. Authentication Logic

- [x] 2.1 Implement the `AuthCoordinator` to manage Google Sign-In requests using the Credential Manager.
- [x] 2.2 Wire the `AuthCoordinator` to the `AuthStore` to handle session persistence and restoration on app launch.
- [x] 2.3 Implement the sign-out logic in `AuthCoordinator`, ensuring only auth data is cleared while local progress remains.
- [x] 2.4 Handle sign-in cancellation and network errors within the `AuthCoordinator` flow.

## 3. Settings UI Implementation

- [x] 3.1 Update `AccountState` domain model and related usages to support real authentication data.
- [x] 3.2 Refactor `SettingsScreen` to use the new `AuthUiState` from the `AuthCoordinator`.
- [x] 3.3 Create the `SignedInAccountCard` component following the Pencil design (avatar, name, email, Connected status, Sign out).
- [x] 3.4 Wire the "Sign in with Google" CTA in `GuestAccountCard` and the "Sign out" action in `SignedInAccountCard` to the `AuthCoordinator`.

## 4. Localization

- [x] 4.1 Extract all auth-related strings (Sign in, Sign out, Guest status, Connected status, account saving info) to `res/values/strings.xml`.
- [x] 4.2 Localize all new auth strings in `res/values-pt-rBR/strings.xml`.
- [x] 4.3 Localize all new auth strings in `res/values-es-rES/strings.xml`.
- [x] 4.4 Ensure no hardcoded strings remain in the authentication components or `AuthCoordinator`.

## 5. Verification

- [x] 5.1 Add unit tests for `AuthCoordinator` covering successful sign-in, cancellation, and sign-out states.
- [x] 5.2 Add unit tests for `AuthStore` to verify user profile persistence and clearing.
- [x] 5.3 Add an Android instrumented test or manual verification script for `SettingsScreen` to confirm it reflects auth state changes correctly.
