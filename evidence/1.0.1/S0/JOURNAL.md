# S0 · AB-BUG-04 Journal (`1.0.1` Store Media — `release/2026-10-20-line-arrows`)

**Date:** 2026-12-06 (Updated after `S0-review-2` Item 10 phone fix)  
**Branch:** `release/2026-10-20-line-arrows` (`tools/`, `store/`, and `evidence/` only — zero changes under `app/`, Gradle files, or `AndroidManifest.xml` per `Incident #AB-001`)  
**Evidence Folder:** `evidence/1.0.1/S0/`

## 1. Review 1 Fixes Applied (Items 1–9)
1. **Corrected `04-home` tablet caption (Items 1, 9):** Updated `tools/store-screenshots.js` (`--tablet 7` and `--tablet 10`) from `"Five gardens, then Infinite Bloom"` to **`"2,000 levels, then Infinite Bloom"`** (matching `1.0.1`: `2,000` campaign levels in `100` gardens of `20`, then Infinite Bloom from level `2,001`). Added `text-wrap: balance` to `.t` so the two-line heading balances cleanly (`2,000 levels, then / Infinite Bloom`).
2. **Fixed Promo Video Right Panel (Item 2):** Replaced `"Five botanical gardens and Infinite Bloom after Stage 100."` with **`"2,000 levels across 100 gardens, then Infinite Bloom."`**, re-exported the `13.20 s` `1920x1080` `60 fps` `H.264 + AAC` master MP4 (`1,257,915 B`, kept locally in Downloads outside Git), and updated [video-frames.png](video-frames.png) (`0.0, 0.8, 3.0, 6.5, 10.0, 12.5 s`).
3. **Recaptured Unclipped `7-inch` `04-home` (Item 3):** In the prior `1200x1920` `04-home` capture, stat tiles and `"How to play"` clipped under the bottom navigation bar. Updated `tools/emulator/store-shots-tablet.sh` so `04-home` captures after `03-daily` and `Claim` with a clean `125 px` vertical scroll adjustment on `7in` — framing `"ARROW BLOOM"`, `Lagoon`, `Lucky Bloom Chest`, `Daily Bloom #48` (`5★`), and all `3` stat tiles completely above the bottom navigation bar with blank margin underneath (`0` text clipping top or bottom). Updated [contact-7in.png](contact-7in.png) and [contact-10in.png](contact-10in.png).
4. **Updated Phone `06-home` & Verified Byte-Identity of `01–05` (Items 4, 9):** Updated phone `06-home` caption in `tools/store-screenshots.js` to **`"2,000 levels, then Infinite Bloom"`** with `text-wrap: balance` and rebuilt `store/screenshots/`:
   * `01-board.png` (`5910C7B2C905B2EA`), `02-hint.png` (`B3BB8F53F8A8983C`), `03-shapes.png` (`5DC2AF9F1896519E`), `04-hearts.png` (`670D960AF13D215A`), `05-daily.png` (`D371F4D156C8BC80`) — **all 5 byte-identical** (`git status -s store/screenshots/` shows **`M store/screenshots/06-home.png` only**, hash `0ADD263D75C796A5`).
   * Saved phone contact sheet: [contact-phone.png](contact-phone.png).
5. **Updated `en-US` Store Description & Synced `shortDescription` (Item 5):** Updated `store/listing_v1.json` (`en-US` only) `fullDescription` garden line to `"🌿 2,000 levels through a journey of gardens: Meadow, Orchard, Lagoon, Dusk, Aurora and more, then Infinite Bloom"` and synced `shortDescription` (`"Tap arrows to clear the path. A calm logic puzzle with no timer. Plays offline."`) with live Play Console (`79/80` chars, no `"free"`). Ran `tools/play-listings-set-multi.js` `--dry-run` for `en-US` and archived output in [listing-dry-run.txt](listing-dry-run.txt).
6. **Strict Flag Validation in Uploader (Item 6):** Updated `tools/play-images-upload.js` to reject any unknown flag (`exit 2`, e.g., `--onIy=...`, `--dryrun`, `--root` without `=`, extra positional args), and moved key reading inside `token()` so invalid flags or image sets fail closed without touching key files or network.
7. **Aligned `store/video/README.md` (Item 7):** Fixed outcome overlay wording (`"Bloom cleared!"`, `bloom_cleared`), set YouTube visibility to **Public**, and aligned panel copy (`"2,000 levels across 100 gardens, then Infinite Bloom."`).

* **Dry-Run & Rejection Test Results (`upload-dry-run.txt` updated post Item 10):**
* **Review 2 Item 10 (`1.0.1` Phone `01-board` & `06-home` Re-Capture):**
  * Re-captured on `1.0.1` debug build (`release/2026-10-20-line-arrows`) at native phone `1080x2400 @ 420 dpi` (`0` logcat crash lines):
    * `store/screenshots/src/01-board.png`: `Lagoon · Level 41 (1/20)` (`13` arrows left, `Combo ×3`, `Hard`) — busy mid-solve board matching the Cobalt Blue `#3049D8` card theme.
    * `store/screenshots/src/06-home.png`: `1.0.1` `5`-tab Home (`ARROW BLOOM`, `Lagoon Level 41`, `Lucky Bloom Chest`, `Daily Bloom #48 5★`), cleanly framed with zero text peeking under the bottom navigation bar.
  * Rebuilt phone screenshots via `tools/store-screenshots.js`:
    * Updated: `01-board.png` (`D8AF4806847BA8F6`, `168 KB`), `06-home.png` (`99A23867E98BF10C`, `220 KB`).
    * Verified **byte-identical** (`02–05`): `02-hint.png` (`B3BB8F53F8A8983C`), `03-shapes.png` (`5DC2AF9F1896519E`), `04-hearts.png` (`670D960AF13D215A`), `05-daily.png` (`D371F4D156C8BC80`).
  * Updated [contact-phone.png](contact-phone.png) and re-ran combined `--dry-run --only=phoneScreenshots,sevenInchScreenshots,tenInchScreenshots` -> `6/6 + 4/4 + 4/4` `HTTP 200`, `read-back ✓`, `edit discarded (HTTP 204)` ([upload-dry-run.txt](upload-dry-run.txt)).

## 2. Dry-Run & Rejection Test Results
* **Combined Image Dry-Run (`upload-dry-run.txt`, `--dry-run --only=phoneScreenshots,sevenInchScreenshots,tenInchScreenshots`):**
  * `phoneScreenshots`: `6/6` `HTTP 200`, `read-back 6/6 ✓`
  * `sevenInchScreenshots`: `4/4` `HTTP 200`, `read-back 4/4 ✓`
  * `tenInchScreenshots`: `4/4` `HTTP 200`, `read-back 4/4 ✓`
  * Icon and feature graphic excluded (`--only`). Edit discarded (`HTTP 204`).
* **`en-US` Listing Dry-Run (`listing-dry-run.txt`):**
  * `en-US`: `title 30/30 ✓`, `shortDescription 79/80 ✓`, `fullDescription 1495/4000 ✓`
  * `listings.update en-US -> HTTP 200 read-back identical ✓`, `edit discarded (HTTP 204)`.
* **Negative Rejection Suite (post-final edit, offline / zero edits opened):**
  * Unknown flags (`--onIy=tenInchScreenshots`, `--dryrun`, `--only=bogus`, `--root`, `extra-arg`): all **`exit=2`**.
  * Invalid image sets (`0` images, `900x1440` for 10-inch, `1080x2400` ratio `2.22`, `9` images): all **`exit=3`**.
* **Live Commit Status (100% Complete — Images, `en-US` Copy & YouTube Promo Video Live):**
  * **Play Images (`--only=phoneScreenshots,sevenInchScreenshots,tenInchScreenshots`):** Committed live in edit `02609256293075229456` (`edits.commit -> HTTP 200`); post-commit `--list` archived in [upload-list-after.txt](upload-list-after.txt) (`icon: 1`, `featureGraphic: 1`, `phoneScreenshots: 6`, `sevenInchScreenshots: 4`, `tenInchScreenshots: 4`).
  * **YouTube Promo Video (`Public`):** Uploaded `ArrowBloom_1.0.1_Promo_16x9.mp4` cleanly (`14 s` HD/SD, `Not made for kids`, `Allow embedding = ON`, `Gaming`), published live at `https://www.youtube.com/watch?v=4muTY6JJsZA`.
  * **`en-US` Store Listing + Video Link:** Updated `store/listing_v1.json` & `tools/play-listings-set-multi.js` (optional `video` field + read-back verification) and committed live in edit `02445762884605012920` (`edits.commit -> HTTP 200`, `read-back identical ✓`, `title 30/30`, `shortDescription 79/80`, `fullDescription 1495/4000`, `video https://www.youtube.com/watch?v=4muTY6JJsZA`), archived in [listing-live.txt](listing-live.txt). All `S0 / AB-BUG-04` store media deliverables are now live on Google Play (`S0 Done`).

## 3. Android 15/16 Non-Blocking Advisories Note (`S0 §3.3`)
* Play Console surfaces **three non-blocking advisories** for `1.0.1`: edge-to-edge guidance, deprecated edge-to-edge APIs, and portrait orientation lock (`android:screenOrientation="portrait"`).
* Nothing changes in `1.0.1` (`D10`, `Incident #AB-001`). Fixed in `1.1.0` (`S8`: `enableEdgeToEdge()`, remove deprecated bar color calls, remove portrait lock with adaptive layouts).
* Answer if asked on production application: **`"known, fixed in the next release (1.1.0)"`**.

## 4. Draft Factual Answers — Google Play Production Access Questionnaire (`S0 §11`)
*(Ajay: verify exact opted-in tester count and `14`-day completion in Play Console before editing and pasting)*
* **Testers & duration:** Closed testing targets `>= 12` opted-in testers continuously across `14` days (recorded baseline `12` opted-in / `7` of `14` days as of `Dec 5`; verify current Play Console counter before submitting around `Dec 12`).
* **Feedback received during testing:** Owner hands-on review on `1.0.1 (vc5)` noted: `"UI doesn't look much interactive, we have to work on UI"`.
* **Changes made and planned in response:**
  * Shipped `1.0.1` (`vc5`) offline update expanding the puzzle set to `2,000` campaign levels across `100` gardens (`20` levels each) plus `Infinite Bloom` (from `2,001`), with a `5`-tab hub, Daily Bloom Calendar archive, Star & Lucky chests, Quests, `14` achievements, `6` arrow styles, and `6` localized languages.
  * Updated `en-US` store listing screenshots (phone + `7"` and `10"` portrait tablet sets), listing description accuracy, and a `13 s` `1080p60` gameplay video are being added to the `en-US` listing.
  * The `1.1.0` visual interactivity, voice/audio, and Android 15/16 edge-to-edge/adaptive tablet upgrade (`S1–S8`) is designed and specified, with implementation starting on `feat/v1.1-engagement-upgrade`.
