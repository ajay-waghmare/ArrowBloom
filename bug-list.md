# Arrow Bloom — Master Bug List (Permanent Stacking Archive)

> **STRICT RULE:** Every bug, defect, and blocking issue ever discovered in **Arrow Bloom (`com.aweagle.arrowbloom`)** stacks here permanently and is **never deleted**.
> * Read [`MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md`](MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md), [`active-bug-list.md`](active-bug-list.md), and this file **before** starting any development work.
> * When resolved live, update Status to **`[FIXED in vcNN]`** here, remove from [`active-bug-list.md`](active-bug-list.md), and sync `../blockbloom-notes/bug-list.md` & `../blockbloom-notes/active-bug-list.md`.

---

## 📋 Cumulative Bug Ledger (Newest First)

| Bug ID | Status | Severity | Discovered | Resolved In | Summary, Root Cause & Evidence |
| :--- | :--- | :---: | :--- | :--- | :--- |
| **`AB-BUG-01`** | **CODE FIXED (Pending `1.1.0` Release)** | **P0** | 2026-12-05 | Code `feat/v1.1` (Dec 5); Pending `1.1.0 vc6+` | **Inherited Eager Video Preload Waste & Flat Banner Cooldown (*Incident #AB-002*):** Replaced `preloadRewarded("game_start"/"resume_board"/"after_show")` & blind Interstitial loops with intent-triggered `AdPreloadRules` (`near_fail`, `near_win`, `low_hints`, `need_hints`, `lucky_chest`, `shop_open`, `calendar_open`, `quest_claim`), `isShowingFullScreenAd` lock, `!adBusy` debouncing across `6` CTAs, and exponential Banner backoff (`30m -> 2h -> 6h`). |
| **`AB-BUG-02`** | **OPEN (ON HOLD)** | **P1** | 2026-12-05 (`16:59 IST`) | On Hold (Ajay trigger) | **UI Interactivity Feedback (`1.0.1 vc5`):** Ajay reported UI does not look interactive enough and requested deferring UI overhaul until his go-ahead later. |
| **`AB-BUG-03`** | **PARTIAL (`Translations/Lint` Fixed)** | **P1** | 2026-12-05 | Translations/Lint Dec 5; Pending `1.1.0 vc6+` | **`1.1.0` Pre-Launch Parity & Config Checklist:** Translated all `107` missing `v1.1` keys across `6` locales (`186/186` parity verified via `AllStringsTranslatedTest`) and fixed `[MissingPermission]` Lint errors in `ReviewAndNotif.kt` (`lintRelease` = `0` errors). Still needed pre-launch: `versionCode >= 6`, live `pub-1693732810683011` AdMob IDs, `arrow-bloom` `google-services.json`, `REMINDER_OPENED`/`InstallReferrer`, Play IAP + Data Safety + `arrow-bloom-privacy.html`. |
| **`AB-BUG-04`** | **OPEN** | **P1** | 2026-12-05 | Pending (`~Dec 12` Prod) | **Missing Play Store Media & Android 15/16 Warnings:** Play Console shows `0` 7"/10" tablet screenshots, `0` promo video, and `3` non-blocking Android 15/16 advisories (`LockedOrientationActivity` / edge-to-edge). |
| **`AB-BUG-R03`** | **[FIXED]** | **P0** | 2026-12-05 (`15:50 IST`) | **`1.0.1 (vc5)`** (`99c8353`) | **Closed-Testing Policy Conflict on New Engagement Update (*Incident #AB-001*):** `feat/v1.1` included Firebase/AdMob/Billing SDKs while `App content` declared `No data / No ads` during 14-day Closed Testing. Resolved cleanly via Option B (`1.0.1 vc5` `VIBRATE`-only offline port with `ADS_ENABLED=false` + hidden ad UI). |
| **`AB-BUG-R02`** | **[FIXED]** | **P1** | 2026-11-25 | **Play Store API** | **Play Store Short Description `"free"` Claim & `ja-JP`/`ko-KR` `\uFFFD` Mojibake:** `en-US` short description contained `"set them free"` and `ja`/`ko` listings held broken `\uFFFD` chars. Replaced cleanly via `tools/play-listings-set-multi.js` (`HTTP 200`). |
| **`AB-BUG-R01`** | **[FIXED]** | **P1** | 2026-10-20 | **`1.0.0 (vc2–vc4)`** (`365d71a`) | **Visual / Mechanics Overhaul (Build 1 -> Build 4):** Replaced rejected build-1 visuals with winding path-line arrows on dot grid, `5`-star scoring, shapes, slimmed stroke proportions (`vc4`), and `tracks.update` draft-overwrites-live safeguard (`tools/play-stage-draft.js`). |
