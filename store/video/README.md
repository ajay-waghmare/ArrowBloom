# Arrow Bloom `1.0.1` Promo Video (`S0 / AB-BUG-04`)

This directory documents the Play Store promotional gameplay video (`1920x1080`, `16:9`, `60 fps`) for `Arrow Bloom 1.0.1 (vc5)`.

> Large video binaries and scratch renders are intentionally excluded from Git history; the rendered master MP4 is stored outside the repository in the owner's local downloads and session archive folders for direct **Public** YouTube upload and Google Play promo linking.

## Strict Creative & Policy Rules
- **Authentic `1.0.1` UI only:** All footage comes directly from `1.0.1 (vc5)` running on `Pixel_8` in portrait orientation at **`1.0x` real-time speed** (no speedups, no mockups, no `1.1.0` screens).
- **Zero prohibited copy:** Side panels use crisp botanical light framing (`NO TIMER` / `CALM PUZZLES` on the left; `DAILY BLOOM` / `PLAYS OFFLINE` / `GOOGLE PLAY` and `2,000 levels across 100 gardens, then Infinite Bloom.` on the right) and never include the word `"free"`.
- **Direct gameplay hook:** Starts directly on live gameplay at `0.0s` (no slow black fade-in or logo bumper).

## Shot List (`13.0 s` Total)
1. **`0.0 – 3.0 s`:** Shaped **Level 20 (Heart, Meadow green)** mid-solve — rapid consecutive arrow taps flying cleanly off the board as petals blossom.
2. **`3.0 – 6.0 s`:** One **blocked arrow tap** flashes red (`3 -> 2` hearts) -> **`Hint`** illuminates a clearable arrow -> hinted arrow glides off the board.
3. **`6.0 – 9.0 s`:** Final arrows clear smoothly into the level-complete blossom burst and **`Bloom cleared!`** overlay (`bloom_cleared`).
4. **`9.0 – 11.0 s`:** **Daily Bloom** Calendar screen showing live completion & streak.
5. **`11.0 – 13.0 s`:** **Home** screen displaying the **Arrow Bloom** wordmark, Journey progress, and completed Daily Bloom card.

## Capture & Render Pipeline
1. **Raw Capture (`1080x2400 @ 60 fps` H.264):** Captured via Android hardware `adb shell screenrecord --bit-rate 20000000` driven deterministically with `tools/emulator/common.sh` and `tools/emulator/uitap.js`.
2. **Audio Synthesis (`44.1 kHz` PCM WAV):** Procedural warm A-minor ambient pad, beat bass pulse, sparse pentatonic arpeggio, and frame-accurate `escapeNote`, `blockedThud`, `hintPing`, and `bloomRun` cues matching `MusicEngine.kt` synthesis equations.
3. **16:9 Landscape Framing (`1920x1080`, `60 fps`):** Headless Chromium renders the light botanical card overlay and exact antialiased rounded-corner phone mask (`450x1000` = true `9:20` aspect ratio centered on `1920x1080`), composited with FFmpeg:
   - Video codec: `H.264` (`libx264`, `-profile:v high -level 4.2 -pix_fmt yuv420p -r 60 -crf 16 -movflags +faststart`)
   - Audio codec: `AAC-LC` (`-c:a aac -b:a 192k -ar 44100`)

## Verification Artifact
- `evidence/1.0.1/S0/video-frames.png` (`6`-frame contact sheet sampled across the `13.0 s` timeline at `0.0 s`, `0.8 s`, `3.0 s`, `6.5 s`, `10.0 s`, and `12.5 s`).
