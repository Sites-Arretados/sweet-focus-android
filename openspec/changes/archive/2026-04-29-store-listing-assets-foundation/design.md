## Context

Sweet Focus is approaching public launch, and the Play Store listing now has to do the first conversion work. The app already has core functionality and premium value, so the main problem is not product capability but presenting the product clearly, consistently, and credibly to first-time visitors.

This change spans marketing copy, translated store metadata, screenshot messaging, visual asset readiness, and launch checklist preparation. The implementation must stay aligned with the existing product brand and the current supported locales.

## Goals / Non-Goals

**Goals:**
- Establish a consistent store positioning narrative for Sweet Focus.
- Produce ready-to-fill Play Store metadata guidance for `en-US`, `pt-BR`, and `es-ES`.
- Define a screenshot content strategy that is concise, persuasive, and tied to real product value.
- Document practical requirements for icon, screenshot, and feature graphic assets.
- Set a lightweight ASO foundation that can guide launch metadata without black-hat tactics.
- Prepare a launch readiness checklist that covers the common Play Store submission blockers.

**Non-Goals:**
- Implementing new product features.
- Changing the runtime app UI beyond what is needed to inform store asset requirements.
- Building automated marketing tooling or a full ASO analytics pipeline.
- Writing final polished marketing copy directly into production resources in this phase.

## Decisions

- Use a calm productivity positioning rather than a generic "productivity app" message.
  - Rationale: Sweet Focus already has a distinct tone around focus sessions, consistency, and premium calmness.
  - Alternatives considered: broad Pomodoro messaging and streak/gamification messaging. Those are less differentiated and can feel generic.

- Treat the listing as a conversion funnel, not just a description page.
  - Rationale: the title, short description, screenshots, and long description should work together and reinforce the same story.
  - Alternatives considered: isolated copy for each surface. That is harder to keep consistent and weakens the overall impression.

- Localize the store messaging structure for the supported locales rather than writing a single English master only.
  - Rationale: the app already supports `pt-BR`, `en-US`, and `es-ES`, so store assets should match that international footprint.
  - Alternatives considered: launch English-only store content first and translate later. That would reduce launch readiness and trust.

- Keep visual asset requirements practical and Play-Store-safe.
  - Rationale: icon, screenshots, and feature graphic assets must be exportable, readable on mobile, and compliant with store expectations.
  - Alternatives considered: highly stylized, text-heavy marketing art. That risks readability and localization issues.

- Use a minimal ASO strategy centered on relevance and clarity.
  - Rationale: the app should rank for the terms users actually search, without over-optimizing or misleading metadata.
  - Alternatives considered: aggressive keyword stuffing or category hopping. Those are risky and inconsistent with the product's tone.

## Risks / Trade-offs

- [Risk] Overly polished store claims could drift away from the real app experience. → Mitigation: keep every claim grounded in shipped features and avoid exaggerated promises.
- [Risk] Screenshot copy may become too dense. → Mitigation: limit each screenshot to a single message and keep the first frame focused on the core value proposition.
- [Risk] Localization may diverge in tone across languages. → Mitigation: maintain the same positioning structure and adapt phrasing per locale instead of rewriting the message entirely.
- [Risk] Asset preparation could become a blocker if export specs are unclear. → Mitigation: define practical asset sizes and a simple launch checklist before final production.
- [Risk] ASO recommendations can become stale after launch. → Mitigation: keep the strategy lightweight so metadata can be updated easily after launch data is available.
