# MixCraft M3 — Proof-of-Concept Plan

**Status:** OWNER-APPROVED — M3 proof-of-concept plan  
**Version:** 0.1.0  
**Date:** 2026-12-12  
**Milestone:** M3 — Architecture and technical specifications  
**Source branch:** `docs/m3-architecture-baseline`

> The owner approved this plan on 2026-12-12. It defines the smallest technical experiments needed to turn the M3 baseline into evidence-backed implementation decisions. It is not a production implementation or a claim that any experiment has passed.

## 1. Current repository baseline

The inspected `main` branch currently contains the README and planning documents only. No Android, iOS, Windows app modules, Gradle wrapper, NDK setup, Xcode project, package manifest for MixCraft, database migrations or hardware adapter implementation were found.

The M3 technical baseline is approved. M4 begins by creating a reproducible Android-first project skeleton and validating the selected toolchain. Do not assume that a dependency or build pipeline has passed until CI proves it.

## 2. Experiment sequence

| Spike | Question answered | Target | Outcome |
|---|---|---|---|
| POC-01 — UI/platform shell | Can the approved console UI be shared without sacrificing native behavior? | Android, Windows, iOS | Compose Multiplatform vertical slice and compatibility matrix |
| POC-02 — Mixer transport | Can native Kotlin connect, identify, sync and reconcile Ui12 state safely? | Android + physical Ui12 | Native adapter proof and protocol fixture corpus |
| POC-03 — Android audio capture | Can Android capture phone mic and tested stereo USB input reliably? | Android phone/tablet | Oboe capture sample with negotiated format and measured latency |
| POC-04 — DSP engine | Can a native C++ engine process audio with stable callback behavior? | Android first; desktop host harness | Minimal graph, parameter handoff and performance report |
| POC-05 — Plug-in host | Which host/format combination is viable on each platform? | Windows, iOS, Android experiment | Platform/format decision record |
| POC-06 — Local persistence | Can local data migrate, export and recover without cloud access? | Android first | SQLite schema and migration/export tests |

Run POC-01 and POC-02 as separate vertical slices. Do not begin POC-04 or POC-05 until POC-03 establishes an actual audio source and output path.

## 3. POC-01 — Kotlin Multiplatform + Compose Multiplatform

### Objective

Prove that a small product shell can run on Android, Windows desktop and iOS while sharing domain/application state and preserving native platform access.

### Scope

- Create a clean Compose Multiplatform project scaffold.
- Use the approved MixCraft M2 design tokens.
- Build only three representative screens: local mixer connection, compact console with four channel strips, and selected-channel inspector.
- Use a fake in-memory mixer repository, clearly labelled as test data.
- Provide a shared connection/state model and one shared navigation model.
- Test Android screen rotation, Windows resize and iOS size/orientation behavior.
- Test TalkBack/VoiceOver semantics and Windows keyboard focus.
- Keep native audio APIs and mixer transport behind interfaces.

### Current platform facts

- Kotlin Multiplatform core lists Android, iOS and desktop JVM as stable.
- Compose Multiplatform's current compatibility documentation lists Android, iOS and desktop/Windows targets. The current 1.13.0 compatibility page lists Windows 10 and iOS 14 as minimum versions for those targets.
- Android Jetpack library multiplatform support must be checked component-by-component; the whole Android Jetpack ecosystem is not automatically available on Windows or iOS.

Sources: [Kotlin Multiplatform platform stability](https://kotlinlang.org/docs/multiplatform/supported-platforms.html), [Compose Multiplatform compatibility](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html), [Android KMP support tiers](https://developer.android.com/kotlin/multiplatform/).

### Acceptance

- One domain model drives all three platform surfaces.
- The same navigation and selected-channel state behavior is preserved.
- Android native permissions and platform audio integration remain accessible.
- Windows can resize and operate with mouse/keyboard without breaking channel-strip density.
- iOS build and run are demonstrated on a real iOS simulator/device using Xcode.
- No hardware control buttons appear enabled from fake data.

### Fail conditions

- A critical UI or state dependency is only available on Android and has no acceptable abstraction.
- Windows desktop cannot maintain the required console density or interaction performance.
- Platform-specific code leaks into the shared domain layer.

## 4. POC-02 — Native Kotlin mixer transport and Ui12 adapter

### Objective

Prove that a native Kotlin transport can implement the verified control/state subset without embedding a JavaScript runtime in the Android app.

### Scope

- Define a transport interface with open, close, send, receive, timeout and structured error behavior.
- Create a fake mixer server/transport for deterministic tests.
- Implement parser tests only from documented or captured protocol fixtures.
- Add model/firmware identity read and initial-state synchronization.
- Implement a limited proof subset after fixture review: fader, mute, gain and phantom-power state read/write.
- Add command lifecycle and session epoch behavior from the M3 contracts.
- Compare every physical result with the official browser UI.

### Dependency and reference boundary

The public `soundcraft-ui-connection` library is TypeScript/JavaScript. Its repository documentation and source are reference/test material; the package is not a native Kotlin dependency. A native adapter must not copy guessed endpoints or payloads. The community library's MIT licence also requires preserving the copyright/licence notice if any code is reused, but this plan recommends protocol-behavior reimplementation from verified evidence rather than importing the JS package.

Reference: [soundcraft-ui-connection repository](https://github.com/fmalcher/soundcraft-ui).

### Acceptance

- Connection errors are explicit domain events.
- Model and firmware are detected before capability enablement.
- Initial sync completes before write controls become available.
- Every proof command is confirmed by mixer-originated read-back.
- A dropped write becomes UNKNOWN, never auto-replayed.
- Reconnect increments the session epoch and rejects old-session frames.
- A second client changing the same control is reflected from mixer state.
- Ui12 physical tests are recorded in the M1 test log.

### Fail conditions

- Any proof command requires guessed protocol payloads.
- The physical device result cannot be reconciled with the browser UI.
- A command is shown as applied after transmit without read-back.
- The transport or adapter cannot distinguish stale events from the active session.

## 5. POC-03 — Android mic and USB stereo capture

### Objective

Prove the independent audio-source path required by Analyzer. This POC does not connect to mixer control.

### Scope

- Android phone microphone capture with explicit permission and active-state indicator.
- Imported WAV/PCM file source with metadata and format validation.
- At least one tested USB stereo audio interface on the target Android phone/tablet matrix.
- Oboe-based capture backend with negotiated sample rate, channel count, sample format and buffer size.
- Capture diagnostics: dropped frames, xruns/overruns, device changes and callback timing.
- A simple real-signal RMS/spectrum test display using captured PCM; no simulated meter data.

### Platform constraints

AOSP's validated USB Audio Class 1 host subset documents PCM, enumerated sample rates/bit depths and channel count 1 or 2. It explicitly does not claim more advanced unvalidated channel capabilities. Oboe is Android's recommended low-latency native audio library and uses AAudio on Android 8.1/API 27+.

Sources: [AOSP USB audio](https://source.android.com/docs/core/audio/usb), [AOSP low-latency audio](https://source.android.com/docs/core/audio/latency/app).

### Acceptance

- Capture starts only after permission and selected-source confirmation.
- The actual negotiated stream format is shown to the user.
- The source can be stopped and restarted without retaining stale buffers.
- USB disconnect and route change are handled safely.
- A 30-minute run on each selected test device has no crash, deadlock or unbounded buffer growth; any xrun is counted and reported.
- Latency is measured and documented using a loopback method where the hardware supports it. Do not claim an absolute latency threshold without the measurement setup.
- Calibration status is explicit. The phone microphone is not labelled a calibrated measurement microphone.

### Fail conditions

- Audio callbacks block or allocate unpredictably.
- The app fabricates data after source loss.
- A selected device's supported channels/sample rates are misreported.

## 6. POC-04 — C++ DSP engine and Oboe backend

### Objective

Prove the minimal processing engine boundary before building broad native DSP or third-party plug-in hosting.

### Scope

- Native C++ engine with input, gain, meter, bypass and output nodes.
- Android Oboe input/output backend.
- Preallocated audio buffers and bounded parameter/event queue.
- Shared domain parameter model mapped to native DSP parameters.
- Graph validation and safe graph activation at an audio-block boundary.
- Callback metrics: duration, sample rate, block size, xrun count and CPU load.

### Acceptance

- Audio callback uses no network, database, file I/O, UI dispatch or blocking locks.
- A graph with supported channel topology activates; an invalid graph is rejected without replacing the active graph.
- Parameter updates do not tear or allocate in the callback.
- Device disconnect or format change produces a controlled stop/bypass state.
- A 30-minute target-device run produces a captured CPU/xrun report.
- p95/p99 callback duration stays below the callback time budget for the negotiated buffer. The measured buffer/time values are included in the report.

### Fail conditions

- DSP stability relies on optimistic assumptions or synthetic callback metrics.
- A plug-in can block the engine callback.
- Graph update failure damages the last valid graph.

## 7. POC-05 — Plug-in host and JUCE decision

### Objective

Determine the minimal practical third-party plug-in strategy without committing to a cross-platform library on marketing claims alone.

### Options to test

| Option | Potential benefit | Principal risk |
|---|---|---|
| JUCE-based audio engine/host | Shared audio/DSP toolkit and plug-in host functionality | License tier, platform format matrix, JNI/native interop and product fit |
| Custom C++ DSP + native host APIs | Explicit control, less dependency lock-in | Larger platform-specific engineering scope |
| Native platform host only | Platform-aligned APIs and formats | Reduced cross-platform code reuse |

### Platform/format starting assumptions

- **iOS:** test AUv3 hosting through Apple's Audio Unit APIs. Apple documents the AUv3 app-extension model and asynchronous plug-in instantiation.
- **Windows:** test VST3 hosting with Steinberg's current SDK.
- **Android:** no third-party plug-in format is selected. Prove a candidate before exposing plug-in hosting in the product UI.

The current VST3 SDK repository identifies VST 3 SDK 3.8.x and its supported platform matrix, including Windows, macOS, iOS and Linux; Android is not listed. The current SDK also includes AUv3 and AU wrapper components. This is a plug-in SDK/format support statement, not proof that a complete host is available in MixCraft.

Sources: [Apple AUv3 host sample](https://developer.apple.com/documentation/audiotoolbox/incorporating-audio-effects-and-instruments), [Steinberg VST3 SDK](https://github.com/steinbergmedia/vst3sdk).

### JUCE commercial consideration

As checked on 2026-12-12, JUCE lists:
- Starter: free with revenue up to $20,000;
- Indie: $40/user/month or $800 perpetual with revenue up to $300,000;
- Pro: $175/user/month or $3,500 perpetual with unlimited revenue.

Check the actual EULA and current terms before adopting it. These prices are not a purchase approval or legal interpretation.

Source: [JUCE licensing and tiers](https://juce.com/get-juce/).

### Acceptance

- Audio graph and mixer control remain separate if a plug-in crashes.
- Plug-in scanning/instantiation occurs off the audio callback.
- Format availability is returned by platform host capabilities, never hard-coded as universal.
- Plugin crash, invalid format, missing binary and latency mismatch each have testable recovery behavior.
- Licence and platform distribution requirements are reviewed before commercial use.

## 8. POC-06 — Local data and migration

### Objective

Validate the local-first persistence boundary before choosing and shipping a database library.

### Scope

- SQLite schema for device alias, user settings, MixCraft presets, calibration metadata and file manifests.
- Versioned export/import for MixCraft-owned presets only.
- Migration and rollback tests using synthetic versioned fixtures.
- Interrupted-write and corrupt-file recovery.
- Explicitly separate local MixCraft presets from mixer-native Show/Snapshot/Cue entities.

### Acceptance

- Local-control launch works offline without identity/authentication.
- A failed migration does not destroy the original database.
- Imported data is schema- and hardware-compatibility-checked.
- No cached mixer value is labelled current after a session ends.
- Users can export/delete local MixCraft-owned data.

## 9. Resource and tooling assumptions

| Capability | Required environment |
|---|---|
| Android build and device tests | Android Studio, JDK/Gradle, Android SDK/NDK, USB host-capable target device |
| iOS build and simulator/device validation | macOS, Xcode, iOS SDK and a code-signing setup for device deployment |
| Windows desktop/audio validation | Windows 10+ host, Visual Studio/MSVC toolchain and selected audio interface/drivers |
| Physical mixer validation | Owner-controlled Ui12 first; Ui16/Ui24R access later |
| USB/audio capture validation | Target phone/tablet, tested USB audio interface, appropriate cabling and loopback measurement setup |
| Plug-in validation | Platform-specific test plug-ins, plugin SDKs, test host and licence review |

A lack of local macOS or Windows hardware does not prove that those platforms are unsupported; it means those platform acceptance gates have not yet been run.

## 10. Decision record produced by these POCs

The POCs should result in a signed-off comparison table with:
- actual supported platform/build matrix;
- dependency versions, licence and maintenance burden;
- device-specific audio format and latency data;
- Ui12 protocol fixture coverage and physical test outcome;
- crash/reconnect/failure test results;
- performance report and known limitations;
- final chosen stack and rejected alternatives.

## 11. Non-goals

- No production UI implementation.
- No write-capable mixer adapter beyond controlled physical proof.
- No claims that Android supports Ui24R 32-channel USB.
- No promise of third-party Android plug-in hosting.
- No cloud backend or account system.
- No production/release readiness claim.
