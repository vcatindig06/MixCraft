# MixCraft M4 — Android Foundation Implementation

**Status:** Implemented on feature branch; CI and hardware verification pending  
**Date:** 2026-12-12  
**Scope:** M4 POC-01 (UI/platform shell) and POC-06 (local SQLite schema proof)

## Delivered

- Android application entry point separated from the shared KMP module for AGP 9 compatibility.
- Compose Multiplatform targets declared for Android, iOS arm64, iOS simulator arm64 and JVM desktop.
- Owner-approved MixCraft dark palette applied to the shared Compose UI.
- Connection screen with local IP field and an intentionally disabled hardware Connect action.
- Four-channel layout preview (KICK, SNARE, BASS, GTR) with channel selection and a channel inspector.
- Console meters display NO LIVE; fader values display — dB; no synthetic telemetry is generated.
- Mute, Solo, mixer connection and processing writes are not connected and cannot be triggered.
- Console, Analyzer, Studio and More navigation shell.
- SQLDelight local mixer-profile schema and Android/iOS driver factories.
- Desktop in-memory database round-trip test and common preview-data tests.
- GitHub Actions workflow for Android debug assembly and desktop tests.

## Explicit limitations

- This is an application foundation and UI layout proof, not a working mixer controller.
- The manual IP field is local UI state only; no socket is opened.
- No automatic network discovery is attempted.
- No INTERNET or local-network permission is requested in this M4 build.
- There are no physical fader, mute, solo, pan, meter, EQ, gain or phantom-power controls.
- iOS and Windows projects are not yet packaged as deployable applications; the shared targets are declared for compile proof.
- Physical Ui12 verification, command read-back and reconnection safety remain M5 gates.

## Verification state

- Source/configuration added on feat/m4-android-foundation.
- Automated build/test workflow added; result must be read from the corresponding GitHub Actions run before claiming a passing build.
- No local Gradle execution was available in the implementation environment.
- No physical mixer was connected or modified.
