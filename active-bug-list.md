# Arrow Bloom — Active Bug List (Unfixed Only)

> **STRICT RULE:** This file holds **ONLY currently unfixed / pre-launch pending bugs & blocking tasks** for **Arrow Bloom (`com.aweagle.arrowbloom`)**.
> * **Before ANY code/console/release change:** Read [`MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md`](MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md), this file (`active-bug-list.md`), and [`bug-list.md`](bug-list.md).
> * **When fixed & verified live:** Remove from this file (`active-bug-list.md`), mark **`[FIXED in vcNN]`** in [`bug-list.md`](bug-list.md) (never delete from `bug-list.md`), and sync `../blockbloom-notes/active-bug-list.md` & `../blockbloom-notes/bug-list.md`.

---

## 🔴 Active Unfixed Bugs & Blockers (`As of Dec 5, 2026 · Alpha Live: 1.0.1 vc5 · Staged Dev: feat/v1.1`)

| Bug ID | Severity | Blocking? | Target Release | Summary, Exact Location & Fix Needed |
| :--- | :---: | :---: | :---: | :--- |
| **`AB-BUG-01`** | **P0 (Major)** | Gate 4 Live Verification (`1.1.0`) | **`1.1.0 (vc6+)`** (`feat/v1.1-engagement-upgrade`) | **Inherited Eager Video Preload Waste & Flat Banner Cooldown (*Incident #AB-002*):** **[CODE FIXED Dec 5, `feat/v1.1` + pure rules mirrored to `release/2026-10-20-line-arrows`]** Added `AdPreloadRules.kt` (JIT triggers: `near_fail`, `near_win`, `low_hints`, `need_hints`, `lucky_chest`, `shop_open`, `calendar_open`, `quest_claim`), removed `game_start`/`resume_board`/`after_show` preloads, added `isShowingFullScreenAd` lock + `8s` on-demand timeout + `!adBusy` UI CTAs, and upgraded `BannerRules` (`30m -> 2h -> 6h`). **Remains until `1.1.0 (vc6+)` goes live post-`~Dec 12` & passes Gate 4 telemetry.** |
| **`AB-BUG-02`** | **P1 (UX)** | Yes (Per Ajay Hold) | **TBD (ON HOLD per Ajay `Dec 5 16:59`)** | **UI Interactivity & Polish Gap (`1.0.1 vc5` Tester Feedback):** Ajay tested `1.0.1 (5)`: *"UI doesn't look much interactive, we have to work on UI but not now — Later i will tell you."* Hold until Ajay triggers UI sprint. |
| **`AB-BUG-03`** | **P1 (Parity)** | Yes (`1.1.0` Pre-Launch) | **`1.1.0 (vc6+)`** (`feat/v1.1-engagement-upgrade`) | **`1.1.0` Pre-Release Config & Wiring Remaining:** **[Translations + Lint `[MissingPermission]` FIXED Dec 5 (`186/186` x `6` locales via `AllStringsTranslatedTest`, `lintRelease` = `0` errors)]** Remaining before Play release: (1) bump `versionCode = 5 -> 6+`; (2) replace `ca-app-pub-3940256099942544...` sample AdMob IDs; (3) add `arrow-bloom` Firebase `app/google-services.json`; (4) wire `REMINDER_OPENED` & `InstallReferrer`; (5) update Play Data Safety, Ads, `AD_ID`, IAP SKUs, & `arrow-bloom-privacy.html`. |
| **`AB-BUG-04`** | **P1 (Store Gate)** | Yes (`Prod` Store Media) | **Before `~Dec 12` Production Push** | **Missing Tablet Store Media & Promo Video + Android 15/16 Warnings:** Play Console currently has `0` 7-inch & `0` 10-inch tablet screenshots (`store/screenshots/`), `0` promo video, and `3` non-blocking Android 15/16 advisories (`LockedOrientationActivity` / edge-to-edge on `vc4`). Generate tablet media before clicking **Apply for production**. |
