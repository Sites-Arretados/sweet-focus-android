# Public Launch Blockers

## External Inputs Still Required

- A real release keystore and matching `keystore.properties` values for production signing.
- A real Google Sign-In server client ID for authenticated account flows.

## Environment-Limited Verification

- Release assemble verification is currently constrained by the sandboxed Gradle cache environment.
- Emulator-based verification is available, but full release-bundle validation should be rerun in a non-sandboxed environment with the final signing inputs.

## Decision

- Do not ship a public release until the release signing inputs are provided and the release bundle has been validated in a clean environment.

