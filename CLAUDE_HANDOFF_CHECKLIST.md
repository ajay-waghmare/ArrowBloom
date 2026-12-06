# AW EagleCraft Studio — Complete Claude Handoff Checklist (Both Apps)

> **Prepared:** December 6, 2026 (`11:05 IST`) · **Audience:** Claude (Engineering, Release, UI/UX & Growth Execution)
> **Scope & STRICT Priority Order (Ajay Directive `Dec 6, 11:02 IST`):**
> 1. **Priority #1 (HIGHEST): Block Bloom (`com.aweagle.blockbloom`)** — Live monetization, `Tier1-EN` icon publish, `vc50` Gate 4 -> `100%`, `E1`, Google Ads Stage 0, `BB-BUG-01..06`.
> 2. **Priority #2: Arrow Bloom (`com.aweagle.arrowbloom`)** — Protect `1.0.1 vc5` through `~Dec 12` Prod unlock (`AB-BUG-04` media) + Whole-App UI/UX Overhaul (`AB-BUG-02` / `AB-BUG-05` on `feat/v1.1`) -> `1.1.0 (vc6+)` (`AB-BUG-03`).
> 3. **Priority #3 (LOWEST PRIORITY): Game #3 ("One More App — Revenue Focused")** — Prototype/validate ONLY after Priority #1 & #2 clear near-term gates (or max `2–3h` exploratory sketch). NEVER pull focus off Block Bloom or Arrow Bloom mid-gate!
> **Mandate (`GEMINI.md` Laws 1–7):** Read this document **plus** both apps' [`MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md`](../BlockBloom/MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md), [`active-bug-list.md`](active-bug-list.md), and [`bug-list.md`](bug-list.md) before changing code, UI, SDKs, or console state. **Never guess metrics, never bypass bots in GA4, and NEVER touch `main` directly on either app repo.**

---

## Section A — Repo Topology, Branch Rules & Build Environment

### 1. Authoritative Repositories & Exact Branches (DO NOT MIX BRANCHES)

| Repo | Active Branch (Push Here) | Never Push Directly | Current State (`Dec 6, 10:30 IST`) |
| :--- | :--- | :--- | :--- |
| **`BlockBloom`** | **`release/vc50`** (`d837e2a`) | **`main`** (Ajay merges post-100%) | `1.20.4 (50)` live at **`20%` Production** + **`100%` Internal** (`1.20.3 vc49` at `80%`). |
| **`ArrowBloom`** *(Closed Alpha Safe)* | **`release/2026-10-20-line-arrows`** (`d089124`) | **`main`** (`dae1664`) | `1.0.1 (5)` **LIVE** on `internal` + `Closed testing - Alpha` (`12/12` testers, **`7/14` days -> `~Dec 12` Prod unlock**). **`VIBRATE`-only offline, ZERO SDKs (`Incident #AB-001`)!** |
| **`ArrowBloom`** *(v1.1 Monetized Dev)* | **`feat/v1.1-engagement-upgrade`** (`86c37cb`) | **`main`** (`dae1664`) | Full-SDK `1.1.0` codebase (`AdMob 23.2.0 + PlayBilling 8.0.0 + Firebase 33.7.0 + Play InAppUpdate`) ready for **`versionCode >= 6`** AFTER `~Dec 12` Prod unlock + Data Safety updates. |
| **`blockbloom-notes`** | **`journal`** (`1dd2a62`) | — | Studio memory, Block Bloom growth plan (`plan-2026-11/`), bug trackers, daily journals. |
| **`arrowbloom-notes`** | **`journal`** (`1a0889d`) | — | Arrow Bloom runbook, copyright rules, `v1.1` engagement plan, Claude memory, daily journals. |
| **`ajay-waghmare.github.io`** | **`main`** (`80d53bb`) | — | Public site (`/blockbloom/`, `robots.txt`, `sitemap.xml`) + policy repo (`/app-policy/arrow-bloom-privacy.html`). |

### 2. Hard Studio Engineering Rules
1. **Law 1 (`Bot Exclusion`):** ALL GA4 analytics queries (`BlockBloom/tools/*.js`) MUST filter out crawlers/emulators/bots (`BlockBloom/tools/lib/ga4-filters.js`); never cite raw unfiltered totals without `--include-bots`.
2. **Law 2 (`Thread Safety & Fail-Open`):** Zero disk/network/IPC/`MobileAds` class-lock calls inside `onCreate`, `onStart`, or `onResume`. Ad initialization MUST decouple `initStarted` from `isInitialized` callback, and use `context.applicationContext`. Gameplay must remain 100% playable offline or during 500/503 outages.
3. **Law 4 (`4-Gate Definition of Done`):**
   - **Gate 1:** Release build passes unit tests (`0` failures), Lint (`0` vital/release errors), R8 minify + resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`), `jarsigner -verify` (`jar verified.`), and `check-16kb.js` (**`0 .so` files** / 16 KB aligned).
   - **Gate 2:** Thread-safety + merged-manifest audit (`targetSdk = 36`, exact permissions/versionCode).
   - **Gate 3:** Staged Play rollout (`internal 100%` -> `production 20%`, never instant `100%` on SDK/monetized builds) via `play-upload.js` / `play-rollout.js` / `play-stage-draft.js` (`--dry-run` first).
   - **Gate 4:** Live Firebase Crashlytics (`100%` crash-free, `0` ANRs) + AdMob/GA4 telemetry confirmation before `100%` promotion & `main` merge.
4. **Build Commands & Local Environment:**
   - **JDK:** `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"` (if Gradle complains about `"different roots"`, run `.\gradlew.bat --stop` first).
   - **ArrowBloom Build Dir:** `C:\Users\Ajay.Waghmare\.build-arrowbloom\app` (also referenced as `C:\Users\Ajay\.build-arrowbloom\...` in checklist); gitignored `keystore.properties` / `local.properties` copied from `D:\DevTools\BlockBloom-oct20` (same upload key as Block Bloom; **never print/commit passwords**).
   - **Play Service Account Key:** `D:\Downloads\avid-airway-498216-e5-9f357c8e6b11.json`.
   - **Text File Writes:** Always write `.md` and localized XML cleanly in **UTF-8** (never raw PowerShell `Add-Content` with `$` strings or ANSI encoding).

---

## Section B — Major Bug List & Critical Incident Register (Both Apps)

> **MUST stay stacked permanently.** Full details & stack traces live in [`BlockBloom/MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md`](../BlockBloom/MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md) and [`ArrowBloom/MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md`](MAJOR_ISSUES_AND_GO_LIVE_CHECKLIST.md).

### Block Bloom Critical Incidents (`#001–#004`)
1. **`Incident #001` (`[FIXED in 1.15.1 vc39]`):** `AdMobAdHost.initializeOnce$lambda$5` Main-Thread ANR (`vz.class` IPC lock contention while `RewardedAd.load()` ran synchronously on `onResume()` -> exceeded `0.85%` Play ANR threshold on Nov 20). **Guardrail:** Strictly separate `initStarted` from `isInitialized` callback + `applicationContext`.
2. **`Incident #002` (`[CODE FIXED in vc50 20% · Awaiting 24–48h Gate 4]`):** Eager full-screen video preloads (`onResume`, `Home`, `game_start`, `after_show`) wasted **`82.5%` of matched Rewarded ads (`1,071 / 1,298` matched -> `17.5%` show rate, `128` US `$98.75`-eCPM matches + `55` US Interstitial matches lost)** and depressed `Moloco` (`12.5%` show) / `Unity` (`13.9%` show) RTB bids. **Guardrail:** Preload strictly on genuine intent (`AdPreloadRules`: board fill `>= 60%`, out of hints/coins, Fail/Chest entry; Interstitial only on `countdown == 1` & `gamesPlayed > 2`).
3. **`Incident #003` (`vc44`, `vc45`, `vc48` FIXED; exponential Banner `vc50 20%` Awaiting Gate 4):**
   - Automated Play review crawlers polluted GA4 + AdMob (`996` `Unknown Region` requests = `$0.00`) -> silenced via `TestLab.kt` + `tools/lib/ga4-filters.js`.
   - `16 KB` page-size violation from legacy `pangle:6.1.0.7.0` / `applovin:12.6.0.0` (`9` `< NDK r28` `.so` libs) -> dropped adapters (`0 .so` files, `-6.66 MB` AAB).
   - Unbounded `120s` Banner `NO_FILL` churn in Türkiye (`4.3%–12.6%` match when Personalized Ads disabled) -> `vc50` upgrades cooldown to persisted exponential backoff (`30m -> 2h -> 6h`).
4. **`Incident #004` (`[FIXED in 1.20.3 vc49]` + Remote Config `v12`):** `0` automatic written reviews (`ReviewRules` blocked returning Classic players, rate card sat below fold, `review_min_days = 14`, single tap permanently locked `markRated`) and `0` QA notifications received (`WinBack` suppressed Freeze-shielded/unclaimed-daily players, missing `BOOT_COMPLETED` / `MY_PACKAGE_REPLACED` wiped alarms on Play updates, delayed `"news"` channel, FCM filter excluded all non-T1/active users).

### Arrow Bloom Critical Incidents (`#AB-001–#AB-002`)
1. **`Incident #AB-001` (`[MITIGATED by 1.0.1 vc5 · ACTIVE GUARDRAIL THROUGH ~DEC 12 PROD UNLOCK]`):** Pushing Firebase (`Analytics`, `Crashlytics`, `Messaging`, `Remote Config`), AdMob (`AD_ID`, `INTERNET`), or Play Billing into Closed Testing Alpha (`12/12` testers, **`7/14` continuous days -> unlocks `~Dec 12`**) while Play Console `App content` declares **`No data collected / No ads / No AD_ID`** risks Play policy rejection and resetting the `14`-day Closed Alpha timer.
   - **Rule:** **`release/2026-10-20-line-arrows` MUST remain `VIBRATE`-only with `ADS_ENABLED=false`, `ANALYTICS_ENABLED=false`, `BILLING_ENABLED=false`, and zero third-party SDKs** until Production is approved and Play Data Safety / `app-ads.txt` / `arrow-bloom-privacy.html` are updated together for **`1.1.0 (vc6+)`**.
2. **`Incident #AB-002` (`[CODE FIXED Dec 5 in feat/v1.1 86c37cb · Gate 4 Pending 1.1.0 Release]`):** `feat/v1.1` initially cloned Block Bloom's eager `preloadRewarded("game_start"/"resume_board"/"after_show")` + flat Banner retry loops (`BB-BUG-01` / `BB-BUG-03`). Fixed via `AdPreloadRules` + `BannerRules` (`30m -> 2h -> 6h`) + `isShowingFullScreenAd` + `!adBusy` CTA debouncing; verified `:app:lintRelease` = `0` errors.

---

## Section C — Complete Bug Lists (Active Unfixed + Master Resolved Archive)

### Part 1: Block Bloom (`com.aweagle.blockbloom`)

#### Active / Gate-4 Pending (`BB-BUG-01..06`)

| Bug ID | Severity | Status (`Dec 6 10:30 IST`) | Area | Exact Location & Ground Truth | Required Action |
| :--- | :---: | :--- | :--- | :--- | :--- |
| **`BB-BUG-01`** | **P0** | Code Fixed in `vc50` (`20%` Prod, `12.5h` old) -> **Gate 4 Pending** | Video Preload Waste (`82.5%` unshown Rewarded) | `AdPreloadRules.kt` + `AdMobAdHost.kt` + `GameViewModel.kt` removed blind `resume`/`game_start`/`home`/`after_show` preloads (`42` suites / `269` tests `0` fail). Dec 5 `vc50` initial sample `3/3` matched/shown (`100%`). | Hold at `20%` until **`Dec 7`** (`15–20+` human users). Verify Rewarded/Int show rate & `0` crashes/ANRs, then promote **`100%`**, mark `[FIXED in vc50]`, & let Ajay merge `release/vc50 -> main`. |
| **`BB-BUG-02`** | **P1** | **OPEN (Console / External Partner)** | AdMob Mediation Adapters Unmapped | Audited live (`a754e55c`): Banner (`8407768586`), Interstitial (`5755580874`), Rewarded (`7054059749`) run **`AdMob Network` only**. `Mintegral` (low-DAU rejected Nov 29), `Liftoff` (`account not activated` Dec 2), `Unity Ads` have `0` mapped units; `Meta` & `Moloco` not yet added in Bidding. Dec 5 Banner still `57/65` matched on AdMob only (`IN 101 req/$0.16`, `TR 43 req/$0.00`). | Add/map external App & Placement IDs (`Liftoff`, `Mintegral`, `Unity`, `Meta`, `Moloco`) once partner accounts activate / Tier-1 DAU scales. |
| **`BB-BUG-03`** | **P1** | Code Fixed in `vc50` (`20%` Prod) -> **Gate 4 Pending** | Türkiye / Low-Fill Banner `NO_FILL` Churn | `BannerRules.kt`, `PersistentBannerManager.kt`, `GamePrefs.kt` upgraded to exponential `30m -> 2h -> 6h` persisted backoff (`MAX_COOLDOWN_MS = 6h`). `Dec 5` had `43` TR req (`$0.00`) from pre-`vc50` (`80%` `vc49`). | Re-audit `TR`/`IN` Banner requests once `vc50` reaches `100%`; close alongside `vc50` Gate 4. |
| **`BB-BUG-04`** | **P1** | Code Fixed in `vc50` (`20%` Prod) -> **Gate 4 Pending** | Full-Screen `CTR > 100%` Multi-Click Spikes | Added `tryAcquireFullScreenShow()` (`120s` stale guard), `enabled = !adLoading` across Rewarded CTAs (`HomeScreen`, `ShopScreen`, `Dialogs.kt`), `adLoading` guard in `runRewarded()`. | Watch AdMob Invalid Traffic / CTR cleanly on `Dec 7–8`; close alongside `vc50`. |
| **`BB-BUG-05`** | **P2** | Code Fixed in `vc50` (`20%` Prod) -> **Gate 4 Pending** | Shop Copy vs `E1` Interstitials | Replaced `no_interstitials_ever` & hardcoded `RemoveAdsHeroBanner` text with localized `no_forced_ads_desc` across all `7` locales (`de/es/ja/ko/pt-rBR/tr/values`). | Close cleanly after `vc50` reaches `100%`. |
| **`BB-BUG-06`** | **P1** | **OPEN (`Dec 6` `E1` Decision + `vc50` Lift)** | `83.7%` Unmonetized Active Users (`102/602` AU) | `admob-report (1).csv`: only `16.28%` AU (`102/602`) & `22.47%` DAU (`9.9/39.5`) saw ads (`$0.010` ARPDAU vs `$0.0395` ARPDAV). `vc50` removes Level-1 FTUE Banner/JIT delay. Meanwhile **`E1` (`abt_1`, `Dec 6 08:23 AM`, `183u`)**: `Baseline` (`94u`) `$1.24` (`$0.013/u`) vs `Variant A` (`89u`) `$3.85` (`$0.043/u` = **`+228%`**, `P=0.193`), 4–7d ret `20%` vs `17%` (`P=0.720`), crash-free `96%` vs `96%`. | Decide with Ajay whether to roll out `Variant A` (`ads_interstitial_enabled = true`) or extend `E1` for stat-sig, AND measure Session-1 Banner/Rewarded reach lift on `vc50` (`100%`). |

#### Recently Fixed Block Bloom Ledger (`BB-BUG-R01..R06` — Do Not Regress!)
- **`BB-BUG-R06 [FIXED in 1.20.3 vc49]`:** `dailySharePayload()` / Home Daily Share missing user referral URLs (`ReferralLink.shareTargetUrl`, `hasRef = true`) & `TUTORIAL_STEP "1_shown"` missing.
- **`BB-BUG-R05 [FIXED in 1.20.3 vc49]`:** Review funnel (`RETURNING_MILESTONE`, above-fold Home card `5` shows/`3d` gap, `LevelResultDialog` review button, `45d` tap cooldown, `review_min_days=5`) + Notifications (`WinBack` Freeze-shielded/unclaimed daily, `WinBackBootReceiver` `BOOT_COMPLETED`+`MY_PACKAGE_REPLACED`, upfront `"winback"`/`"news"` channels, `Settings` blocked-OS hint).
- **`BB-BUG-R04 [FIXED in 1.20.2 vc48]`:** Off-screen detached `Banner` refresh (`view.parent == null` guard), initial `30m` `NO_FILL` cooldown, `blockingOverlayOpen` guard on `AuroraHomeRateCard`.
- **`BB-BUG-R03 [FIXED in 1.19.1 vc45]`:** Removed `pangle`/`applovin` (`9` non-16KB `.so` files -> **`0 .so`**, `-6.66 MB` AAB).
- **`BB-BUG-R02 [FIXED in 1.19.0 vc44 & tools]`:** Play crawler `Unknown Region` noise silenced via `TestLab.kt` & `tools/lib/ga4-filters.js`.
- **`BB-BUG-R01 [FIXED in 1.15.1 vc39]`:** `AdMobAdHost` `onResume` class-lock ANR.

---

### Part 2: Block Bloom Live Operational Concerns (`Dec 6, 2026 · 09:02–10:30 IST`)

> **Special Focus Requested by Ajay:** Every item below is live as of this morning and needs Claude + Ajay coordination immediately.

1. **[IMMEDIATE HUMAN CLICK] `Tier1-EN` Store Icon Is Built & Approved But NOT Live (`Changes ready to publish`)!**
   - Play `/publishing` showed `Default store listing` (`en-US`) + `Stop experiment` (`Variant 1` Neon Jewel Blast won `239` vs `192` clicks = `+24.5%`) published on Dec 5, **but Custom Store Listing `Tier1-EN` (`Change app icon` — `Neon Jewel Blast`) cleared review and is still sitting under `Changes ready to publish` (`Publish 1 change`)!**
   - **Impact:** Tier-1 English Google Ads users clicking `BlockBloom-Tier1-EN` still see the old 4-tile icon until **`Publish 1 change`** is clicked!
2. **[HOLD FOR GATE 4] `vc50 (1.20.4)` Rollout Status (`20%` Prod vs `vc49 80%`):**
   - Live check (`aa3c328e`, `09:59 IST`): `internal = completed (100%)`, `production = inProgress (20%, since Dec 5 21:24 IST, 66 available users, 0.00% install base yet)`.
   - Telemetry so far: `1` human user in GA4 (`0/1` `app_exception`, `617ms` start time), **`100%` crash-free (`0` issues)** in Crashlytics, **`0` Pre-launch issues** (`16K` Android 16 Arm virtual device), AdMob `Dec 5` `1.20.4` = `3/3` matched/shown (`100%`, `$1.63` eCPM).
   - **Rule:** Do NOT promote to `100%` yet on `n = 1` user. Wait until **`Dec 7`** when `15–20+` human users have run `vc50`, verify `vc46-verify.js --version 1.20.4`, Crashlytics `100%`/`0` ANR, and AdMob show rate — then promote `100%` & merge `release/vc50 -> main`.
3. **[MONITOR] Google Ads `BlockBloom-Tier1-EN` Dec 6 Morning CPI Spike (`₹57.90` vs `₹32` Avg tCPI):**
   - `BlockBloom-Tier1-EN` (`Eligible (Learning)`, `United States` ONLY `Presence`, `₹400/day`, Avg tCPI `₹32.00`, `App-1` `Paused`):
     - **`Dec 5` Final:** `₹56.15` (`79` imp, `10` clk `12.66%` CTR, **`2.00` inst = `₹28.08` CPI**).
     - **`Dec 6` Morning (`09:02 IST`):** `₹173.71` (`60` imp, `9` clk `15.00%` CTR, **`3.00` inst = `₹57.90` CPI**, `₹19.30` CPC). Wallet = **`₹4,089.24`** (`Dec` cost `₹222.23`, India tax `Accepted`, notification `"Add a video of each orientation"` for full ad coverage).
   - **Concern:** Learning-phase bids spiked CPI to `₹57.90` early Dec 6. Also note Google Ads `In-app actions = 0.00` from earlier audit, and **Stage 0 manual `₹2,800` spend cap check lands `Thu Dec 10 / Fri Dec 11`**.
4. **[DECIDE DEC 6 / DEC 7] Firebase `E1` Interstitial Experiment (`abt_1`) & Low Show Rate:**
   - `E1` (`183u`): `+228%` rev/user (`$0.043` vs `$0.013`) at `P = 0.193` (not stat-sig), `4–7d` ret `17%` vs `20%` (`P = 0.720`), `96%` vs `96%` crash-free (`77` days left). Plus Dec 5 Rewarded show rate across legacy `80% vc49` was still `6/34 = 17.65%` (`Dec 6 AM: 1/12 = 8.33%`) until `vc50` replaces `vc49` at `100%`!
5. **[CALENDAR GATES DEC 7–14] Active FCM Test + Seasonal Events:**
   - **5-Day Morning/Night FCM Test (`Dec 5–10`):** `Morning Brain Warm-Up ☀️` (`9:30 AM` recipient TZ) & `Evening Puzzle Unwind 🌙` (`8:30 PM` recipient TZ) both `Scheduled` globally (`2/10`). Evaluate `notification_open` vs uninstall rate on **`Fri Dec 11`**.
   - **Mon `Dec 7`:** Remote Config & `vc50` Gate-4 `100%` check.
   - **Wed `Dec 9`:** `Holiday Bloom` Play event card check (avoid `"leaderboard"` preview text).
   - **Fri `Dec 11`:** Stage 0 Gate (`₹2,800` cap, US D1/CPI verdict, recurring FCM test verdict).
   - **Mon `Dec 14–21`:** `Winter Bloom 2026` Play Promotional Event starts.
6. **[OPTIONAL `vc51` POLISH] APK/AAB `ic_launcher` Still Old 4-Square Art:**
   - `vc50` kept the legacy `ic_launcher_foreground.xml` 4-tile vector while the Play Store switches to **`Neon Jewel Blast` (`Variant 1`)**. Matching the installed launcher icon in `vc51` keeps store-to-homescreen trust consistent.
7. **[CONVERSION & COMPLIANCE BACKLOG]:**
   - Play Store Explore CVR `16.4%` (`11/67`) vs `25.1%` peer median & US installed audience retention;
   - Google Ads notification `"Add a video of each orientation"` (`16:9` / `9:16` / square coverage if `BlockBloom-Tier1-EN` needs another asset ratio);
   - YouTube 1-time Advanced Features verification (to pin comments + make `V1`/`V3`/`V4` description Play links clickable);
   - Search Console `Request Indexing` (had reCAPTCHA on manual submit — sitemap `/sitemap.xml` already `200`);
   - **USA `Form W-8BEN`** tax filing before AdMob/Play reaches `$100` payout (`24–30%` US withholding avoidance — low MTD `$1.74` + Nov `$7.39` means non-urgent for Dec Stage 0, mandatory before payout).

---

### Part 3: Arrow Bloom (`com.aweagle.arrowbloom`) — Bug List

#### Active Bugs & Blockers (`AB-BUG-01..05`)

| Bug ID | Severity | Blocking? | Target Branch / Release | Summary, Exact Code Location & Required Fix |
| :--- | :---: | :---: | :--- | :--- |
| **`AB-BUG-01`** | **P0** | Gate 4 Live Verification (`1.1.0`) | **`feat/v1.1-engagement-upgrade`** (`vc6+`) | **[CODE FIXED Dec 5 (`86c37cb`) + pure rules mirrored to `release/2026-10-20-line-arrows`]** Added `AdPreloadRules` (JIT triggers: `near_fail`, `near_win`, `low_hints`, `need_hints`, `lucky_chest`, `shop_open`, `calendar_open`, `quest_claim`), removed blind `game_start`/`resume_board`/`after_show` preloads, added `isShowingFullScreenAd` + `!adBusy` CTA debouncing, exponential `BannerRules` (`30m -> 2h -> 6h`). Remains active until `1.1.0 (vc6+)` ships post-`~Dec 12` & clears Gate 4. |
| **`AB-BUG-02`** | **P1 (Whole-App UI/UX Redesign)** | **UNLOCKED FOR CLAUDE SPRINT** *(Respect `Incident #AB-001` branch lock!)* | **`feat/v1.1-engagement-upgrade`** *(or UI sprint branch; do NOT push SDKs to Alpha before `~Dec 12`!)* | **UI Interactivity & Polish Overhaul (`Dec 5` Tester Feedback + Dec 6 Deep UI Code Audit):** Owner reported *"UI doesn't look much interactive, we have to work on UI"*. Full whole-app UX redesign blueprint in **Section E** below (`ArrowCanvas` pinch-zoom/pan + press-down ray preview + petal scatter, interactive Day-0 `HeroBoard` + instant Level 1 hook, sanctuary path `GardensScreen`, spring transitions preserving scroll, tactile haptic/synth depth — honoring [`03-COPYRIGHT-AND-DIFFERENTIATION.md`](../arrowbloom-notes/03-COPYRIGHT-AND-DIFFERENTIATION.md) light paper + garden tints). |
| **`AB-BUG-03`** | **P1** | Yes (`1.1.0` Pre-Launch) | **`feat/v1.1-engagement-upgrade`** (`vc6+`) | **[Translations (`107` keys x `6` locales = `186/186` via `AllStringsTranslatedTest`) & `ReviewAndNotif.kt` `[MissingPermission]` Lint FIXED Dec 5 (`0` Lint errors)]** Remaining: (1) bump `versionCode = 5 -> 6+`; (2) create dedicated **`arrow-bloom` Firebase project** under GA4 `409217568` & add `app/google-services.json`; (3) create live **`pub-1693732810683011` AdMob units** + GDPR/US messaging + `Mintegral`/`Meta` adapters replacing sample `ca-app-pub-3940256099942544...`; (4) wire **`Analytics.REMINDER_OPENED`** (`Analytics.kt` constant defined, currently un-fired!) & **`InstallReferrer`**; (5) configure Play IAP SKUs (`remove_ads`, `hint_pack_small`, `hint_pack_large`, `garden_starter`); (6) update Play **Data Safety**, **Contains Ads**, **`AD_ID`**, **`arrow-bloom-privacy.html`**, & **`app-ads.txt`**. |
| **`AB-BUG-04`** | **P1** | Yes (**Before `~Dec 12` Apply for Production**) | **`store/` + Play Console** | **Missing Tablet Media, Promo Video & Android 15/16 Advisories:** `ArrowBloom/store/` currently has **`0` 7" tablet screenshots, `0` 10" tablet screenshots, `0` promo video**, plus `3` non-blocking Android 15/16 advisories (`LockedOrientationActivity` / edge-to-edge on `vc4`). Generate via `tools/store-screenshots.js` & record `13s` gameplay video (`V1`-style fast hook) before clicking **Apply for production**. |
| **`AB-BUG-05`** | **P2** *(New Dec 6 Audit)* | Pre-Launch Polish | **Both Branches (`feat/v1.1` + optional `1.0.2` post-Prod)** | **Hardcoded UI Strings + Missing `SettingsScreen` `ToastHost` + Small Touch Targets:** (1) Hardcoded English strings bypassing `6`-locale `strings.xml`: `HomeScreen.kt#L150` (`"Level ${state.currentLevel}"`, `#L348` `"Decorative only"`), `HubScreens.kt#L185` (`"Tier"`), `#L297` (`ym.month.name`), `#L300` (`"M","T","W","T","F","S","S"`), Shop (`"Coins"`, `"Hints"`); (2) Unused `accent` variable in `GardensScreen` (`HubScreens.kt#L139`); (3) `MainActivity.kt#L110` renders `ToastHost` only `if (onHub)` + inside `GameScreen`, omitting `Screen.SETTINGS`; (4) Calendar day cells (`vertical = 8.dp`) & Gardens chests/levels (`vertical = 6.dp`) in `HubScreens.kt` fall under `48.dp` minimum accessible touch height; (5) Ensure `requestNotifs` stays gated cleanly per branch (`release/` intentionally omits `POST_NOTIFICATIONS` and passes `true` offline; `feat/v1.1` already uses `ActivityResultContracts.RequestPermission()`). |

#### Master Resolved Arrow Bloom Ledger (`AB-BUG-R01..R03`)
- **`AB-BUG-R03 [FIXED in 1.0.1 vc5]` (`99c8353`):** Resolved `Incident #AB-001` via pure offline `2,000+`-level `1.0.1 vc5` (`VIBRATE`-only, `0` SDKs, `2,362,892` B signed 16KB AAB) keeping `12/12` testers & `7/14` days clean.
- **`AB-BUG-R02 [FIXED in Play API]`:** Removed `"free"` claim (`"set them free"`) in `en-US` short description & cleaned `\uFFFD` mojibake in `ja-JP`/`ko-KR`.
- **`AB-BUG-R01 [FIXED in 1.0.0 vc2–vc4]` (`365d71a`):** Upgraded path-line arrows, `5`-star scoring, shapes, slim stroke geometry (`vc4`), & `play-stage-draft.js` draft-overwrites-live safeguard.

---

## Section D — Arrow Bloom Complete End-to-End App Flows (`All 14 Verified Flows`)

> Every flow below was verified directly against `MainActivity.kt`, `GameViewModel.kt`, `ArrowCanvas.kt`, `HomeScreen.kt`, `GameScreen.kt`, `HubScreens.kt`, `Dialogs.kt`, `SettingsScreen.kt`, `Economy.kt`, `Gardens.kt`, `Scoring.kt`, `Quests.kt`, `Achievements.kt`, `DailyBloom.kt`, `StreakRules.kt`, `LuckyChestTimer.kt`, `ReviewAndNotif.kt`, `ArrowStyles.kt`, `AdRules.kt`, `PlayBillingHost.kt`, and `MusicEngine.kt`.
> **Architecture Legend:** **`[1.0.1 Offline]`** uses `NoOpAdHost` / `NoOpBillingHost` / `NoOpInAppUpdateHost` (`ADS_ENABLED=false`, `ANALYTICS_ENABLED=false`, `BILLING_ENABLED=false`). **`[1.1.0 Full-SDK]`** activates `AdMobAdHost`, `PlayBillingHost`, `PlayInAppUpdateHost`, Firebase (`Analytics`, `Crashlytics`, `RemoteConfig`, `Messaging`), and `AdPreloadRules`.

### Flow 1 — Cold Start, Process Init & State Restoration
1. **`Application.onCreate()`:**
   - `[1.0.1]`: Lightweight `AndroidViewModel` prefs load (zero third-party SDKs).
   - `[1.1.0]`: `ArrowBloomApp.onCreate()` initializes Firebase (when `BuildConfig.ANALYTICS_ENABLED`), Remote Config defaults, `NotificationChannels.ensureAll()` (`"winback"`, `"news"`), `TestLab` check (silences Firebase Test Lab ads/analytics), and schedules notifications safely (`Application` context).
2. **`MainActivity.onCreate()` -> `onResume()`:**
   - Edge-to-edge light status/navigation bars on warm paper canvas (`#F6F8FC`).
   - `vm.attachActivity(activity)` binds activity (`[1.1.0]` starts `AdMobAdHost` -> async `MobileAds.initialize(applicationContext)` decoupled from load callbacks; starts `PlayBillingHost`; runs `InAppUpdateHost.checkForUpdates()`).
   - `GameViewModel.init`: calls `restoreSavedRun()`, evaluates `refreshHome()`, schedules quest day rollover (`ensureQuestDay()`), Lucky Chest readiness, streak shield check, Home Rate Card & Notif Card eligibility, and preloads saved `bestStars`, `coins`, `hintBank`, `unlockedStyles`, `selectedStyleId`.
   - `BackHandler` wires: `Screen.GAME -> vm.goHome()`, `Screen.SETTINGS -> vm.closeSettings()`.
   - **`Saved Run Restore` (`restoreSavedRun()`):** If `prefs.savedRun` exists and isn't completed/failed and `escapeOrder.isNotEmpty()`, `HomeScreen` highlights **"Continue"** alongside current level; otherwise **"Play Level N"**.

### Flow 2 — Onboarding & First-60s FTUE (`Level 1`)
1. Cold user lands on **`HomeScreen`** (`Screen.HOME`), seeing top coin/hint pills, `ARROW BLOOM` wordmark, static `HeroBoard` preview (`"Decorative only"`), Journey card (`Level 1`, `Meadow` garden, `0★`), Daily Bloom card, `3` `StatTile`s, and `How to Play` trigger -> `HowToPlayDialog`.
2. Tapping **`Play`**: calls `startLevel(1)`.
3. **`Gardens.configFor(1)`:** Overrides generator with calm **5x6 grid, max 5 short arrows (length 2–3), `freeOnly = true` (zero dependencies/blockers)** so every tap succeeds.
4. Coach banner (`AnimatedVisibility` at top of board) guides user (`coachTextRes`) + highlights `guidedArrowId`; each valid escape updates `coach_keep_going` (wrong tap shows `coach_blocked`).
5. Clearing Level 1 sets `prefs.coached = true` and logs `[1.1.0]` `Analytics.TUTORIAL_COMPLETE` + `FIRST_CLEAR`.

### Flow 3 — Home Hub Navigation & Dynamic Action Cards
- **`Screen` Destinations:** `Screen.HOME`, `Screen.GARDENS`, `Screen.CALENDAR`, `Screen.QUESTS`, `Screen.SHOP` (via bottom `ArrowBottomNav`, Quest tab shows unclaimed badge dot), plus modal/full `Screen.GAME` and `Screen.SETTINGS` (bottom nav hides on `GAME`/`SETTINGS`).
- **Conditional Action Cards on `HomeScreen`:**
  1. **Update Banner (`updateAvailable` / `updateDownloaded`):** Tapping runs `tapUpdateBanner()` (`[1.1.0]` triggers flexible Play In-App Update download / install completion).
  2. **Notification Ask Card (`showNotifCard`):** Gated by `BuildConfig.ANALYTICS_ENABLED && NotifCardRules.shouldShowHomeCard(...)` (`!hasPermission && notificationsOn && !dismissed && today > firstOpenDay`).
  3. **Home Rate Card (`showHomeRateCard`):** Gated by `ReviewRules.shouldShowHomeCard(...)` (`enabled && !hasRated && today > firstOpenDay && sessionCount >= 2 && gamesPlayed >= 3 && shownCount < 5 && gap >= 3d`).
  4. **Lucky Bloom Chest Card (`luckyChestReady` / cooldown timer):** Cooldown `1h` (`LuckyChestTimer.DEFAULT_COOLDOWN_HOURS`, RC overrideable). Free claim = **`+60 Coins, +1 Hint`**; `[1.1.0]` Rewarded `2x` claim (`"lucky_chest_2x"`) = **`+120 Coins, +2 Hints`**!
  5. **Tab-Switch JIT Preload (`[1.1.0]` `AB-BUG-01`):** Switching to `SHOP` (`shop_open`), `CALENDAR` (`calendar_open`), `QUESTS` with claimable reward (`quest_claim`), or `HOME` with ready chest (`lucky_chest`) gently warms 1 Rewarded ad if none is cached.

### Flow 4 — Core Board Play Loop (`GameScreen` + `ArrowCanvas` + Audio/Haptics)
1. **Board Setup (`launchBoard`):** Resolves `Gardens.configFor(level)`:
   - **Levels `1–2,000` (`100` structured Chapters, `20` levels/Garden, `12` rotating `GardenPalette`s):** progressive scaling from Meadow (`5–8` cols, len `2–5`, fill `0.55–0.75`) -> Chapter `99` (`up to 14–15` cols, maxLen `18`, fill `0.95`);
   - **Levels `2,001+` (`Endless` Garden):** `13–14` cols, maxLen `14–18`, fill `0.92–0.95`;
   - **Shaped Boards (`level > 2 && level % 5 == 0`):** `DIAMOND`, `CIRCLE` (`<=100`), + `LOTUS`, `CROWN`, `BUTTERFLY` (`101+`), computed by proven solvable DAG generator (`PuzzleGenerator`).
2. **Board HUD & Controls:**
   - Top bar: Back (`goHome()`), Garden title + Level/Daily number (`Difficulty` pill), Settings (`openSettings()`); **Debug APK long-press hooks** on title (next garden), subtitle (`+5` levels), arrows chip (auto-hint tap), hearts (wrong tap).
   - HUD Row: Remaining arrows chip, `HeartsRow` (`3` hearts + up to `maxRevives = 3` bonus hearts), `Combo xN` badge (`combo >= 2`), Difficulty badge.
   - Bottom `3` `RoundAction` buttons: **Hint** (count badge or `+`), **Grid `#`** (`toggleGrid()`), **Restart** (`restart()`).
3. **Tap Interaction (`ArrowCanvas` `detectTapGestures` -> `vm.onArrowTapped(arrowId)`):**
   - **Case A (`TapResult.Escaped`):**
     - Animates `Flight` sliding off the board edge + soft pastel `drawOval` edge petals (`escapeEvent`).
     - Triggers `MusicEngine.escapeNote(combo, col, cols)` (climbing pentatonic scale across columns + combo intensity) + `Feedback.escape(combo)` haptic.
     - Updates `prefs.arrowsEscaped`, `bestCombo`, quests (`ESCAPE_ARROWS`, `REACH_COMBO`), saves run (`RunCodec v2`), and checks `AdPreloadRules.shouldPreloadRewardedNearWin` (`[1.1.0]`).
     - When `remainingArrows == 0` (`isLevelCompleted`), delays **`COMPLETE_DELAY_MS = 520ms`** for final flight, then calls `finishBoard(e)`.
   - **Case B (`TapResult.Blocked`):**
     - Arrow lunges `freeSteps` toward `blockerId` and bumps back in `AccentError` red (`blockedEvent`, duration `bumpDurationMs(freeSteps)`), resets state after animation, **costs `1` Heart**, resets combo/music intensity to `0`, plays `MusicEngine.blockedThud()` + `Feedback.blocked()`, and clears active hint.
     - Saves run if hearts remain (`near_fail` JIT preload `[1.1.0]`); clears `savedRun` and enters Fail state when `heartsLeft == 0` (`revive_offer` JIT preload `[1.1.0]`).

### Flow 5 — Hint System & Empty-Hint Offer Flow
1. Tapping **`Hint`** (`vm.hint()`):
   - Uses per-board free hints first (`HINTS_PER_BOARD = 3` free per board).
   - When `hintsRemaining == 0`, pulls `1` hint from `prefs.hintBank` (`from_bank = true`).
   - Plays `MusicEngine.hintPing()`, highlights deterministic solver arrow (`hintArrowId`) for `HINT_MS`, reduces star ceiling (`hintsUsed` penalty only applies to board star calculation in `Scoring.starsFor(blockedTaps, hintsUsed)`).
2. **`HintOfferDialog` (when board hints = 0 AND `hintBank == 0`):**
   - Triggers `[1.1.0]` `need_hints` JIT preload.
   - **Option A (`[1.1.0]` Rewarded Video):** Watch Ad (`extra_hints`, disabled while `adBusy`) -> **`+2` Hints** added to `hintBank` + auto-triggers `hint()`.
   - **Option B (Coins):** Spend **`80` Coins** (`Economy.HINT_COIN_COST`) -> **`+1` Hint** + auto-triggers `hint()`.

### Flow 6 — Board Failure & Multiple-Chances Revive Flow
1. On `heartsLeft == 0`: `GameScreen` displays **`FailOverlay`** (`LEVEL_FAILED`, `[1.1.0]` `REVIVE_OFFERED` if `revivesUsed < maxRevives` where `DEFAULT_MAX_REVIVES_PER_BOARD = 3`).
2. **Player Choices (`up to 3 revives per board`):**
   - **`[1.1.0]` Watch Rewarded Ad (`revive_hearts`, `!adBusy`):** Grants `+2 Hearts` (`GameEngine.REVIVE_HEARTS`), increments `totalRevivesUsed`, saves run, logs `REVIVE_USED(source="ad")`.
   - **Spend `150` Coins (`Economy.REVIVE_COIN_COST`):** Grants `+2 Hearts`, logs `REVIVE_USED(source="coins")` (shows toast `"Not enough coins"` if `< 150`).
   - **Restart Board:** Fresh generation / reset of current level or daily (`0` cost).

### Flow 7 — Victory, Star Scoring, Economy Payout & `2x` Coin Multiplier
1. **`finishBoard(e)` executes cleanly once:**
   - Plays `MusicEngine.bloomRun()` + `Feedback.complete()`.
   - **`Scoring.starsFor(blockedTaps, hintsUsed, bonusHearts)`:** `5 - blockedTaps - hintsUsed`, clamped `[1, 5]` (perfect clear = `0` wrong taps & `0` hints).
   - **`Economy.coinsForClear(level, stars, difficulty, isDaily)`:** Base (`15` L1–99, `22` L100–299, `28` L300–999, `35` L1000+, `60` Daily) + `stars * 4` + `12` perfect bonus + Difficulty bonus (`0/4/8/14/20/28`).
   - Updates `levelsCleared`, `perfectClears`, `bestStars`, `highestCleared`, `currentLevel`, quests (`CLEAR_LEVELS`, `PERFECT_CLEARS`), clears `savedRun`.
2. **`OutcomeOverlay`:**
   - Animated `PoppingStars`, stats summary, coin payout banner, **`[1.1.0]` `"Watch Ad for 2x Coins"`** button (`watchAdToDoubleWinCoins()`, `win_double` JIT preloaded), **`Next Level`** / **`Replay`** / Daily **`Share`** (`DailyBloom.shareText(...)` Wordle-style spoiler-free card), plus optional `[1.1.0]` Interstitial gate on non-FTUE transitions when `ads_interstitial_enabled` RC flag is true (`!adRemoved && gamesPlayed >= interval && minGap`).
   - Calls `maybeTriggerInAppReview(...)`.

### Flow 8 — Daily Bloom & Historical Calendar Archive Flow
1. **`DailyBloom`:** Launch epoch **`2026-10-20` (`Daily #1`)**, deterministic seed `year*10000 + month*100 + day` -> works 100% offline and identical for all players worldwide.
2. **Streak & Shield (`StreakRules`):**
   - Consecutive day (`gap == 1`): `streak + 1`.
   - Reach `streak >= 7` (`SHIELD_MIN_STREAK = 7`): earns **Streak Freeze Shield** forgiving a 1-day miss (`gap == 2`). Consumed on save; re-earned only after a reset climbs back to `7`.
3. **`CalendarScreen`:** Displays monthly calendar with star dots on completed days & Daily # header.
   - **Today:** Plays free anytime (replay upgrades `dailyStars` if higher).
   - **Past Missed Dates (Archive Unlock):** Either spend **`100` Coins (`DAILY_ARCHIVE_COIN_COST`)** OR **`[1.1.0]` Watch Rewarded Ad** (`playArchivedDailyWithAd`).

### Flow 9 — Gardens Sanctuary Map & Star Chest Progression Flow
1. **`GardensScreen` (`100` Chapters across `10` Tiers + Chapter `100` `Infinite Garden`):**
   - Lists Chapters `1..100` (20 levels each, `100` max stars/chapter) with unique per-chapter pastel tint & accent from the `12` `GardenPalette`s (`Meadow` -> `Moonlight` -> `Infinite`).
   - Each unlocked Chapter renders a `5`-column grid of its `20` levels showing earned `bestStars` (`1..5★`) + tapping any unlocked level calls `startLevel(lvl)` (playable up to `highestCleared + 1`).
   - **Star Chests (`Economy.STAR_CHEST_THRESHOLDS = [15, 30, 50, 80, 100]`):** Claimable per Garden once chapter stars reach threshold -> **`15★: 80c+1h`**, **`30★: 120c+1h`**, **`50★: 180c+2h`**, **`80★: 260c+2h`**, **`100★: 400c+4h`**.

### Flow 10 — Daily Quests & 14 Lifetime Achievements Flow
1. **`Quests.forDay(epochDay)`:** Deterministic `3` daily quests shuffled from `5` templates (`CLEAR_LEVELS`, `ESCAPE_ARROWS`, `PERFECT_CLEARS`, `REACH_COMBO`, `DAILY_BLOOM`). Claiming grants `95–140` Coins (+ `1` Hint on Perfect/Daily). **`[1.1.0]`:** Optional **Watch Ad for `2x`** claim (`claimQuest(index, doubled = true)`).
2. **`Achievements.ALL` (`14` milestones):** Tracks `LEVELS_CLEARED` (`10/50/200`), `HIGHEST_LEVEL` (`500/1000/2000`), `PERFECT_CLEARS` (`10/50`), `ARROWS_ESCAPED` (`500/5000`), `BEST_COMBO` (`10/25`), `DAILY_STREAK` (`7/30`). Claiming pays `100–2,500` Coins & `1–12` Hints. Bottom nav badge indicates unclaimed items!

### Flow 11 — Shop, Arrow Ink Styles & Play Billing (`1.1.0`) Flow
1. **Free Coins / `[1.1.0]` Rewarded Top-Up (`watchAdForCoins`):** Pays **`120` Coins (`COINS_AD_TOP_UP`)** when `!adBusy`.
2. **`ArrowStyles` (`6` Unlockable Ink Themes in `ShopScreen`):**
   - `INK` (0 Coins — Free default) -> unlocked presets through `MOONLIGHT` (up to `1,000` Coins) change stroke sheen/head styling on `ArrowCanvas`.
3. **Play Billing (`[1.1.0]` `PlayBillingHost`, `BillingClient` 8.0.0):**
   - Non-consumable: **`remove_ads`** (`Products.REMOVE_ADS`) -> disables Banner + Interstitials permanently (`prefs.adsRemoved = true`) while optional Rewarded videos remain available;
   - Consumable bundles (`Products.PACKS`): **`hint_pack_small`** (`5h + 100c`, `$0.99`), **`hint_pack_large`** (`20h + 500c`, `$2.99`), **`garden_starter`** (`12h + 1500c`, `$4.99`); auto-recovers unconsumed purchases on `start()`!
   - `[1.0.1]`: `billingAvailable = false`, hides/disables store IAP rows cleanly.

### Flow 12 — Settings, Procedural Audio/Haptics, Language & Notifications Flow
- **`SettingsScreen`:**
  - **Audio/Tactile:** Toggles **Sound**, **Music** (synthesizes live ambient + pentatonic notes at `44.1 kHz` PCM with ZERO `.mp3`/`.wav` assets), **Haptics**.
  - **Notifications:** Toggle calls `vm.toggleNotifications()`. If OS notification permission is blocked (`systemNotificationsAllowed == false`), Settings shows deep-link CTA to Android Notification Settings!
  - **Utility Links:** `How to Play`, **Language picker** (`SDK >= 33` per-app locale across `6` supported locales), **Rate App** (`ReviewPrompter.openPlayStore`), **Privacy Policy** (`https://ajay-waghmare.github.io/app-policy/arrow-bloom-privacy.html`).

### Flow 13 — In-App Review, Local Alarms & Firebase Push (`1.1.0`) Flow
1. **Review Funnel (`ReviewRules`):** Never prompts Day-0 (`today <= firstOpenDay`) or `< 3` games. Eligible moments: `PERFECT_CLEAR` (`L>=2`), `LEVEL_WIN` (`L>=2`), `DAILY_BLOOM`, `RETURNING_MILESTONE` (`games >= 5`). Launches `[1.1.0]` Play In-App Review (`minDays = 5` cooldown) or Play Store (`45`-day `RATED_COOLDOWN_DAYS` after store click).
2. **Alarms & Boot Survival (`[1.1.0]` `ReviewAndNotif.kt`):** Schedules daily `WinBack` via `AlarmManager`; **`WinBackBootReceiver`** listens to `BOOT_COMPLETED` + `MY_PACKAGE_REPLACED` so alarms aren't erased after Play updates. Upfront `"winback"` + `"news"` channels created at launch (`REMINDER_OPENED` constant exists in `Analytics.kt` — **must be wired in notification trampoline/launch intent** under `AB-BUG-03`).
3. **FCM (`BloomMessagingService`):** Handles foreground/background `news` push notifications with `[1.1.0]` `[MissingPermission]` Lint guard verified.

### Flow 14 — Monetization Guardrails, Backoff & In-App Updates (`1.1.0` `AB-BUG-01`)
1. **Rewarded JIT Lifecycle:** Loaded ONLY on explicit intent triggers (`near_fail`, `near_win`, `low_hints`, `need_hints`, `revive_offer`, `win_double`, `lucky_chest`, `shop_open`, `calendar_open`, `quest_claim`), `55m` freshness, `60s` fail backoff, `8s` on-demand timeout, `isShowingFullScreenAd` mutex, `!adBusy` CTA lock, optional RC fallback grant (`ads_rewarded_fallback_grant = false` default).
2. **Banner & Interstitial Defaults:** Both **`DEFAULT_BANNER = false`** and **`DEFAULT_INTERSTITIAL = false`** in `AdsRules` for Rewarded-first retention! When enabled via Remote Config, `BannerRules` enforces **`30m -> 2h -> 6h`** persisted cooldown after `3` failures; `InterstitialRules` uses **`30s -> 120s -> 600s`** retry backoff + `150s` min gap + interval `4` boards (`> L1`).
3. **Offline / Crawler Fail-Open:** Test Lab silences ads/analytics; network/Play outages never block boards or daily calendar (`offline-first` deterministic seeds).

---

## Section E — Arrow Bloom Whole-App UI/UX Redesign Blueprint (`AB-BUG-02` + `AB-BUG-05`)

> **Creative & Legal Boundary ([`03-COPYRIGHT-AND-DIFFERENTIATION.md`](../arrowbloom-notes/03-COPYRIGHT-AND-DIFFERENTIATION.md)):**
> - **DO KEEP:** Always-light calm paper aesthetic (`#F6F8FC`), deep navy Ink (`#1D2A4D`), **`12` `GardenPalette` seasonal/botanical tints + `4.5:1` accents**, petal escape blooms, 5-star clean-solve identity, Daily Bloom, and deterministic shaped boards.
> - **NEVER DO:** Copy any competitor's dark-slate UI, icon layout, exact color swatches, or marketing taglines.

### Root Cause of Current `"UI Doesn't Look Much Interactive"` Experience
Auditing the actual Compose files revealed **7 concrete reasons** `1.0.1 (5)` feels flat / passive right now:
1. **`ArrowCanvas.kt` (`detectTapGestures` only):** Zero press-down touch feedback (arrow only changes after finger lifts), no sightline/ray preview showing which way an arrow points or what blocks it, **zero pinch-zoom & pan** on dense `13–15` column chapters/shapes (tiny tap targets!), basic vector strokes with muted `drawOval` edge blobs on clear, and no board-complete celebration wave!
2. **`HomeScreen.kt` Passive Hero & Friction Before First Tap:** Top above-fold features **`HeroBoard` explicitly tagged `"Decorative only"` (`L348`)** — a player taps the shiny center board and **nothing happens**! Plus Day-0 starts on a static card hub instead of letting the player feel an instant interactive bloom within 2 seconds.
3. **Static Screen Swaps (`MainActivity.kt#L95`):** Uses a flat `Crossfade` between all `7` screens with zero directional spring motion, and destroys `GardensScreen` / `ShopScreen` / `CalendarScreen` scroll state every time the user enters/exits `Screen.GAME`.
4. **Card Wall Fatigue (`HomeScreen.kt`, `HubScreens.kt`):** Home, Gardens, Quests, Calendar, and Shop all render nearly identical flat bordered `SectionCard` rectangles at `1.dp` stroke — weak visual hierarchy between Primary Play CTA, Collectible Progress, and Utility info.
5. **Under-Interactive `GardensScreen` & `CalendarScreen` (`HubScreens.kt`):**
   - `GardensScreen` declares `accent` (`L139`) **and never uses it**, displays `100` linear level cards without botanical chapter progression rings or quick "Jump to Current Level / Claimable Chest" strip, and uses small `<48dp` chip heights (`vertical=6.dp`).
   - `CalendarScreen` looks like a utilitarian grey table rather than a Botanical Bloom Almanac (missing clear `Flame` streak hero card, Shield badge tooltip, & missed-day visual contrast).
6. **Subtle Feedback & Dialog Choreographies (`Dialogs.kt`, `Press.kt`):** Overlays (`OutcomeOverlay`, `FailOverlay`, `HintOfferDialog`) appear abruptly without spring card entrance + sequential star pop + staggered coin count-up + confetti/petal particle burst.
7. **Localization & Component Hygiene (`AB-BUG-05`):** Hardcoded `"Level"`, `"Tier"`, `"Coins"`, `"Hints"`, `ym.month.name`, `"M..S"`, plus `ToastHost` absent on `SettingsScreen`.

### Whole-App Redesign Architecture (Targeted Work Packages for Claude)

#### WP-1: Living `ArrowCanvas.kt` — Tactile, Zoomable & Celebratory Board
- **Finger-Down Preview (`pointerInput` `awaitEachGesture` / press state):** On touch-down inside an arrow's hit radius/path, gently pulse/highlight that arrow + project a faint dotted directional sightline (`20%` alpha Ink/Accent) while finger holds; cancel cleanly if dragged outside tap slop or pinched!
- **Pinch-to-Zoom + Pan Viewport (`detectTransformGestures` + Reset Pill) for `cols >= 10` (or all boards smoothly):** Transform canvas matrix cleanly (`1.0x -> 2.4x` clamped), map inverse tap coordinates accurately, and show a tiny subtle `"1x"` recenter pill when zoomed so `14–15` col `Butterfly`/`Lotus` boards feel effortless on small phones.
- **Richer Arrow Ink & `ArrowStyles` Rendering:** Give each `ArrowStyle` (`INK`..`MOONLIGHT`) true visual personality on Canvas — inner gloss highlight / tapered feather-notch tail / subtle shadow depth on valid arrows, plus ripple ring at the arrow head on escape & multi-petal burst particles (`Palette.petals` cycling) streaking off the board edge.
- **Board-Clear Bloom Cascade (`outcome` anticipation during `520ms` delay):** Radial petal confetti / shimmer ring around the board perimeter synced cleanly with `music.bloomRun()` before `OutcomeOverlay` rises.
- **Wrong-Tap Tactile Polish:** Brief gentle horizontal micro-shake on the bumped `blockerId` arrow + `1`-frame heart break shrink on `HeartsRow` so mistakes feel unmistakably physical.

#### WP-2: Magnetic `HomeScreen.kt` — Interactive Hero & Clear Focal Hierarchy
- **Replace Dead `"Decorative only"` `HeroBoard` with Interactive Mini-Board Widget:** Tapping arrows inside the Home hero actually **pops & blooms** those demo arrows right on the Home screen (cycling a calm 3-arrow mini loop or launching straight into current level if user taps the glowing centerpiece!) — immediately proving core delight before even opening a puzzle.
- **Clean 3-Zone Above-the-Fold Rhythm:**
  1. Compact Top Capsule Bar (Coins counter, Hints counter, Settings cog — localize `"Coins"`/`"Hints"` via `@stringRes`).
  2. **Signature Current Garden Hero Card** (subtle radial botanical wash from `state.palette`, animated SVG/Canvas chapter ring showing `stars / 100`, bold `Continue` / `Play Level N` primary pill CTA with shimmer sheen + `"Has Saved Board"` badge).
  3. **2-Column Action Strip:** Today's **Daily Bloom** card (date pill, flame streak + Shield badge, `Done ✓` / `Play` pill) beside **Lucky Bloom Chest** card (animated lid shake + glow pulse when `luckyChestReady`, live countdown ring when recharging!).
- **Contextual Cards Below-Fold / Slide-In:** Rate/Notification cards styled with lightweight icon medallions cleanly separated from primary cards.
- *(Consider optional **Day-0 Fast Hook** toggle via UX review: auto-load Tutorial Level 1 cleanly or keep interactive HeroBoard tap launching L1 in 1 tap so Day-0 reaches puzzle #1 in < 3s!)*

#### WP-3: Smooth App Navigation (`MainActivity.kt`), `GameScreen.kt` & `ToastHost`
- Replace flat `Crossfade` with **`AnimatedContent`** (`slideInHorizontally`/`fadeIn` between hub <-> `GAME`/`SETTINGS`, lightweight crossfade across bottom nav tabs) while **preserving LazyColumn/Grid scroll state** across tab visits & game returns (`rememberLazyListState` hoisted or keyed cleanly).
- Render **`ToastHost` globally above ALL screens** (including `Screen.SETTINGS`) inside the root `Box`!
- **`GameScreen.kt` Ergonomics:**
  - Clean breathing room above `ArrowCanvas` and minimum **`>= 12.dp` spacing** beneath bottom `RoundAction` dock (keeping room clean for `[1.1.0]` bottom banner when RC turns it on!).
  - Micro-animated `HeartsRow` (heart pulses/fades when lost, green/gold glow when +2 recovered on Revive), bouncing `Combo xN` pill on increments (`AnimatedContent` counter pop), and crisp hint glow ring pulsing smoothly around `hintArrowId`.

#### WP-4: World-Class Hub Screens (`HubScreens.kt`)
- **`GardensScreen` Sanctuary Journey:** Use chapter **`accent`** (`L139`) actively on locked/active chapter headers, progress bars (`X / 100 ★`), and integrated horizontal **`Star Chest` milestone strip (`15/30/50/80/100★`)** with bounce animation when claimable. Auto-scroll to player's active chapter on open; expand/collapse older cleared chapters (`100` chapters shouldn't force endless scrolling!); ensure `>= 48.dp` min level cell height.
- **`CalendarScreen` Daily Almanac:** Add elevated **Daily Streak & Freeze Shield Hero Card** at top, localize month name (`DateTimeFormatter` locale-aware instead of `ym.month.name`) & localized weekday headers (`DayOfWeek.getDisplayName`), enlarge day tiles cleanly (`>= 48.dp`), distinguish **`Today` (pulsing ring)**, **`Cleared (stars + gold tint)`**, and **`Archive Missed (lock/coin badge)`**.
- **`QuestsScreen` & `Achievements`:** Segmented tab pill (`Quests` | `Milestones`), glowing emerald/gold border on claimable rows, smooth animated progress bars (`animateFloatAsState`), claim confetti flash + audio chime, localize all badges.
- **`ShopScreen` (`[1.0.1]` Clean Hide / `[1.1.0]` Merchandising):** Group into **`Arrow Ink Styles` Live Preview Carousel** (render an actual mini interactive curved arrow preview inside each style card so users see what **`MOONLIGHT`** looks like before spending `1,000` Coins!), Free Coins CTA (`!adBusy`), and clean `No Forced Ads` + Coin/Hint bundles when `BILLING_ENABLED`.

#### WP-5: Choreographed Overlays (`Dialogs.kt`) & Micro-Feedback (`MusicEngine` / `Press.kt`)
- Spring-enter card container + staggered `PoppingStars` (`1..5★` pop sequentially with ascending pitched chime notes!) + animated coin odometer (`0 -> +coinsEarned`) in **`OutcomeOverlay`**.
- Urgent yet calm **`FailOverlay`**: clearly compares **`Watch Ad -> +2 Hearts`** (`!adBusy`, emerald/gold highlight on `[1.1.0]`) vs **`150 Coins`** vs **`Restart`**.
- **`Press.kt`:** Add subtle optional click-tick haptic (`HapticFeedbackType.TextHandleMove` or micro waveform) on tab/card presses respecting `prefs.hapticsOn` + optional soft wood/marimba UI tap note via `MusicEngine`!
- **Full Localization Audit (`AB-BUG-05`):** Eliminate every hardcoded English UI literal (`Level`, `Tier`, `Coins`, `Hints`, weekday/month literals, `Decorative only`), translate all new UI strings across `values` + all `6` translated locales (`values-de`, `values-es`, `values-ja`, `values-ko`, `values-pt-rBR`, `values-tr`), and verify **`AllStringsTranslatedTest`** passes `100%`.

---

## Section F — Arrow Bloom Remaining Release & Launch Readiness Concerns

1. **Protect `~Dec 12` Production Unlock (`12/12` Testers Currently at `7/14` Days on `Dec 5`):**
   - **NEVER upload `feat/v1.1-engagement-upgrade` (`vc6+`) to Closed Alpha before `~Dec 12` Apply for Production!**
   - Wait for `14/14` days -> resolve **`AB-BUG-04`** (capture `7"` & `10"` tablet screenshots via `tools/store-screenshots.js` + `13s` gameplay promo video) -> Ajay clicks **Apply for production** & answers Play questionnaires honestly for offline `1.0.1`.
   - *(If Ajay decides to ship the pure offline UI overhaul BEFORE `1.1.0`, port only pure UI/non-SDK commits to a clean `1.0.2` branch — keeping `VIBRATE`-only & `0` SDKs — ONLY after confirming with Ajay! Otherwise build the entire UI/UX overhaul directly on `feat/v1.1-engagement-upgrade` so `1.1.0 (vc6+)` launches with BOTH new interactive UI + full monetization/Firebase!)*
2. **Complete `AB-BUG-03` Full-SDK Checklist Before Shipping `1.1.0 (vc6+)`:**
   - Bump `versionCode >= 6` (`versionName = "1.1.0"`).
   - Create dedicated Firebase project **`arrow-bloom`** under GA4 Account **`409217568`**, download real `app/google-services.json`, register custom GA4 event parameters + audiences + Crashlytics.
   - Add **Arrow Bloom** in AdMob (**`pub-1693732810683011`**), create Banner + Interstitial + Rewarded live units, replace sample `ca-app-pub-3940256099942544...` IDs, configure GDPR/US privacy messages + Mediation adapters (`Meta`, `Mintegral`, etc.), and confirm `ajay-waghmare.github.io/app-ads.txt` returns `HTTP 200`.
   - Wire **`Analytics.REMINDER_OPENED`** on notification open Intent + wire Play **`InstallReferrer`** attribution capture (`Test` & verify DebugView).
   - Create Play Console In-App Products matching exact IDs in `Products` (`remove_ads`, `hint_pack_small`, `hint_pack_large`, `garden_starter`).
   - Update Play Console **App Content (`Data safety`, `Contains ads`, `Advertising ID`)** + update **`ajay-waghmare.github.io/app-policy/arrow-bloom-privacy.html`** to disclose AdMob/Firebase/Play Billing/Mediation BEFORE pushing `1.1.0` to `internal` / `production (20%)`.
   - Audit & resolve/document Android 15/16 advisories (`LockedOrientationActivity` / edge-to-edge) cleanly during `vc6+` build.

---

## Section G — Recommended Execution Sequence for Claude

1. **Block Bloom (`release/vc50` + Play/Firebase Consoles):**
   - Ask Ajay to click **`Publish 1 change`** (`Tier1-EN` `Neon Jewel Blast` icon) immediately + decide **`E1` (`abt_1`)**.
   - On **`Mon Dec 7`**, run `BlockBloom/tools/play-status.js`, `vc46-verify.js --version 1.20.4`, & `growth-kpi.js` -> if `15–20+` users show `100%` crash-free, `0` ANRs, and improved Rewarded show rate, stage/promote `vc50` -> `100%`, update bug trackers (`BB-BUG-01/03/04/05` -> `[FIXED in vc50]`), and hand `release/vc50` to Ajay to merge to `main`.
   - Watch `BlockBloom-Tier1-EN` CPI (`₹57.90` Dec 6 AM vs `₹32` Avg tCPI) & `Dec 10–11` `₹2,800` Stage 0 gate + Dec 5–10 FCM test verdict on `Dec 11`. Optional `vc51`: update `ic_launcher_foreground.xml` to `Neon Jewel Blast` + follow up `BB-BUG-02` partner mediation IDs.
2. **Arrow Bloom (`feat/v1.1-engagement-upgrade` UI Overhaul + `store/` Prep):**
   - Implement **Section E (`WP-1..WP-5` + `AB-BUG-05` i18n/`ToastHost`/touch-target fixes)** cleanly on **`feat/v1.1-engagement-upgrade`** (do NOT touch `release/2026-10-20-line-arrows` SDKs).
   - Verify Gate 1–3 on `C:\Users\Ajay.Waghmare\.build-arrowbloom\app` (`:app:testReleaseUnitTest`, `:app:lintRelease`, `:app:bundleRelease`, `AllStringsTranslatedTest`, `jarsigner -verify`, `check-16kb.js` -> `0 .so`) and visually test every screen/interaction on `Pixel_8` / `bloomtest` AVD!
   - Prepare **`AB-BUG-04`** media (`7"`/`10"` tablet screenshots + `13s` gameplay promo video) so Ajay can apply for Production on `~Dec 12`, then unlock `AB-BUG-03` console/Firebase/AdMob/Billing wiring for **`1.1.0 (vc6+)`**!
3. **Game #3 ("One More App — Revenue Focused", Lowest Priority `#3`):**
   - Do NOT start full engineering until Priority #1 (`vc50` `100%` + Stage 0 `Dec 11`) and Priority #2 (`Arrow Bloom` `~Dec 12` Prod + `1.1.0` readiness) are settled. Then run **Section H Step 1** (`5`-day core prototype test) before building any hub/SDK shell.

---

## Section H — Priority #3 (`LOWEST PRIORITY`): Game #3 ("One More App — Revenue Focused") Strategy & Spec

> **Sequencing Guardrail:** Start only after Priorities #1 & #2 clear their Dec 7–15 gates (or keep exploration strictly to a lightweight `2–3h` playable proof). Do not split attention across 3 half-finished monetization funnels.

### 1. Why Change Genre Model Before Building Game #3 (Studio Ground-Truth Lessons)
* **Block Bloom Verified Data:** Nov total = `\$7.39`, Dec 1–6 MTD = `\$1.74`, `83.7%` of Active Users (`500/602`) saw `0` ads, minimal/zero recent IAP (`remove_ads` ceiling), Tier-1 CPI `₹28.08–₹57.90` against classic pure-ad LTV (`~₹5–₹15` when Tier-1 D0 churn is ~45%).
* **Strategic Pivot for Game #3 (2025–2026 Hybrid-Casual Puzzle Model):** Target **D1 `35%–45%`**, **D7 `12%–18%`**, and **Tier-1 hybrid splits (`55%–70%` IAP / `30%–45%` Rewarded Video)** rather than Banner/classic score mechanics.

### 2. The 4 Mandatory Product Rules for Game #3
1. **Built-In Buffer / Dock Scarcity:** Force routing decisions through `4–6` temporary slots/holes so **"1 slot left -> Watch Ad for `+1 Slot` / Buy Booster Pack"** converts **`40%–70%`** of active users (vs Block Bloom `16.28%`).
2. **Instant `< 1s` Store/Shorts Visual Hook:** Gameplay rules must be readable silently in `0.8s` of a `13s` video (lowering Google Ads CPI).
3. **Persistent Visual Restoration Meta:** Clear awards stars/petals to restore `2D` cozy dioramas (conservatory/café/reef), lifting D7 retention cleanly without backend servers.
4. **Solo Kotlin/Compose Reusable Stack (`0 .so`, `< 15 MB`):** Reuse ~65% of proven AW EagleCraft infrastructure (`AdPreloadRules` JIT-only, `BannerRules` backoff, `PlayBillingHost`, `TestLab`, `ga4-filters.js`, `AllStringsTranslatedTest`, `16 KB` clean).

### 3. Top 3 Ranked Candidates for Game #3

| Rank & Concept | Core Loop | Monetization Engine | Solo Fit |
| :--- | :--- | :--- | :--- |
| **#1 Recommended: Layered Pin / Unpack Sort** *(e.g., "Petal Pin" / "Glass Unbolt")* | Tap color pins/clasps holding overlapping `2D` glass/botanical plates into active crates + **`4–5` overflow holes**; unpinned plates tumble physically under gravity. | **`+1 Extra Hole`**, `Drill Slot`, `Clear 3` (Rewarded Video + repeatable `$0.99–$9.99` Booster Packs) + `No-Ads Bundle`. Ultra-high `13s` ad appeal! | **4–5 wks** in Compose `Canvas` + lightweight `2D` drop physics (`MusicEngine` click notes); zero `3D` artists. |
| **#2 Highest LTV Ceiling: Cozy Merge-2 + Renovation** | Energy-gated (`100` max) Merge-2 board fulfilling orders to renovate themed rooms/gardens. | Strongest D30 (`5%+`) & IAP depth (`>$10` Tier-1 LTV benchmarks) via Energy refills, Bubbles, Album events. | **8–10 wks** + `80–150` cohesive item sprites + delicate economy balancing. |
| **#3 Fastest Code Reuse: Tactile Gate-Slide Blast** | Slide polyomino crystal blocks across tight paths out matching color perimeter gates (`Hammer`, `Freeze Time`, `Color Bomb`). | Hard bottleneck levels drive booster + coin pack buys. | **3–4 wks** reusing Block/Arrow grid solvers, but Tier-1 UA auctions are heavily saturated. |

### 4. Lean `5`-Step Validation Funnel (Never Over-Build Unproven Mechanics)
1. **5-Day Core-Loop Prototype (`Zero Meta, Zero SDKs`):** Build 1 screen + 8 handcrafted levels focusing purely on tactile drop physics, sounds, haptics, and **`+1 Extra Hole`** urgency. Test on 3–5 real phones for impulse retry behavior.
2. **Creative Hook Check:** Record two `13s` `60fps` clips of near-fail `+1 Slot` saves; validate curiosity on Shorts / puzzle communities before building 500+ levels.
3. **Design Near-Win Economy First:** Price repeatable sinks (`+1 Slot`, `Undo`, `Magnet`, `Revive +2 Slots`, `No-Forced-Ads + Starter Coins $2.99`, `$0.99–$9.99` packs, `10`-scene restoration diorama).
4. **Bake In Studio Infrastructure on Day 1:** Include `AdPreloadRules` (JIT only), callback-gated `isInitialized` AdMob, `BannerRules` backoff, `TestLab` suppression, `ga4-filters.js`, and strictly align `VIBRATE`-only Closed Alpha vs Declared-Ads `App content` rules (`Incident #AB-001`).
5. **Kill / Scale Gate (`n >= 40` Real Tier-1 Humans):** Only pour paid Google Ads if Tier-1 metrics clear **D1 `>= 35%`**, **Rewarded Viewer Rate `>= 40%`**, and **D7 `>= 10%–12%`** (until cohort LTV > `1.2x` CPI).
