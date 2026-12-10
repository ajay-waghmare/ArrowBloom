# Arrow Bloom Praise Voice Licence Record

## Current App Status (voice A shipped from `1.0.5`, 10 Dec 2026)

- **Active in-app audio clips (`app/src/main/res/raw/voice_*.ogg`):** 30 real voice clips, 15 lines × 2 takes,
  synthesized locally with `Kokoro-82M v1.0` (`onnx-community/Kokoro-82M-v1.0-ONNX`, q8, `kokoro-js` 1.2.1) in voice
  **`af_heart`** = audition `sample-a.ogg`, picked by Ajay on 10 Dec 2026. Take 1 at speed 1.0, take 2 at 1.1.
  Trimmed (30 ms pad), peak-normalised to -1 dBFS, 8 ms fades, Ogg Vorbis mono 24 kHz (vbr quality 4): 0.5–1.0 s,
  7–11 KB each. `VoiceDurations.kt` is generated from the same run.
- **Generator:** a local Node script (`gen.mjs`: Kokoro + `wasm-media-encoders`), kept outside the repo; it takes the
  worktree path and rewrites the 30 clips and `VoiceDurations.kt`. Nothing is sent to any service; the model is
  downloaded once from Hugging Face.
- **Licence:** Apache-2.0 (below): commercial in-app use worldwide, no attribution required.
- **Before:** `1.0.2`–`1.0.4` shipped 200 ms placeholder chimes from `tools/generate-voice-placeholders.js`.

## Candidate AI Voice Audition Set (`evidence/1.1.0/S2/voice-samples/`)

- **Provider / Model:** `Kokoro-82M v1.0` (`onnx-community/Kokoro-82M-v1.0-ONNX`, synthesized locally via `kokoro-js` `1.2.1`)
- **Date Generated:** 2026-12-06
- **Licence Terms:** Apache License 2.0 (`Apache-2.0`)
  - **Commercial In-App Use:** Permitted worldwide, perpetual, royalty-free, including ad-supported and paid games/apps (`S2 §3.4 D5`).
  - **Attribution Requirement:** None required by Apache-2.0 for compiled/rendered audio outputs; NOTICE/license terms retained here for provenance.
  - **Scope / Talent Signal (D11):** Adult conversational voices only (`af_heart`, `bf_emma`, `am_michael`); zero child or cartoon voice presets.

### Candidate Audition Files (each speaking "Excellent!", "Fabulous!", "So close!")

1. `sample-a.ogg` — `af_heart` (en-US Adult Female, warm upbeat smiling tone)
2. `sample-b.ogg` — `bf_emma` (en-GB Adult Female, crisp warm encouraging tone)
3. `sample-c.ogg` — `am_michael` (en-US Adult Male, calm warm upbeat tone)

Once a sample is picked, generate all 15 lines × 2 takes = 30 clips (`res/raw/voice_<key>_<take>.ogg`), update `VoiceDurations.kt`, and record final clip provenance here.
