# Arrow Bloom — Major Issues Register & Pre-Release Go-Live Checklist

This document is the **authoritative engineering reference** and **mandatory pre-release quality gate** for **Arrow Bloom (`com.aweagle.arrowbloom`)**. Every major blocking issue that risked Play rejection, Closed Testing resets, crashes, or monetization loss is documented permanently here alongside mandatory verification gates.

> **Mandatory Lifecycle Rule:** Every AI/developer MUST read this file alongside [`active-bug-list.md`](active-bug-list.md) and [`bug-list.md`](bug-list.md) **before** making any code or release change. Major blocking bugs stack permanently here; unfixed active bugs live in [`active-bug-list.md`](active-bug-list.md); all bugs ever found stack in [`bug-list.md`](bug-list.md) and `../blockbloom-notes/{active-bug-list.md, bug-list.md}`.

---

## 🚨 Critical Incident & Policy Blocker Register

### Incident #AB-001: Closed-Testing Policy Risk — Deploying SDKs Before Production Access & Data Safety
* **Date:** December 5, 2026 (`15:50 IST`)
* **Affected Context:** Bridging `1.0.0 (vc4)` Closed Testing (`7/14` continuous days, `12` testers opted in) with the `2,000+`-level `feat/v1.1-engagement-upgrade` upgrade.
* **Risk / Blocker Prevented:** Pushing Firebase (`Analytics`, `Crashlytics`, `Messaging`, `Remote Config`), AdMob (`AD_ID`, `INTERNET`), or Play Billing directly onto Closed Testing Alpha while Play Console's declared App Content is **`App doesn't collect or share data / Contains no ads / No AD_ID`** risks Play policy rejection and disrupting the `14`-day Closed Alpha production gate.
* **Resolution Applied (`Option B`, `1.0.1 vc5`, `release/2026-10-20-line-arrows`):**
  1. Shipped pure offline gameplay/meta-progression (`2,000+` levels, `101` Gardens, `5`-tab hub, Star/Lucky Chests, Quests, `14` Achievements, `6` Styles) in **`1.0.1 (5)`** with **`ADS_ENABLED=false`**, **`ANALYTICS_ENABLED=false`**, **`BILLING_ENABLED=false`**, **`VIBRATE`-only manifest** (`0` `INTERNET`/`AD_ID`/`POST_NOTIFICATIONS`), and zero third-party SDKs (`2,362,892` B signed AAB).
  2. Kept full-SDK `1.1.0` work safely isolated on **`feat/v1.1-engagement-upgrade`** for post-`~Dec 12` **`versionCode >= 6`** AFTER updating Play Data Safety, Ads, `AD_ID`, Firebase (`arrow-bloom`), live AdMob units, and `arrow-bloom-privacy.html`.
* **Permanent Rule:** NEVER add `INTERNET`, `AD_ID`, `POST_NOTIFICATIONS`, Firebase, AdMob, or Billing libraries to `release/2026-10-20-line-arrows` before Play Production approval AND Console Data Safety / `app-ads.txt` / `arrow-bloom-privacy.html` updates land in the same release.

---

### Incident #AB-002: Cross-Game Inherited Preload Waste Risk (`BB-BUG-01` / `BB-BUG-03`) on `feat/v1.1`
* **Date Discovered & Code-Fixed:** December 5, 2026 (from Block Bloom 29-day `admob-report.csv` audit)
* **Affected Branch:** `feat/v1.1-engagement-upgrade` (**code fixed Dec 5, unreleased**; pure non-SDK rules mirrored to `release/2026-10-20-line-arrows`)
* **Why Critical:** `feat/v1.1` cloned Block Bloom's `AdMobAdHost` / `GameViewModel` preload pattern (`preloadRewarded("game_start")`, `"resume_board"`, `"after_show"`), which caused `82.5%` wasted Rewarded matches (`1,071 / 1,298`) and `128` lost US `$98.75`-eCPM opportunities on Block Bloom, plus unbounded Banner `NO_FILL` retries in low-fill regions.
* **Code Fix Verified (`Dec 5, 21:09 IST`):** Implemented `AdPreloadRules.kt` (`near_fail`, `near_win`, `low_hints`, `need_hints`, `lucky_chest`, `shop_open`, `calendar_open`, `quest_claim`), removed all `game_start`/`resume_board`/`after_show`/`maybeShowInterstitial` loops, added `isShowingFullScreenAd` lock + `8s` timeout + `!adBusy` debouncing across UI CTAs, upgraded `BannerRules` to `30m -> 2h -> 6h` capped backoff, and translated `107` missing `v1.1` strings (`186/186` x `6` locales, `:app:lintRelease` = `0` errors).
* **Permanent Rule (`Mandatory Before Launching 1.1.0 vc6+`):** Never reintroduce `onResume`/`game_start`/`after_show` ad preloads, and verify Gate 4 live Crashlytics/AdMob show-rate once `1.1.0` reaches Production.

---

## 📋 Mandatory Pre-Release Go-Live Checklist (`ArrowBloom`)

Every release must pass **all 4 Gates** before uploading or rolling out on Google Play:

### Gate 1: Privacy, Manifest & Closed-Testing Compliance
- [ ] **Track Compliance:** If pre-Production (`1.0.x`), confirm `AndroidManifest.xml` requests **ONLY `android.permission.VIBRATE`** and zero `INTERNET`/`AD_ID`/`POST_NOTIFICATIONS` or third-party SDK bytecode (`BuildConfig.ADS_ENABLED/ANALYTICS_ENABLED/BILLING_ENABLED == false`).
- [ ] **Post-Production SDK Checklist (`1.1.0 vc6+` only):** Confirm dedicated `arrow-bloom` Firebase (`app/google-services.json`), live `pub-1693732810683011` AdMob unit IDs, Play IAP product IDs, updated Data Safety / Contains Ads / Advertising ID declarations, updated `arrow-bloom-privacy.html`, and `app-ads.txt` (`HTTP 200`).
- [ ] **Zero Main-Thread SDK Lock Contention:** No synchronous third-party `.load()` calls inside `onResume()` / `onCreate()` (when SDKs are active, strictly gate on `isInitialized` callbacks using `applicationContext`).

### Gate 2: Monetization, Retention & UI Quality
- [ ] **Bug Check First:** Confirm no open blocking bug in [`active-bug-list.md`](active-bug-list.md) applies to the release being shipped.
- [ ] **Intent-Only Video Preload (`1.1.0 vc6+`):** No eager Rewarded/Interstitial preload on cold launch, `onResume`, or `Home`; debounce `"Watch Ad"` buttons with `adBusy`.
- [ ] **Store Media Parity:** Ensure `en-US` & key locales include `7"` and `10"` tablet screenshots + `13s` promo video (`Apply for production` requirement) and `<= 500`-char release notes.

### Gate 3: Build, `16 KB`, Signing & Manifest Proof
- [ ] **Gradle Release Verification:** `$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"; .\gradlew.bat :app:testReleaseUnitTest :app:lintRelease :app:bundleRelease --rerun-tasks` passes with **`0` unit test failures** and **`0` lint errors**.
- [ ] **Signing & `16 KB` Check:** Verify `jarsigner -verify <aab>` -> `jar verified.` and `node ../BlockBloom/tools/check-16kb.js <aab>` -> **`0 .so` files** (`16 KB` clean), `targetSdk = 36`, `versionCode` bumped (`next available = 7+`, since offline `1.0.2` took `vc6` on `internal`).
- [ ] **Merged Manifest Audit:** Inspect `C:\Users\Ajay\.build-arrowbloom\app\intermediates\merged_manifest\release\processReleaseMainManifest\AndroidManifest.xml` to verify exact permissions, `versionCode`, and `versionName`.

### Gate 4: Play Release & Post-Release Sync
- [ ] **Dry-Run Before Commit:** Run `node tools/play-release.js ... --dry-run` (`edits:validate -> HTTP 200`), then commit and confirm via `node tools/play-status.js`.
- [ ] **Staged Production Rule (Once Production Unlocked):** Never ship monetized/major SDK builds straight to `100%` — stage via **`20%`** (or `10% -> 50%`) first.
- [ ] **Git & Memory Sync:** Keep `keystore.properties` / `*.jks` gitignored, push active branch (**never merge directly to `main`** — Ajay merges), and sync `../arrowbloom-notes/` & `../blockbloom-notes/` cleanly.
