# Arrow Bloom — Master Bug List (Permanent Stacking Archive)

> **STRICT RULE:** Every bug, defect, and blocking issue ever discovered in **Arrow Bloom (`com.aweagle.arrowbloom`)** stacks here permanently and is **never deleted**.
> * Read [`MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md`](MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md), [`active-bug-list.md`](active-bug-list.md), and this file **before** starting any development work.
> * When resolved, update Status to **`[FIXED in vcNN]`** here, remove from [`active-bug-list.md`](active-bug-list.md), and sync `../blockbloom-notes/bug-list.md` & `../blockbloom-notes/active-bug-list.md`.

---

## 📋 Cumulative Bug Ledger (Newest First)

| Bug ID | Status | Severity | Discovered | Resolved In | Summary, Root Cause & Evidence |
| :--- | :--- | :---: | :--- | :--- | :--- |
| **`AB-BUG-01`** | **OPEN** | **P0** | 2026-12-05 | Pending (`1.1.0 vc6+`) | **Inherited Eager Video Preload Waste & Flat Banner Cooldown (*Incident #AB-002*):** `feat/v1.1-engagement-upgrade` inherited Block Bloom's `preloadRewarded("game_start"/"resume")` pattern (`BB-BUG-01`) and flat `30m` Banner backoff (`BB-BUG-03`). Must convert to intent-only preloading + exponential backoff before `1.1.0` launch. |
| **`AB-BUG-02`** | **OPEN (ON HOLD)** | **P1** | 2026-12-05 (`16:59 IST`) | On Hold (Ajay trigger) | **UI Interactivity Feedback (`1.0.1 vc5`):** Ajay reported UI does not look interactive enough and requested deferring UI overhaul until his go-ahead later. |
| **`AB-BUG-03`** | **OPEN** | **P1** | 2026-12-05 | Pending (`1.1.0 vc6+`) | **`1.1.0` Pre-Launch Parity & Config Checklist:** Bump `versionCode >= 6`, swap sample AdMob IDs for live `pub-1693732810683011` units, create `arrow-bloom` Firebase (`409217568`) + `google-services.json`, add `REMINDER_OPENED`/`InstallReferrer`, translate new strings to `6` locales (`de/es/ja/ko/pt-BR/tr`), configure Play IAP + Data Safety + `arrow-bloom-privacy.html`. |
| **`AB-BUG-04`** | **OPEN** | **P1** | 2026-12-05 | Pending (`~Dec 12` Prod) | **Missing Play Store Media & Android 15/16 Warnings:** Play Console shows `0` 7"/10" tablet screenshots, `0` promo video, and `3` non-blocking Android 15/16 advisories (`LockedOrientationActivity` / edge-to-edge). |
| **`AB-BUG-R03`** | **[FIXED]** | **P0** | 2026-12-05 (`15:50 IST`) | **`1.0.1 (vc5)`** (`99c8353`) | **Closed-Testing Policy Conflict on New Engagement Update (*Incident #AB-001*):** `feat/v1.1` included Firebase/AdMob/Billing SDKs while `App content` declared `No data / No ads` during 14-day Closed Testing. Resolved cleanly via Option B (`1.0.1 vc5` `VIBRATE`-only offline port with `ADS_ENABLED=false` + hidden ad UI). |
| **`AB-BUG-R02`** | **[FIXED]** | **P1** | 2026-11-25 | **Play Store API** | **Play Store Short Description `"free"` Claim & `ja-JP`/`ko-KR` `\uFFFD` Mojibake:** `en-US` short description contained `"set them free"` and `ja`/`ko` listings held broken `\uFFFD` chars. Replaced cleanly via `tools/play-listings-set-multi.js` (`HTTP 200`). |
| **`AB-BUG-R01`** | **[FIXED]** | **P1** | 2026-10-20 | **`1.0.0 (vc2–vc4)`** (`365d71a`) | **Visual / Mechanics Overhaul (Build 1 -> Build 4):** Replaced rejected build-1 visuals with winding path-line arrows on dot grid, `5`-star scoring, shapes, slimmed stroke proportions (`vc4`), and `tracks.update` draft-overwrites-live safeguard (`tools/play-stage-draft.js`). |
