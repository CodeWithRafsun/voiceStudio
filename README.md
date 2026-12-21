# CodeSun Voice Studio

**Excellence in Every Line.**

Privacy-first Android AI Voice Generation & Voice Cloning Studio built with Kotlin, Jetpack Compose, Material 3, Room Database, DataStore Preferences, and a provider-based audio engine.

## Features
- **Zero-Account Onboarding:** 5 animated onboarding questions persisted strictly on-device via DataStore Preferences.
- **Liquid Glass Editorial UI:** Dark (`#050706`) and Light themes with `#39F58A` neon green accents, `Manrope`, `Noto Sans Bengali`, and `JetBrains Mono` typography bundled locally.
- **Bilingual UI:** Instant English & বাংলা (Bangla) switching from Settings.
- **Functional TTS Studio (Provider 1):** Real Android Native `TextToSpeech` engine detecting installed languages/voices, offline availability, live preview, speed & pitch controls, and direct local `.wav` file synthesis.
- **Voice Clone Lab:** Mandatory voice ownership consent gate, runtime `RECORD_AUDIO` permission flow, real 16kHz PCM WAV microphone recording with live waveform visualization, SAF audio import, local voice profiles, and honest hardware/runtime diagnostics (`RAM` & free storage check).
- **Audio History Manager:** Room-backed local archive with search, date/language filters, rename, FileProvider sharing, SAF WAV export, and graceful missing-file handling.
- **Floating Mini Audio Player:** Play/pause, seekable waveform scrubber, playback speed cycling (`0.75x–2.0x`), persists across all tabs.
- **Help, FAQ & Local Reports:** Expandable bilingual guides and device-local report storage.

## Provider Architecture
1. **Android Native TTS** (Active): Free, offline-capable, zero API keys.
2. **Cloud Free-Tier TTS Interface**: Ready for optional user-supplied provider keys; zero hardcoded secrets.
3. **On-Device Neural Cloning Interface**: Hardware compatibility checks ready for optional manual model packs; never fakes cloned audio.

## Website
https://codesunorg.vercel.app
