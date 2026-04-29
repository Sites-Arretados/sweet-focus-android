## Context

Sweet Focus already has the product capabilities needed for a public launch: onboarding, sessions, retention systems, premium monetization, analytics, and store-listing assets. The remaining work is launch hardening. That means validating the production build path, checking critical flows under release conditions, ensuring monitoring is in place, and removing any launch blockers that would harm trust or reviews.

The change spans build configuration, QA, observability, and release readiness. It should not introduce new product features or large UI redesigns.

## Goals / Non-Goals

**Goals:**
- Produce a production-ready release build path, including bundle output and signing readiness.
- Validate core product flows in a launch-like state.
- Confirm analytics and crash visibility in production builds.
- Establish a staged rollout plan suitable for a new public release.
- Finalize launch readiness for the Play Store submission checklist.
- Add review prompt timing only if it can be done without introducing spam or user friction.

**Non-Goals:**
- Redesigning core user flows.
- Adding major new product capabilities.
- Building a new analytics backend or crash reporting stack from scratch.
- Delaying release for minor cosmetic issues that do not affect trust, stability, or conversion.

## Decisions

- Use the existing app architecture and release pipeline, and harden it rather than replacing it.
  - Rationale: the app already ships stable product behavior; launch work should reduce risk, not increase change surface.
  - Alternatives considered: rewrite build and release tooling or adopt a new architecture. That would add risk and delay launch.

- Treat launch readiness as a verification and cleanup pass across known product flows.
  - Rationale: the main risk before public launch is regression in the flows users already depend on.
  - Alternatives considered: only checking the app starts. That misses the real trust and retention risks.

- Keep observability production-oriented and lightweight.
  - Rationale: crash reporting and analytics should provide enough signal for post-launch decisions without adding operational complexity.
  - Alternatives considered: complex multi-vendor observability stacks. That is too heavy for this stage.

- Prefer a staged rollout strategy.
  - Rationale: a small initial release reduces the blast radius of any launch issue and gives time to validate metrics.
  - Alternatives considered: full production rollout on day one. That increases exposure before metrics are known.

- Only include in-app review prompts if they can be triggered from positive moments.
  - Rationale: review prompts should reinforce satisfaction rather than interrupt focus.
  - Alternatives considered: immediate or frequency-based prompting. That would risk annoyance and poor reviews.

## Risks / Trade-offs

- [Risk] Release build or signing misconfiguration could block shipping. → Mitigation: validate bundle generation and signing early, before final rollout work.
- [Risk] A late stability pass may uncover regressions in core flows. → Mitigation: focus on launch-blocking issues first and keep fixes surgical.
- [Risk] Crash reporting or analytics configuration may be incomplete in production. → Mitigation: verify release builds and production-ready event visibility before rollout.
- [Risk] In-app review prompts could become annoying if triggered too often. → Mitigation: gate prompts behind positive moments and keep the trigger frequency low.
- [Risk] Staged rollout may slow exposure after launch. → Mitigation: use a measured rollout to protect user trust and enable fast rollback if needed.

## Migration Plan

1. Verify release build configuration, versioning, and signing in the current branch.
2. Validate critical flows on a release-like build profile or release build.
3. Confirm crash reporting and analytics visibility are active in production-capable builds.
4. Review Play Store submission readiness items and fix remaining blockers.
5. Release first to internal test, then closed test, then a small production rollout.
6. Expand rollout only after crash rate, retention, and purchase metrics are stable.

Rollback strategy:
- If a launch-blocking issue is found before rollout, stop the release and fix the issue in branch.
- If a production issue appears during staged rollout, halt the rollout and revert to the last stable version or reduce rollout percentage.

## Open Questions

- Is the production crash reporting provider already finalized, or does it still need to be selected?
- Does the team want explicit in-app review prompting behavior shipped in v1, or documented as a future enhancement if implementation is not already present?
- Are there any external Play Store compliance items still awaiting confirmation, such as privacy policy finalization or billing disclosure review?
