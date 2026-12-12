# MixCraft M3 — System Architecture

**Status:** OWNER-APPROVED — M3 architecture baseline  
**Version:** 0.1.0  
**Date:** 2026-12-12  
**Milestone:** M3 — Architecture and technical specifications  
**Product baseline:** M0–M2 owner-approved; M1 physical hardware validation remains open  
**Implementation status:** M4 Android foundation authorized; M5 hardware writes remain gated

> This owner-approved document defines the implementation baseline and authorizes the staged M4 Android foundation. It does not imply physical device validation, authorize unrestricted mixer writes, or promote community protocol behavior to an official Soundcraft API.

## 1. Executive recommendation

Build MixCraft as a **local-first modular application**, with a shared Kotlin/Compose application layer and separate, native audio and plug-in backends.

| Concern | Recommended direction | Why |
|---|---|---|
| UI and product application | Kotlin Multiplatform + Compose Multiplatform | Shared Android/iOS/Windows desktop UI, while keeping platform APIs accessible |
| Android first | Kotlin + Compose Android target | Fastest path to validate the owner-approved console design on actual phones/tablets |
| Shared domain/application logic | Kotlin Multiplatform common modules | One set of use cases, state models, validation and capability rules |
| Mixer control | A dedicated Soundcraft Ui-series adapter over a local WebSocket transport | Keep protocol parsing, device differences and command reconciliation outside the UI |
| Mixer protocol reference | Community `soundcraft-ui-connection` documentation/source as a test reference only | Covers Ui12, Ui16 and Ui24R, but is explicitly not associated with Soundcraft and is not complete |
| Local data | SQLite-backed local store with exportable, versioned application data | Local mixer use must not require internet or a cloud account |
| Audio acquisition | Independent platform audio-source layer | Mixer control WebSocket is not a digital PCM audio stream |
| Native DSP | Shared C++ DSP core with platform audio-I/O backends | Real-time processing must not run in UI or network callbacks |
| External plug-ins | Separate plug-in-host interface and platform-specific format adapters | Plug-in formats and runtime support are not uniform across Android, iOS and Windows |
| Deployment | One modular app per platform; no backend service required for local control | Avoid premature distributed services and cloud dependencies |

**Key boundary:** mixer remote control, audio capture, MixCraft DSP and third-party plug-in hosting are four separate capabilities. They may appear in one product workspace, but they must not share an assumed data path.

### Proposed platform delivery

- **Android:** first shipping client. Compose UI, shared Kotlin domain, local SQLite, local mixer WebSocket adapter, Oboe/AAudio audio backend, built-in MixCraft DSP. USB audio is capability-probed; the validated Android USB Audio Class baseline must be treated as mono/stereo, not assumed multichannel.
- **iOS:** subsequent client using the shared Kotlin/Compose application layer where suitable and native Audio Unit v3 hosting through the Apple audio stack. Xcode/macOS is required for the iOS build and device validation.
- **Windows:** subsequent desktop client using the Compose Desktop/JVM target, a native low-latency audio backend, and a VST3 plug-in adapter where supported and licensed. WASAPI shared mode with low-latency periods should be evaluated before forcing exclusive mode; ASIO may be an optional device-driver path.

Compose Multiplatform is documented as stable for Android, iOS and desktop; desktop includes Windows. JetBrains and Android's Jetpack support tiering are not identical, so Windows-specific third-party libraries still require compatibility checks. `[Kotlin/Compose platform stability](https://kotlinlang.org/docs/multiplatform/supported-platforms.html)`, `[Android KMP support tiers](https://developer.android.com/kotlin/multiplatform/)`.

## 2. Architecture principles

1. **Mixer-confirmed state wins.** Requested, transmitted and observed states are separate. The UI never treats a local gesture or a successful socket write as proof that the mixer applied a value.
2. **Capability before control.** Detect model and firmware, load a capability profile, and complete initial state synchronization before enabling hardware controls.
3. **No implicit audio path.** A control socket does not provide PCM audio. Audio sources are independently discovered, opened and validated.
4. **No optimistic replay after reconnect.** A command with an uncertain result is marked unknown, not automatically resent.
5. **Local-first operation.** Network control, local shows/presets and local analysis must work without cloud authentication.
6. **Real-time isolation.** The audio callback never performs network, file, database, UI, logging or blocking plug-in discovery operations.
7. **Explicit risk handling.** Phantom power, routing, snapshot recall and output-level changes require context, confirmation and post-command read-back.
8. **Model-specific behavior.** Ui12, Ui16 and Ui24R share a product family but are not treated as identical mixers.
9. **Modular monolith first.** Keep deployable clients simple. Use module boundaries rather than microservices for a product whose core operation is local to one venue network.
10. **Evidence labels.** A feature is labelled supported, unavailable, unverified or experimental; it is not silently inferred from a similar model.

## 3. System context and trust boundaries

```mermaid
flowchart LR
  operator[FOH / Monitor / Performer]
  ui[MixCraft UI]
  app[Application use cases]
  domain[Domain state + policy]
  mixer[Mixer adapter]
  ws[Local WebSocket transport]
  hw[Soundcraft Ui12 / Ui16 / Ui24R]
  audio[Audio source layer]
  io[Phone mic / USB interface / file / verified direct audio]
  dsp[MixCraft DSP engine]
  plugin[Platform plug-in host]
  local[(Local SQLite + file store)]

  operator --> ui --> app --> domain
  domain --> mixer --> ws --> hw
  hw --> ws --> mixer
  domain --> audio --> io
  io --> dsp
  dsp --> plugin
  domain <--> local
  dsp --> io
```

### Trust boundaries

| Boundary | Data crossing it | Required controls |
|---|---|---|
| UI → application/domain | User intent, selected mixer, target values | Validate role, active model, capability, units and safety policy |
| Application → mixer network | Protocol commands and control state | Local-network endpoint policy, bounded queue, write ordering, timeouts, read-back |
| Mixer → application | Device info, state updates, meter values, status/error frames | Strict parsing, schema fixtures, range checks, model-aware mapping |
| OS audio APIs → audio engine | PCM buffers, device changes, route state | Explicit user permission, format negotiation, hot-plug handling, calibration metadata |
| Audio engine → plug-in | Audio blocks and parameter events | Real-time-safe calls, format negotiation, crash/latency policy |
| App → local persistence | User presets, show metadata, settings, local measurement files | Schema migrations, user-controlled export/delete, no hidden upload |
| Third-party plug-in → host | Executable code, audio buffers, parameter metadata | Trust policy, format allow-list, crash recovery and platform sandbox capability |

The mixer transport may be plain local WebSocket depending on actual device firmware and endpoint behavior. Encryption and authentication must be verified on physical hardware; do not claim transport confidentiality merely because the device is on a local subnet. The app should show a local-network trust warning and must never expose the mixer endpoint through a public relay by default.

## 4. Logical module boundaries

The repository is currently documentation-only. The following is the proposed module map, not a claim that these modules exist.

| Module | Responsibility | Must not contain |
|---|---|---|
| `app-compose` | Navigation, console surfaces, platform windowing and accessibility presentation | Raw mixer frames, audio callback code |
| `shared-domain` | Mixer identity, capabilities, state, commands, analyzer and processing models | Android/iOS/Windows APIs |
| `shared-application` | Use cases, workflows, safety policy, validation and state coordination | UI rendering or socket implementation |
| `shared-mixer-contracts` | Transport and adapter interfaces, internal command/event envelopes | Unverified raw protocol constants embedded in UI |
| `adapter-soundcraft-ui` | Model/firmware-specific protocol mapping and capability profiles | Product screens, audio DSP |
| `data-local` | SQLite repositories, migrations, local file manifests, export/import | Cloud-required flows |
| `audio-contracts` | Audio source, stream, calibration and engine contracts | Device-specific I/O implementation |
| `audio-engine-cpp` | MixCraft DSP graph, block processing, parameter translation | Network/database/UI work |
| `audio-android` | Android audio routing, mic/USB discovery and Oboe/AAudio backend | Mixer protocol commands |
| `audio-ios` | Core Audio/AVAudioEngine audio backend and Audio Unit access | Android-only code |
| `audio-windows` | WASAPI backend; optional ASIO adapter | Mobile-only code |
| `plugin-contracts` | Format-independent plug-in graph and metadata model | Assumption that one format runs on every OS |
| `plugin-ios-auv3` | AUv3 host integration | Windows or Android APIs |
| `plugin-windows-vst3` | VST3 host integration | Mobile APIs |
| `plugin-android` | Android-specific plug-in capability experiment | Unverified format claims |

For the first Android release, keep the UI and mixer-control adapter in Kotlin. Keep the audio callback and DSP kernel behind a C ABI/JNI-compatible native boundary. Do not move high-frequency meter data or every fader drag through an expensive cross-language bridge one event at a time; batch/conflate presentation updates while preserving command ordering.

## 5. Mixer control architecture

### 5.1 Connection and initialization

```mermaid
sequenceDiagram
  participant UI as Compose UI
  participant Use as Connect Use Case
  participant Adapter as UiSeries Adapter
  participant WS as WebSocket Transport
  participant Mixer as Soundcraft Ui Mixer
  participant Store as Mixer State Store

  UI->>Use: connect(endpoint)
  Use->>Adapter: validate endpoint + start session
  Adapter->>WS: open local socket
  WS->>Mixer: WebSocket handshake
  Mixer-->>WS: connection / device frames
  WS-->>Adapter: decoded events
  Adapter->>Adapter: detect model + firmware
  Adapter->>Adapter: build verified capability profile
  Adapter->>Mixer: request initial state using validated protocol
  Mixer-->>Adapter: state frames
  Adapter->>Store: publish confirmed initial state
  Store-->>UI: synchronized state + capability profile
  Note over UI,Store: Controls stay disabled until initial state is usable.
```

1. Connect only to a user-selected endpoint or a verified local discovery result.
2. Start a new local session epoch. Any events from a prior connection epoch are ignored.
3. Read device model and firmware.
4. Map the detected identity to a versioned capability profile.
5. Load the initial authoritative state and the client-specific show/snapshot catalogue separately.
6. Enable only the controls that passed model/firmware and initial-state gates.
7. Keep unsupported/unverified controls unavailable and explain why.

The community `soundcraft-ui-connection` package exposes device model, firmware and capability streams, connection status, command methods and feedback streams. Its documentation says `connect()` resolves when open but does not reject on connection errors; consumers must observe the status stream. This is a strong reason to make connection status an explicit domain stream rather than infer it from a resolved method call. The package is MIT licensed and currently published as 7.1.0, but its author explicitly states that it is a community project, not associated with Soundcraft, and not complete. Treat it as a **protocol reference/test harness**, not an official API or an assumed production dependency. Sources: [project documentation](https://fmalcher.github.io/soundcraft-ui/), [NPM package](https://www.npmjs.com/package/soundcraft-ui-connection), [GitHub source](https://github.com/fmalcher/soundcraft-ui).

### 5.2 Model and firmware capability registry

Capabilities are data, not UI conditionals scattered throughout screens.

`CapabilityProfile` identity:

- normalized product model: `UI12`, `UI16`, `UI24R`;
- observed firmware string;
- adapter/profile version;
- supported operations and parameter bounds;
- evidence status: `verified-on-hardware`, `reference-only`, `unverified` or `unsupported`;
- validation date and test-fixture revision.

Example fields include channel counts, bus counts, matrix availability, hardware-input patching, parametric EQ options, gain and phantom-power control, meter taps, show/snapshot operations, recording capabilities and audio transport paths. Unknown values remain unknown; they are not filled from the nearest related model.

Important reference constraints that the adapter must preserve:

- The community library documents that Ui24R hardware input gain/phantom-power channels can be patched independently from input fader channels; Ui12/Ui16 represent those relationships differently.
- Matrix buses are Ui24R-specific and occupy AUX slots; the same output slot changes type.
- The library documents Ui24R-only low-pass and EQ slope behavior for input channels.
- Gain dB conversion can differ from the values shown by the original Web UI; empirical cross-check remains required.
- VU streams are documented for supported mixer channels, but the library cautions that the processor's available channel scope is limited. The adapter must not infer a meter tap that has not been verified.

Sources: [hardware-channel mapping](https://fmalcher.github.io/soundcraft-ui/buses/hwchannel), [matrix bus](https://fmalcher.github.io/soundcraft-ui/buses/matrix), [channel EQ](https://fmalcher.github.io/soundcraft-ui/features/eq), [VU metering](https://fmalcher.github.io/soundcraft-ui/features/vu).

### 5.3 Command lifecycle and source of truth

```mermaid
sequenceDiagram
  participant UI
  participant Policy as Safety + Capability Policy
  participant Queue as Session Command Queue
  participant Adapter as UiSeries Adapter
  participant Mixer as Mixer
  participant State as Confirmed State Store

  UI->>Policy: request absolute target value
  Policy->>Policy: validate capability, range, role, session epoch
  Policy->>Queue: enqueue local command envelope
  Queue-->>UI: QUEUED
  Queue->>Adapter: serialize one command
  Adapter->>Mixer: transmit protocol message
  Queue-->>UI: TRANSMITTED / AWAITING READ-BACK
  Mixer-->>Adapter: feedback or state update
  Adapter->>State: publish observed value
  State->>State: compare with requested target + session epoch
  alt matching observed state
    State-->>UI: CONFIRMED
  else rejection or conflicting value
    State-->>UI: REJECTED / DIFFERENT VALUE / UNKNOWN
  end
```

The internal command lifecycle is:

`CREATED → VALIDATED → QUEUED → TRANSMITTED → CONFIRMED | REJECTED | UNKNOWN | CANCELLED`

Rules:

- `TRANSMITTED` is not success. A socket write only shows that bytes were handed to the transport.
- `CONFIRMED` requires a mixer-originated state update that matches the expected normalized value for the same session epoch.
- If no matching feedback/read-back arrives before the operation timeout, mark `UNKNOWN`; do not assume rejection or success.
- If the mixer reports a different value, keep the actual mixer value and expose the difference.
- Commands carry an app-local operation ID, session epoch, target entity, action, normalized target value, priority and creation time. Do not send those internal fields to the mixer unless the hardware protocol explicitly supports them.
- Prefer absolute setter commands over relative increments and toggles. A toggle is not safe to retry after an uncertain result.
- Coalesce high-frequency continuous controls only while they are still queued; never reorder discrete or safety-critical operations.
- On disconnect, cancel unsent commands, mark in-flight commands `UNKNOWN`, increment the session epoch and require a fresh state sync. Never replay stale commands automatically.

### 5.4 Command classes and safety policy

| Command class | Examples | Queue/retry policy | UI policy |
|---|---|---|---|
| Continuous | Absolute fader, pan, EQ parameter | Serialize; coalesce queued updates to latest target; no blind retry | Preview target, then show mixer-confirmed value |
| Discrete | Mute, solo, bus mode | Preserve order; only retry after state reconciliation and idempotency check | Distinct state label and clear current context |
| High-impact | Phantom power, routing, master output, snapshot/cue recall | Explicit confirmation; no automatic retry when result is unknown | Show target and consequence; pending until read-back |
| Read/query | Device identity, full state, shows catalogue | Safe to request again within adapter limits | Show last-updated/stale state |

The library documentation says saving an existing mixer snapshot or cue overwrites it without a built-in confirmation, and the show catalogue is requested per-client rather than being part of the global mixer state. MixCraft therefore needs a separate overwrite guard and a separately timestamped local cache for show/snapshot metadata. Source: [Shows, Snapshots and Cues](https://fmalcher.github.io/soundcraft-ui/features/shows).

## 6. Audio acquisition architecture

### 6.1 Independent source paths

```mermaid
flowchart TB
  selection[User selects audio source]
  selection --> mic[Phone microphone]
  selection --> file[Imported audio file]
  selection --> usb[USB audio interface]
  selection --> direct[Direct digital mixer audio]
  mic --> negotiate[Format + permission negotiation]
  file --> decode[File decode + format validation]
  usb --> probe[USB descriptors + OS route + channel count]
  direct --> verified[Verified model / firmware / driver / channel map]
  negotiate --> capture[Audio source session]
  decode --> capture
  probe --> capture
  verified --> capture
  capture --> calibrate[Calibration + channel mapping metadata]
  calibrate --> dsp[MixCraft DSP / analyzer engine]
```

A source session must expose actual device identity, input/output direction, sample rate, channel count, sample format, latency estimates, permissions, calibration state and a monotonic capture timeline. The UI must not offer a direct mixer audio source merely because a control socket is connected.

### 6.2 Android constraints

Android's current AOSP USB audio documentation lists a validated UAC1 host-mode baseline with PCM, specified sample rates/bit depths and **one or two channels**. It explicitly says that more advanced capabilities seen in source code have not been validated. Therefore:

- Android analyzer v1 supports phone microphone, imported files and tested USB stereo interfaces.
- Android multichannel direct USB from Ui24R is **not a baseline requirement** and is not advertised until device-specific testing demonstrates it.
- The Ui24R's documented multichannel USB capability remains a desktop-first path pending a real Android device/firmware/interface proof.
- USB host support depends on the Android device hardware and user permission.
- Oboe is the recommended Android low-latency audio API; it uses AAudio on Android 8.1/API 27+ and OpenSL ES on earlier supported versions.

Sources: [AOSP USB digital audio support](https://source.android.com/docs/core/audio/usb), [Android USB host API](https://developer.android.com/develop/connectivity/usb/host), [AOSP low-latency app audio](https://source.android.com/docs/core/audio/latency/app).

### 6.3 Platform audio backends

| Platform | Initial backend | Notes |
|---|---|---|
| Android | Oboe/AAudio, plus Android audio device routing | Probe devices/formats; validate stereo USB and phone mic on target hardware |
| iOS | Core Audio / AVAudioEngine | Use audio session categories/routes and AUv3 only through the supported platform host path |
| Windows | WASAPI shared mode with low-period buffers; optional ASIO | Test shared low-latency first; exclusive mode disables competing audio clients and requires a visible fallback |

Sources: [Android Oboe guidance](https://source.android.com/docs/core/audio/latency/app), [Apple AUv3 hosting sample](https://developer.apple.com/documentation/audiotoolbox/incorporating-audio-effects-and-instruments), [Windows low-latency audio](https://learn.microsoft.com/en-us/windows-hardware/drivers/audio/low-latency-audio), [WASAPI exclusive mode trade-offs](https://learn.microsoft.com/en-us/windows/win32/coreaudio/exclusive-mode-streams).

### 6.4 Calibration and measurement

- The built-in phone microphone is not treated as a calibrated measurement microphone.
- Room/system measurement metadata must identify the mic, calibration profile, sample rate, channel mapping, position and timing/loopback assumptions.
- Without calibration, report relative/analyzer observations only; do not claim calibrated SPL or absolute room frequency response.
- Direct audio capture and mixer control are separate interfaces. WebSocket control state is never used as PCM input.
- Analyzer recommendations are advisory; they never automatically write EQ, routing, phantom power or master output.

## 7. DSP and external plug-in architecture

### 7.1 Engine contract

Use a shared native DSP graph behind a platform-neutral `AudioEngine` contract. The real-time engine owns audio blocks, processing nodes, parameter smoothing, bypass, latency reporting, clipping detection and device recovery. Kotlin/Compose owns user intent and presentation, not the audio callback.

The audio callback must:
- avoid heap allocation, blocking locks, disk access, network access, database access, UI dispatch and plug-in scanning;
- use preallocated buffers and bounded parameter/event queues;
- apply parameter changes through a real-time-safe handoff;
- expose xruns/glitches, sample rate, block size, CPU load and latency as measured metrics;
- stop safely when the device disappears or its stream format changes.

### 7.2 Plug-in hosting is a separate platform capability

The product-level requirement is for both MixCraft-native DSP and third-party plug-in hosting. The architecture includes a stable `PluginHost` port, but the format available is platform-dependent.

| Platform | Candidate plug-in format | Status for M3 |
|---|---|---|
| iOS | AUv3 | Supported platform host path; verify extension lifecycle, audio graph integration and latency |
| Windows | VST3 | Supported desktop host candidate; verify scanning, sandbox/crash isolation and licensing |
| Android | Not yet locked | Must pass a dedicated host-format and distribution-policy proof before the UI advertises arbitrary third-party plug-ins |

Apple documents AUv3 hosting through app extensions; the extension runs out of process and the host instantiates plug-ins asynchronously. Steinberg's VST3 SDK documents Windows and iOS/macOS build targets, but no Android target in its listed system requirements. JUCE advertises cross-platform audio and plug-in hosting, but its exact format/platform matrix, lifecycle, performance and licensing must be validated against the selected JUCE version before adopting it.

Sources: [Apple AUv3 hosting](https://developer.apple.com/documentation/audiotoolbox/incorporating-audio-effects-and-instruments), [VST3 SDK supported platforms](https://github.com/steinbergmedia/vst3sdk), [JUCE features](https://juce.com/features/), [JUCE licensing](https://juce.com/get-juce/).

### 7.3 JUCE decision gate

JUCE is a leading candidate for DSP building blocks and platform plug-in hosting, but it is **not yet an approved dependency**. Its current Starter tier is free only up to a stated revenue cap; Indie and Pro are paid tiers. Before adoption, complete a prototype on Android, iOS and Windows, verify plug-in formats per platform, test actual latency/glitch behavior, review third-party UI integration, and approve the licence tier. Do not make a revenue assumption for the project. Source: [JUCE licensing and tiers](https://juce.com/get-juce/).

If JUCE is not selected, use a small C++ DSP core with native platform host APIs and a narrower supported plug-in feature set. The plug-in host port must keep UI code independent from the host implementation.

## 8. Local data and application topology

### 8.1 Local-first data boundary

The first local-control release has no required cloud service:

- device aliases and recent local endpoints;
- user settings and accessibility preferences;
- local shows, preset metadata, analyzer profiles and calibration records;
- imported file manifests and user-selected recordings;
- local support bundle and redacted diagnostics;
- local state cache with timestamps and stale flags.

Mixer snapshots/cues remain mixer-owned unless an exact export/import contract is verified. A MixCraft local preset is a different artifact from a native Soundcraft snapshot. Never label a local parameter export as a restorable mixer show without a tested round-trip.

Cloud identity, community distribution and sync are later product capabilities and must not be dependencies of local mixing.

### 8.2 Proposed module/deployment topology

```text
MixCraft/
  composeApp/
    androidMain/
    iosMain/
    desktopMain/
  shared/
    domain/
    application/
    mixer-contracts/
    capability-registry/
    local-data/
    analyzer/
    processing-contracts/
    plugin-contracts/
  mixer/
    soundcraft-ui-adapter/
    protocol-fixtures/
  audio/
    engine-core-cpp/
    android-oboe/
    ios-core-audio/
    windows-wasapi/
  plugins/
    android-capability-spike/
    ios-auv3/
    windows-vst3/
  docs/
```

This is a proposed module boundary map, not a generated or existing repository tree. Start as a modular monolith with one app process per platform. Do not introduce microservices, a backend control relay or a cloud event bus for the first release.

## 9. Security and privacy boundary

1. Default mixer control to local-only network endpoints. No public relay or internet-exposed mixer socket.
2. Validate selected endpoint and detected model; do not auto-connect to an arbitrary discovered device and enable write controls.
3. Treat protocol frames as untrusted input. Validate fields, ranges, enum values, payload length and model capability before state mutation.
4. Log the command lifecycle with local operation IDs, but redact audio payloads, user files and any device credentials.
5. Keep microphone, file and USB permissions contextual and revocable. Do not capture until the user starts a session.
6. Third-party plug-ins are executable code. Require a trust policy, signature/source metadata where available, explicit install/enable action, format allow-list and a crash recovery strategy. Do not load a plug-in on the audio thread.
7. Local presets and captures remain on-device unless explicitly exported or later synced through an owner-approved service.
8. Permission/role checks happen in the application/domain layer and not solely by hiding a UI control.
9. A local subnet is not automatically a trusted environment. Show a warning when the app is connected to an open/untrusted network; do not claim cryptographic protection until the mixer protocol's actual transport is tested.

## 10. Reliability and failure behavior

| Failure | Required behavior |
|---|---|
| Discovery timeout / host unreachable | Preserve manual IP entry; no simulated connected state |
| WebSocket error | Surface explicit error event; preserve last confirmed state as stale |
| Device info unavailable | Do not enable model-specific write controls |
| Firmware unknown / unsupported | Limited/read-only mode until compatibility is approved |
| Initial state incomplete | Keep the affected controls disabled and offer resync |
| Conflicting controller update | Accept observed mixer state; mark local edit superseded |
| Command timeout after transmission | `UNKNOWN`; read back before any retry |
| Disconnect during command | Cancel unsent work, mark in-flight unknown, increment epoch, resync |
| Meter stream overload | Conflate/drop intermediate meter frames, never control-state events |
| USB device removed | Close stream, mark capture interrupted and preserve recording safely |
| Audio xrun / callback overload | Count and surface glitches; bypass/stop safely when required |
| Plug-in crash / invalid format | Isolate failure, bypass/remove instance and preserve the rest of the graph |
| Local DB migration failure | Do not overwrite user data; provide recovery/export path |

## 11. Performance and non-functional targets

Targets below are proposed engineering budgets to validate, not measured product results.

- The mixer command path must prioritize predictable ordering and reconciliation over optimistic speed.
- Continuous control updates may be conflated; discrete/high-impact commands must not be dropped or reordered.
- Audio processing targets a stable low-latency stream on qualified hardware. Choose block sizes/sample rates only after device measurement; expose actual negotiated settings.
- No unbounded queues or allocations in the audio callback.
- Meter presentation may be downsampled to the display refresh budget; raw state changes remain available to the domain store.
- Application control remains usable offline from the internet when the device can reach the mixer locally.
- Every hardware-specific action has a deterministic unit-test fixture plus a physical-device acceptance case.
- Local session state must survive an ordinary app restart; live mixer state is reloaded from the mixer, never restored as truth from the local cache.

## 12. M3 exit criteria before implementation

M3 is ready for owner review when the following artifacts are approved:

1. Shared application/domain boundaries and per-platform deployment plan.
2. Mixer identity, capability registry and protocol adapter contract.
3. Command lifecycle, queue ordering, session epoch, read-back and reconnection policy.
4. Audio-source contracts and platform-specific acquisition constraints.
5. DSP graph and plug-in-host boundary, with a platform-by-platform format matrix.
6. Local data ownership, migration/export and no-cloud MVP boundary.
7. Threat model, permission policy, plugin trust boundary and privacy rules.
8. Unit, protocol-fixture, simulator, hardware, audio and failure-injection test matrix.
9. Risk register and explicit proof-of-concept gates.
10. Owner approval of the proposed stack and any licensed/third-party dependency.

M1 physical hardware gates remain separate prerequisites. M3 architecture can be reviewed while those tests are pending, but implementation of the Soundcraft adapter or safety-critical control paths cannot be declared hardware-verified until those tests pass.

## 13. Open decisions and proof-of-concept gates

- Confirm whether Compose Multiplatform should be the shared UI framework or Android-native UI with later native clients.
- Validate Ktor/local WebSocket behavior on Android Wi-Fi AP, home router, iOS and Windows desktop; confirm the real transport security characteristics.
- Build a Ui12-only protocol proof: device info, initial sync, fader, mute, gain, phantom-power read-back, AUX send, EQ and reconnect.
- Validate protocol library coverage versus physical Ui12 behavior; package version 7.1.0 is reference material, not a dependency approval.
- Test Android USB stereo input on the minimum supported target-device matrix; do not promise 32-channel Android input.
- Test Ui24R multichannel USB on Windows with actual device drivers and stream-format inspection.
- Prototype a minimal C++ DSP graph and compare JUCE versus a small custom engine.
- Verify JUCE host formats and licensing on actual target platforms; if not, scope explicit native host adapters.
- Decide Android third-party plug-in format only after a working proof-of-concept and distribution-policy review.
- Confirm whether local database should use SQLDelight or a platform-specific SQLite wrapper after testing migrations and backup/restore.

## 14. References

- Soundcraft Ui Series manuals, firmware and product references: https://www.soundcraft.com/en-US/get-started/ui-series.html
- Soundcraft/HARMAN Ui Series FAQ (local connection and product behavior): https://harman.helpjuice.com/sc-ui-series/ui-series-digital-mixers-faq
- Community Soundcraft Ui protocol library and documentation (MIT; not affiliated with Soundcraft): https://github.com/fmalcher/soundcraft-ui and https://fmalcher.github.io/soundcraft-ui/
- Package status/version: https://www.npmjs.com/package/soundcraft-ui-connection
- Android USB Audio Class: https://source.android.com/docs/core/audio/usb
- Android USB host APIs: https://developer.android.com/develop/connectivity/usb/host
- Android low-latency audio / Oboe: https://source.android.com/docs/core/audio/latency/app
- Kotlin Multiplatform and Compose platform stability: https://kotlinlang.org/docs/multiplatform/supported-platforms.html
- JetBrains Compose Multiplatform compatibility and supported targets: https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html
- Apple AUv3 hosting: https://developer.apple.com/documentation/audiotoolbox/incorporating-audio-effects-and-instruments
- Steinberg VST3 SDK: https://github.com/steinbergmedia/vst3sdk
- JUCE platform/plug-in hosting overview and licensing: https://juce.com/features/ and https://juce.com/get-juce/
- Microsoft low-latency Windows audio and WASAPI exclusive-mode guidance: https://learn.microsoft.com/en-us/windows-hardware/drivers/audio/low-latency-audio and https://learn.microsoft.com/en-us/windows/win32/coreaudio/exclusive-mode-streams

---

**Scope notice:** No application code, build configuration, hardware integration, database migration or live mixer command is part of this architecture document.


## Owner approval record

The owner granted standing technical and implementation approval on **2026-12-12**. The approved baseline is Kotlin Multiplatform + Compose Multiplatform; native Kotlin Soundcraft adapter; SQLite local-first persistence; audio acquisition independent from mixer control; shared C++ DSP core with native audio backends; AUv3 on iOS and VST3 on Windows as platform-specific hosting directions. Android third-party plug-in hosting and multichannel USB remain proof-of-concept-only. Physical Ui12/Ui16/Ui24R validation remains mandatory and is not replaced by this approval.
