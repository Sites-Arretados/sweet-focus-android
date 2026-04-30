## ADDED Requirements

### Requirement: Ambient audio catalog is small and curated
The app SHALL expose a small curated set of ambient sounds for sessions. The catalog SHALL include an Off option and at minimum SHALL include Rain, Forest, and Brown Noise.

#### Scenario: User opens the ambient picker
- **WHEN** the user opens ambient audio selection during a session
- **THEN** the picker SHALL present Off, Rain, Forest, and Brown Noise
- **AND** the picker SHALL NOT expose removed or deprecated presets

#### Scenario: User disables ambient audio
- **WHEN** the user selects Off
- **THEN** the app SHALL stop ambient playback
- **AND** the current ambient preset SHALL remain stored but inactive

### Requirement: Ambient loops are distinct and pleasant
Each ambient sound SHALL be a clearly distinct, pleasant loop suitable for long focus sessions. The app SHALL replace or remove sounds that are harsh, noisy, or too similar to other presets.

#### Scenario: Ambient catalog is reviewed
- **WHEN** a sound preset is evaluated for inclusion
- **THEN** it SHALL be distinct enough from the other presets to be meaningfully selectable
- **AND** it SHALL be smooth enough to avoid harsh or chiado-like playback

#### Scenario: User listens to ambient audio during a session
- **WHEN** the user starts a session with ambient audio enabled
- **THEN** the selected loop SHALL play smoothly without audible restart artifacts during normal use
