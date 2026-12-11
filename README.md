# MixCraft

MixCraft is a local-first live-audio mixing, control and analysis platform for Soundcraft Ui12, Ui16 and Ui24R mixers.

## Product baseline

- **Primary platform:** Android first; iOS and Windows planned.
- **Hardware priority:** Ui12 → Ui16 → Ui24R.
- **Primary users:** FOH engineers, monitor engineers, performers and audio staff.
- **Audio analysis sources:** phone microphone, imported files, external audio equipment and direct mixer audio where validated.
- **Processing strategy:** control of mixer-native processing plus a separate MixCraft native-DSP path and external plugin-host path.
- **Authentication:** local-first; cloud sign-in is not required for local mixer control.
- **Visual direction:** professional console UI; charcoal surfaces, amber active/selected controls and red reserved for clip/peak warnings.

## Current project status

| Area | Status |
|---|---|
| Product decisions | Owner-confirmed baseline |
| M1 hardware research | Desk research complete; physical hardware validation pending |
| M2 UI/UX research | Desk research and design synthesis complete; draft ready for owner review |
| M2 Figma design / prototype | Created: 22 editable screen frames and 24 click-through prototype interactions |
| Technical architecture specification | Pending M3 |
| App implementation | Not started; this project remains in planning/design |

## Design artifacts

- [MixCraft M2 Figma design file](https://www.figma.com/design/Nrwc8P5pmT8dU505GKdcs9/MixCraft)
- [UI/UX Design System](docs/02_UI_UX_DESIGN_SYSTEM.md)
- [M2 UX Research and Design Decisions](docs/11_M2_RESEARCH_AND_DECISIONS.md)

The Figma file contains Foundations, Components and Responsive Screens pages. The prototype is a navigational design prototype only: it does not connect to a mixer, send commands, acquire live audio or simulate telemetry. All mixer-specific controls remain subject to actual model, firmware and physical validation.

All design documents and Figma screens are drafts until reviewed and approved by the owner. M2 is not formally closed until design review, accessibility review and hardware-capability traceability review are complete.

## Important engineering principles

1. The mixer is authoritative for hardware state. A local gesture is not proof that a command was applied.
2. The UI must be driven by the connected mixer's verified capabilities.
3. Remote mixer control and live digital audio acquisition are separate capabilities.
4. Local mixer operation must not depend on internet access or cloud authentication.
5. No fabricated meter, RTA, waveform, telemetry or connection status.
6. High-impact actions require explicit context and safeguards.
7. Implementation begins only after the required product, UX, architecture, security and test specifications are approved.

## Milestones

- M0 — Scope and requirements lock
- M1 — Soundcraft hardware research and technical feasibility
- M2 — UI/UX research and design
- M3 — Architecture and specifications
- M4–M18 — Implementation, integrations, cross-platform delivery and release

See the milestone plan and the design documents as they are added to this repository.
