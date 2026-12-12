# MixCraft M2 — UX Research and Design Decision Log

**Status:** OWNER-APPROVED M2 RESEARCH SYNTHESIS  
**Version:** 0.1.0  
**Date:** 2026-12-11  
**Milestone:** M2 — UI/UX research and design

## 1. Purpose

This document records the design evidence used to shape the MixCraft interface. It distinguishes observed competitor capabilities, owner-approved requirements, MixCraft proposals and unresolved questions.

The goal is not to copy an existing mixing app. MixCraft should adopt proven interaction patterns where they fit the Ui hardware and add its own visual system and workflows.

## 2. Product and interaction references

### 2.1 Soundcraft Ui browser interface

**Source:** [Soundcraft Ui Series Getting Started](https://www.soundcraft.com/en-US/get-started/ui-series.html), [Ui12/Ui16 User Manual](https://www.harmanaudio.com/on/demandware.static/-/Sites-masterCatalog_Harman/default/dw7e1f8a21/pdfs/Soundcraft_UserManual_Ui1216.pdf).

**Observed facts**
- The Ui mixer is controlled through a browser over Wi-Fi or Ethernet.
- Soundcraft provides a small-screen phone interface and a large-screen tablet/computer interface.
- The Ui application is the hardware-native reference for control terminology and mixer behavior.

**Design implications**
- Preserve familiar Soundcraft signal-flow concepts and control names where appropriate.
- Avoid forcing the full tablet channel-strip density into phone portrait.
- Make model and firmware capability differences explicit.

### 2.2 Mixing Station

**Sources:** [Product site](https://mixingstation.app/), [Custom Layouts](https://mixingstation.app/docs/custom-layouts/), [Sends on Faders](https://mixingstation.app/docs/sends-on-faders/), [UI Controls](https://mixingstation.app/docs/ui-controls/), [App settings and metering](https://mixingstation.app/docs/settings/app/).

**Observed facts**
- The app supports Soundcraft Ui among many mixer families.
- It offers user-configurable layouts, layers, channel strips and themes.
- Sends on Fader changes the meaning of the faders to show channel contribution to a selected mix.
- Fine mode makes fader adjustment less sensitive.
- Meterbridge, peak hold, meter decay and RTA-follow behavior are configurable.
- A channel button opens channel detail; longer interaction can reveal secondary channel labeling or editing behavior.

**Design implications**
- Treat layers and Sends on Fader as first-class console workflows.
- Always make the current fader context explicit.
- Provide a fine/precision control mode.
- Let expert users tune channel density, but keep the default layout coherent and safe.
- Use meter configuration only where the connected mixer exposes the necessary telemetry.

**Do not copy**
- Do not copy its theme, icons, layout editor, or community-created custom layouts.
- Do not reproduce every option in the first release. MixCraft should start with a well-designed default layout and expose customization later.

### 2.3 Allen & Heath Qu MixPad

**Sources:** [Qu MixPad product page](https://www.allen-heath.com/hardware/qu/qu-mixpad/), [Google Play listing](https://play.google.com/store/apps/details?id=com.allenheath.qu.mixpad), [Qu User Guide](https://www.allen-heath.com/content/uploads/2025/06/Qu567_User_Guide_V1_1_0_Iss3.pdf).

**Observed facts**
- Qu MixPad supports independent remote control from a tablet.
- It offers channel and bus level/routing controls, processing, FX, scene/cue management, custom layers and metering.
- The current app listing describes offline editing and multiple simultaneous control positions for supported Qu models.
- The app is tied to the Qu hardware family and its firmware compatibility rules.

**Design implications**
- The tablet experience should support monitor mixing away from FOH.
- A selected-channel inspector paired with channel strips is a useful tablet pattern.
- Show-scene recall, custom layers and meter/RTA access belong in the overall UX plan.
- Treat multi-controller state synchronization as a product requirement, not simply a networking detail.

**Do not copy**
- Do not assume Qu-specific processing or routing features exist on Soundcraft Ui.
- Do not assume a feature is available across all supported Ui models.

## 3. Reference image notes

The following visual references were reviewed as examples of control hierarchy and screen density:

- [Mixing Station EQ and channel strip example](https://www.boxcast.com/hs-fs/hubfs/_BXC%20Website/Mixing%20Station/BXC-MS_Presets.png?height=675&name=BXC-MS_Presets.png&width=1025).
- [Soundcraft Ui mixer browser control example](https://help.harmanpro.com/creating-a-ui-mixer-desktop-shortcut-for-safari-on-iphone-and-ipad).
- [Allen & Heath Qu MixPad tablet interface](https://www.allen-heath.com/content/uploads/2025/05/Qu-5-MixPad-2048-768x512.jpg).

These are external product images and are not MixCraft assets. They are references only.

## 4. Figma UI kit and design-resource assessment

Figma's official documentation confirms that UI kits can be enabled through the Assets/Libraries workflow or copied from Figma Community. It also notes that copied UI kit files do not automatically receive future library updates.

Source: [Figma — Start designing with UI kits](https://help.figma.com/hc/en-us/articles/24037724065943-Start-designing-with-UI-kits).

**Assessment**
- A specific Figma Community kit for a professional live-sound mixer was not verified in this research pass.
- No third-party kit has been approved for MixCraft.
- A generic Material 3 or mobile UI kit may accelerate standard controls, settings, dialogs and navigation.
- Mixer-specific elements must be purpose-designed: channel strips, faders, scribble strips, meters, sends-on-fader, EQ/RTA, routing matrices and bus masters.
- Before using any third-party kit, record its author, source URL, license, attribution requirement, update policy and whether commercial use is allowed.

**Recommendation**
Use Figma for the design artifact and component library, but do not select a generic kit as the product's visual identity. Adopt the owner-approved charcoal/amber palette and create custom mixer controls around real hardware behavior.

## 5. Accessibility evidence

- Android recommends a minimum 48 × 48 dp focusable/touch target for interactive controls: [Android accessibility guidance](https://developer.android.com/guide/topics/ui/accessibility/apps).
- WCAG 2.2 includes target-size and dragging-movement requirements. Dragging-only functions need an alternative unless dragging is essential: [WCAG 2.2](https://www.w3.org/TR/WCAG22/).

**Design decisions**
- Provide numeric or step-based alternatives for fader and encoder values.
- Give mute/solo and critical actions adequate touch areas.
- Do not encode channel state using color alone.
- Provide TalkBack descriptions and Windows keyboard alternatives.
- Validate text and control contrast against WCAG 2.2.

## 6. Research-derived design decisions

| ID | Decision | Rationale | Status |
|---|---|---|---|
| M2-D01 | Four primary mobile destinations: Console, Analyzer, Studio, More | Preserves room for a live console while keeping core tools reachable | Proposed |
| M2-D02 | Console is the default destination after local connection | Supports the primary live-mixing job | Proposed |
| M2-D03 | Mixer-native processing is contextual to channel/bus detail in MVP | Keeps the console focused; avoids a redundant top-level screen | Proposed |
| M2-D04 | Sends on Fader gets a persistent, explicit mode label and exit control | Prevents the user from confusing AUX sends with Main LR levels | Proposed |
| M2-D05 | Phone, tablet and Windows layouts use adaptive information density | Soundcraft itself has separate phone and large-screen control modes | Proposed |
| M2-D06 | UI values distinguish pending commands from mixer-confirmed state | Prevents optimistic UI from misrepresenting the physical console | Proposed |
| M2-D07 | Red is reserved for clipping/peak warnings | Owner-approved color semantics | Owner-approved |
| M2-D08 | Active/selected state uses amber | Owner-approved color semantics | Owner-approved |
| M2-D09 | No fake meters, waveforms, RTA traces or connection animations | Critical operational data must remain trustworthy | Proposed |
| M2-D10 | Phone microphone measurement must expose calibration limitations | A phone mic is not an automatically calibrated measurement mic | Proposed |
| M2-D11 | Third-party Figma UI kit remains unselected pending license and fit review | No specific live mixer kit was verified | Open |

## 7. Design risks

| Risk | Impact | Mitigation |
|---|---|---|
| Too many channels on a narrow phone screen | Small controls and incorrect operation | Adaptive density and focused channel detail |
| Sends on Fader mode is ambiguous | Incorrect bus mix changes | Persistent mode and destination labels |
| UI shows an unconfirmed value as applied | User may make unsafe follow-up changes | Pending/confirmed state distinction |
| Color alone communicates status | Inaccessible and easy to misread in poor lighting | Labels, icons and patterns accompany colors |
| Generic UI kit dominates visual identity | App looks like a generic dashboard | Custom mixer-control component system |
| Unsupported mixer capabilities are exposed | Invalid commands or false expectations | Capability-driven UI and model test matrix |
| Overloaded tablet UI | Excessive cognitive load | Hierarchical inspector and user-configurable density |

## 8. Research limitations

- This is desk research, not moderated usability testing.
- The existing repository does not contain screenshots, Figma files, user journeys or a prior UI system.
- Figma Community search did not produce a verified, licensed live-sound mixer kit in this pass.
- Competitor features were reviewed from public product pages and manuals; no competitor app was instrumented or tested hands-on.
- Physical Ui12/Ui16/Ui24R behavior must be validated separately from UI design.

## 9. M2 exit criteria

M2 is ready for owner review when:
- The proposed information architecture and user journeys are reviewed.
- Phone portrait/landscape, tablet landscape and Windows console wireframes exist.
- Main LR and Sends on Fader views are represented.
- Selected channel detail and analyzer flows are represented.
- Connection, pending, stale, disconnected and recovery states are represented.
- Safety confirmation screens are represented.
- A token and component library is documented.
- Accessibility annotations and hardware capability traceability are included.

**M2 is not approved until the owner reviews the design artifacts.**

---

## 10. Figma design deliverable and implementation status

**Design file:** [MixCraft — M2 UI/UX Design](https://www.figma.com/design/Nrwc8P5pmT8dU505GKdcs9/MixCraft)

The M2 visual design has moved from written recommendations to an editable Figma deliverable. The file contains three pages:

- **Foundations:** 20 scoped variables, color/spacing/radius specimen, accessibility and hardware-capability annotations.
- **Components:** five reusable native Figma components for confirmed/pending/disconnected fader states, local mixer status and active-bus identity; supporting channel-strip and control specimens.
- **Responsive Screens:** 22 editable frames across Android phone portrait/landscape, Android tablet and Windows desktop, including the core console, EQ, RTA, Sends on Fader, analyzer capture, local connection, Studio, snapshots, performer monitor, Processing, Settings, phantom-power confirmation and connection/command recovery states.

The file contains 24 click-through prototype interactions. Important paths include:
- Connect Mixer → Console → Analyzer / Studio / More.
- Analyzer → RTA → Analyzer.
- Studio snapshot → confirmation → pending read-back.
- More → My Monitor / Settings / Processing.
- Channel EQ → phantom-power confirmation → pending state.
- Pending → resynchronization path or rejection example.
- Disconnected → local connection/retry flow.

These are navigational prototype interactions only. No prototype interaction connects to a Soundcraft mixer, sends hardware commands, reads live state, plays an audio stream or simulates telemetry. Sample discovery text is labelled as example data. Fader levels, EQ values, analyzer traces and snapshot results are not presented as verified live values.

### Figma library and token findings

- The connected Figma workspace exposes Material 3 Design Kit and Simple Design System libraries.
- No verified, licensed live-sound mixer UI kit was identified or adopted.
- Mixer-specific components are custom editable Figma elements; generic UI library components were not allowed to define MixCraft's visual identity.
- The MixCraft variable collection has 20 variables with explicit property scopes and Android/iOS code handoff syntax.
- The current collection uses one Dark mode. A second mode is outside the available Starter-plan mode limit in this workspace; this is a Figma authoring constraint, not a requirement that the shipping app support dark mode only.
- Five primary components are token-bound for surface, outline, meter track, active state and label color.

## 11. M2 design validation and remaining risks

### Preliminary contrast results

Mathematical contrast checks were performed for the current draft color pairs:

| Pair | Ratio |
|---|---:|
| Primary text on canvas | 16.44:1 |
| Primary text on primary surface | 14.49:1 |
| Primary text on raised surface | 12.75:1 |
| Secondary text on canvas | 8.46:1 |
| Secondary text on primary surface | 7.46:1 |
| Secondary text on raised surface | 6.56:1 |
| Active amber on canvas | 7.67:1 |
| Active amber on primary surface | 6.76:1 |
| Clip red on canvas | 5.11:1 |

The text and accent pairs listed above clear the 4.5:1 benchmark for normal text in those tested combinations. This is not a full WCAG audit or conformance claim.

**Outstanding contrast risk:** the current neutral outline `#3A414B` and meter track `#343B44` are deliberately subdued and fall below a 3:1 contrast ratio against some dark surfaces. They must not be the sole way a user identifies a control boundary, state, selection or measurement. The design requires a further non-text contrast review and likely stronger supporting values where those elements are essential.

### Design validation status

| Gate | Status |
|---|---|
| Phone portrait and landscape console | Draft screens created |
| Tablet and Windows console | Draft screens created |
| Main LR and Sends on Fader | Draft screens created |
| Channel EQ and RTA | Draft screens created with explicit no-data states |
| Analyzer source selection | Draft screens created |
| Local connection and model/firmware context | Draft screens created; example result labelled |
| Studio and snapshot recall confirmation | Draft screens created |
| Performer-limited monitor view | Draft screen created; controls remain unverified until read-back |
| Phantom-power confirmation | Draft screen created |
| Pending, rejected and disconnected states | Draft screens created |
| Click-through prototype paths | 24 interactions read back and verified |
| Token scopes and platform code syntax | 20 variables verified |
| Text contrast | Preliminary pair calculations pass for tested text colors |
| Non-text contrast | Open; outlines and meter tracks require review |
| Runtime touch target and TalkBack validation | Open; requires Android runtime/device validation |
| Physical mixer capability traceability | Open; requires M1 physical tests and M3 capability registry |
| Owner design approval | Pending |

### Research and scope boundaries

- M2 is still a desk-research and design pass; no moderated usability study or live-venue user test has been performed.
- The Figma prototype is not an app prototype connected to hardware.
- M1 physical device validation remains pending, starting with Ui12.
- M3 architecture, transport, capability adapters, command queue/reconciliation, native DSP and digital audio acquisition are not specified by the Figma file.
- Application implementation, dependencies and build configuration remain untouched.

**M2 approval:** the owner approved the M2 design baseline on 2026-12-11. PR #1 merged the M2 planning documents into `main`. This approval closes the M2 design deliverable; it does not complete the physical M1 hardware tests or runtime accessibility QA. M3 architecture/specification is the next planning milestone. Do not begin implementation until M3 decisions and required proof gates are approved.


## 12. Owner approval record

M2 was approved by the owner on **2026-12-11**. PR #1 (`docs(m2): establish MixCraft UI/UX design baseline`) was merged into `main` at commit `7490149400d6ad7138805793e550803f0ad6a7b8`. The Figma prototype and written research are accepted as the M2 design baseline. Outstanding runtime accessibility and physical hardware validation items remain explicit gates for later implementation and release.
