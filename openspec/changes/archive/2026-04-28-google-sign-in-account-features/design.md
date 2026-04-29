## Context

Sweet Focus currently uses a static `AccountState.GUEST` enum and a `GuestAccountCard` in `SettingsScreen.kt`. While it provides a "Connect account" CTA, it only triggers a placeholder dialog. There is no actual authentication logic, session persistence, or Google Sign-In integration.

The app follows a "Guest First" principle, meaning all core functionality must remain accessible without an account. Authentication is optional and additive.

## Goals / Non-Goals

**Goals:**
- Replace the static `AccountState` with a reactive auth state powered by Google Sign-In.
- Use Android **Credential Manager** for a modern, supported sign-in experience.
- Implement a dedicated `AuthCoordinator` or `AuthManager` to isolate auth side-effects from the UI.
- Update `SettingsScreen` to reflect real account data (avatar, name, email) when signed in.
- Preserve all guest data and local progress during and after sign-in/sign-out.

**Non-Goals:**
- Implement backend data synchronization in this pass (this change is strictly for the *authentication* layer).
- Add email/password or other non-Google social login methods.
- Force sign-in at any point in the user journey.

## Decisions

### 1. Introduce `AuthCoordinator` and `AuthUiState`
Following the project's "coordinator" pattern (seen in `ReminderSettingsCoordinator`), we will create an `AuthCoordinator` that manages:
- Credential Manager initialization and requests.
- Sign-in/Sign-out side effects.
- User profile persistence.

Rationale: Isolates platform-specific auth logic from Compose code and makes it easier to test.

### 2. Use Credential Manager API
We will use `androidx.credentials:credentials` and `androidx.credentials:credentials-play-services-auth`.

Rationale: It's the current Android recommendation, unifying multiple sign-in methods and replacing the deprecated `GoogleSignInClient`.

### 3. Store User Profile Locally
We will store basic user info (name, email, photo URI) in `SharedPreferences` (or similar existing local store) to maintain the "Signed In" state across restarts without re-authenticating every time.

Rationale: Provides the "persisted session" requirement with minimal overhead.

### 4. Safe Sign-Out
Sign-out will clear local user profile data but will **not** touch local progress data (sessions, study history).

Rationale: Aligns with the "Safe Sign Out" and "Do NOT unexpectedly wipe user progress" requirements.

## Risks / Trade-offs

- [Risk] Google Play Services unavailable. → Mitigation: Handle the failure gracefully in the `AuthCoordinator` and keep the user in Guest mode with an appropriate error message or state.
- [Risk] Avatar loading impact on performance/UX. → Mitigation: Use a standard placeholder while loading and ensure no blocking calls on the main thread.
- [Risk] Credential Manager complexity on older Android versions. → Mitigation: The library handles backward compatibility, but we will verify behavior on older APIs during testing.
