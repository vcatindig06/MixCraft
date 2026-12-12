# MixCraft M3 — Security, Reliability and Verification Plan

**Status:** OWNER-APPROVED — M3 security and verification gates  
**Version:** 0.1.0  
**Date:** 2026-12-12  
**Milestone:** M3 — Architecture and technical specifications  
**Scope:** Android first; iOS and Windows follow

## 1. Security and privacy objectives

MixCraft controls physical audio equipment and may process microphone or programme audio. The priority order is:

1. prevent unintended mixer state changes;
2. keep local network control restricted to the selected mixer;
3. prevent unverified or stale state from being represented as confirmed;
4. protect local recordings, presets, calibration data and diagnostics;
5. isolate third-party executable plug-in code from unrelated app functionality;
6. keep local mixer operation independent of a cloud account.

No remote backend or online account is required for the local-control MVP.

## 2. Threat model

| Threat / failure | Impact | Required mitigation | Verification |
|---|---|---|---|
| Rogue or wrong device appears in discovery | Commands reach the wrong mixer | Show endpoint/model before connect; do not enable writes until identity and initial sync pass | Wrong-model and duplicate-device tests |
| Local network is untrusted/open | Nearby party may observe or manipulate traffic if protocol is unauthenticated or unencrypted | Warn on untrusted network; restrict endpoint policy; verify actual mixer transport security; no public relay | Network capture and threat review |
| Protocol frame is malformed or unexpected | Crash, incorrect state or invalid control | Length/type/range validation; model-aware parser; unknown-frame handling | Fuzz/property tests and captured fixtures |
| Stale command is replayed after reconnect | Unexpected physical change | Session epochs; cancel unsent commands; in-flight writes become UNKNOWN; read-back before retry | Drop connection at every command stage |
| Multiple controllers modify same value | Conflicting values or display drift | Mixer feedback is authoritative; detect conflicting read-back; refresh/resolve state | Two-client hardware test |
| Unsupported command sent to a model | No-op or unsafe state | Capability gate enforced in domain and adapter, not only UI | Negative capability matrix tests |
| Phantom power/routing/master output changed accidentally | Equipment or live-mix risk | Explicit context, confirmation and read-back; never toggle blindly | UI and physical hardware safety tests |
| Snapshot saved over an existing item | User data overwritten | Detect name collision, show overwrite confirmation and verify result | Duplicate-name and interrupted-save tests |
| Malicious/unstable plug-in | Crash, data access or audio engine failure | Allow-list/trust status, explicit user action, host isolation where available, crash containment, safe bypass | Malformed plug-in, crash and timeout tests |
| Imported file malformed | Crash or oversized resource use | File type/size limits, decoder isolation, streaming decode, parse failure UX | Corrupt/oversized/unsupported media tests |
| Microphone or USB captured without consent | Privacy breach | Contextual permissions, explicit capture control and visible active state | Permission-denied and backgrounding tests |
| Local data corrupted during upgrade | Presets/configuration loss | Transactional migrations, backup/restore and export | Migration, rollback and power-loss tests |
| Diagnostic log exposes private information | Venue/network or audio privacy leak | Redact SSID, IP, credentials, audio payload and personal filenames by default | Log redaction tests |

### Trust assumptions

- A venue LAN is not inherently trusted.
- The Soundcraft Ui protocol security properties must be verified from real hardware and protocol inspection. Do not assume encryption, authentication or replay protection.
- The app's local role/performer restrictions are not a substitute for a mixer-enforced permission boundary. Until that boundary is verified, performer mode should be treated as a constrained MixCraft UI, not a secure tenant boundary against a user with direct mixer access.
- The community connection library is third-party reference code and not vendor-supported.
- Plug-ins are executable code, not inert data.

## 3. Network and command safeguards

### Endpoint policy

- Default to the local network connection explicitly selected by the user.
- Keep recent endpoint records local and user-removable.
- Do not scan arbitrary internet address ranges.
- Discovery must not trigger a write command.
- Show model and firmware after identification; use a read-only or recovery state if identification is incomplete.
- Re-validate endpoint identity after reconnect.
- Never log raw credentials or unrestricted protocol payloads in production diagnostics.

### Command policy

Every write must pass:

1. active session check;
2. active session epoch check;
3. current model/firmware capability check;
4. parameter range/unit validation;
5. current-state freshness check where needed;
6. action-specific confirmation policy;
7. serialized per-session command queue;
8. transmit;
9. matching mixer read-back;
10. outcome publication.

A socket write, successful coroutine completion or optimistic UI animation is not command success.

### Retry policy

| Command type | On timeout/disconnect |
|---|---|
| Read/query | Safe retry after reconnect, subject to adapter rules |
| Absolute continuous setter | Read actual state, then retry only if still desired and session is current |
| Relative change/toggle | Never blindly replay; read state and ask/derive a new absolute target |
| Phantom power / routing / snapshot recall / master output | Mark unknown, re-read, require deliberate user decision before another write |

The app must not queue hardware writes for execution after the connection returns.

## 4. Audio safety and real-time requirements

- Microphone, USB and imported-file source permissions are granted only in the corresponding user flow.
- Recording/capture has a visible active indicator and a clear stop action.
- Audio capture is stopped or placed in a defined safe state when the input device disappears.
- The audio callback performs no network I/O, database access, file I/O, logging, blocking lock acquisition or dynamic memory allocation.
- Audio graph updates are staged and committed at a safe block boundary.
- Processing graphs are validated for channel layout, sample rate, supported parameters and latency before activation.
- Meter/RTA/latency values are only shown when generated from the actual source and actual signal path.
- An uncalibrated phone microphone cannot produce a calibrated SPL/absolute room-response claim.
- Output routing to the mixer requires an explicit supported physical or digital path. A live mixer-control socket is never treated as an audio output path.
- Plug-in crash, invalid format or processing deadline miss must lead to a controlled bypass/stop behavior, not a hung audio callback.

### Audio metrics to record locally

- negotiated sample rate and channel count;
- actual buffer/block size;
- callback duration and deadline misses;
- xrun/underrun/overrun count;
- measured capture/playback latency where a loopback method exists;
- DSP CPU load;
- plug-in-reported and graph-measured latency;
- source route changes and device disconnects.

Performance targets will be set from measured device baselines. No latency figure is declared achieved by this specification.

## 5. Verification strategy

### 5.1 Unit and property tests — no hardware required

| Component | Required tests |
|---|---|
| Capability registry | Model/firmware lookup, unknown model and unknown firmware behavior, feature gating |
| Value converters | Fader, gain dB, EQ frequency/Q/gain; boundary and round-trip tests against verified fixtures |
| Protocol decoder | Valid frames, malformed frames, unknown fields, invalid numbers and out-of-range values |
| Command queue | Ordering, continuous coalescing, bounded queue, cancellation and stale epoch rejection |
| Read-back reconciliation | Match, mismatch, timeout, duplicate update and conflicting controller update |
| Local storage | Migration, rollback, export/import, corrupt file and duplicate preset/snapshot names |
| DSP graph | Invalid graph rejected, supported graph commits, graph rollback/bypass, format mismatch |
| Plugin host interface | Unsupported format, scan error, instantiate failure, missing binary and crash signal |
| Audio source negotiation | Unsupported sample rate/channel count and permission failure |
| Accessibility state model | Status labels and non-color state representation |

### 5.2 Protocol fixture tests — no live writes

Build a versioned fixture corpus from:
- published community protocol reference behavior;
- raw frames captured from an owner-controlled mixer session;
- expected model/firmware capability responses;
- state changes observed in the official browser UI.

Each fixture must record source, capture date, model, firmware and intended assertion. Sanitise network and identity details. Tests must never depend on guessed message names or fabricated payloads.

### 5.3 Fake transport integration tests

Use an in-memory or loopback transport to inject:
- open/close/error/reconnect sequences;
- delayed feedback;
- missing read-back;
- malformed frames;
- stale events from the previous epoch;
- multiple concurrent controllers;
- writes that reach the fake mixer but lose the acknowledgment path;
- a command accepted with a normalized value different from the requested value.

The expected outcome is determined by the observed state, not by the write result.

### 5.4 Physical hardware-in-the-loop matrix

| Test | Ui12 | Ui16 | Ui24R | Gate |
|---|---|---|---|---|
| Identify model and firmware | Required | Required later | Required later | M1 |
| Initial state load before enabling writes | Required | Required later | Required later | M1 |
| Fader/mute/solo round-trip against official browser UI | Required | Required later | Required later | M1 |
| Gain conversion and displayed dB comparison | Required | Required later | Required later | M1 |
| Phantom-power mapping and read-back | Required | Required later | Required later | M1 |
| AUX/FX send and EQ/dynamics mapping | Required | Required later | Required later | M1 |
| VU/meter channel and tap mapping | Required | Required later | Required later | M1 |
| Connection loss during a write | Required | Required later | Required later | M1/M3 |
| Reconnect and state reconciliation | Required | Required later | Required later | M1/M3 |
| Multiple controllers changing same value | Required | Required later | Required later | M1/M3 |
| Snapshot save/overwrite/recall | Required | Required later | Required later | M3 |
| Model-specific features / Ui24R matrix and patching | N/A | Partial | Required | M1/M3 |

A physical test record must include mixer model, firmware, test date, protocol adapter revision, actual state before/after, official-browser comparison, expected/actual result and tester. A simulator pass does not substitute for a hardware pass.

### 5.5 Audio hardware tests

| Source | Android | iOS | Windows |
|---|---|---|---|
| Built-in microphone | Device-specific capture/permission | Device-specific capture/permission | Device-specific capture/permission |
| Imported file | Decode/seek/channel mapping | Decode/seek/channel mapping | Decode/seek/channel mapping |
| USB stereo interface | UAC1/host route/channel/sample-rate matrix | USB/Core Audio compatibility matrix | WASAPI/driver matrix |
| Ui24R multichannel USB | Experimental; not promised by Android UAC1 baseline | Driver/route-specific proof required | Desktop-first proof with actual hardware |
| Direct Ui12 live-feed analyzer | External interface capture path required unless a separate PCM stream is verified | Same principle | Same principle |

Android AOSP lists its validated UAC1 host baseline as 1–2 channels. The Ui24R's 32×32 multichannel USB capability must be separately verified on each desktop/mobile platform. `[Android USB audio documentation](https://source.android.com/docs/core/audio/usb)`.

### 5.6 Plug-in tests

- Verify each format separately on each target platform.
- Verify host discovery and scanning without blocking the UI thread or audio callback.
- Verify parameter metadata, presets, channel layout and reported latency.
- Test instantiate, unload, host sleep/resume, device format change and plug-in crash.
- Test that an incompatible/missing plug-in does not prevent show load or mixer control.
- Android remains a plug-in-format proof-of-concept gate until a supported runtime and distribution policy are selected.
- Confirm commercial/open-source licensing obligations for any third-party SDK before distribution.

### 5.7 Accessibility and product tests

- Android 48 × 48 dp target sizes where practical.
- TalkBack label/value/state for faders, mute/solo, EQ controls, buses, connection and analyzer source.
- Numeric/step alternative for every drag-only control.
- Keyboard focus and shortcuts on Windows.
- Large text, high-contrast settings, reduced motion and orientation changes.
- No color-only status communication.
- No accidental repeat of high-impact actions.

## 6. Release/implementation gates

| Gate | Required evidence | Blocks |
|---|---|---|
| G0 — Design approval | Owner-approved M2 design baseline | Feature implementation |
| G1 — Ui12 protocol proof | Model/firmware, initial sync, safe command/read-back, reconnect and gain/phantom tests | Write-capable mixer control |
| G2 — Capability registry | Versioned Ui12 profile with tested feature coverage | Enablement of controls |
| G3 — Android audio proof | Mic and USB stereo input, sample negotiation, no fabricated meters | Android analyzer capture |
| G4 — DSP proof | Stable C++ engine, Oboe path, measured CPU/latency/glitch report | Live MixCraft DSP |
| G5 — Plug-in host proof | Platform format matrix, crash handling, license approval | Third-party plug-in loading |
| G6 — Local data proof | Migration, backup/export, interrupted-write recovery | Persistent user shows/presets |
| G7 — Security/privacy review | Network boundary, logs, plugin trust, permissions and local data review | External testing/release |
| G8 — Platform validation | Android/iOS/Windows build, hardware/audio/accessibility matrix | Public release |

## 7. M3 risks and mitigations

| Risk | Rating | Mitigation |
|---|---|---|
| Community protocol incomplete or changes | High | Adapter boundary, fixture corpus, physical test gate, versioned mappings |
| Unsupported mixer state / firmware combinations | High | Read-only/limited mode, explicit capability evidence |
| Command succeeds but feedback is missed | High | UNKNOWN lifecycle, read-back before retry, never blind replay |
| Android cannot provide expected multichannel USB | High | Android stereo baseline; direct multichannel desktop-first |
| Audio engine glitch under load | High | Native callback, profiling, fixed buffers, overload/underrun testing |
| Android third-party plug-in support unclear | High | Do not promise until format, host and distribution spike passes |
| JUCE license tier affects economics | Medium | Compare license options before committing to JUCE |
| KMP/Compose desktop dependency coverage differs from Android/iOS | Medium | Pin compatible dependencies and build Windows early in M3 proof-of-concept |
| Multi-controller state conflicts | Medium | Mixer-confirmed state and two-client hardware testing |
| Snapshot save overwrites data | High | Overwrite preview and confirmation regardless of protocol helper behavior |

## 8. M3 exit checklist

- [ ] Owner approves the application architecture and cross-platform UI direction.
- [ ] Owner approves the protocol adapter strategy and dependency boundary.
- [ ] Owner approves the audio/DSP and plug-in-host phase plan.
- [ ] Ui12 physical M1 gate plan and test fixture format are accepted.
- [ ] API contracts and command lifecycle are accepted.
- [ ] Security, privacy and failure policies are accepted.
- [ ] Audio/plugin proof-of-concept acceptance criteria are accepted.
- [ ] Implementation backlog and delivery stages are approved.

**No application code is authorized by this document.** Implementation begins only after M3 design and architecture approval.


## Owner approval record

The owner approved this security, reliability and verification plan on **2026-12-12**. The gates are mandatory implementation and release criteria. Approval of the plan is not evidence that any hardware, audio, plug-in, security or accessibility test has passed.
