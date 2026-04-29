## 1. Session and navigation stability

- [x] 1.1 Audit the core timer, stopwatch, and session-completion paths to identify invalid transitions, duplicate completion risks, and background/resume edge cases.
- [x] 1.2 Fix the session lifecycle handling so active sessions resume safely, complete exactly once, and preserve the last valid state across backgrounding.
- [x] 1.3 Audit navigation, modal, and onboarding flows for ghost state and back-stack inconsistencies introduced by interruption or early dismissal.
- [x] 1.4 Fix the navigation and transient-surface behavior so leaving a screen clears stale state and returns to the expected destination.

## 2. Localization and launch polish

- [x] 2.1 Review the supported locales for stale strings, truncation, and layout regressions in the highest-traffic screens.
- [x] 2.2 Fix the locale-switch flow so supported strings refresh cleanly without black blink or mixed-language flashes.
- [x] 2.3 Adjust any affected localized layouts so pt-BR and es-ES remain readable without clipping critical controls or labels.

## 3. Premium and cloud reliability

- [x] 3.1 Audit premium entitlement, restore purchases, sign-in, sign-out, and sync flows for inconsistent loading, retry, or cached-state behavior.
- [x] 3.2 Fix the premium and cloud/account state handling so failures remain recoverable and never strand the user on a broken screen.

## 4. Performance and regression coverage

- [x] 4.1 Identify the most expensive launch-critical screens and remove unnecessary recomposition, redundant work, or oversized composables that can cause visible lag.
- [x] 4.2 Add or update unit and instrumentation tests for the launch-critical scenarios in the spec, including session continuity, navigation cleanup, locale switching, premium gating, and cloud/account recovery.
- [x] 4.3 Run the targeted test suite and address any warnings, flaky assertions, or regressions uncovered by the launch-readiness pass.
