# MixCraft M3 — Implementation Roadmap and Handoff Gates

**Status:** OWNER-APPROVED — implementation roadmap  
**Version:** 0.1.0  
**Date:** 2026-12-12  
**Milestone:** M3 — Architecture and specifications  
**Implementation authorization:** Granted for M4 Android foundation; M5 hardware writes remain gated

This owner-approved roadmap converts the architecture baseline into a dependency-ordered delivery plan. M4 Android foundation work is authorized; physical mixer command writes remain disabled until M5 hardware acceptance.

## 1. Delivery principles

- Android and Ui12 are the first integration target.
- Do not build all three platform clients or all three mixer adapters simultaneously.
- Prove the connection/state/command loop on real Ui12 hardware before exposing write controls broadly.
- Keep audio acquisition separate from mixer control and prove each source independently.
- Build DSP as a separate milestone; external plug-in hosting depends on native engine and platform-specific proof.
- Keep all work behind acceptance gates; simulator success is not hardware validation.
- UI implementation follows the owner-approved M2 Figma baseline and its still-open accessibility QA.

## 2. Dependency order

```mermaid
flowchart TD
  M3[M3 Architecture + contracts approval]
  P0[Android build and module skeleton]
  P1[Local connection + identity + initial sync]
  P2[Capability registry + state store]
  P3[Safe commands + read-back + reconnect]
  P4[Console / channel processing / sends]
  P5[Local persistence + shows and snapshots]
  A1[Audio capture: mic / file / stereo USB]
  A2[Analyzer and calibration model]
  D1[Native DSP engine + Oboe]
  H1[Plug-in host proof-of-concept]
  I1[iOS port + Core Audio / AUv3]
  W1[Windows client + WASAPI / VST3]
  HW[Ui16 / Ui24R hardware expansion]
  M4[M4 Android foundation]
  M5[M5 Ui12 control]
  M6[M6 audio acquisition and analyzer]
  M7[M7 native DSP]
  M8[M8 plug-in hosting]
  M9[M9 iOS and Windows expansion]

  M3 --> M4
  M4 --> P0 --> P1 --> P2 --> P3 --> P4
  P3 --> P5
  P0 --> A1 --> A2
  A1 --> D1
  D1 --> H1
  P4 --> I1
  A2 --> I1
  P4 --> W1
  A2 --> W1
  D1 --> W1
  H1 --> I1
  H1 --> W1
  P3 --> HW
```

## 3. Proposed implementation milestones

| Milestone | Scope | Exit evidence |
|---|---|---|
| M3 | Architecture and technical specifications | Owner-approved architecture decisions, contracts, security/test plan and stack proof gates |
| M4 | Android project foundation | Reproducible Android build, module boundaries, design tokens, navigation shell, local persistence and CI |
| M5 | Ui12 connection and safe control | Real device identity/firmware, full state sync, fader/mute/solo/gain/phantom/AUX/EQ tests, command read-back and reconnect |
| M6 | Analyzer and audio acquisition | Phone mic, imported file and tested USB stereo source; calibration metadata, capture lifecycle and no fake data |
| M7 | MixCraft-native DSP | Stable C++ engine, Android Oboe backend, graph model, parameter handoff, measured latency/xrun/CPU proof |
| M8 | External plug-in host | Host proof-of-concept per platform/format; plugin trust, crash handling, licensing and graph lifecycle |
| M9 | iOS and Windows expansion | iOS Core Audio and AUv3 proof; Windows WASAPI and VST3 proof; parity matrix and hardware/audio device validation |
| M10 | Ui16 and Ui24R expansion | Per-model profile, routing and meter tests; Ui24R matrix/patching and multichannel USB validation |
| M11 | Release hardening | Security/privacy, accessibility, stress/recovery, installer/update, support diagnostics and release gates |

Milestone numbers are proposals and may be subdivided or reordered after proof-of-concept results. M1 physical tests can run in parallel with M3/M4 planning where hardware is available, but implementation gates remain dependent on them.

## 4. M4 — Android foundation

### In scope
- Android target with Compose UI and local-first launch.
- Kotlin domain/application module structure based on the M3 contracts.
- Navigation aligned to the Figma-approved Console, Analyzer, Studio and More hierarchy.
- Local SQLite persistence and schema migration baseline.
- Logging/diagnostic infrastructure with redaction.
- Unit-test, formatting, lint and build CI.
- No cloud account requirement to launch and use local features.

### Not yet in scope
- Enabling physical mixer writes.
- Direct Ui24R USB multichannel input.
- Third-party plug-in hosting.
- Cloud sync/community services.
- iOS/Windows production clients.

### Acceptance
- Reproducible debug/release build from a clean checkout.
- Local database migration and recovery tests pass.
- No mixer-control screen enables writes when no adapter session is ready.
- Figma navigation structure has a screen-to-route traceability map.
- Accessibility baseline test includes touch targets, TalkBack semantics and large text.

## 5. M5 — Ui12 connection and safe control

### Required proof
1. Identify Ui12 model and installed firmware from the device.
2. Establish local connection and report connection errors via explicit state.
3. Load initial state before enabling writes.
4. Validate channel map, fader, mute, solo and pan against the official mixer browser UI.
5. Validate gain dB conversion across a safe range.
6. Validate phantom power against the correct hardware input mapping.
7. Validate AUX send mode, FX send and EQ/dynamics capability mappings.
8. Validate meter tap points and scaling using known test signals.
9. Interrupt connection during queued, transmitted and awaiting-read-back command states.
10. Reconnect, change session epoch, reload state and prove no stale command is replayed.
11. Test a second controller changing values during a MixCraft session.

### Acceptance
- No action is labelled confirmed without matching mixer feedback/read-back.
- A command timeout after transmission resolves to UNKNOWN until state is re-read.
- Unsupported/unverified operations remain disabled.
- Multi-controller conflicts resolve to observed mixer state.
- A full fixture set exists for each tested device/firmware combination.

**Gate:** no broad write-capable MVP until all required Ui12 safety tests are complete.

## 6. M6 — Audio acquisition and analyzer

Deliver separate source adapters:
- phone microphone;
- imported audio file;
- external USB stereo audio interface;
- direct mixer digital audio only where a validated PCM path exists.

### Acceptance
- Source selection and permission are explicit.
- Negotiated sample rate, channel count, sample format and route are displayed.
- USB device disconnect and route change are handled.
- File seek/decode and unsupported/corrupt media are tested.
- Phone microphone calibration status is explicit.
- Direct mixer audio is not inferred from WebSocket connection.
- RTA, waveform and analyzer values come from real frames only.
- Calibrated SPL/room-response outputs are disabled unless the supported calibration chain is present.

## 7. M7 — MixCraft-native DSP

### In scope
- Native audio engine and DSP graph contracts.
- Android Oboe/AAudio backend.
- Parameter smoothing, bypass, graph activation at audio-block boundary.
- Signal routing and output safety.
- Xrun/overload measurement and safe bypass/stop.

### Acceptance
- Audio callback is allocation-free and non-blocking by design.
- No database/network/UI work occurs in the callback.
- DSP graph can be validated, staged and atomically activated or rolled back.
- CPU, block size, sample rate, latency and glitch metrics are measured on target devices.
- A device loss or format change moves engine into a visible safe state.

## 8. M8 — External plug-in hosting

### Required proof before selection
- Platform/format host compatibility matrix.
- AUv3 iOS host lifecycle and extension behavior.
- VST3 Windows host discovery/instantiate/unload behavior.
- Android format feasibility and policy review; no format promised until proven.
- Plugin signature/trust, scan cache, crash isolation, parameter metadata and latency handling.
- Third-party SDK licensing and distribution obligations reviewed.

### Acceptance
- Plug-in scan is asynchronous and never blocks the audio callback.
- Invalid/missing/crashing plug-in does not corrupt the mixer-control session or other processing nodes.
- Graph can bypass or remove failed plug-in and preserve the last valid graph.
- UI only exposes plug-in formats supported in the current build/platform.

## 9. M9 — Cross-platform expansion

### iOS
- Reuse shared domain/application behavior.
- Native audio acquisition through Core Audio/AVAudioEngine.
- AUv3 proof and host restrictions.
- App lifecycle, audio session interruptions, backgrounding and route changes.

### Windows
- Compose Desktop user interface and resizable console surfaces.
- WASAPI shared-mode low-latency proof, device hot-plug and format negotiation.
- ASIO optional support only after driver and licensing/redistribution review.
- VST3 proof and plugin crash isolation.
- Keyboard/mouse/touch accessibility and multi-window/state synchronization only where required.

Do not claim UI, DSP or plug-in parity until each platform passes its own acceptance matrix.

## 10. M10 — Ui16 and Ui24R expansion

- Use independent model/firmware capability profiles.
- Re-run connection, state sync, command/read-back and disconnect tests per model.
- Verify different channel counts, hardware input mappings, meter taps and output topology.
- For Ui24R, validate patchable hardware inputs, matrix/AUX slot semantics and model-only EQ options.
- Validate 32×32 USB audio on actual Windows hardware and driver path before claiming the full channel count.
- Treat Android multichannel USB as a separate proof; do not inherit the Windows outcome.

## 11. M11 — Release hardening

- Hardware safety validation and repeatable show rehearsal.
- Network security and plugin threat review.
- Data backup/export, update rollback and crash recovery.
- Android accessibility and target device matrix.
- iOS App Store and Windows packaging/distribution constraints.
- Support bundle redaction and user-controlled diagnostics.
- Release checklist, privacy notice, license attribution and third-party notices.

## 12. Workstream ownership and parallelism

Suggested parallel workstreams after M3 approval:
- **Mixer control:** protocol adapter, capability registry, read-back and hardware tests.
- **Audio:** acquisition and DSP engine contracts/prototypes.
- **UI/application:** Compose shell, state-driven view models and accessibility.
- **Quality/security:** fixture generation, fake transport, failure injection, local data/security review.

Do not allow parallel workstreams to define separate sources of truth or duplicate capability logic. All workstreams consume the same shared-domain contracts and capability registry.

## 13. Owner-approved M4 handoff decisions

The owner approved the M3 technical baseline and authorized M4 implementation on **2026-12-12**. The initial handoff is:

1. Build the Android app entry point and shared KMP/Compose module using the compatible Kotlin/Compose/AGP toolchain.
2. Use native Kotlin for the Soundcraft adapter, but keep all physical write commands disabled until M5 device validation.
3. Use SQLDelight 2.4.1 for the first SQLite schema/migration proof.
4. Keep DSP and third-party plug-in hosting outside M4; the first native DSP spike will use custom C++.
5. Keep Android multichannel USB and Android third-party plug-in hosting experimental.
6. Implement only truthful connection, disconnected, loading, empty and diagnostic states until real integrations provide data.
