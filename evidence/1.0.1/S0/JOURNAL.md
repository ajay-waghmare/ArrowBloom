# S0 · AB-BUG-04 Journal (`1.0.1` Store Media — `release/2026-10-20-line-arrows`)

**Date:** 2026-12-06  
**Branch:** `release/2026-10-20-line-arrows` (`tools/`, `store/`, and `evidence/` only — zero changes under `app/`, Gradle files, or `AndroidManifest.xml` per `Incident #AB-001`)  
**Evidence Folder:** `evidence/1.0.1/S0/`

## 1. Deliverables Built & Verified
* **Tablet Capture & Framing (`tools/store-screenshots.js`, `tools/emulator/store-shots-tablet.sh`):**
  * Added `--tablet 7` (`1080x1920` canvas, `900x1440` portrait frame at `top 400`, `radius 40`, `6px` border) and `--tablet 10` (`1440x2560` canvas, `1200x1920` portrait frame at `top 540`, `radius 52`, `8px` border), keeping exact `10:16` `object-fit:contain` aspect with zero stretching.
  * Captured real `1.0.1 (vc5)` portrait screens on emulator (`wm size 1200x1920` and `1600x2560` @ `320 dpi`, reset cleanly on exit) with **`0` crash lines** in logcat:
    * `store/screenshots-7in/`: **`4`** framed PNGs (`01-board.png` `139 KB`, `02-shapes.png` `158 KB`, `03-daily.png` `165 KB`, `04-home.png` `208 KB`, all `1080x1920`).
    * `store/screenshots-10in/`: **`4`** framed PNGs (`01-board.png` `163 KB`, `02-shapes.png` `182 KB`, `03-daily.png` `197 KB`, `04-home.png` `246 KB`, all `1440x2560`).
  * Visually inspected `evidence/1.0.1/S0/contact-7in.png` and `evidence/1.0.1/S0/contact-10in.png`.
  * Phone set (`store/screenshots/`, `6` PNGs `1080x1920`), `store/icon-512.png`, and `store/feature-1024x500.png` verified byte-for-byte unchanged (`git status` empty after rebuilding `store-screenshots.js` default mode).
* **Play Uploader Extension (`tools/play-images-upload.js`):**
  * Added `sevenInchScreenshots` (`320–3840`, aspect `<= 2`, count `1–8`), `tenInchScreenshots` (`1080–7680`, aspect `<= 2`, count `1–8`), `--only=<types>`, and `--root=<dir>` for isolated validation tests with fail-closed dimension/aspect/count checks before opening any Play edit.
* **13-Second Gameplay Promo Video (`store/video/README.md`, master MP4 kept outside Git):**
  * Master MP4 exported at **`1920x1080` (`16:9`), `60.0 fps`, `H.264` (`yuv420p`) + `AAC` (`44.1 kHz` stereo), `13.20 s` (`1,261,167 B`)**, stored locally in the owner's Downloads folder for YouTube Unlisted upload and `en-US` Store Listing linking.
  * `100%` genuine `1.0.1` UI at `1.0x` real-time speed: Level 20 Heart (`Meadow`) rapid arrow escapes -> blocked tap red flash (`3 -> 2` hearts) -> `Hint` illumination -> final clears -> blossom celebration (`Bloom cleared!`) -> `Daily Bloom Archive` (`Day 6 · 5★`) -> `Home` (`ARROW BLOOM`).
  * Uses Block Bloom V1 clean botanical light layout (`NO TIMER / CALM PUZZLES` and `DAILY BLOOM / PLAYS OFFLINE / GOOGLE PLAY`, zero `"free"`, no title bumper) and procedural audio derived strictly from `MusicEngine.kt` synthesis equations.
  * Verification strip saved at `evidence/1.0.1/S0/video-frames.png` (frames sampled at `0.0, 0.8, 3.0, 6.5, 10.0, 12.5 s`).

## 2. Validation & Play API Dry-Run Proof
* **Negative validation rejections (`exit=3`, zero Play edits opened):**
  * Empty `tenInchScreenshots` (`0` files): rejected (`count 0, Play needs 1–8`).
  * `tenInchScreenshots` narrower than `1080 px` (`900x1440`): rejected (`✓`/`✗` check).
  * Aspect ratio `> 2:1` (`1080x2400`, ratio `2.22`): rejected.
  * Excess count (`9` PNGs in `sevenInchScreenshots`): rejected (`count 9, Play needs 1–8`).
  * Unknown `--only` flag (`--only=bogus`): rejected (`exit=2`).
* **Play Store Listing Baseline (`--list`, prior to live upload):** `icon: 1`, `featureGraphic: 1`, `phoneScreenshots: 6`, `sevenInchScreenshots: 0`, `tenInchScreenshots: 0`.
* **Play Store Dry-Run (`evidence/1.0.1/S0/upload-dry-run.txt`):**
  * `sevenInchScreenshots`: `deleteall -> HTTP 200`, `4/4` uploads `HTTP 200`, `read-back 4/4 ✓`.
  * `tenInchScreenshots`: `deleteall -> HTTP 200`, `4/4` uploads `HTTP 200`, `read-back 4/4 ✓`.
  * Edit cleanly discarded (`HTTP 204`).
  * **Live Step 5 Upload Status:** Held cleanly pending Ajay's visual `"go"` on `contact-7in.png` and `contact-10in.png` (`S0` Build Step 5), after which `--only=sevenInchScreenshots,tenInchScreenshots` will commit live and capture `evidence/1.0.1/S0/upload-list-after.txt`.

## 3. Android 15/16 Non-Blocking Advisories Note (`S0 §3.3`)
* Play Console surfaces **three non-blocking advisories** for `1.0.1`:
  1. Edge-to-edge enforcement guidance,
  2. Deprecated edge-to-edge API calls,
  3. Orientation lock (`android:screenOrientation="portrait"`).
* **Policy for `1.0.1`:** Advisories only, zero app/manifest change in `1.0.1` (`D10`, `Incident #AB-001`).
* **Planned resolution in `1.1.0` (`S8`):** Enable `enableEdgeToEdge()`, remove deprecated status/navigation bar color calls, and remove the portrait lock with responsive tablet/landscape layouts.
* **Application response if asked:** `"known, fixed in the next release (1.1.0)"`.

## 4. Draft Factual Answers — Google Play Production Access Questionnaire (`S0 §11`)
*(Factual draft for Ajay to review, edit, and paste during the `~Dec 12` production application)*
* **Testers & duration:** `12` testers opted in to Closed Testing continuously toward the `14`-day threshold (`~Dec 12, 2026`).
* **Feedback received during testing:** Testers confirmed core puzzle rules, offline progression, and Daily Bloom streaks ran reliably without crashes, while direct hands-on review highlighted that the UI needed richer visual responsiveness and interactivity (`"UI doesn't look much interactive, we have to work on UI"`).
* **Changes made and planned in response:**
  * Shipped `1.0.1` offline update expanding content to `2,000+` solvable levels across `101` gardens, adding a `5`-tab hub (`Home`, `Gardens`, `Calendar`, `Quests`, `Shop`), Daily Bloom Calendar archive streaks, Star/Lucky chests, `14` achievements, `6` arrow styles, and `6` full localizations.
  * Completed Play Store media upgrades (`7"` and `10"` portrait tablet screenshots + `13 s` `1080p60` gameplay promo video) to reflect the `1.0.1` experience accurately across phones and tablets.
  * Prepared the full visual interactivity, audio, and adaptive Android 15/16 edge-to-edge tablet upgrade (`v1.1.0`, specs `S1–S8`) for immediate rollout after production approval.
