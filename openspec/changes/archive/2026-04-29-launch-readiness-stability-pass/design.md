## Context

Sweet Focus is preparing for public launch, which makes quality regressions more expensive than feature gaps. The app already has a broad product surface, but several areas can still create trust issues if they fail in the wild: timer/session continuity, navigation stability, locale switching, premium entitlement handling, cloud/account flows, and the highest-traffic screens.

The current architecture already separates domain logic, screen composables, and controller-style state holders. That gives us enough structure to improve stability without introducing a new framework or broad refactor. The launch pass should therefore favor targeted fixes, defensive state handling, and coverage around the flows most likely to be exercised by new users.

## Goals / Non-Goals

**Goals:**
- Make the core session flow resilient across background, resume, completion, and mode-switch edge cases.
- Eliminate navigation and modal states that can trap the user, duplicate actions, or leave stale UI visible.
- Stabilize locale changes and supported-language rendering so language switching is smooth and visually consistent.
- Harden premium, restore purchases, cloud sync, and account transitions so entitlement and connectivity problems degrade gracefully.
- Improve performance and correctness on the most important screens by removing unnecessary work and identifying oversized composables.
- Add or tighten tests for critical paths so the launch pass reduces future regressions, not just current bugs.

**Non-Goals:**
- Rebuilding the app architecture or introducing new persistence or navigation frameworks.
- Redesigning core product flows for aesthetics alone.
- Adding new launch features unrelated to reliability or polish.
- Rewriting every screen or performing a full performance tuning campaign.

## Decisions

1. **Prefer targeted fixes inside existing layers rather than a broad refactor.**
   The app already has a workable separation between UI, domain, and controllers. Launch-readiness work should improve stability without risking unrelated churn. Keeping changes local makes it easier to reason about regressions and easier to roll back if needed.
   Alternatives considered: a cross-cutting architecture rewrite or centralized state machine. Both would take longer and raise launch risk without solving the immediate quality issues faster.

2. **Treat session continuity as domain behavior first, UI behavior second.**
   Timer state, stopwatch transitions, and completion handling should be consistent even when the app backgrounds or resumes. The safest path is to make the domain and controller logic define valid transitions, then have UI reflect that state instead of trying to infer it independently.
   Alternatives considered: fixing each screen ad hoc or relying on view state only. That would make background/resume bugs harder to prevent and test.

3. **Use existing locale infrastructure and fix the transition path, not just the strings.**
   The launch pass should address black blink and stale-string issues by improving how locale changes propagate through the app and by validating supported translations. This keeps the work aligned with the current resource system instead of introducing a custom localization layer.
   Alternatives considered: delaying locale polish until after launch or adding a custom runtime language manager. The first leaves a visible regression, and the second increases maintenance cost.

4. **Keep premium and cloud flows resilient by failing open to understandable states, not hard errors.**
   Restore, sign-in, entitlement refresh, and sync operations should preserve usable UI state and clear messaging when something goes wrong. The user should know what happened and what to do next rather than seeing empty or contradictory states.
   Alternatives considered: blocking the screen until operations settle or surfacing raw error states. Those approaches increase frustration and can look broken during launch.

5. **Focus performance work on the high-traffic screens and obvious waste.**
   The best launch ROI comes from reducing unnecessary recompositions, oversized composables, and expensive screen setup in the main paths. This is preferable to speculative micro-optimizations across the codebase.
   Alternatives considered: premature global optimization or profiling every screen equally. That would consume time without improving the visible launch experience as much.

6. **Use behavior-focused tests as the primary verification tool.**
   Critical flows should be covered by unit tests when logic is deterministic and by instrumentation tests when UI/state interaction matters. Visual assertions should stay minimal and behavior-oriented so tests stay stable.
   Alternatives considered: adding snapshot-heavy UI tests or broad end-to-end coverage. Those are slower and more fragile for the stability issues being targeted here.

## Risks / Trade-offs

- [State fixes may expose hidden assumptions in existing controllers] → Mitigate by making changes incrementally and adding regression tests alongside each behavior change.
- [Locale transitions can still surface platform-specific quirks] → Mitigate by validating all supported locales on-device and keeping the locale switch path as simple as possible.
- [Performance improvements may be limited without deeper profiling] → Mitigate by focusing on the largest visible wins first and documenting any remaining hotspots for follow-up work.
- [Hardened error handling may hide useful failure details] → Mitigate by preserving diagnostics in logs and internal state while keeping the user-facing message clear and calm.
- [Launch-focused fixes can increase surface area for regressions] → Mitigate by keeping the scope limited to the top-risk flows and covering them with tests before moving on.
