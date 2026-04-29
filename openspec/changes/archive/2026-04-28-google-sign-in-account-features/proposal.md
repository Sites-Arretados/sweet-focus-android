## Why

Sweet Focus currently operates entirely locally with a guest-first approach. While this provides low friction, it prevents users from accessing future cloud-based features like cross-device sync or backup. This change introduces an optional Google Sign-In layer that allows users to connect an account without sacrificing the established guest-first experience.

## What Changes

- Add **Google Sign-In** integration using the modern Android **Credential Manager** API.
- Implement a dual-state **Authentication Model** (Guest and Signed In) where Guest mode remains fully functional and preserves local data.
- Update the **Settings Screen** with a new Account section following Pencil designs, showing guest status or user profile (avatar, name, email) based on auth state.
- Add **Sign-In/Sign-Out** flows triggered from Settings, ensuring sign-out safely returns the user to Guest mode without data loss.
- Ensure **Session Persistence** so users remain signed in across app restarts.
- Add localized strings for all new UI components in **pt-BR, en-US, and es-ES**.

## Capabilities

### New Capabilities
- `google-auth`: Modern Google Sign-In integration using Credential Manager, session management, and UI state coordination for Guest vs. Signed In states.

### Modified Capabilities
- `guest-first-authentication`: Update the existing guest-first strategy to accommodate an optional transition to a signed-in state while maintaining "no-login-required" for core features.

## Impact

- **UI**: `SettingsScreen` will be modified to include the account section. New account-related composables will be added.
- **Data**: Local preferences or a dedicated auth store will need to track the current authentication state and user profile.
- **Dependencies**: Addition of Google Play Services Auth and Credential Manager libraries.
- **Architecture**: Auth logic should be isolated in a dedicated manager or coordinator to avoid bloat in UI files.
