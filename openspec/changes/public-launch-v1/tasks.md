## 1. Release Build Readiness

- [x] 1.1 Verify production versionCode, versionName, application ID, and release signing configuration.
- [ ] 1.2 Confirm the Android App Bundle release build generates successfully without debug-only build behavior.
- [x] 1.3 Remove or gate any launch-incompatible debug flags, test hooks, or temporary development leftovers.

## 2. Final Stability Validation

- [ ] 2.1 Validate onboarding, first-session entry, and navigation into the core app flow on a release-like build.
- [ ] 2.2 Validate timer, stopwatch, and completion flows in release conditions.
- [ ] 2.3 Validate reminders, premium paywall, purchase flow, restore purchases, and entitlement state.
- [ ] 2.4 Validate sign-in, sign-out, sync, and restore-progress flows.
- [ ] 2.5 Validate pt-BR, en-US, and es-ES localization switching and layout behavior.

## 3. Observability and Analytics

- [x] 3.1 Finalize crash reporting for production-capable builds.
- [ ] 3.2 Verify launch-critical analytics events are emitted in release builds.
- [ ] 3.3 Confirm event visibility for first open, onboarding completion, session completion, and monetization conversion.

## 4. Release and Store Readiness

- [x] 4.1 Confirm package name, app name, icon, screenshots, and store metadata are final and consistent.
- [x] 4.2 Review privacy policy, billing disclosures, content rating, and subscription text compliance items.
- [x] 4.3 Prepare the staged rollout plan from internal test through small production rollout.

## 5. Launch Polish and Review Gating

- [ ] 5.1 Verify in-app review prompt timing only occurs after positive milestones if implemented.
- [ ] 5.2 Check for launch-blocking performance issues such as slow startup, jank, or obvious memory waste.
- [x] 5.3 Capture any remaining release blockers and decide whether they require fixes before rollout.

## 6. Verification

- [ ] 6.1 Run the relevant release build and test commands to verify the launch-ready state.
- [ ] 6.2 Confirm no avoidable warnings, dead feature flags, or temporary hacks remain in the production build path.
