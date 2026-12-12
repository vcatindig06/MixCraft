# MixCraft UI/UX Design System

**Status:** OWNER-APPROVED DESIGN BASELINE — M2 completed  
**Version:** 0.1.0  
**Date:** 2026-12-11  
**Milestone:** M2 — UI/UX research and design  
**Platforms:** Android first; iOS and Windows planned  
**Hardware priority:** Ui12 → Ui16 → Ui24R

> This owner-approved document defines the M2 interaction and visual baseline. The linked Figma file is an editable, navigational design prototype, not a hardware-connected app or implementation specification. Mixer-specific controls must remain conditional on the connected model, firmware and verified capabilities.

## 1. Product design intent

MixCraft is a professional live-audio mixing and analysis application. Its interface must support fast, precise decisions during soundcheck and live performance, often under time pressure and in changing lighting conditions.

The design should feel like a purpose-built digital console, not a generic productivity dashboard or AI assistant.

### Design priorities

1. **Operational clarity:** The active mixer, selected bus, selected channel, current control mode and connection state are always clear.
2. **Control precision:** Faders, encoders, EQ points and numeric values are usable on touch screens and with a mouse.
3. **Real state only:** Meters, RTA, connection status, command status and analyzer visualizations must come from actual data. Never use decorative or fabricated telemetry.
4. **Hardware-aware UI:** Only show controls supported by the connected mixer and firmware.
5. **Low cognitive load:** Keep frequently used mix controls visible; group deeper processing and configuration behind predictable channel details.
6. **Safe operation:** High-impact actions require clear context, confirmation and observable completion.
7. **Responsive density:** Use screen space intelligently without making touch controls too small.

## 2. Users and primary jobs

| User | Primary job | Main workspace |
|---|---|---|
| FOH / audio engineer | Control the main mix, channels, groups, FX and system outputs | Console |
| Monitor engineer | Build and adjust performer mixes from the stage or monitor position | Monitor / Console |
| Performer | Adjust only their permitted personal monitor mix | My Monitor |
| Audio staff | Prepare shows, snapshots, channel presets and routing | Studio |
| Analyst / engineer | Inspect a live feed, recording or acoustic measurement | Analyzer |
| Community user | Discover and share versioned presets | Community — later release |

The same account may have more than one role. Role and mixer capability restrictions must be enforced by the control layer, not only by hiding buttons.

## 3. Information architecture

### 3.1 Mobile navigation proposal

Use four primary destinations on phone:

1. **Console** — default destination after a successful mixer connection.
2. **Analyzer** — capture, import and inspect audio.
3. **Studio** — shows, snapshots, scenes and presets.
4. **More** — Monitor workspace, Processing, Community, connection details and settings, filtered by role and availability.

The connection/setup flow is shown before the console when no mixer is connected. Do not force cloud sign-in before local mixer control.

Processing is contextual during the first release: mixer-native EQ, dynamics and FX are opened from the selected channel or bus. A standalone Processing destination can be introduced when the MixCraft native DSP and external plugin-host workflows are ready.

The Monitor workspace is role-aware. A performer should land on their assigned personal mix and should not be exposed to FOH controls unless separately authorized.

### 3.2 Tablet navigation proposal

Use a persistent compact navigation rail or top-level workspace switcher, depending on orientation. Keep the console as the primary surface. Prefer a split view with channel strips on one side and a selected-channel inspector on the other when screen width allows.

### 3.3 Windows navigation proposal

Use a persistent left navigation rail, a central work surface and a resizable inspector. Allow optional separate windows for meters, analyzer and monitor controls only when state synchronization remains reliable. Support keyboard focus, mouse, trackpad and touch.

### 3.4 Console hierarchy

- Mixer connection and identity
- Current workspace: Main LR, AUX, FX return, subgroup, matrix or other supported bus
- Layer / channel bank
- Channel strips and master strip
- Selected channel or bus inspector
- Contextual processing sections: Preamp, EQ, Dynamics, Sends, Routing, FX
- Snapshot / scene access

Do not present every mixer parameter at the same hierarchy level.

## 4. Core screen inventory

| Screen | Purpose | Essential content |
|---|---|---|
| Connect | Establish local mixer connection | Discovery/manual IP, model, firmware, connection diagnostics |
| Console | Live mixing | Channel strips, meters, layer selection, master, selected mix |
| Channel detail | Edit a selected input or bus | Name, channel identity, meter, processing chain, sends and routing |
| Sends on Fader | Adjust channel contribution to a selected bus | Persistent bus identity, send faders, explicit exit |
| Analyzer | Inspect sound or recordings | Source, capture controls, spectrum/RTA, measurement results |
| Studio | Manage show assets | Shows, snapshots, scenes, channel presets and import/export |
| Monitor | Personal or stage monitor workflows | Assigned mix, allowed channels, master level and permitted sends |
| Processing | MixCraft-native DSP and external host | Routing, plugin chain, latency, bypass and output state; later phase |
| Community | Share compatible presets | Model/firmware compatibility, version, attribution and moderation; later phase |
| Settings | Configure app and hardware behavior | Appearance, controls, audio devices, permissions, local data and cloud options |

## 5. Primary user journeys

### 5.1 First local connection

1. Launch MixCraft without requiring a cloud account.
2. Choose automatic local discovery or manual IP entry.
3. Connect to the mixer.
4. Read and display the detected model and firmware.
5. Load the mixer state and capability profile.
6. Show the console only after the initial state is available.
7. If model or firmware support is partial, show the supported and unavailable features explicitly.

**Failure paths:** wrong IP, no network route, connection timeout, unsupported model, firmware not validated, state load failure and connection lost during startup. Each path must offer a clear retry or manual recovery action.

### 5.2 Live mixing

1. Open Console.
2. Confirm the displayed mixer and active mix.
3. Select a channel layer or bank.
4. Adjust a channel fader, mute, solo, pan or supported processing control.
5. Distinguish the local gesture preview from the value confirmed by the mixer.
6. Show an unconfirmed or failed command distinctly; never silently present it as applied.

### 5.3 Sends on Fader

1. Select a supported AUX or bus.
2. Enter Sends on Fader.
3. Show a persistent, high-contrast label identifying the selected destination mix.
4. Change channel send levels.
5. Keep the destination bus master visible.
6. Exit through an explicit, always-visible control.
7. Restore the previous normal-mix view without changing the underlying send values.

Do not rely on color alone to distinguish Sends on Fader from Main LR mode.

### 5.4 Channel processing

1. Select a channel strip.
2. Open channel detail.
3. Select Preamp, EQ, Dynamics, Sends or Routing.
4. Adjust controls using touch or numeric entry.
5. Display pending state until the mixer reports the resulting value.
6. Provide a clear path back to the console without losing the selected channel or bus context.

### 5.5 Analyzer

1. Choose Mix Analysis, Live Feed Analysis or Room/System Measurement.
2. Choose a supported source: phone microphone, imported file, external audio interface or validated direct mixer feed.
3. Request only the permissions needed for that source.
4. Show input device, channel count, sample rate and calibration state where available.
5. Start capture or analysis.
6. Display measured data, source details and warnings.
7. Present recommendations as proposals, with an explanation and preview before any mixer change is sent.

An ordinary phone microphone is not a calibrated measurement microphone. Room/system measurements must show the calibration status and must not claim calibrated SPL or frequency response when calibration data is absent.

## 6. Responsive layout rules

### Android phone — portrait

- Prioritize one-handed access to navigation and essential actions.
- Use horizontally scrollable channel banks with a visible channel identity and a stable master/output area.
- Keep the selected channel inspector focused and navigable.
- Use a dedicated full-height Sends on Fader mode to reduce ambiguity.
- Avoid squeezing a full tablet console into phone width.

### Android phone — landscape

- Show more channel strips while retaining readable scribble strips and usable controls.
- Allow a compact inspector or overlay that does not obscure the master/output context.
- Keep connection and active-bus identity visible.

### Tablet — landscape

- Use multiple channel strips with configurable channel density.
- Keep a master strip and bus context persistently visible.
- Use a side inspector for EQ, dynamics and routing.
- Support a meterbridge when real meter telemetry is available.

### Windows

- Use wide channel banks, resizable panels and persistent navigation.
- Support mouse wheel, keyboard focus, text/numeric input and context menus.
- Preserve a visible master/output control when the console is the active workspace.
- Do not make long-press the only way to access an action; provide a mouse and keyboard alternative.

## 7. Visual design tokens

### 7.1 Owner-approved colors

| Token | Value | Use |
|---|---|---|
| Base background | `#141619` | Main application canvas |
| Primary surface | `#1E2228` | Console panels and controls |
| Active / selected | `#FF8A00` | Selected controls, active faders and current mode |
| Peak / clip warning | `#FF3B30` | Clipping and peak-warning state only |

### 7.2 Proposed supporting tokens

These values are draft design proposals and require contrast review in Figma.

| Token | Proposed value | Use |
|---|---|---|
| Elevated surface | `#272C33` | Nested panels and inspectors |
| Divider / outline | `#3A414B` | Panel separation and inactive boundaries |
| Primary text | `#F2F4F6` | Main labels and numeric values |
| Secondary text | `#AAB2BC` | Supporting labels and metadata |
| Neutral meter track | `#343B44` | Meter background and inactive scale |
| Focus indicator | `#F2F4F6` | Keyboard/accessibility focus where contrast permits |

**Color semantics:** Red is reserved strictly for clip/peak warnings. Do not use red for ordinary errors, destructive actions, selection or branding. Amber denotes active/selected state; do not use it as the only indication that a command succeeded. Use text, icons and state labels in addition to color.

### 7.3 Typography and numeric display

- Use a legible system sans-serif family.
- Use tabular numerals for dB, Hz, ms, percentages, sample rates and other frequently changing values.
- Keep channel names and values readable at normal viewing distance.
- Do not truncate critical channel or bus identity without an accessible way to inspect the full name.

### 7.4 Density and spacing

- Use a consistent 4 dp base spacing scale.
- Provide a compact/comfortable density preference where it does not compromise safety or accessibility.
- Preserve adequate separation between mute, solo, phantom-power and routing controls.
- Density must be tuned per device class; do not shrink all controls to fit more channels.

## 8. Control interaction specifications

### Faders

- Drag to adjust.
- Provide a precision mode with reduced movement sensitivity.
- Provide numeric entry or equivalent accessible increment/decrement controls.
- Show the value and relevant unit/scale.
- Separate gesture preview, command-in-flight and mixer-confirmed values.
- Never silently reset a fader on double tap.
- Avoid sending every raw touch event without coalescing and command-order protection.

### Encoders and numeric parameters

- Drag or use step controls for ordinary changes.
- Provide numeric entry for precise values.
- Show parameter units, valid range and reset behavior.
- Make reset an explicit action; do not bind it to an accidental gesture.

### Mute and Solo

- Provide clear labels and persistent state.
- Keep Mute and Solo visually and spatially distinct.
- Provide an explicit Clear Solo action.
- Support accessibility descriptions and focus state.

### EQ and RTA

- Render only measured/actual analyzer data.
- Distinguish EQ response from measured spectrum/RTA.
- Provide numeric frequency, gain and Q controls alongside graph interaction.
- Show the selected band identity and value.
- Do not imply an RTA trace is a room-response measurement unless the signal path and calibration support that interpretation.

### Sends on Fader

- Make the selected destination bus visible at all times.
- Give the mode a distinct, persistent label and exit action.
- Keep bus master controls visually distinct from channel send controls.
- Hide or disable unsupported destinations based on the capability profile.

### High-impact controls

- Phantom power: explicit channel-specific confirmation.
- Snapshot/scene recall: show the selected asset and confirm before applying.
- Routing: show source and destination before applying.
- Master output automation: no autonomous change by analyzer or AI features.
- All critical changes must show whether the mixer confirmed the requested state.

## 9. Connection, loading and error states

| State | UI behavior |
|---|---|
| Connecting | Show target mixer/IP and a real connection progress indicator |
| Loading state | Show a content skeleton for layout only; do not animate fake meters |
| Connected / synchronized | Show model, firmware and confirmed connection state |
| Command pending | Mark the affected control as pending |
| Command rejected | Show a concise reason and the last confirmed value |
| Stale state | Mark values as not current and offer resynchronization |
| Reconnecting | Preserve the last view but visibly mark controls unavailable/unconfirmed |
| Disconnected | Disable live controls and show retry/manual reconnect |
| Unsupported firmware | Show the compatibility limitation and affected capabilities |
| Permission denied | Explain which permission is required for the selected audio source |
| Audio input unavailable | Show the selected device and a route to choose another input |
| Clipping | Use the reserved red peak/clip indicator and identify the source/channel |

## 10. Accessibility requirements

- Android interactive touch targets should be at least 48 × 48 dp wherever practical.
- Do not rely on dragging alone for a value change; provide numeric entry or an equivalent single-pointer alternative.
- Support TalkBack labels for channel strips, faders, mute/solo, EQ bands, meters and connection status.
- Do not use color as the sole carrier of state.
- Maintain sufficient text/control contrast; validate tokens against WCAG 2.2.
- Support system font scaling without hiding critical controls.
- Support keyboard focus and keyboard alternatives on Windows.
- Provide non-gesture alternatives for actions that would otherwise require long-press or multi-finger gestures.
- Test high-contrast settings, large text, switch access and reduced motion behavior.

## 11. Anti-patterns and explicit non-goals

- No generic card-grid dashboard for the live console.
- No decorative/fake waveform, spectrum, meter, latency or connection animation.
- No AI-branded icons or generic AI dashboard patterns.
- No hidden high-impact actions behind ambiguous gestures.
- No unlabeled faders, unlabeled buses or ambiguous color-only modes.
- No cloud-login requirement for local mixer control.
- No unsupported Ui24R-only or third-party mixer controls shown on Ui12.
- No claim that a phone microphone provides calibrated room measurement.
- No automatic application of analyzer recommendations to phantom power, master output or routing.

## 12. M2 design acceptance criteria

M2 design can be submitted for approval when the design artifacts demonstrate:

1. Phone portrait and landscape console layouts.
2. Tablet landscape console with selected-channel inspector.
3. Windows console with resizable panels and keyboard access.
4. Ui12 channel strip and master strip states.
5. Main LR and Sends on Fader states with unmistakable bus context.
6. Channel detail for preamp, EQ, dynamics and sends.
7. Connection and state-reconciliation states, including disconnect and pending command.
8. Analyzer source selection and three analysis modes.
9. Snapshot recall and phantom-power safety confirmation.
10. Performer/monitor permission-limited view.
11. Design-token contrast review and accessibility annotations.
12. A traceability map from each control to a verified mixer capability or explicit planned feature.

## 13. Open design decisions

- Exact phone channel-strip density after testing on target Android devices.
- Whether the phone inspector is a full-screen page or a modal sheet.
- Final tablet navigation placement.
- Which meter types and tap points the Ui12 protocol exposes reliably.
- Exact typography and supporting neutral tokens after contrast validation.
- Figma UI-kit selection and licensing; no specific third-party live-mixer kit is approved yet.
- Final Windows windowing model and audio-device control layout.

## 14. Evidence and references

- Soundcraft, [Ui Series getting started and browser control](https://www.soundcraft.com/en-US/get-started/ui-series.html).
- Soundcraft, [Ui12/Ui16 User Manual](https://www.harmanaudio.com/on/demandware.static/-/Sites-masterCatalog_Harman/default/dw7e1f8a21/pdfs/Soundcraft_UserManual_Ui1216.pdf).
- Mixing Station, [Custom Layouts](https://mixingstation.app/docs/custom-layouts/).
- Mixing Station, [Sends on Faders](https://mixingstation.app/docs/sends-on-faders/).
- Mixing Station, [UI Controls](https://mixingstation.app/docs/ui-controls/).
- Mixing Station, [Metering and application settings](https://mixingstation.app/docs/settings/app/).
- Allen & Heath, [Qu MixPad](https://www.allen-heath.com/hardware/qu/qu-mixpad/).
- Android Developers, [Make apps more accessible](https://developer.android.com/guide/topics/ui/accessibility/apps).
- W3C, [Web Content Accessibility Guidelines (WCAG) 2.2](https://www.w3.org/TR/WCAG22/).
- Figma Help, [Start designing with UI kits](https://help.figma.com/hc/en-us/articles/24037724065943-Start-designing-with-UI-kits).

## 15. Change control

This document is a DRAFT. Changes to navigation, visual tokens, control behavior or safety interactions should be recorded in the M2 research and design decision log. No item becomes owner-approved merely because it appears in this proposal.

---

## 16. Figma design artifact

**Figma file:** [MixCraft — M2 UI/UX Design](https://www.figma.com/design/Nrwc8P5pmT8dU505GKdcs9/MixCraft)  
**Status:** DRAFT — editable wireframes and navigational prototype  
**Review state:** Ready for owner review; not approved for implementation

The Figma file is organized into three pages:

1. **01 — Foundations:** Dark console color, spacing and radius tokens; accessibility annotations; hardware-capability and audio-path rules.
2. **02 — Components:** Five reusable Figma components (confirmed, pending and disconnected fader states; local mixer status; active-bus chip) plus channel-strip and control specimens.
3. **03 — Responsive Screens:** 22 editable screen frames, covering Android phone portrait/landscape, Android tablet landscape and Windows desktop.

### Screen inventory

| No. | Screen | Layout |
|---:|---|---|
| 01 | Console | Android phone portrait |
| 02 | Console | Android phone landscape |
| 03 | Console | Android tablet landscape |
| 04 | Console | Windows desktop |
| 05 | Channel EQ | Tablet |
| 06 | RTA | Tablet |
| 07 | Sends on Fader | Tablet |
| 08 | Analyzer capture and source selection | Tablet |
| 09 | Connect mixer | Android phone |
| 10 | Studio: shows and snapshots | Android phone |
| 11 | Snapshot recall confirmation | Android phone |
| 12 | My Monitor: assigned performer mix | Android phone |
| 13 | MixCraft processing workspace | Tablet |
| 14 | Settings | Android tablet |
| 15 | Phantom-power confirmation | Android phone |
| 16 | Analyzer source and mode selection | Android phone |
| 17 | More destinations | Android phone |
| 18 | RTA empty state | Android phone |
| 19 | Command pending | Android phone |
| 20 | Command rejected | Android phone |
| 21 | Connection lost and recovery | Android phone |
| 22 | Snapshot recall pending | Android phone |

### Prototype connections

The file contains 24 native click-through interactions. They cover local connection to Console; Console navigation to Analyzer, Studio and More; analyzer/RTA navigation; snapshot selection, confirmation and pending read-back; More to My Monitor, Settings and Processing; channel EQ to phantom-power confirmation; pending/rejected command examples; and connection-loss/reconnect routes.

These interactions are **navigation-only design behavior**. They do not send mixer commands, connect to hardware, acquire PCM audio, simulate a successful read-back or represent live telemetry. A screen that says pending remains unconfirmed; the prototype does not auto-transition it into a success state.

### Token and component foundation

The MixCraft variable collection contains 20 variables in one Dark mode. Every variable has an explicit property scope and Android/iOS handoff syntax. The currently available Figma Starter plan supports a single mode in this collection; additional theming modes can be designed separately if the workspace plan changes.

The reusable Figma components are:
- `Fader / Confirmed`
- `Fader / Pending`
- `Fader / Disconnected`
- `Status / Local Mixer`
- `Chip / Active Bus`

Component fills, outlines, fader tracks, state thumbs and labels are bound to the MixCraft token collection. The component page includes editable channel-strip, mode and control specimens.

## 17. Accessibility and contrast review

Accessibility and hardware-capability annotations are included on the Foundations page. The following are preliminary contrast calculations for the current draft color pairs:

| Foreground | Background | Contrast |
|---|---|---:|
| Primary text `#F2F4F6` | Canvas `#141619` | 16.44:1 |
| Primary text `#F2F4F6` | Surface `#1E2228` | 14.49:1 |
| Primary text `#F2F4F6` | Raised `#272C33` | 12.75:1 |
| Secondary text `#AAB2BC` | Canvas `#141619` | 8.46:1 |
| Secondary text `#AAB2BC` | Surface `#1E2228` | 7.46:1 |
| Secondary text `#AAB2BC` | Raised `#272C33` | 6.56:1 |
| Active amber `#FF8A00` | Canvas `#141619` | 7.67:1 |
| Active amber `#FF8A00` | Surface `#1E2228` | 6.76:1 |
| Clip red `#FF3B30` | Canvas `#141619` | 5.11:1 |

These figures are mathematical checks of the listed color pairs, not a complete WCAG conformance claim. Actual text sizing, component states, disabled states and all rendered combinations still require review.

**Known contrast follow-up:** the proposed border `#3A414B` and meter track `#343B44` are intentionally subdued. Their contrast is below 3:1 against some dark surfaces. They must not be the sole visual cue for an interactive boundary, selection, meter state or control affordance. Review these roles and raise contrast where needed before approval.

### Accessibility acceptance items still open

- Verify touch-target dimensions in Android dp on actual target devices; Figma canvas pixels are not a substitute for runtime dp measurement.
- Validate keyboard focus, TalkBack labels, font scaling and numeric/step alternatives in implementation.
- Confirm contrast for all control boundaries and disabled/pending/selected states.
- Verify that long channel and bus labels remain available without truncating operational identity.
- Validate large-text and reduced-motion behavior when the implementation architecture is defined.

## 18. M2 design status and review gates

The design artifact now demonstrates the requested phone, tablet and Windows console layouts; Main LR and Sends on Fader; channel EQ and RTA; analyzer source selection; local connection; Studio and snapshot recall; performer-limited monitor controls; processing and settings; phantom-power confirmation; pending/rejected/disconnected states; and reconnect/read-back paths.

M2 design baseline was **approved by the owner on 2026-12-11**. M2 is closed as a design deliverable, with implementation and validation dependencies remaining:
1. Runtime accessibility validation (Android dp touch targets, TalkBack, keyboard focus, text scaling and non-text contrast) remains an implementation/QA gate.
2. Capability-to-control mapping must be checked against physical model/firmware evidence; no hardware-specific feature is considered proven by the Figma prototype.
3. Physical Ui12 protocol and audio-path tests remain M1 dependencies; Ui16 and Ui24R device verification follows later.
4. M3 architecture, transport, capability adapters, command reconciliation, audio acquisition, DSP/plugin boundaries and security are specified separately before implementation.

No app code, build configuration, hardware integration or live telemetry is included in this Figma deliverable.


### Approval record

The owner approved the M2 UI/UX design baseline on **2026-12-11**. The baseline and Figma artifact were merged into the repository's `main` branch through PR #1. This approval covers the planning/design deliverable; it does not waive physical hardware validation, accessibility QA, or M3 technical approval.
