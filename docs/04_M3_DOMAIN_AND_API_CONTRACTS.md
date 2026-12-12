# MixCraft M3 — Domain Model and Internal API Contracts

**Status:** OWNER-APPROVED — M3 internal domain and API baseline  
**Version:** 0.1.0  
**Date:** 2026-12-12  
**Milestone:** M3 — Architecture and technical specifications  
**Depends on:** `docs/03_M3_SYSTEM_ARCHITECTURE.md`

> These are MixCraft's internal application contracts. They are not Soundcraft wire-protocol definitions. The exact device messages, payload shapes and command semantics must be derived from verified protocol fixtures and physical mixer tests.

## 1. Contract rules

1. Each repository exposes domain values and typed outcomes; the UI never sends raw protocol strings.
2. Each mixer write is validated against the active model, firmware and capability profile before it reaches the transport.
3. Every write is represented internally by a local `operationId` and `sessionEpoch`. Do not transmit those fields unless the actual mixer protocol supports them.
4. Every reported hardware value carries provenance and freshness. A cached value is not automatically current.
5. Connection status, device identity, global state, client-specific show catalogues and meters are separate streams.
6. No remote command is assumed to have succeeded because a local call returned or a socket write completed.
7. Unsupported, unverified and unavailable capabilities are distinct states.
8. Audio-source and plug-in contracts are separate from mixer-control contracts.

## 2. Core identifiers and domain records

### 2.1 Mixer endpoint and identity

| Record | Fields | Notes |
|---|---|---|
| `MixerEndpoint` | `host`, `port?`, `transportScheme?`, `userLabel?`, `connectionMode` | Endpoint is local-network only by default. Do not assume a fixed IP or port in the domain contract. |
| `MixerLocalId` | App-generated opaque ID | Identifies a locally remembered mixer record. It is not a hardware serial number. |
| `MixerIdentity` | `localId`, `model`, `firmwareVersion?`, `hardwareSerial?`, `displayName?`, `observedAt` | Optional fields remain absent until provided by a verified device-information frame. |
| `MixerModel` | `UI12`, `UI16`, `UI24R`, `UNKNOWN` | Internal normalized model names. Do not expose library-specific spelling as the app's canonical model name. |
| `MixerSessionId` | App-generated opaque ID | New value per connection session. |
| `SessionEpoch` | Monotonic local integer | Increment after reconnect/session replacement; rejects stale events and in-flight completions from prior sessions. |

Do not derive a serial number or stable hardware identifier from the IP address, SSID or product model.

### 2.2 Capability profile

`CapabilityProfile` contains:

| Field | Type / meaning |
|---|---|
| `model` | Normalized `MixerModel` |
| `firmwareVersion` | Observed firmware string, if available |
| `profileVersion` | MixCraft's capability registry version |
| `capabilityEvidence` | `VERIFIED_HARDWARE`, `REFERENCE_ONLY`, `UNVERIFIED` |
| `inputChannelCount` | Known value or unknown |
| `lineInputCount` | Known value or unknown |
| `playerChannelCount` | Known value or unknown |
| `auxOutputCount` | Known value or unknown |
| `fxBusCount` | Known value or unknown |
| `matrixBusCount` | Known value or unknown |
| `hardwareInputPatching` | `SUPPORTED`, `UNSUPPORTED`, `UNKNOWN` |
| `features` | Feature-key to capability status map |
| `parameterRanges` | Parameter-key to validated min/max/unit/scale map |
| `validationReferences` | Protocol fixture IDs, manual revision, physical test record IDs |
| `lastValidatedAt` | Date of most recent applicable validation |

Feature status enum:

- `SUPPORTED`: observed on the model/firmware combination with adequate evidence.
- `UNSUPPORTED`: known not to be available.
- `UNVERIFIED`: expected or described by a secondary reference but not yet confirmed on target hardware.
- `UNKNOWN`: no reliable evidence.

The UI may expose read-only information for `UNVERIFIED` or `UNKNOWN` features, but must not send their control commands.

### 2.3 Confirmed mixer state

`MixerStateSnapshot` includes:

- `mixerLocalId`, `sessionId`, `sessionEpoch`;
- `observedAtMonotonic` and wall-clock `observedAt`;
- `completeness`: `INITIAL`, `PARTIAL`, `FULL`;
- `channels`, `buses`, `outputs`, `hardwareInputs`, `processing`, `routing`;
- `source`: `MIXER_FEEDBACK`, `INITIAL_SYNC`, `LOCAL_CACHE`;
- `freshness`: `CURRENT`, `STALE`, `UNKNOWN`.

Each control value should carry or inherit:
- canonical domain entity ID;
- value and unit/scale;
- last observed session epoch;
- last observation time;
- source and freshness.

The mixer is the authority for live hardware state. A local cache may populate a disconnected reference view, but it must be explicitly stale and read-only.

### 2.4 Client-specific show catalogue

`MixerShowCatalog` is separate from `MixerStateSnapshot` and includes:
- `mixerLocalId`, `sessionId`, `requestedAt`, `receivedAt`;
- `shows[]`, each with name and snapshot/cue name lists;
- `freshness`;
- `source`: `MIXER_RESPONSE` or `LOCAL_CACHE`.

The current community protocol reference documents shows/snapshots/cues as data requested per client, not part of the global mixer state. Store the catalogue separately, refresh after connection and expose its age. A local preset library is a different entity type.

## 3. Mixer connection API

The following is a proposed internal application interface. It must be adapted to the selected multiplatform network implementation.

```kotlin
interface MixerSessionRepository {
    val connectionEvents: Flow<MixerConnectionEvent>
    val sessionState: StateFlow<MixerSessionState>

    suspend fun connect(endpoint: MixerEndpoint): ConnectResult
    suspend fun disconnect(reason: DisconnectReason)
    suspend fun requestFullSync(): SyncResult
    suspend fun refreshShowCatalog(): CatalogRefreshResult
}
```

Connection state:

| State | Meaning | Write permission |
|---|---|---|
| `DISCONNECTED` | No active session | No |
| `DISCOVERED` | Endpoint detected but not connected | No |
| `CONNECTING` | Handshake in progress | No |
| `IDENTIFYING` | Device model/firmware being resolved | No |
| `SYNCING` | Capability profile and initial state being loaded | No |
| `READY` | Current session and initial state available | Capability-gated |
| `DEGRADED` | Connection open but required state/capability data incomplete | Restricted / read-only |
| `RECONNECTING` | Session recovery in progress | No |
| `CLOSED` | Session intentionally closed | No |
| `ERROR` | Connection or protocol error | No |

`ConnectResult` is not equivalent to `READY`. It may report that a transport opened while identity or state synchronization remains incomplete.

## 4. Mixer command API

### 4.1 Internal command envelope

`MixerCommandEnvelope`:

| Field | Purpose |
|---|---|
| `operationId` | Unique app-local ID for logging, UI tracking and deduplication |
| `mixerLocalId` | Intended local mixer record |
| `sessionId` | Originating session |
| `sessionEpoch` | Prevents stale-session transmission |
| `targetEntityId` | Canonical channel, bus, output or hardware-input ID |
| `commandType` | Typed command enum |
| `normalizedTarget` | Absolute desired value, with units and scale |
| `priority` | `READ`, `CONTINUOUS`, `DISCRETE`, `SAFETY_CRITICAL` |
| `expectedCapability` | Capability key required to issue the command |
| `precondition` | Optional expected current state and freshness requirement |
| `createdAt` | App-local timestamp |
| `origin` | `USER`, `PRESET`, `ANALYZER_PROPOSAL`, `AUTOMATION` |

The operation ID and other envelope metadata are internal. The protocol adapter maps only the verified command payload into the mixer protocol.

### 4.2 Commands and safeguards

| Command | Class | Required validation | Completion |
|---|---|---|---|
| `SET_CHANNEL_FADER` | Continuous | Channel exists, fader range/scale verified, session ready | Matching mixer read-back |
| `SET_MUTE` | Discrete | Channel and mute capability valid | Matching mixer state |
| `SET_SOLO` / `CLEAR_SOLO` | Discrete | Channel/bus scope valid | Matching mixer state |
| `SET_PAN` | Continuous | Bus mode and mono/stereo constraints verified | Matching mixer state |
| `SET_GAIN_DB` | Discrete/continuous | Hardware input identity mapped; model-specific range and conversion validated | Matching mixer read-back |
| `SET_PHANTOM_POWER` | Safety-critical | Explicit user confirmation, hardware input mapping verified, current power state fresh | Matching mixer state |
| `SET_AUX_SEND_LEVEL` | Continuous | AUX exists, source exists, Sends on Fader destination is explicit | Matching mixer state |
| `SET_EQ_PARAMETER` | Continuous | Channel has that EQ capability; parameter range/scale verified | Matching mixer state |
| `SET_ROUTING` | Safety-critical | Source/destination both capability-gated; before/after impact shown | Matching mixer state |
| `RECALL_SNAPSHOT` | Safety-critical | Mixer catalogue current, target exists, compatibility confirmed, explicit confirmation | State read-back and comparison |
| `SAVE_SNAPSHOT` | Safety-critical | Target name resolved, overwrite status checked, explicit confirmation | Catalogue refresh and result read-back |
| `SET_MASTER_OUTPUT` | Safety-critical | Correct output target, active session, explicit user intent | Matching mixer state |

Do not create commands for unsupported parameters. Do not silently map a Ui24R-specific feature to a similarly named Ui12/Ui16 control.

### 4.3 Command result

```kotlin
data class CommandReceipt(
    val operationId: String,
    val lifecycle: CommandLifecycle,
    val transmittedAt: Instant?,
    val completedAt: Instant?,
    val requestedValue: ControlValue?,
    val observedValue: ControlValue?,
    val result: CommandResult,
    val diagnosticCode: String?
)
```

`CommandLifecycle` values:

- `VALIDATED`
- `QUEUED`
- `TRANSMITTED`
- `CONFIRMED`
- `REJECTED`
- `UNKNOWN`
- `CANCELLED`

`CommandResult` includes the actual observed outcome, if available. A timeout after transmission is `UNKNOWN`, not success and not necessarily failure. A mismatching mixer value is recorded as an observed conflict.

### 4.4 Queue ordering and idempotency

- One ordered write queue per mixer session.
- Continuous absolute set operations may be coalesced while still queued.
- Relative increments and toggle commands are not considered idempotent.
- Discrete/safety-critical actions retain order and are not coalesced.
- Unsent commands are cancelled on disconnect.
- In-flight commands at disconnect become `UNKNOWN`.
- Do not replay stale commands after reconnect.
- Read the current value before any retry when the previous result is unknown.
- Command rate limits and coalescing windows must be measured against real mixer behavior; do not invent a universal protocol rate.

## 5. Mixer event API

`MixerEvent` is a sealed internal event family:

| Event | Payload |
|---|---|
| `ConnectionChanged` | State, endpoint and diagnostic |
| `DeviceIdentified` | Model, firmware and identity evidence |
| `CapabilityProfileLoaded` | Profile version and feature evidence |
| `InitialSyncProgress` | Completeness and categories received |
| `StateSnapshotReceived` | Confirmed state snapshot |
| `StateValueChanged` | Entity, field, observed value, freshness |
| `MeterFrameReceived` | Meter source/tap, values and timestamp |
| `CommandLifecycleChanged` | Operation ID and lifecycle |
| `ShowCatalogChanged` | Client-specific catalogue and freshness |
| `ProtocolWarning` | Unknown field, unsupported frame or decode issue |

Meter events may be conflated to the latest value for display. Control-state changes, command outcomes and protocol errors must not be dropped by meter backpressure policy.

## 6. Audio source API

`AudioSourceDescriptor` must describe:
- source ID and provider;
- source kind: `PHONE_MIC`, `USB_AUDIO`, `IMPORTED_FILE`, `DIRECT_MIXER_DIGITAL`;
- direction, input channels, output channels;
- supported sample rates, sample formats and channel map;
- current route/permission status;
- platform-reported latency/buffer characteristics;
- whether a calibration profile is attached and valid.

Proposed interface:

```kotlin
interface AudioSourceRepository {
    fun observeSources(): Flow<List<AudioSourceDescriptor>>
    suspend fun requestPermission(sourceId: AudioSourceId): PermissionResult
    suspend fun open(sourceId: AudioSourceId, config: AudioCaptureConfig): AudioSourceSession
    suspend fun close(sessionId: AudioSourceSessionId)
}
```

Opening a source returns a negotiated configuration. It must not silently substitute a different channel count, sample rate or device without informing the user.

### Capture session

`AudioCaptureSession` carries:
- source descriptor and negotiated stream format;
- start/stop timestamps and monotonic sample timeline;
- channel map;
- calibration profile ID/status;
- clipping, xrun and overrun counters;
- actual dropped-frame count;
- file/source provenance for imported audio.

A phone microphone session defaults to `UNCALIBRATED`. Calibrated measurement outputs require validated microphone calibration and a documented measurement method.

## 7. DSP and plug-in API

### 7.1 Processing graph

`ProcessingGraph` is a directed graph of source, processing and output nodes. Each node contains:
- stable node ID and type;
- input/output channel topology;
- typed parameters, units and validated ranges;
- enabled/bypassed state;
- latency contribution;
- plug-in provenance if applicable.

Graph edits are validated before engine activation. A graph update is staged, checked for channel/format compatibility and activated at a safe audio-block boundary. If validation fails, the active graph remains unchanged.

### 7.2 Engine interface

```kotlin
interface ProcessingEngine {
    val engineState: StateFlow<ProcessingEngineState>
    suspend fun prepare(config: EngineConfig): EnginePrepareResult
    suspend fun activate(graph: ProcessingGraph): GraphActivationResult
    suspend fun bypass(nodeId: ProcessingNodeId, enabled: Boolean): ParameterApplyResult
    suspend fun updateParameter(nodeId: ProcessingNodeId, parameterId: String, value: ParameterValue): ParameterApplyResult
    suspend fun stop(reason: EngineStopReason)
}
```

The methods above are control-plane calls; they must not execute synchronously on the real-time audio callback.

### 7.3 Plug-in descriptors and host interface

`PluginDescriptor` must include:
- format and format version;
- stable plugin identifier, vendor, version and display name;
- platform/architecture compatibility;
- input/output channel layouts;
- parameter metadata and default values;
- latency/reported processing delay;
- source, signature/trust information and scan status.

`PluginHostCapabilities` returns supported formats for the current platform/build and whether the host is enabled, experimental or unavailable. The UI must not show a format as available just because another platform supports it.

### 7.4 Host lifecycle

`DISCOVERED → VALIDATED → LOADED → CONFIGURED → ACTIVE → BYPASSED / UNLOADED / FAILED`

Plugin scanning and instantiation are asynchronous control-plane work. Audio callback integration uses preallocated buffers and bounded real-time-safe parameter/event handoff. A plugin failure must not corrupt the mixer-control session.

## 8. Local storage and export contracts

| Entity | Owner | Persistence rule |
|---|---|---|
| Mixer endpoint alias | MixCraft local store | Local; user can remove |
| Mixer last-seen identity | MixCraft local store | Cached, never treated as live |
| Confirmed mixer state | Mixer | Local cache is stale after session close |
| Shows/snapshot catalogue | Mixer; per-client response | Local cache with received timestamp |
| MixCraft preset | MixCraft | Versioned app-owned artifact, hardware compatibility metadata |
| Soundcraft snapshot/cue | Mixer | Do not claim an app export can restore it until round-trip is verified |
| Calibration profile | MixCraft | User-supplied/verified, tied to source and method |
| Imported audio | User file / app file access | Explicit storage/export/delete behavior |
| Processing graph | MixCraft | Versioned, validates node/plugin availability |
| Plugin scan cache | Platform plug-in host | Invalidate when plugin binary/version/OS changes |

Exports must include a schema version and product version. Import must validate model compatibility, schema version and unsupported fields. Unknown fields are preserved only when safe and specified; otherwise reject with an actionable compatibility error.

## 9. Error and retry taxonomy

| Error family | Example | Retry behavior |
|---|---|---|
| Network | No route, socket closed, timeout | Retry connection only after user/network recovery; then identify and full-sync |
| Identity | Unknown model, missing firmware value | Read-only/limited; never guess a profile |
| Capability | Unsupported feature on this model | No retry; disable/omit control |
| Protocol | Unknown frame, malformed payload, decode mismatch | Preserve safe last state, log redacted fixture and raise diagnostic |
| Command | Rejected or mismatching read-back | Show actual state and reason if known; user decides next step |
| Unknown write | Connection dropped after transmit | Read-back before retry |
| Permission | Microphone, USB or file permission absent | Ask only when source is selected; show recovery path |
| Audio | Device lost, unsupported format, xrun | Stop or re-open safely; do not fabricate continuation |
| DSP | Graph invalid, device format changed | Keep last valid graph or bypass safely |
| Plug-in | Scan/load/crash failure | Disable that instance, preserve other graph nodes and provide diagnostics |
| Storage | Migration/import/export error | Preserve original data; abort non-atomic write and offer recovery |

## 10. Versioning rules

- Version internal repository contracts independently from protocol-adapter revisions.
- Version capability profiles and protocol-fixture sets.
- Version persisted data and processing graph formats.
- Preserve unknown firmware strings; do not coerce into a numeric version when vendor formatting differs.
- A capability change requires a profile/test revision.
- Breaking app-owned export changes require migration or a clear unsupported-version error.
- No public HTTP API is defined in M3 because first-release local control is an on-device application. Future cloud APIs require a separate tenancy/auth/privacy specification.

## 11. Contract acceptance criteria

- Every user-visible control maps to a typed internal command or a clearly read-only feature.
- Every command declares its capability requirement, command class and confirmation policy.
- A transmitted write cannot become `CONFIRMED` without a matching observed state.
- Events from a prior session epoch cannot update current UI state.
- Client-specific show catalogue is separate from global mixer state.
- Unknown model/firmware prevents write mode.
- Android USB channel count is negotiated and displayed.
- Direct mixer audio is represented only when a separately validated PCM source exists.
- Plugin host format availability comes from the active platform adapter.
- All unit and fixture tests can run without a physical mixer; hardware acceptance tests remain explicitly separate.


## Owner approval record

The owner approved these internal contracts as the shared implementation baseline on **2026-12-12**. Device wire-protocol payloads, parameter conversions and model-specific capability claims remain evidence-gated and must be verified against fixtures and physical hardware before write controls are enabled.
