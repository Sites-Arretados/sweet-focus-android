## Why

Sweet Focus has enough product breadth for a public launch, but the current experience still needs a stability pass to reduce crash risk, flow breakage, localization regressions, and other issues that would hurt trust or retention. This change focuses on the highest-impact quality gaps now, before they reach public users.

## What Changes

- Harden the core session flow so timer and stopwatch states survive backgrounding, resume cleanly, and complete sessions consistently.
- Fix navigation and modal edge cases that can leave ghost states, broken back stacks, or inconsistent onboarding behavior.
- Stabilize locale switching and localized layouts so pt-BR, en-US, and es-ES remain visually consistent without stale text or black blink regressions.
- Verify premium, restore purchases, cloud sync, and account flows for edge cases that can block access or produce misleading states.
- Reduce launch-risk performance issues by targeting unnecessary recompositions, slow screens, and oversized composables in the main user journeys.
- Expand and tighten tests around critical flows so the most important stability regressions are caught earlier.

## Capabilities

### New Capabilities
- `launch-readiness-stability-pass`: launch hardening requirements for session flow reliability, navigation correctness, localization stability, premium and cloud flow resilience, performance sanity, and critical-flow test coverage.

### Modified Capabilities
- None.

## Impact

This change may affect timer/session state handling, navigation routing, onboarding entry points, locale-change behavior, premium subscription screens and controllers, cloud sync/account screens, and the related unit and instrumentation tests. It is expected to touch both shared infrastructure and screen-specific UI, but the goal is to keep the fixes surgical and aligned with the existing architecture.
