# MixCraft M3 — Architecture Decision Log

**Status:** OWNER-APPROVED — M3 architecture decisions  
**Version:** 0.1.0  
**Date:** 2026-12-12  
**Milestone:** M3 — Architecture and technical specifications

This log records the owner-approved M3 architecture baseline. Proof-of-concept and physical hardware gates remain open where stated.

## 1. Summary of recommended decisions

| ID | Decision area | Recommendation | Status |
|---|---|---|---|
| ADR-M3-01 | Application architecture | Modular monolith with shared Kotlin domain/application modules | Owner-approved |
| ADR-M3-02 | Cross-platform UI | Kotlin Multiplatform + Compose Multiplatform; Android first | Owner-approved |
| ADR-M3-03 | Mixer protocol | Native Kotlin Soundcraft Ui adapter; community library used as reference/test harness only | Owner-approved |
| ADR-M3-04 | Source of truth and commands | Mixer-confirmed state store + serialized command queue + read-back reconciliation | Owner-approved |
| ADR-M3-05 | Local data | SQLite-backed local-first repositories; no cloud dependency for mixer control | Owner-approved |
| ADR-M3-06 | Audio acquisition | Independent platform audio backends, separate from mixer WebSocket control | Owner-approved |
| ADR-M3-07 | DSP | Shared C++ processing engine, platform audio backends; custom C++ core first | Owner-approved |
| ADR-M3-08 | Plug-in hosting | AUv3 iOS and VST3 Windows direction; Android remains proof-of-concept-only; no JUCE dependency in M4 | Approved direction; proof required |
| ADR-M3-09 | Android USB audio | Support tested stereo baseline; multichannel only after device proof | Owner-approved |
| ADR-M3-10 | Backend/cloud | No backend required for local-control MVP | Owner-approved |

## 2. ADR-M3-01 — Modular monolith, not microservices

**Context:** The first product operation happens on a local venue network and one user device controls a Soundcraft mixer. Splitting this into remote services would add network dependencies and failure modes to the live control path.

**Options:**

| Option | Advantages | Disadvantages |
|---|---|---|
| Modular monolith with clear module boundaries | Simple deploy/debug/release; local-first; strong test seams | Must enforce module boundaries in build and code review |
| Distributed services / microservices | Independent deployment and scaling | Unneeded operational burden; would introduce service availability into live local control |
| Browser/server architecture | Potential reuse of web UI and server-side workflows | Does not fit the approved Android-first native console and local audio requirements |

**Recommendation:** one application per platform with modules for shared domain, application use cases, mixer adapter, local data, audio and plug-in hosting. No service split in MVP.

**Revisit when:** community distribution, cloud sync or multi-site management becomes a material user requirement.

## 3. ADR-M3-02 — Kotlin Multiplatform + Compose Multiplatform UI

**Context:** Android is first, with iOS and Windows planned. MixCraft requires a high-density, custom console UI and consistent behavior across devices. Kotlin and Compose are already familiar to the project owner from other Android work, but that preference does not remove platform-specific audio integration work.

**Options:**

| Option | Strengths | Trade-offs |
|---|---|---|
| **Kotlin Multiplatform + Compose Multiplatform** | Shared Kotlin domain and UI; Compose-style custom controls; Android/iOS/desktop targets; direct access to native APIs | Platform-specific audio/plug-in adapters remain necessary; Windows dependency compatibility must be checked |
| Flutter + Dart | Mature shared UI workflow and broad device targets | Audio, USB and plug-in hosting still require Kotlin/Swift/C++ native modules; adds a Dart/native boundary to a Kotlin-focused plan |
| Separate native UI per platform | Strongest platform-specific conventions and API access | Duplicated console, accessibility and interaction logic; larger long-term UI maintenance cost |

**Recommendation:** Kotlin Multiplatform for shared domain/application logic and Compose Multiplatform for a shared Android/iOS/Windows desktop UI. Ship Android first and keep native escape hatches for audio/plug-in integration.

**Evidence:** JetBrains lists Compose Multiplatform as stable for Android, iOS and desktop (Windows uses the desktop JVM target). Android's Jetpack library platform support tiering is more conservative for Windows, so each non-core dependency must be checked rather than assuming every Jetpack library works on Windows. Sources: [Compose platform stability](https://kotlinlang.org/docs/multiplatform/supported-platforms.html), [Compose compatibility/platform targets](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html), [Android KMP support tiers](https://developer.android.com/kotlin/multiplatform/).

**Proof required:** build a small vertical slice with console navigation, a custom fader control, TalkBack semantics, keyboard navigation and Windows resize behavior on all three targets before locking the full UI stack.

## 4. ADR-M3-03 — Soundcraft protocol adapter is native, not a JavaScript runtime dependency

**Context:** The current repository has no application source code. The external `soundcraft-ui-connection` package is a TypeScript/JavaScript library. It is a valuable protocol reference but not a native Kotlin dependency.

**Options:**

| Option | Advantages | Disadvantages |
|---|---|---|
| Embed/bridge the JavaScript library into each native client | Reuse existing helper APIs | Adds a JS runtime/bridge, makes native lifecycle/debugging harder, ties control behavior to a community library |
| Port the verified protocol behavior into a Kotlin adapter | Native coroutines/flows, testable boundary, clear model capability handling | Requires protocol fixtures and physical-device validation |
| Use browser control inside a WebView | Quick screen reuse | Less control over state/command reconciliation, audio integration and platform UX; not recommended |

**Recommendation:** implement a native Kotlin adapter only after M1 physical evidence and protocol fixtures exist. Use the community project as reference/test harness. Do not claim Soundcraft endorsement or complete feature coverage.

The public library currently documents Ui12, Ui16 and Ui24R support, WebSocket communication, connection status, device information, command/feedback streams and an MIT license. Its author explicitly states the project is community-maintained, not associated with Soundcraft and potentially incomplete. The package listing currently shows version 7.1.0. Sources: [library docs](https://fmalcher.github.io/soundcraft-ui/), [GitHub source](https://github.com/fmalcher/soundcraft-ui), [NPM package](https://www.npmjs.com/package/soundcraft-ui-connection).

**Important reference-only observations to test:**
- `connect()` resolves when the connection opens but the documented connection method does not reject on errors; the documented status stream carries errors.
- Device-info surfaces include model, firmware and a model-derived capability object.
- Shows/snapshots/cues are requested per client and are not part of global state; save operations can overwrite existing items without confirmation.
- Ui24R matrix slots, hardware input patching and certain EQ options differ from Ui12/Ui16.
- Gain dB conversion may differ from the original browser UI.

These observations are not a substitute for a physical test record.

## 5. ADR-M3-04 — Mixer state reconciliation and command queue

**Context:** The app operates physical hardware. The local UI may be ahead of, behind or in conflict with the mixer because of network delay, device feedback or another control client.

**Options:**

| Option | Advantage | Risk |
|---|---|---|
| Optimistic UI; assume command success after transmit | Feels fast | Can misrepresent the live console |
| Wait only for a transport callback | Simple | A transport write is not necessarily hardware-applied state |
| **Mixer read-back/feedback reconciliation** | Accurate source-of-truth model | Some actions may remain pending/unknown until feedback or a fresh sync arrives |

**Recommendation:** use the third model. Every write moves through a local lifecycle. The mixer is authoritative. On disconnect, cancel unsent writes, mark in-flight writes unknown, change session epoch and fully resynchronize before writes resume.

**Acceptance criterion:** no user-visible value is labelled confirmed until matching mixer-originated state is observed.

## 6. ADR-M3-05 — Local SQLite first; no cloud dependency

**Context:** Owner approved local-first authentication. Live mixer control must keep working without an internet connection or signed-in account.

**Recommendation:**
- Local SQLite-backed repositories for settings, shows metadata, presets, calibration profiles and local analysis manifests.
- Mixer live state is read from the mixer each session; local copies are cache only.
- Local app presets and mixer-native shows/snapshots are separate entity types.
- No cloud identity, sync, community or remote database is required for local mixing MVP.
- If cloud features are introduced later, they must be optional and must not enter the live command path.

**M4 persistence selection:** SQLDelight 2.4.1 is the selected KMP/SQLite implementation candidate. Its schema, Android driver, migration/export behavior and platform support must pass M4 tests before it becomes a release dependency.

## 7. ADR-M3-06 — Audio acquisition is a separate subsystem

**Context:** The mixer control WebSocket is not a digital PCM input. Phone microphone, USB audio, imported files and direct mixer audio have different permissions, timing, format and calibration requirements.

**Recommendation:** model each source as an explicit `AudioSourceDescriptor` and `AudioCaptureSession`. Do not show live spectrum data until actual frames are flowing. Do not claim that USB multichannel is available on Android because the connected mixer can be controlled.

**Evidence:**
- AOSP documents a validated Android USB Audio Class 1 host subset with PCM and 1–2 channels; more advanced capability is explicitly not validated in that baseline: [AOSP USB audio](https://source.android.com/docs/core/audio/usb).
- AOSP recommends Oboe for lowest-latency Android audio: [Android low-latency audio](https://source.android.com/docs/core/audio/latency/app).
- Android USB host access is device-hardware-dependent and requires user permission: [USB host APIs](https://developer.android.com/develop/connectivity/usb/host).

## 8. ADR-M3-07 — Shared C++ DSP core with native platform audio backends

**Context:** MixCraft requires real-time DSP but cannot block the mixer-control connection, UI or local store. Sample-level processing needs predictable buffer ownership and native audio I/O.

**Options:**

| Option | Strengths | Trade-offs |
|---|---|---|
| C++ DSP core + native platform backends | Explicit control over callback, memory and buffer behavior; portable DSP algorithms | More native build/toolchain and interop work |
| JUCE for complete audio engine and plug-in integration | DSP utilities, multiple host formats and target platforms | Licensing tier, platform format matrix and bridge/UI integration must be verified |
| Kotlin/Swift/Dart-only processing | Simpler application code | Not recommended for hard real-time audio processing in the UI/application runtime |

**Recommendation:** keep a shared C++ DSP/graph boundary and platform-native device backends. Evaluate JUCE against a small custom C++ DSP prototype before selecting a dependency. Android's low-latency backend should use Oboe/AAudio where available; Apple uses Core Audio/AVAudioEngine; Windows uses WASAPI, with ASIO an optional driver-specific path.

This is not a measured latency claim. A hardware/device proof-of-concept must establish buffer size, sample rate, CPU, xruns and latency.

## 9. ADR-M3-08 — Third-party plug-in host is format- and platform-specific

**Context:** Owner-approved product scope includes both MixCraft-native DSP and external plug-in hosting. There is no reason to assume one plug-in format is equally available on all target platforms.

**Recommendation:**
- Keep MixCraft-native DSP available independently from any plug-in SDK.
- Expose a plug-in-host port with per-platform capabilities.
- Evaluate AUv3 host integration for iOS and VST3 for Windows.
- Keep Android third-party plug-in hosting as a proof-of-concept gate until a working format/runtime and distribution approach are demonstrated.
- Never show plug-in actions for an unsupported platform/format.
- Require user trust/permission and failure isolation for executable plug-ins.

Apple documents AUv3 plug-in hosting and notes that extensions run out-of-process; Steinberg's VST3 SDK lists Windows, macOS, iOS and Linux platforms but does not list Android among supported build targets. JUCE advertises a wider multi-format host API and is a candidate, but the actual format/platform combination must be validated. Sources: [Apple AUv3 hosting](https://developer.apple.com/documentation/audiotoolbox/incorporating-audio-effects-and-instruments), [VST3 SDK](https://github.com/steinbergmedia/vst3sdk), [JUCE features](https://juce.com/features/).

### JUCE licensing gate

JUCE currently offers a Starter tier with a stated revenue cap and paid Indie/Pro tiers. This is a commercial licensing consideration, not a final recommendation to purchase. Validate the project's planned revenue/use case against the full EULA before adopting JUCE. Source: [JUCE licensing](https://juce.com/get-juce/).

## 10. ADR-M3-09 — Android USB multichannel remains experimental

**Recommendation:** qualify phone mic, imported files and tested stereo USB interfaces first. A multichannel direct feed from Ui24R is not part of the Android baseline until a device/firmware/USB host matrix passes. Use Windows desktop as the first proof target for Ui24R 32×32 USB if the actual driver and interface path can be verified.

This reflects AOSP's documented Android UAC1 host baseline of one or two channels, not a claim that no Android device could ever support more. Advanced capability requires direct testing.

## 11. ADR-M3-10 — No cloud backend for local-control MVP

**Recommendation:** the first release has no mandatory remote API, account system or multi-tenant service. Future sync/community features must be a separate product phase with their own privacy, auth, storage, retention and deletion contracts.

## 12. Owner approval record

The owner granted standing approval for the M3 technical baseline on **2026-12-12**:

1. Kotlin Multiplatform + Compose Multiplatform; Android first.
2. Native Kotlin Soundcraft Ui adapter; the community protocol project remains reference/test material, not an official API or production runtime dependency.
3. SQLite local-first storage with no required cloud account/backend for local mixer control; SQLDelight 2.4.1 selected for the M4 persistence spike.
4. Shared C++ DSP core and native platform audio backends; start with a small custom C++ engine and do not add JUCE in M4.
5. AUv3 iOS and VST3 Windows are the target plug-in directions; Android hosting remains experimental and hidden unless proven.
6. Android USB stereo capture is the initial test scope; multichannel remains experimental and must be proven per device/interface.

This approval authorizes M4 project foundation work. It does not waive M1 physical hardware validation or the M5 command-safety acceptance gate.
