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
| M1 hardware research | Desk research complete; physical hardware validation pending, starting with Ui12 |
| M2 UI/UX design | **Owner-approved on 2026-12-11** |
| M2 Figma design / prototype | Created: 22 editable screen frames, 24 click-through interactions, 20 design variables |
| M3 architecture and technical specifications | **Owner-approved on 2026-12-12**; baseline merged to `main` |
| App implementation | M4 Android foundation authorized; implementation begins on a separate feature branch |

## Design and planning artifacts

- [MixCraft M2 Figma design file](https://www.figma.com/design/Nrwc8P5pmT8dU505GKdcs9/MixCraft)
- [UI/UX Design System](docs/02_UI_UX_DESIGN_SYSTEM.md)
- [M2 UX Research and Design Decisions](docs/11_M2_RESEARCH_AND_DECISIONS.md)
- [M3 System Architecture](docs/03_M3_SYSTEM_ARCHITECTURE.md)
- [M3 Domain and API Contracts](docs/04_M3_DOMAIN_AND_API_CONTRACTS.md)
- [M3 Security, Reliability and Test Plan](docs/05_M3_SECURITY_RELIABILITY_AND_TEST_PLAN.md)
- [M3 Architecture Decision Log](docs/12_M3_ARCHITECTURE_DECISIONS.md)
- [M3 Implementation Roadmap and Gates](docs/13_M3_IMPLEMENTATION_ROADMAP.md)
- [M3 Proof-of-Concept Plan](docs/14_M3_PROOF_OF_CONCEPT_PLAN.md)

The Figma prototype is navigational only: it does not connect to a mixer, send commands, acquire live audio or simulate telemetry. Accessibility/runtime validation and physical hardware-capability tests remain required before release.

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
- M2 — UI/UX research and design — owner-approved
- M3 — Architecture and specifications — owner-approved — draft for review
- M4 — Android project foundation (in progress); M5+ — mixer control, audio acquisition, DSP and cross-platform delivery

See the M3 architecture, domain contracts, security/test plan, decision log, implementation roadmap and POC plan for current technical gates.

## M3 technical approval record

The owner granted standing implementation approval on **2026-12-12**. The M3 architecture baseline is approved for Android-first development: Kotlin Multiplatform + Compose Multiplatform, native Kotlin Soundcraft adapter, SQLite local-first persistence, shared C++ DSP core, Android Oboe/AAudio, iOS Core Audio/AUv3, Windows WASAPI/VST3. Android third-party plug-in hosting and multichannel USB remain experimental. This approval does not waive physical Ui12 validation or permit write-capable mixer controls before M5 acceptance.
