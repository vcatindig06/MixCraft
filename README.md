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
| M2 Figma design / prototype | 22 editable screen frames, 24 click-through interactions, 20 design variables |
| M3 architecture and technical specifications | **Owner-approved on 2026-12-12**; baseline merged to `main` |
| M4 Android foundation | Initial Android/KMP application shell and safe console preview added on `feat/m4-android-foundation`; build verification pending |
| M5 mixer control | Not started; physical Ui12 proof and read-back gates remain mandatory |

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
- [M4 Android Foundation Implementation](docs/15_M4_ANDROID_FOUNDATION_IMPLEMENTATION.md)

The Figma prototype is navigational only: it does not connect to a mixer, send commands, acquire live audio or simulate telemetry. Runtime accessibility validation and physical hardware-capability tests remain required.

## Important engineering principles

1. The mixer is authoritative for hardware state. A local gesture is not proof that a command was applied.
2. The UI must be driven by the connected mixer's verified capabilities.
3. Remote mixer control and live digital audio acquisition are separate capabilities.
4. Local mixer operation must not depend on internet access or cloud authentication.
5. No fabricated meter, RTA, waveform, telemetry or connection status.
6. High-impact actions require explicit context and safeguards.
7. M4 demo data is channel identity metadata only. Meter values, fader levels and mixer status are not fabricated.
8. No physical mixer writes are enabled before M5 acceptance.

## Milestones

- M0 — Scope and requirements lock
- M1 — Soundcraft hardware research and technical feasibility; physical Ui12 validation pending
- M2 — UI/UX research and design; owner-approved
- M3 — Architecture and specifications; owner-approved
- M4 — Android foundation and Compose/KMP proof of concept; implementation branch in progress
- M5+ — Ui12 physical control proof, processing, audio acquisition, DSP, cross-platform delivery and release

See the M3 architecture, domain contracts, security/test plan, decision log, implementation roadmap and POC plan for technical gates.

## M3 technical approval record

The owner granted standing implementation approval on **2026-12-12**. The M3 architecture baseline is approved for Android-first development: Kotlin Multiplatform + Compose Multiplatform, native Kotlin Soundcraft adapter, SQLite local-first persistence, shared C++ DSP core, Android Oboe/AAudio, iOS Core Audio/AUv3, Windows WASAPI/VST3. Android third-party plug-in hosting and multichannel USB remain experimental. This approval does not waive physical Ui12 validation or permit write-capable mixer controls before M5 acceptance.

## M4 build notes

The Android foundation uses the pinned Gradle distribution in CI. The initial CI run is the source of truth for build/test status. iOS device/simulator execution requires macOS and Xcode; Windows desktop packaging and input-device validation remain separate platform gates.
