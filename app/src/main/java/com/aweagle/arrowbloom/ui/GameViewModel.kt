package com.aweagle.arrowbloom.ui

import android.app.Activity
import android.app.Application
import android.os.SystemClock
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.achievement.AchievementState
import com.aweagle.arrowbloom.achievement.Achievements
import com.aweagle.arrowbloom.analytics.Analytics
import com.aweagle.arrowbloom.audio.Feedback
import com.aweagle.arrowbloom.audio.MusicEngine
import com.aweagle.arrowbloom.audio.VoicePlayer
import com.aweagle.arrowbloom.cosmetics.ArrowStyle
import com.aweagle.arrowbloom.cosmetics.ArrowStyles
import com.aweagle.arrowbloom.daily.DailyBloom
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.data.RunCodec
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.data.SavedRun
import com.aweagle.arrowbloom.data.StreakRules
import com.aweagle.arrowbloom.engagement.ClearContext
import com.aweagle.arrowbloom.engagement.NotifAskRules
import com.aweagle.arrowbloom.engagement.NotifCardRules
import com.aweagle.arrowbloom.engagement.PraiseDirector
import com.aweagle.arrowbloom.engagement.PraiseLine
import com.aweagle.arrowbloom.engagement.QuestProgress
import com.aweagle.arrowbloom.engagement.QuestType
import com.aweagle.arrowbloom.engagement.Quests
import com.aweagle.arrowbloom.engagement.ReturnGiftRules
import com.aweagle.arrowbloom.engagement.ReviewPrompter
import com.aweagle.arrowbloom.engagement.ReviewRules
import com.aweagle.arrowbloom.engagement.WinBackScheduler
import com.aweagle.arrowbloom.engagement.decideVoiceDefault
import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.ArrowState
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.CollisionDetector
import com.aweagle.arrowbloom.engine.Difficulty
import com.aweagle.arrowbloom.engine.GameEngine
import com.aweagle.arrowbloom.engine.Gardens
import com.aweagle.arrowbloom.engine.GridPos
import com.aweagle.arrowbloom.engine.PuzzleGenerator
import com.aweagle.arrowbloom.engine.PuzzleStats
import com.aweagle.arrowbloom.engine.Scoring
import com.aweagle.arrowbloom.engine.TapResult
import com.aweagle.arrowbloom.monetize.AdHost
import com.aweagle.arrowbloom.monetize.AdMobAdHost
import com.aweagle.arrowbloom.monetize.AdPreloadRules
import com.aweagle.arrowbloom.monetize.AdsConfig
import com.aweagle.arrowbloom.monetize.BillingHost
import com.aweagle.arrowbloom.monetize.LuckyChestTimer
import com.aweagle.arrowbloom.monetize.NoOpBillingHost
import com.aweagle.arrowbloom.monetize.PlayBillingHost
import com.aweagle.arrowbloom.monetize.StorePack
import com.aweagle.arrowbloom.ui.components.bumpDurationMs
import com.aweagle.arrowbloom.ui.home.CoachRules
import com.aweagle.arrowbloom.ui.home.CoachTarget
import com.aweagle.arrowbloom.ui.home.CoachUi
import com.aweagle.arrowbloom.ui.home.HeroBoardController
import com.aweagle.arrowbloom.ui.home.HeroTapOutcome
import com.aweagle.arrowbloom.ui.home.HeroUi
import com.aweagle.arrowbloom.ui.home.HomeReveal
import com.aweagle.arrowbloom.ui.home.V11PrefsMigration
import com.aweagle.arrowbloom.ui.home.cropBoardForPreview
import com.aweagle.arrowbloom.ui.hubs.QuestClaimRules
import com.aweagle.arrowbloom.ui.game.GameZonesRules
import com.aweagle.arrowbloom.ui.game.IdleGlowRules
import com.aweagle.arrowbloom.ui.game.IdleGlowTracker
import com.aweagle.arrowbloom.ui.overlays.CheckKind
import com.aweagle.arrowbloom.ui.overlays.GardenCompleteRules
import com.aweagle.arrowbloom.ui.overlays.GardenCompleteUi
import com.aweagle.arrowbloom.ui.overlays.MercyHintRules
import com.aweagle.arrowbloom.ui.overlays.checksFor
import com.aweagle.arrowbloom.ui.overlays.chestRowModel
import com.aweagle.arrowbloom.ui.theme.GardenPalette
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.update.InAppUpdateHost
import com.aweagle.arrowbloom.update.PlayInAppUpdateHost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class Screen { HOME, GARDENS, CALENDAR, QUESTS, SHOP, GAME, SETTINGS }

data class EscapeEvent(val seq: Long, val arrow: Arrow, val combo: Int)
data class BlockedEvent(val seq: Long, val arrowId: Int, val blockerId: Int, val freeSteps: Int)
data class PraiseUi(val text: String, val seq: Long)
data class HeartGlow(val from: Int, val seq: Long)

data class Outcome(
    val mode: RunMode,
    val level: Int,
    val stars: Int,
    val heartsLost: Int,
    val hintsUsed: Int,
    val isNewBest: Boolean,
    val coinsEarned: Int = 0,
    val coinsDoubled: Boolean = false,
    val dailyNumber: Int = 0,
    val streak: Int = 0,
    val usedShield: Boolean = false,
    val shareText: String? = null,
    val praiseText: String = "",
    val praiseVoiceAtMs: Long = 0L,
    val firstClearEver: Boolean = false,
    val isRepair: Boolean = false,
    val checks: List<CheckKind> = emptyList(),
    val chestBefore: Int = 0,
    val chestAfter: Int = 0,
    val chestTarget: Int? = null,
    val gardenStarsAfter: Int = 0,
    @StringRes val gardenNameRes: Int = R.string.garden_meadow,
    val gardenComplete: GardenCompleteUi? = null,
    val streakMilestone: Int? = null,
)

data class GameUiState(
    val screen: Screen = Screen.HOME,
    val mode: RunMode = RunMode.LEVEL,
    val board: Board = Board.empty(6, 5),
    val boardSeq: Long = 0,
    val palette: GardenPalette = Palettes.MEADOW,
    val arrowStyle: ArrowStyle = ArrowStyles.INK,
    val level: Int = 1,
    @StringRes val gardenNameRes: Int = R.string.garden_meadow,
    val gardenIndex: Int = 0,
    val gardenTier: Int = 1,
    val gardenPosition: Int = 1,
    val gardenSize: Int = Gardens.LEVELS_PER_GARDEN,
    val dailyNumber: Int = 0,
    val difficulty: Difficulty = Difficulty.EASY,
    val totalArrows: Int = 0,
    val remainingArrows: Int = 0,
    val heartsLeft: Int = Scoring.MAX_HEARTS,
    val maxHeartsThisRun: Int = Scoring.MAX_HEARTS,
    val combo: Int = 0,
    val failed: Boolean = false,
    val canRevive: Boolean = false,
    val revivesUsed: Int = 0,
    val maxRevives: Int = 3,
    val adBusy: Boolean = false,
    val showHintOfferDialog: Boolean = false,
    val isLoadingBoard: Boolean = false,
    val hintArrowId: Int? = null,
    val hintsRemaining: Int = HINTS_PER_BOARD,
    val mercyHintReady: Boolean = false,
    val hintBank: Int = 2,
    val showGrid: Boolean = false,
    val escapeEvent: EscapeEvent? = null,
    val blockedEvent: BlockedEvent? = null,
    val outcome: Outcome? = null,
    val praise: PraiseUi? = null,
    val failPraise: String? = null,
    val coach: CoachUi? = null,
    val coachTapMarker: GridPos? = null,
    val tutorial: Boolean = false,
    val hasCoachZone: Boolean = false,
    val guidedArrowId: Int? = null,
    /** FTU guide: the arrow the Level 1 hand is tapping (first escapes only), or null. */
    val guideHandArrowId: Int? = null,
    val heartGlow: HeartGlow? = null,
    val idleGlow: Boolean = false,
    val reveal: HomeReveal = HomeReveal.of(0, 0),
    val tabsRevealedSeen: Boolean = false,
    val cardsRevealedSeen: Boolean = false,
    val hero: HeroUi = HeroUi(),
    val nextBoardPreview: Board? = null,
    // economy & hub
    val coins: Int = 100,
    val unlockedStyles: Set<String> = setOf("INK"),
    val selectedStyleId: String = "INK",
    val currentLevel: Int = 1,
    val highestCleared: Int = 0,
    val hasSavedRun: Boolean = false,
    val savedRunMode: RunMode? = null,
    val savedRunLevel: Int = 1,
    val bestStars: Map<Int, Int> = emptyMap(),
    val claimedChests: Set<String> = emptySet(),
    val gardenStars: Int = 0,
    val gardenMaxStars: Int = Gardens.LEVELS_PER_GARDEN * Scoring.MAX_STARS,
    val dailyHistory: Map<Long, Int> = emptyMap(),
    val dailyShieldDays: Set<Long> = emptySet(),
    val dailyDoneToday: Boolean = false,
    val dailyStarsToday: Int = 0,
    val dailyBlockedToday: Int = 0,
    val dailyHintsToday: Int = 0,
    val dailyArrows: Int = 24,
    val dailyStreak: Int = 0,
    val bestStreak: Int = 0,
    val streakShieldReady: Boolean = false,
    val streakState: StreakRules.StreakState = StreakRules.StreakState.NONE,
    val repairDayEpoch: Long? = null,
    val dailyClearedOnce: Boolean = false,
    val gardensAutoScrollSeq: Long = 0L,
    val showNotifAskSheet: Boolean = false,
    val reminderMinute: Int = WinBackScheduler.REMINDER_USUAL_MINUTE,
    val usualReminderHour: Int = 19,
    val levelsCleared: Int = 0,
    val perfectClears: Int = 0,
    val bestCombo: Int = 0,
    val arrowsEscaped: Int = 0,
    val totalRevivesUsed: Int = 0,
    val quests: List<QuestProgress> = emptyList(),
    val achievements: List<AchievementState> = emptyList(),
    val luckyChestReady: Boolean = true,
    val luckyChestRemainingMs: Long = 0L,
    // monetization / lifecycle / cards
    val rewardedReady: Boolean = false,
    val rewardedAvailable: Boolean = false,
    val adsRemoved: Boolean = false,
    val billingAvailable: Boolean = false,
    val removeAdsPrice: String? = null,
    val storePacks: List<StorePack> = emptyList(),
    val updateAvailable: Boolean = false,
    val updateDownloaded: Boolean = false,
    val showHomeRateCard: Boolean = false,
    val showNotifCard: Boolean = false,
    // settings
    val soundOn: Boolean = true,
    val musicOn: Boolean = true,
    val voiceOn: Boolean = true,
    val hapticsOn: Boolean = true,
    val reduceMotion: Boolean = false,
    val systemReduceMotion: Boolean = false,
    val largerText: Boolean = false,
    val settingsNewSeen: Boolean = false,
    val notificationsOn: Boolean = true,
    val systemNotificationsAllowed: Boolean = true,
    // one-shot
    val toast: String? = null,
    val toastSeq: Long = 0,
)

const val HINTS_PER_BOARD = 3

class GameViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = Prefs(app)
    private val adsConfig = AdsConfig()
    val analytics: Analytics = Analytics.create(app)
    val music = MusicEngine()
    val feedback = Feedback(app) { prefs.hapticsOn }
    val voicePlayer = VoicePlayer(app, music, soundOn = { prefs.soundOn }, voiceOn = { prefs.voiceOn }, scope = viewModelScope)
    val reviewPrompter = ReviewPrompter(app)

    private val adMobHost: AdMobAdHost = AdMobAdHost(
        context = app,
        adsRemovedProvider = { prefs.adsRemoved },
        interstitialWantedProvider = { adsConfig.interstitialEnabled() },
        analyticsProvider = { analytics },
        adsConfigProvider = { adsConfig },
    )
    val adHost: AdHost = adMobHost

    private val playBilling: PlayBillingHost = PlayBillingHost(app)
    val billingHost: BillingHost = if (BuildConfig.BILLING_ENABLED) playBilling else NoOpBillingHost
    val updateHost: InAppUpdateHost = PlayInAppUpdateHost(app)

    private var engine: GameEngine? = null
    private var mode: RunMode = RunMode.LEVEL
    private var dailyDate: LocalDate = LocalDate.now()
    private var dailyRepairRun: Boolean = false
    private var repairOfferLoggedDay: Long = -1L
    private var difficulty: Difficulty = Difficulty.EASY
    private var seq = 0L
    private var boardSeq = 0L
    private var hintJob: Job? = null
    private var loadJob: Job? = null
    private var inForeground = false
    private var settingsFrom: Screen = Screen.HOME
    private var activityRef: Activity? = null
    private var dailyArrowsCache: Pair<Long, Int>? = null
    private var prefetchedLevel: Triple<Int, Board, Difficulty>? = null
    private var previewBoardCache: Pair<Int, Board>? = null
    private val praiseDirector = PraiseDirector()
    private val heroController = HeroBoardController(praiseDirector)
    private var appOpenElapsedMs: Long = SystemClock.elapsedRealtime()
    private var heroTapLogged = false
    private var heroCaptionJob: Job? = null
    private var heroPraiseJob: Job? = null
    private var heroResetJob: Job? = null
    private var coachHideJob: Job? = null
    private var coachSeq = 0
    private val idleGlowTracker = IdleGlowTracker()
    private var idleGlowJob: Job? = null
    private var lastWindowClassProp: String? = null
    private var heartGlowSeq = 0L
    private var praiseSeq = 0L
    private var praiseDueJob: Job? = null
    private var praiseClearJob: Job? = null
    private var clearVoiceJob: Job? = null
    private var completeJob: Job? = null
    private var isUpgradeInstall = false
    private val rcActivationListener: () -> Unit = { decideVoiceBucketIfNeeded(atPraiseMoment = false) }

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        V11PrefsMigration.applyTo(prefs)
        val today = LocalDate.now().toEpochDay()
        isUpgradeInstall = prefs.sessionCount > 0 ||
            prefs.levelsCleared > 0 ||
            (prefs.firstOpenDay in 1L until today)
        if (prefs.firstOpenDay <= 0L) prefs.firstOpenDay = today
        prefs.sessionCount += 1
        music.setMusicOn(prefs.musicOn)
        music.setSoundOn(prefs.soundOn)
        decideVoiceBucketIfNeeded(atPraiseMoment = false)
        if (prefs.voiceBucket.isEmpty()) AdsConfig.addActivationListener(rcActivationListener)

        adHost.onRewardedReadyChanged = { ready ->
            _uiState.update { it.copy(rewardedReady = ready) }
        }
        playBilling.onChanged = { refreshStoreAndHub() }
        playBilling.onRemoveAdsOwned = {
            prefs.adsRemoved = true
            refreshStoreAndHub()
        }
        playBilling.onPackRecovered = { pack ->
            prefs.hintBank += pack.hints
            prefs.coins += pack.coins
            refreshStoreAndHub()
        }

        restoreSavedRun()
        _uiState.update {
            refreshHome(it).copy(
                soundOn = prefs.soundOn,
                musicOn = prefs.musicOn,
                voiceOn = prefs.voiceOn,
                hapticsOn = prefs.hapticsOn,
                reduceMotion = prefs.reduceMotion,
                largerText = prefs.largerText,
                settingsNewSeen = prefs.settingsNewSeen,
                showGrid = prefs.gridOn,
                notificationsOn = prefs.notificationsOn,
                adsRemoved = prefs.adsRemoved,
                rewardedReady = adHost.rewardedReady,
            )
        }
    }

    // ----- activity & lifecycle -----------------------------------------------------------

    fun markAppCreated() {
        appOpenElapsedMs = SystemClock.elapsedRealtime()
    }

    fun attachActivity(activity: Activity) {
        activityRef = activity
        adMobHost.start(activity)
        if (BuildConfig.BILLING_ENABLED) playBilling.start(activity)
        updateHost.checkForUpdates { avail, downloaded ->
            if (avail) analytics.event(Analytics.UPDATE_AVAILABLE)
            _uiState.update { it.copy(updateAvailable = avail, updateDownloaded = downloaded) }
        }
    }

    fun detachActivity() {
        activityRef = null
        adMobHost.bindActivity(null)
        playBilling.bindActivity(null)
    }

    fun onForeground() {
        inForeground = true
        music.setPlaying(true)
        recordPlayHour()
        val today = LocalDate.now().toEpochDay()
        val daysAway = ReturnGiftRules.daysAwayForGift(prefs.lastActiveDay, today, prefs.returnGiftDay)
        if (daysAway != null) {
            prefs.hintBank += ReturnGiftRules.RETURN_HINTS
            prefs.returnGiftDay = today
            analytics.event(Analytics.RETURN_GIFT, mapOf("days_away" to daysAway))
            toast(getApplication<Application>().getString(R.string.return_gift_toast))
        }
        if (today > prefs.lastActiveDay) prefs.lastActiveDay = today
        val app = getApplication<Application>()
        val allowed = WinBackScheduler.hasSystemPermission(app)
        analytics.setUserProperty("push_ready", Analytics.flagString(prefs.notificationsOn && allowed))
        _uiState.update { refreshHome(it).copy(systemNotificationsAllowed = allowed) }
        if (_uiState.value.screen == Screen.GAME) scheduleIdleGlow()
    }

    fun onBackground() {
        inForeground = false
        idleGlowJob?.cancel()
        saveRun()
        voicePlayer.stop()
        music.setPlaying(false)
        prefs.lastReminderMode = adsConfig.reminderMode()
        prefs.lastReminderVariant = adsConfig.reminderVariant()
        WinBackScheduler.reschedule(getApplication(), prefs, analytics)
    }

    override fun onCleared() {
        idleGlowJob?.cancel()
        AdsConfig.removeActivationListener(rcActivationListener)
        saveRun()
        voicePlayer.release()
        music.release()
        updateHost.destroy()
        super.onCleared()
    }

    private fun recordPlayHour() {
        val h = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(ZoneId.systemDefault()).hour
        val list = prefs.playHoursCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toMutableList()
        list.add(h)
        if (list.size > 24) list.removeAt(0)
        prefs.playHoursCsv = list.joinToString(",")
    }

    // ----- hub & screen navigation --------------------------------------------------------

    fun selectTab(tab: Screen) {
        feedback.tap()
        if (tab == Screen.HOME || tab == Screen.GARDENS || tab == Screen.CALENDAR || tab == Screen.QUESTS || tab == Screen.SHOP) {
            idleGlowJob?.cancel()
            saveRun()
            _uiState.update {
                val base = refreshHome(it.copy(screen = tab)).copy(
                    hintArrowId = null,
                    showHintOfferDialog = false,
                    idleGlow = false,
                )
                if (tab == Screen.GARDENS) base.copy(gardensAutoScrollSeq = base.gardensAutoScrollSeq + 1) else base
            }
            preloadRewardedForTab(tab)
        }
    }

    fun goHome() {
        goHomeToTab(Screen.HOME)
    }

    fun goHomeToTab(tab: Screen) {
        idleGlowJob?.cancel()
        val closedOutcome = _uiState.value.outcome
        saveRun()
        _uiState.update {
            refreshHome(it.copy(screen = tab)).copy(
                hintArrowId = null,
                showHintOfferDialog = false,
                outcome = null,
                mercyHintReady = false,
                idleGlow = false,
            )
        }
        preloadRewardedForTab(tab)
        if (closedOutcome != null) {
            onCelebrationClosed(closedOutcome)
        }
    }

    private fun preloadRewardedForTab(tab: Screen) {
        val state = _uiState.value
        val trigger = when {
            tab == Screen.SHOP -> "shop_open"
            tab == Screen.CALENDAR -> "calendar_open"
            tab == Screen.QUESTS && state.quests.any { it.claimable } -> "quest_claim"
            tab == Screen.HOME && state.luckyChestReady -> "lucky_chest"
            else -> return
        }
        maybePreloadRewarded(trigger)
    }

    private fun maybePreloadRewarded(trigger: String) {
        if (!BuildConfig.ADS_ENABLED) return
        if (adHost.rewardedReady || adHost.rewardedLoading) return
        adHost.preloadRewarded(trigger)
    }

    fun openSettings() {
        idleGlowJob?.cancel()
        val alreadySeen = prefs.settingsNewSeen
        prefs.settingsNewSeen = true
        settingsFrom = _uiState.value.screen.takeIf { it != Screen.SETTINGS } ?: Screen.HOME
        _uiState.update {
            it.copy(
                screen = Screen.SETTINGS,
                settingsNewSeen = alreadySeen,
                idleGlow = false,
                systemNotificationsAllowed = WinBackScheduler.hasSystemPermission(getApplication()),
            )
        }
    }

    fun closeSettings() {
        val back = if (settingsFrom == Screen.GAME && engine != null) Screen.GAME else settingsFrom.takeIf { it != Screen.SETTINGS } ?: Screen.HOME
        _uiState.update {
            val synced = it.copy(settingsNewSeen = prefs.settingsNewSeen)
            if (back == Screen.GAME) gameState(synced).copy(screen = back) else refreshHome(synced.copy(screen = back))
        }
        if (back == Screen.GAME) scheduleIdleGlow()
    }

    fun playOrContinue() {
        val e = engine
        if (e != null && !e.isLevelCompleted && !e.isFailed && _uiState.value.hasSavedRun) {
            _uiState.update { gameState(it).copy(screen = Screen.GAME, idleGlow = false) }
            scheduleIdleGlow()
            if (AdPreloadRules.shouldPreloadRewardedOnNearFail(
                    adsEnabled = BuildConfig.ADS_ENABLED,
                    heartsLeft = e.heartsLeft,
                    canRevive = e.revivesUsed < adsConfig.maxRevivesPerBoard(),
                    alreadyReady = adHost.rewardedReady,
                    currentlyLoading = adHost.rewardedLoading,
                )
            ) {
                adHost.preloadRewarded("near_fail")
            }
        } else {
            startLevel(prefs.currentLevel)
        }
    }

    fun startLevel(level: Int) {
        dailyRepairRun = false
        val lvl = level.coerceAtLeast(1)
        loadJob?.cancel()
        val cached = prefetchedLevel?.takeIf { it.first == lvl }
        if (cached != null) {
            prefetchedLevel = null
            launchBoard(RunMode.LEVEL, lvl, LocalDate.now(), cached.second, cached.third)
            return
        }
        _uiState.update { it.copy(isLoadingBoard = true, screen = Screen.GAME, outcome = null, failed = false) }
        loadJob = viewModelScope.launch {
            val (board, diff) = withContext(Dispatchers.Default) {
                val b = PuzzleGenerator.generateLevel(lvl)
                b to PuzzleStats.difficultyOf(b)
            }
            launchBoard(RunMode.LEVEL, lvl, LocalDate.now(), board, diff)
        }
    }

    fun startDaily(date: LocalDate = LocalDate.now(), repair: Boolean = false) {
        dailyRepairRun = repair
        loadJob?.cancel()
        _uiState.update { it.copy(isLoadingBoard = true, screen = Screen.GAME, outcome = null, failed = false) }
        loadJob = viewModelScope.launch {
            val (board, diff) = withContext(Dispatchers.Default) {
                val b = DailyBloom.board(date)
                b to PuzzleStats.difficultyOf(b)
            }
            launchBoard(RunMode.DAILY, PuzzleGenerator.DAILY_LEVEL_NUMBER, date, board, diff)
        }
    }

    fun playArchivedDailyWithAd(date: LocalDate) {
        val daysMap = prefs.dailyHistory()
        if (date == LocalDate.now() || daysMap.containsKey(date.toEpochDay())) {
            startDaily(date)
            return
        }
        watchRewardedVideo("daily_archive") {
            startDaily(date)
        }
    }

    fun playArchivedDailyWithCoins(date: LocalDate) {
        if (prefs.coins < Economy.DAILY_ARCHIVE_COIN_COST) {
            toast(getApplication<Application>().getString(R.string.not_enough_coins))
            return
        }
        prefs.coins -= Economy.DAILY_ARCHIVE_COIN_COST
        startDaily(date)
    }

    private fun launchBoard(runMode: RunMode, lvl: Int, dDate: LocalDate, board: Board, diff: Difficulty) {
        mode = runMode
        dailyDate = dDate
        difficulty = diff
        engine = GameEngine(board, lvl)
        hintJob?.cancel()
        praiseDueJob?.cancel()
        praiseClearJob?.cancel()
        clearVoiceJob?.cancel()
        completeJob?.cancel()
        praiseDirector.onBoardStart()
        boardSeq++
        if (runMode == RunMode.LEVEL) {
            analytics.event(Analytics.LEVEL_START, mapOf("level" to lvl))
            if (lvl == 1 && !prefs.coached) analytics.event(Analytics.TUTORIAL_BEGIN)
        } else {
            analytics.event(Analytics.DAILY_START, mapOf("number" to DailyBloom.numberFor(dDate)))
        }
        analytics.event(Analytics.GAME_START, mapOf("mode" to runMode.name, "level" to lvl))
        prefs.gamesPlayed += 1
        // Just-In-Time Show-Rate Discipline (AB-BUG-01): wait for real near-offer intent signals
        // (`near_fail`, `near_win`, `need_hints`, hub CTAs) instead of preloading every board start.
        if (runMode == RunMode.LEVEL) prefetchNextLevel(lvl + 1)

        saveRun()
        val guided = if (runMode == RunMode.LEVEL && !prefs.coached && lvl == 1) engine?.getHintArrowId() else null
        val coachTapMarker = guided?.let { id ->
            engine?.board?.getArrowById(id)?.body?.let { body -> body[body.size / 2] }
        }
        coachSeq++
        val coach = CoachRules.initialCoach(
            runMode,
            lvl,
            prefs.coached,
            coachSeq,
            heartsTaught = prefs.heartsTaught,
            hintTaught = prefs.hintTaught,
        )
        // FTU guide: the hearts and hint tips show once, even if the board is left early.
        when (coach?.target) {
            CoachTarget.HEARTS -> prefs.heartsTaught = true
            CoachTarget.HINT -> prefs.hintTaught = true
            else -> Unit
        }
        val failKey = MercyHintRules.keyFor(runMode, lvl, dDate)
        val mercyReady = MercyHintRules.isArmed(failKey, prefs.failKey, prefs.failCount)
        _uiState.update {
            gameState(it).copy(
                screen = Screen.GAME,
                isLoadingBoard = false,
                hintArrowId = null,
                hintsRemaining = HINTS_PER_BOARD,
                mercyHintReady = mercyReady,
                escapeEvent = null,
                blockedEvent = null,
                outcome = null,
                praise = null,
                failPraise = null,
                showHintOfferDialog = false,
                coach = coach,
                // The FTU hand replaces the static tap marker while it shows.
                coachTapMarker = if (CoachRules.showsHand(coach, 0)) null else coachTapMarker,
                tutorial = coach != null,
                hasCoachZone = GameZonesRules.nextCoachZoneState(false, coach != null),
                guidedArrowId = guided,
                guideHandArrowId = if (CoachRules.showsHand(coach, 0)) guided else null,
                heartGlow = null,
                idleGlow = false,
            )
        }
        idleGlowTracker.onBoardStarted(boardSeq, SystemClock.elapsedRealtime())
        scheduleIdleGlow()
    }

    private fun prefetchNextLevel(nextLvl: Int) {
        if (prefetchedLevel?.first == nextLvl) return
        viewModelScope.launch(Dispatchers.Default) {
            val b = PuzzleGenerator.generateLevel(nextLvl)
            val d = PuzzleStats.difficultyOf(b)
            val cropped = cropBoardForPreview(b)
            prefetchedLevel = Triple(nextLvl, b, d)
            previewBoardCache = nextLvl to cropped
            _uiState.update { s ->
                if (s.currentLevel == nextLvl && s.nextBoardPreview == null && !s.hasSavedRun) {
                    s.copy(nextBoardPreview = cropped)
                } else {
                    s
                }
            }
        }
    }

    fun nextLevel() {
        val e = engine ?: return
        val closedOutcome = _uiState.value.outcome
        if (mode == RunMode.DAILY) {
            goHome()
            return
        }
        startLevel(e.levelNumber + 1)
        if (closedOutcome != null) onCelebrationClosed(closedOutcome)
    }

    fun replay() {
        val closedOutcome = _uiState.value.outcome
        if (mode == RunMode.DAILY) startDaily(dailyDate) else startLevel(engine?.levelNumber ?: prefs.currentLevel)
        if (closedOutcome != null) onCelebrationClosed(closedOutcome)
    }

    fun restart() {
        feedback.tap()
        replay()
    }

    // ----- core gameplay & multiple chances ------------------------------------------------

    fun skipClearCascade() {
        val e = engine ?: return
        if (e.isLevelCompleted && _uiState.value.outcome == null) {
            completeJob?.cancel()
            completeJob = null
            finishBoard(e)
        }
    }

    fun onArrowPressed(arrowId: Int?) {
        if (arrowId == null) return
        val e = engine ?: return
        if (_uiState.value.outcome != null || _uiState.value.failed) return
        if (e.board.getArrowById(arrowId) == null) return
        music.pressTick()
        feedback.tick()
    }

    fun onBoardZoomThreshold(level: Int, maxScale: Float) {
        val rounded = kotlin.math.round(maxScale * 10f) / 10f
        analytics.event(
            Analytics.BOARD_ZOOM,
            mapOf("level" to level, "max_scale" to rounded),
        )
    }

    fun onArrowTapped(arrowId: Int) {
        val e = engine ?: return
        if (_uiState.value.outcome != null || _uiState.value.failed) return
        onGameInteraction()
        when (val result = e.onArrowTapped(arrowId)) {
            is TapResult.Escaped -> onEscaped(e, result)
            is TapResult.Blocked -> onBlocked(e, result)
            else -> Unit
        }
    }

    private fun onEscaped(e: GameEngine, result: TapResult.Escaped) {
        seq++
        music.escapeNote(result.combo, result.arrow.head.col, e.board.cols)
        music.petalPuff()
        music.setIntensity(result.combo / 10f)
        feedback.escape(result.combo)
        if (!result.isLevelCompleted && PraiseDirector.chainEntryFor(result.combo) != null) {
            music.chainSparkle()
            feedback.tick()
        }
        if (result.isLevelCompleted) {
            if (mode == RunMode.DAILY) music.bloomMotif() else music.bloomSwell()
        }
        prefs.arrowsEscaped += 1
        if (result.combo > prefs.bestCombo) prefs.bestCombo = result.combo
        if (prefs.arrowsEscaped == 1) analytics.event(Analytics.FIRST_ESCAPE)

        bumpQuestProgress(QuestType.ESCAPE_ARROWS, 1, add = true)
        bumpQuestProgress(QuestType.REACH_COMBO, result.combo, add = false)

        val guided = if (_uiState.value.guidedArrowId != null && e.remainingArrowsCount > 0) e.getHintArrowId() else null
        val escapedSoFar = e.totalArrowsCount - e.remainingArrowsCount
        val currentCoach = _uiState.value.coach
        val nextCoach = CoachRules.onEscape(currentCoach, escapedSoFar, if (currentCoach != null) ++coachSeq else coachSeq)
        if (nextCoach == null) coachHideJob?.cancel()
        val hand = if (CoachRules.showsHand(nextCoach, escapedSoFar) && !result.isLevelCompleted) guided else null
        _uiState.update {
            gameState(it).copy(
                escapeEvent = EscapeEvent(seq, result.arrow, result.combo),
                hintArrowId = if (it.hintArrowId == result.arrow.id) null else it.hintArrowId,
                coach = nextCoach,
                coachTapMarker = null,
                guidedArrowId = guided,
                guideHandArrowId = hand,
            )
        }
        val nowMs = SystemClock.elapsedRealtime()
        val praiseLine = praiseDirector.onChain(result.combo, result.isLevelCompleted, nowMs)
        praiseDueJob?.cancel()
        if (praiseLine != null) {
            emitChainOrHeroPraise(praiseLine, e.levelNumber)
        } else if (!result.isLevelCompleted) {
            val dueAt = praiseDirector.nextDueAtMs()
            if (dueAt != null) {
                val expectedSeq = boardSeq
                praiseDueJob = viewModelScope.launch {
                    delay((dueAt - SystemClock.elapsedRealtime()).coerceAtLeast(1L))
                    if (boardSeq != expectedSeq || engine !== e || e.isLevelCompleted || e.isFailed) return@launch
                    val dueLine = praiseDirector.due(SystemClock.elapsedRealtime()) ?: return@launch
                    emitChainOrHeroPraise(dueLine, e.levelNumber)
                }
            }
        }
        saveRun()
        if (AdPreloadRules.shouldPreloadRewardedNearWin(
                adsEnabled = BuildConfig.ADS_ENABLED,
                remainingArrows = e.remainingArrowsCount,
                wonAlready = result.isLevelCompleted,
                alreadyReady = adHost.rewardedReady,
                currentlyLoading = adHost.rewardedLoading,
            )
        ) {
            adHost.preloadRewarded("near_win")
        }
        if (result.isLevelCompleted) {
            val reduceMotionNow = _uiState.value.reduceMotion || _uiState.value.systemReduceMotion
            val delayMs = if (reduceMotionNow) REDUCE_MOTION_COMPLETE_DELAY_MS else COMPLETE_DELAY_MS
            completeJob?.cancel()
            completeJob = viewModelScope.launch {
                delay(delayMs)
                finishBoard(e)
            }
        }
    }

    private fun onBlocked(e: GameEngine, result: TapResult.Blocked) {
        seq++
        praiseDueJob?.cancel()
        praiseClearJob?.cancel()
        praiseDirector.onBlocked()
        music.blockedThud()
        music.heartCrack()
        music.setIntensity(0f)
        feedback.blocked()
        analytics.event(Analytics.BLOCKED_TAP, mapOf("level" to e.levelNumber))
        var updatedCoach = _uiState.value.coach
        if (mode == RunMode.LEVEL && !prefs.blockedTaught) {
            prefs.blockedTaught = true
            coachSeq++
            val lessonSeq = coachSeq
            val blockedLesson = CoachRules.onBlocked(mode, blockedTaught = false, seq = lessonSeq)
            if (blockedLesson != null) {
                updatedCoach = blockedLesson
                coachHideJob?.cancel()
                coachHideJob = viewModelScope.launch {
                    delay(CoachRules.BLOCKED_LESSON_HIDE_MS)
                    _uiState.update { s -> if (s.coach?.seq == lessonSeq) s.copy(coach = null) else s }
                }
            }
        }
        _uiState.update {
            gameState(it).copy(
                blockedEvent = BlockedEvent(seq, result.arrow.id, result.blockerId, result.freeSteps),
                praise = null,
                coach = updatedCoach,
                hasCoachZone = GameZonesRules.nextCoachZoneState(it.hasCoachZone, updatedCoach != null),
                hintArrowId = null,
                // FTU guide: the hand stops once the blocked lesson takes over the coach zone.
                guideHandArrowId = if (updatedCoach?.target == CoachTarget.ARROW) it.guideHandArrowId else null,
            )
        }
        if (result.isFailed) {
            prefs.savedRun = null
            if (e.revivesUsed < adsConfig.maxRevivesPerBoard()) {
                maybePreloadRewarded("revive_offer")
            }
        } else {
            saveRun()
            if (AdPreloadRules.shouldPreloadRewardedOnNearFail(
                    adsEnabled = BuildConfig.ADS_ENABLED,
                    heartsLeft = e.heartsLeft,
                    canRevive = e.revivesUsed < adsConfig.maxRevivesPerBoard(),
                    alreadyReady = adHost.rewardedReady,
                    currentlyLoading = adHost.rewardedLoading,
                )
            ) {
                adHost.preloadRewarded("near_fail")
            }
        }
        val id = result.arrow.id
        viewModelScope.launch {
            delay(bumpDurationMs(result.freeSteps))
            e.resetBlockedState(id)
            if (engine !== e) return@launch
            var failPraiseText: String? = null
            if (result.isFailed) {
                val fKey = MercyHintRules.keyFor(mode, e.levelNumber, dailyDate)
                val (nextKey, nextCount) = MercyHintRules.recordFail(fKey, prefs.failKey, prefs.failCount)
                prefs.failKey = nextKey
                prefs.failCount = nextCount
                analytics.event(Analytics.LEVEL_FAILED, mapOf("level" to e.levelNumber, "revives" to e.revivesUsed))
                if (e.revivesUsed < adsConfig.maxRevivesPerBoard()) {
                    analytics.event(Analytics.REVIVE_OFFERED, mapOf("level" to e.levelNumber, "attempt" to e.revivesUsed + 1))
                }
                music.setIntensity(0f)
                music.failNotes()
                val failLine = praiseDirector.onFail(SystemClock.elapsedRealtime())
                failPraiseText = praiseTextFor(failLine.voiceKey)
                playPraiseAudioAndLog(failLine, e.levelNumber)
            }
            _uiState.update { gameState(it).copy(failPraise = failPraiseText) }
        }
    }

    /** Multiple Chances: watch a Rewarded Ad to recover +2 Hearts and keep playing the board! */
    fun reviveWithAd() {
        val e = engine ?: return
        if (!e.isFailed || e.revivesUsed >= adsConfig.maxRevivesPerBoard()) return
        watchRewardedVideo("revive_hearts") {
            applyRevive(e, "ad")
        }
    }

    /** Alternative coin revive when player prefers spending earned Coins. */
    fun reviveWithCoins() {
        val e = engine ?: return
        if (!e.isFailed || e.revivesUsed >= adsConfig.maxRevivesPerBoard()) return
        if (prefs.coins < Economy.REVIVE_COIN_COST) {
            toast(getApplication<Application>().getString(R.string.not_enough_coins))
            return
        }
        prefs.coins -= Economy.REVIVE_COIN_COST
        applyRevive(e, "coins")
    }

    private fun applyRevive(e: GameEngine, source: String) {
        val prevHearts = e.heartsLeft.coerceAtLeast(0)
        if (!e.revive(GameEngine.REVIVE_HEARTS)) return
        heartGlowSeq++
        val glowNow = HeartGlow(prevHearts, heartGlowSeq)
        prefs.totalRevivesUsed += 1
        saveRun()
        voicePlayer.stop()
        analytics.event(Analytics.REVIVE_USED, mapOf("level" to e.levelNumber, "source" to source, "attempt" to e.revivesUsed))
        _uiState.update { refreshHome(gameState(it)).copy(failPraise = null, heartGlow = glowNow) }
        scheduleIdleGlow()
        toast(getApplication<Application>().getString(R.string.revived_toast))
    }

    private fun finishBoard(e: GameEngine) {
        if (!e.isLevelCompleted || _uiState.value.outcome != null || engine !== e) return
        val stars = e.starsSoFar
        val level = e.levelNumber
        val prevHighest = prefs.highestCleared
        praiseDueJob?.cancel()
        praiseClearJob?.cancel()
        clearVoiceJob?.cancel()
        music.setIntensity(0f)
        feedback.complete()

        val wasFirstClear = prefs.levelsCleared == 0
        prefs.levelsCleared += 1
        if (stars == Scoring.MAX_STARS) {
            prefs.perfectClears += 1
            bumpQuestProgress(QuestType.PERFECT_CLEARS, 1, add = true)
        }
        bumpQuestProgress(QuestType.CLEAR_LEVELS, 1, add = true)
        if (mode == RunMode.LEVEL && !prefs.coached) {
            prefs.coached = true
            analytics.event(Analytics.TUTORIAL_COMPLETE)
        }
        if (wasFirstClear) analytics.event(Analytics.FIRST_CLEAR)
        prefs.savedRun = null
        val boardFailKey = MercyHintRules.keyFor(mode, level, dailyDate)
        if (prefs.failKey == boardFailKey) {
            prefs.failCount = 0
        }

        val coinsEarned = Economy.coinsForClear(level, stars, difficulty, mode == RunMode.DAILY)
        prefs.coins += coinsEarned

        var gardenCompleteUi: GardenCompleteUi? = null
        var streakMilestone: Int? = null
        var isRepairClearOut = false
        val checks = checksFor(wasFirstClear, e.blockedTaps, e.hintsUsed)
        val baseOutcome = if (mode == RunMode.LEVEL) {
            val garden = Gardens.forLevel(level)
            val preStars = prefs.bestStars()
            val starsBefore = if (garden.isEndless) 0 else (garden.firstLevel..garden.lastLevel).sumOf { preStars[it] ?: 0 }
            val claimedBefore = Economy.STAR_CHEST_THRESHOLDS.filter { prefs.isChestClaimed(garden.index, it) }.toSet()
            val chestInfoBefore = if (garden.isEndless) null else chestRowModel(starsBefore, claimedBefore)

            val newBest = prefs.recordStars(level, stars)
            if (level > prefs.highestCleared) prefs.highestCleared = level
            if (prefs.currentLevel <= level) prefs.currentLevel = level + 1

            val postStars = prefs.bestStars()
            val starsAfter = if (garden.isEndless) 0 else (garden.firstLevel..garden.lastLevel).sumOf { postStars[it] ?: 0 }
            gardenCompleteUi = GardenCompleteRules.check(
                clearedLevel = level,
                prevHighestCleared = prevHighest,
                garden = garden,
                bestStarsAfterClear = postStars,
                claimedThresholdsInGarden = claimedBefore,
            )
            if (gardenCompleteUi != null) {
                for (chest in gardenCompleteUi.claimedChests) {
                    prefs.markChestClaimed(garden.index, chest.threshold)
                    prefs.coins += chest.coins
                    prefs.hintBank += chest.hints
                }
                if (gardenCompleteUi.claimedChests.isNotEmpty()) {
                    music.chestPop()
                }
                music.fanfare()
            }
            analytics.event(Analytics.LEVEL_COMPLETE, mapOf("level" to level, "stars" to stars, "blocked" to e.blockedTaps, "revives" to e.revivesUsed))
            Outcome(
                mode = RunMode.LEVEL,
                level = level,
                stars = stars,
                heartsLost = e.blockedTaps,
                hintsUsed = e.hintsUsed,
                isNewBest = newBest,
                coinsEarned = coinsEarned,
                firstClearEver = wasFirstClear,
                checks = checks,
                chestBefore = starsBefore,
                chestAfter = starsAfter,
                chestTarget = chestInfoBefore?.target,
                gardenStarsAfter = starsAfter,
                gardenNameRes = garden.nameRes,
                gardenComplete = gardenCompleteUi,
            )
        } else {
            val todayDate = LocalDate.now()
            val todayEpoch = todayDate.toEpochDay()
            val dayEpoch = dailyDate.toEpochDay()
            prefs.recordDailyHistory(dayEpoch, stars)
            prefs.dailyClearedOnce = true
            bumpQuestProgress(QuestType.DAILY_BLOOM, 1, add = false)
            val isToday = dailyDate == todayDate
            val isRepairClear = dailyRepairRun &&
                dayEpoch == todayEpoch - 1L &&
                StreakRules.state(
                    lastDay = prefs.lastDailyDay,
                    today = todayEpoch,
                    streak = prefs.dailyStreak,
                    shieldUsed = prefs.streakShieldUsed,
                    repairUsedForDay = prefs.streakRepairDay,
                ) == StreakRules.StreakState.REPAIRABLE
            isRepairClearOut = isRepairClear
            var usedShield = false
            var advancedForMilestone: StreakRules.Outcome? = null

            if (isRepairClear) {
                val rep = StreakRules.repair(prefs.lastDailyDay, todayEpoch, prefs.dailyStreak)
                prefs.dailyStreak = rep.streak
                prefs.lastDailyDay = dayEpoch
                prefs.streakRepairDay = dayEpoch
                if (rep.streak > prefs.bestStreak) prefs.bestStreak = rep.streak
                analytics.event(Analytics.STREAK_REPAIRED, mapOf("streak" to rep.streak))
            } else {
                val advanced = if (isToday) StreakRules.advance(prefs.lastDailyDay, dayEpoch, prefs.dailyStreak, prefs.streakShieldUsed) else null
                advancedForMilestone = advanced
                if (advanced != null) {
                    prefs.dailyStreak = advanced.streak
                    if (advanced.resetShield) prefs.streakShieldUsed = false
                    if (advanced.usedShield) {
                        prefs.streakShieldUsed = true
                        prefs.recordDailyShieldDay(dayEpoch - 1L)
                    }
                    usedShield = advanced.usedShield
                    if (advanced.streak > prefs.bestStreak) prefs.bestStreak = advanced.streak
                    prefs.lastDailyDay = dayEpoch
                    prefs.dailyStars = stars
                    prefs.dailyBlockedTaps = e.blockedTaps
                    prefs.dailyHints = e.hintsUsed
                    if (advanced.streak in PraiseDirector.STREAK_MILESTONES) {
                        streakMilestone = advanced.streak
                        music.flameWhoosh()
                        feedback.tick()
                    }
                    analytics.event(Analytics.STREAK_CLAIMED, mapOf("streak" to advanced.streak))
                } else if (isToday && stars > prefs.dailyStars) {
                    prefs.dailyStars = stars
                    prefs.dailyBlockedTaps = e.blockedTaps
                    prefs.dailyHints = e.hintsUsed
                }
            }
            val number = DailyBloom.numberFor(dailyDate)
            analytics.event(Analytics.DAILY_COMPLETE, mapOf("number" to number, "stars" to stars))
            Outcome(
                mode = RunMode.DAILY,
                level = level,
                stars = stars,
                heartsLost = e.blockedTaps,
                hintsUsed = e.hintsUsed,
                isNewBest = advancedForMilestone != null || isRepairClear,
                coinsEarned = coinsEarned,
                dailyNumber = number,
                streak = prefs.dailyStreak,
                usedShield = usedShield,
                shareText = if (isRepairClear) {
                    null
                } else {
                    DailyBloom.shareText(
                        number = number,
                        stars = stars,
                        arrows = e.totalArrowsCount,
                        blockedTaps = e.blockedTaps,
                        hintsUsed = e.hintsUsed,
                        storeUrl = BuildConfig.STORE_URL,
                        streak = prefs.dailyStreak,
                    )
                },
                firstClearEver = wasFirstClear,
                isRepair = isRepairClear,
                checks = checks,
                gardenNameRes = R.string.daily_bloom,
                streakMilestone = streakMilestone,
            )
        }

        val nowMs = SystemClock.elapsedRealtime()
        val scheduled = if (isRepairClearOut) {
            null
        } else {
            praiseDirector.onClear(
                ClearContext(
                    stars = stars,
                    firstClearEver = wasFirstClear,
                    gardenComplete = gardenCompleteUi != null,
                    dailyStreakMilestone = streakMilestone,
                    afterRevive = e.revivesUsed > 0,
                    isDaily = mode == RunMode.DAILY,
                ),
                nowMs = nowMs,
            )
        }
        val outcome = if (scheduled != null) {
            baseOutcome.copy(
                praiseText = praiseTextFor(scheduled.line.voiceKey),
                praiseVoiceAtMs = scheduled.voiceAtMs,
            )
        } else {
            baseOutcome.copy(
                praiseText = getApplication<Application>().getString(R.string.praise_streak_saved),
                praiseVoiceAtMs = 0L,
            )
        }

        val kind = when {
            outcome.gardenComplete != null -> "garden"
            outcome.mode == RunMode.DAILY && outcome.isRepair -> "repair"
            outcome.mode == RunMode.DAILY -> "daily"
            outcome.firstClearEver -> "first"
            else -> "level"
        }
        analytics.event(
            Analytics.CELEBRATION_SHOWN,
            mapOf("kind" to kind, "stars" to stars, "level" to level),
        )
        analytics.event(Analytics.GAME_OVER, mapOf("won" to 1, "level" to level, "stars" to stars))
        _uiState.update {
            refreshHome(gameState(it)).copy(
                outcome = outcome,
                mercyHintReady = false,
                praise = null,
                failPraise = null,
                coach = null,
                coachTapMarker = null,
                tutorial = false,
                hasCoachZone = false,
                guidedArrowId = null,
                guideHandArrowId = null,
                idleGlow = false,
                hintArrowId = null,
            )
        }
        idleGlowJob?.cancel()
        if (scheduled != null) {
            val expectedSeq = boardSeq
            clearVoiceJob = viewModelScope.launch {
                val waitMs = (scheduled.voiceAtMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                if (waitMs > 0L) delay(waitMs)
                if (boardSeq != expectedSeq || _uiState.value.outcome == null) return@launch
                playPraiseAudioAndLog(scheduled.line, level)
            }
        }
        if (outcome.coinsEarned > 0) {
            maybePreloadRewarded("win_double")
            _uiState.update { it.copy(rewardedAvailable = adHost.rewardedReady || adHost.rewardedLoading) }
        }
    }

    fun watchAdToDoubleWinCoins() {
        val current = _uiState.value.outcome ?: return
        if (current.coinsDoubled || current.coinsEarned <= 0) return
        watchRewardedVideo("double_win_coins") {
            val bonus = current.coinsEarned
            prefs.coins += bonus
            _uiState.update {
                refreshHome(it).copy(outcome = current.copy(coinsEarned = current.coinsEarned + bonus, coinsDoubled = true))
            }
            toast(getApplication<Application>().getString(R.string.coins_added, bonus))
        }
    }

    // ----- hints (board + bank + rewarded ad + coins) -----------------------------------

    fun hint() {
        val e = engine ?: return
        if (_uiState.value.outcome != null || _uiState.value.failed) return
        val wasIdleGlowing = _uiState.value.idleGlow
        if (_uiState.value.coach?.target == CoachTarget.HINT) {
            _uiState.update { it.copy(coach = CoachRules.onHintUsed(it.coach)) }
        }
        onGameInteraction()
        if (_uiState.value.mercyHintReady) {
            applyHint(e, fromBank = false, afterIdleGlow = wasIdleGlowing, isMercyFree = true)
            return
        }
        val boardLeft = _uiState.value.hintsRemaining
        if (boardLeft > 0) {
            applyHint(e, fromBank = false, afterIdleGlow = wasIdleGlowing)
            if (boardLeft == 1 && prefs.hintBank == 0) {
                maybePreloadRewarded("low_hints")
            }
            return
        }
        if (prefs.hintBank > 0) {
            prefs.hintBank -= 1
            applyHint(e, fromBank = true, afterIdleGlow = wasIdleGlowing)
            if (prefs.hintBank == 0) {
                maybePreloadRewarded("low_hints")
            }
            return
        }
        _uiState.update { it.copy(showHintOfferDialog = true, idleGlow = false) }
        idleGlowJob?.cancel()
        maybePreloadRewarded("need_hints")
    }

    fun dismissHintOfferDialog() {
        _uiState.update { it.copy(showHintOfferDialog = false) }
        scheduleIdleGlow()
    }

    fun watchAdForHints() {
        _uiState.update { it.copy(showHintOfferDialog = false) }
        watchRewardedVideo("extra_hints") {
            prefs.hintBank += 2
            _uiState.update { refreshHome(it) }
            toast(getApplication<Application>().getString(R.string.hints_added, 2))
            engine?.let { hint() }
        }
    }

    fun buyHintWithCoins() {
        if (prefs.coins < Economy.HINT_COIN_COST) {
            toast(getApplication<Application>().getString(R.string.not_enough_coins))
            return
        }
        prefs.coins -= Economy.HINT_COIN_COST
        prefs.hintBank += 1
        _uiState.update { refreshHome(it).copy(showHintOfferDialog = false) }
        engine?.let { hint() } ?: toast(getApplication<Application>().getString(R.string.hints_added, 1))
    }

    private fun applyHint(
        e: GameEngine,
        fromBank: Boolean,
        afterIdleGlow: Boolean = false,
        isMercyFree: Boolean = false,
    ) {
        val id = e.useHint() ?: return
        music.hintPing()
        feedback.tap()
        if (isMercyFree) {
            analytics.event(
                Analytics.MERCY_HINT_USED,
                mapOf("level" to e.levelNumber, "fail_count" to prefs.failCount),
            )
        }
        analytics.event(
            Analytics.HINT_USED,
            mapOf(
                "level" to e.levelNumber,
                "from_bank" to fromBank,
                "after_idle_glow" to if (afterIdleGlow) 1 else 0,
                "mercy" to if (isMercyFree) 1 else 0,
            ),
        )
        val newLeft = if (fromBank || isMercyFree) {
            _uiState.value.hintsRemaining
        } else {
            (_uiState.value.hintsRemaining - 1).coerceAtLeast(0)
        }
        _uiState.update {
            refreshHome(it).copy(
                hintArrowId = id,
                hintsRemaining = newLeft,
                mercyHintReady = if (isMercyFree) false else it.mercyHintReady,
            )
        }
        saveRun()
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(HINT_MS)
            _uiState.update { if (it.hintArrowId == id) it.copy(hintArrowId = null) else it }
        }
    }

    fun toggleGrid() {
        prefs.gridOn = !prefs.gridOn
        feedback.tap()
        onGameInteraction()
        _uiState.update { it.copy(showGrid = prefs.gridOn) }
    }

    fun onGameInteraction() {
        idleGlowTracker.onInteraction(SystemClock.elapsedRealtime())
        if (_uiState.value.idleGlow) {
            _uiState.update { it.copy(idleGlow = false) }
        }
        scheduleIdleGlow()
    }

    private fun scheduleIdleGlow() {
        idleGlowJob?.cancel()
        val s = _uiState.value
        val e = engine
        val allowed = IdleGlowRules.canRunTimer(
            inForeground = inForeground,
            isGameScreen = s.screen == Screen.GAME,
            isLoadingBoard = s.isLoadingBoard,
            hasCoach = s.coach != null,
            hasOverlay = s.showHintOfferDialog || s.failed || s.outcome != null,
            isCompletedOrFailed = e == null || e.isLevelCompleted || e.isFailed,
        )
        if (!allowed) return
        val seqAtStart = boardSeq
        idleGlowJob = viewModelScope.launch {
            delay(IdleGlowRules.IDLE_DELAY_MS)
            val nowState = _uiState.value
            val nowEngine = engine ?: return@launch
            if (seqAtStart != boardSeq) return@launch
            val shouldLog = idleGlowTracker.tick(
                nowMs = SystemClock.elapsedRealtime(),
                inForeground = inForeground,
                isGameScreen = nowState.screen == Screen.GAME,
                isLoadingBoard = nowState.isLoadingBoard,
                hasCoach = nowState.coach != null,
                hasOverlay = nowState.showHintOfferDialog || nowState.failed || nowState.outcome != null,
                isCompletedOrFailed = nowEngine.isLevelCompleted || nowEngine.isFailed,
            )
            if (idleGlowTracker.isGlowing && !nowState.idleGlow) {
                _uiState.update { it.copy(idleGlow = true) }
            }
            if (shouldLog) {
                analytics.event(
                    Analytics.IDLE_GLOW_SHOWN,
                    mapOf("level" to nowEngine.levelNumber, "mode" to mode.name),
                )
            }
        }
    }

    // ----- chests, quests, achievements, shop & rewarded helper ----------------------------

    fun claimStarChest(gardenIndex: Int, threshold: Int) {
        if (prefs.isChestClaimed(gardenIndex, threshold)) return
        val g = Gardens.ALL.getOrNull(gardenIndex) ?: return
        val stars = prefs.bestStars()
        val earned = if (g.isEndless) 0 else (g.firstLevel..g.lastLevel).sumOf { stars[it] ?: 0 }
        if (earned < threshold) return
        prefs.markChestClaimed(gardenIndex, threshold)
        val c = Economy.starChestRewardCoins(threshold)
        val h = Economy.starChestRewardHints(threshold)
        prefs.coins += c
        prefs.hintBank += h
        music.chestPop()
        feedback.tick()
        _uiState.update { refreshHome(it) }
        toast(getApplication<Application>().getString(R.string.chest_claimed, c, h))
    }

    fun claimLuckyChest(doubled: Boolean) {
        val now = System.currentTimeMillis()
        val cd = adsConfig.luckyChestCooldownHours()
        if (!LuckyChestTimer.isReady(now, prefs.luckyChestLastClaimMs, cd)) return
        if (doubled) {
            watchRewardedVideo("lucky_chest_2x") {
                grantLuckyChest(120, 2)
            }
        } else {
            grantLuckyChest(60, 1)
        }
    }

    private fun grantLuckyChest(coins: Int, hints: Int) {
        prefs.luckyChestLastClaimMs = System.currentTimeMillis()
        prefs.coins += coins
        prefs.hintBank += hints
        music.chestPop()
        feedback.tick()
        analytics.event(Analytics.LUCKY_CHEST_CLAIMED, mapOf("coins" to coins, "hints" to hints))
        _uiState.update { refreshHome(it) }
        toast(getApplication<Application>().getString(R.string.chest_claimed, coins, hints))
    }

    private fun ensureQuestDay(): Long {
        val today = LocalDate.now().toEpochDay()
        if (prefs.questEpochDay != today) {
            prefs.questEpochDay = today
            prefs.questProgressCsv = "0,0,0"
            prefs.questClaimedMask = 0
            prefs.questNotifiedMask = 0
        }
        return today
    }

    private fun bumpQuestProgress(type: QuestType, delta: Int, add: Boolean) {
        val today = ensureQuestDay()
        val defs = Quests.forDay(today)
        val cur = parseQuestProgress().toMutableList()
        var changed = false
        val app = getApplication<Application>()
        var notifiedMask = prefs.questNotifiedMask
        defs.forEachIndexed { idx, q ->
            if (q.type == type) {
                val updated = if (add) cur[idx] + delta else maxOf(cur[idx], delta)
                cur[idx] = updated
                changed = true
                val bit = 1 shl idx
                if (updated >= q.target && (notifiedMask and bit) == 0 && (prefs.questClaimedMask and bit) == 0) {
                    notifiedMask = notifiedMask or bit
                    music.coinTick()
                    toast(app.getString(R.string.quest_done_toast, q.describe(app)))
                }
            }
        }
        if (notifiedMask != prefs.questNotifiedMask) prefs.questNotifiedMask = notifiedMask
        if (changed) prefs.questProgressCsv = cur.joinToString(",")
    }

    fun claimAllQuests() {
        val today = ensureQuestDay()
        val defs = Quests.forDay(today)
        val prog = parseQuestProgress()
        val mask = prefs.questClaimedMask
        val states = defs.mapIndexed { idx, q ->
            QuestProgress(q, prog.getOrElse(idx) { 0 }, (mask and (1 shl idx)) != 0)
        }
        val summary = QuestClaimRules.claimAllSummary(states, mask)
        if (summary.claimedIndices.isEmpty()) return
        prefs.questClaimedMask = summary.nextClaimedMask
        prefs.coins += summary.totalCoins
        prefs.hintBank += summary.totalHints
        music.chestPop()
        feedback.complete()
        analytics.event(Analytics.QUEST_CLAIM_ALL, mapOf("count" to summary.claimedIndices.size))
        _uiState.update { refreshHome(it) }
        val app = getApplication<Application>()
        if (summary.totalHints > 0) {
            toast(app.getString(R.string.chest_claimed, summary.totalCoins, summary.totalHints))
        } else {
            toast(app.getString(R.string.coins_added, summary.totalCoins))
        }
    }

    private fun parseQuestProgress(): List<Int> {
        val raw = prefs.questProgressCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
        return List(Quests.COUNT) { i -> raw.getOrElse(i) { 0 }.coerceAtLeast(0) }
    }

    fun claimQuest(index: Int, doubled: Boolean = false) {
        val today = ensureQuestDay()
        val defs = Quests.forDay(today)
        val q = defs.getOrNull(index) ?: return
        val prog = parseQuestProgress().getOrElse(index) { 0 }
        val mask = prefs.questClaimedMask
        if (prog < q.target || (mask and (1 shl index)) != 0) return

        val grant = { mult: Int ->
            prefs.questClaimedMask = prefs.questClaimedMask or (1 shl index)
            prefs.coins += q.rewardCoins * mult
            prefs.hintBank += q.rewardHints * mult
            feedback.complete()
            analytics.event(Analytics.QUEST_CLAIMED, mapOf("type" to q.type.name, "mult" to mult))
            _uiState.update { refreshHome(it) }
            toast(getApplication<Application>().getString(R.string.coins_added, q.rewardCoins * mult))
        }
        if (doubled) watchRewardedVideo("quest_2x") { grant(2) } else grant(1)
    }

    fun claimAchievement(id: String) {
        val def = Achievements.ALL.firstOrNull { it.id == id } ?: return
        val claimed = prefs.achievementsClaimedCsv.split(",").mapNotNull { it.trim().takeIf(String::isNotEmpty) }.toMutableSet()
        if (id in claimed) return
        val evaluated = Achievements.evaluate(
            claimedIds = claimed,
            levelsCleared = prefs.levelsCleared,
            highestLevel = maxOf(prefs.highestCleared, prefs.currentLevel - 1),
            perfectClears = prefs.perfectClears,
            arrowsEscaped = prefs.arrowsEscaped,
            bestCombo = prefs.bestCombo,
            bestStreak = prefs.bestStreak,
        )
        if (evaluated.firstOrNull { it.def.id == id }?.claimable != true) return
        claimed.add(id)
        prefs.achievementsClaimedCsv = claimed.joinToString(",")
        prefs.coins += def.rewardCoins
        prefs.hintBank += def.rewardHints
        feedback.complete()
        analytics.event(Analytics.ACHIEVEMENT_CLAIMED, mapOf("id" to id))
        _uiState.update { refreshHome(it) }
        toast(getApplication<Application>().getString(R.string.chest_claimed, def.rewardCoins, def.rewardHints))
    }

    fun onShopPreview(style: ArrowStyle) {
        analytics.event(Analytics.SHOP_PREVIEW, mapOf("style" to style.id))
    }

    fun restorePurchases() {
        feedback.tap()
        billingHost.restore { count ->
            refreshStoreAndHub()
            val app = getApplication<Application>()
            toast(app.getString(if (count > 0) R.string.restore_done else R.string.restore_none))
        }
    }

    fun selectOrUnlockStyle(style: ArrowStyle) {
        val unlocked = prefs.unlockedStyles()
        if (style.id in unlocked) {
            prefs.selectedArrowStyle = style.id
            feedback.tap()
            _uiState.update { refreshHome(it) }
            return
        }
        if (prefs.coins < style.coinCost) {
            toast(getApplication<Application>().getString(R.string.not_enough_coins))
            return
        }
        prefs.coins -= style.coinCost
        prefs.unlockStyle(style.id)
        prefs.selectedArrowStyle = style.id
        feedback.complete()
        _uiState.update { refreshHome(it) }
    }

    fun watchAdForCoins() {
        watchRewardedVideo("shop_free_coins") {
            prefs.coins += Economy.COINS_AD_TOP_UP
            prefs.hintBank += 1
            _uiState.update { refreshHome(it) }
            toast(getApplication<Application>().getString(R.string.chest_claimed, Economy.COINS_AD_TOP_UP, 1))
        }
    }

    fun purchaseRemoveAds() {
        billingHost.purchaseRemoveAds { ok ->
            analytics.event(Analytics.PURCHASE_RESULT, mapOf("product" to "remove_ads", "ok" to ok))
            if (ok) {
                prefs.adsRemoved = true
                refreshStoreAndHub()
                toast(getApplication<Application>().getString(R.string.ads_removed_thanks))
            }
        }
    }

    fun purchasePack(pack: StorePack) {
        billingHost.purchasePack(pack) { ok ->
            analytics.event(Analytics.PURCHASE_RESULT, mapOf("product" to pack.id, "ok" to ok))
            if (ok) {
                prefs.hintBank += pack.hints
                prefs.coins += pack.coins
                refreshStoreAndHub()
                toast(getApplication<Application>().getString(R.string.chest_claimed, pack.coins, pack.hints))
            }
        }
    }

    private fun watchRewardedVideo(placement: String, onGranted: () -> Unit) {
        if (_uiState.value.adBusy) return
        analytics.event(Analytics.REWARDED_OFFER, mapOf("placement" to placement))
        if (!adHost.rewardedReady && !BuildConfig.DEBUG && adsConfig.rewardedFallbackGrant()) {
            prefs.totalRewardedAdsWatched += 1
            onGranted()
            return
        }
        _uiState.update { it.copy(adBusy = true) }
        adHost.showRewarded(
            onShown = { _uiState.update { it.copy(adBusy = false) } },
            onReward = {
                prefs.totalRewardedAdsWatched += 1
                _uiState.update { it.copy(adBusy = false) }
                onGranted()
            },
            onFail = {
                _uiState.update { it.copy(adBusy = false) }
                if (adsConfig.rewardedFallbackGrant()) {
                    onGranted()
                } else {
                    toast(getApplication<Application>().getString(R.string.ad_not_ready_retry))
                }
            }
        )
    }

    // ----- reviews, notifications & updates ----------------------------------------------

    private fun maybeTriggerInAppReview(levelWon: Boolean, level: Int, perfectClear: Boolean, dailyWon: Boolean) {
        val today = LocalDate.now().toEpochDay()
        val (should, moment) = ReviewRules.evaluate(
            enabled = adsConfig.reviewPromptEnabled(),
            hasRated = reviewPrompter.hasRated(today),
            firstOpenDay = prefs.firstOpenDay,
            lastPromptDay = reviewPrompter.lastLaunchDay(),
            today = today,
            gamesPlayed = prefs.gamesPlayed,
            levelWon = levelWon,
            levelId = level,
            perfectClear = perfectClear,
            dailyWon = dailyWon,
            minDays = adsConfig.reviewMinDays(),
        )
        if (!should || moment == null) return
        analytics.event(Analytics.REVIEW_PROMPT, mapOf("action" to "requested", "moment" to moment.value))
        reviewPrompter.launchInAppReview(activityRef, today) { ok ->
            if (ok) analytics.event(Analytics.REVIEW_PROMPT, mapOf("action" to "launched", "moment" to moment.value))
        }
    }

    fun rateAppOnStore() {
        feedback.tap()
        analytics.event(Analytics.REVIEW_PROMPT, mapOf("action" to "direct_tap"))
        val launched = reviewPrompter.openPlayStore(activityRef, BuildConfig.STORE_URL)
        if (!launched) toast(getApplication<Application>().getString(R.string.could_not_open_link))
        else _uiState.update { refreshHome(it) }
    }

    fun dismissHomeRateCard() {
        prefs.homeRateCardShownCount += 1
        prefs.homeRateCardLastDay = LocalDate.now().toEpochDay()
        _uiState.update { it.copy(showHomeRateCard = false) }
    }

    fun dismissNotifCard() {
        prefs.notifCardDismissed = true
        prefs.notifCardShownCount += 1
        prefs.notifCardLastDay = LocalDate.now().toEpochDay()
        analytics.event(Analytics.NOTIF_CARD, mapOf("action" to "dismiss"))
        _uiState.update { it.copy(showNotifCard = false) }
    }

    fun onNotifPermissionResult(granted: Boolean) {
        prefs.notificationsOn = granted
        val wasFromAskSheet = _uiState.value.showNotifAskSheet
        if (wasFromAskSheet) {
            analytics.event(Analytics.NOTIF_ASK, mapOf("result" to if (granted) "granted" else "denied"))
        }
        analytics.event(Analytics.NOTIFICATION_PERMISSION, mapOf("granted" to granted))
        WinBackScheduler.reschedule(getApplication(), prefs, analytics)
        _uiState.update {
            refreshHome(it).copy(
                notificationsOn = granted,
                systemNotificationsAllowed = granted,
                showNotifCard = false,
                showNotifAskSheet = false,
            )
        }
    }

    fun logCelebrationAction(action: String, msOnScreen: Long) {
        analytics.event(
            Analytics.CELEBRATION_ACTION,
            mapOf("action" to action, "ms_on_screen" to msOnScreen),
        )
    }

    fun logFailSheetAction(action: String, cleared: Int, total: Int) {
        analytics.event(
            Analytics.FAIL_SHEET_ACTION,
            mapOf("action" to action, "cleared" to cleared, "total" to total),
        )
    }

    private fun onCelebrationClosed(closed: Outcome) {
        maybeTriggerInAppReview(
            levelWon = true,
            level = closed.level,
            perfectClear = closed.stars == Scoring.MAX_STARS,
            dailyWon = closed.mode == RunMode.DAILY,
        )
        if (closed.mode == RunMode.DAILY) {
            onDailyCelebrationClosed()
        }
    }

    fun onDailyCelebrationClosed() {
        val today = LocalDate.now().toEpochDay()
        val hasPerm = WinBackScheduler.hasSystemPermission(getApplication())
        if (NotifAskRules.shouldShow(
                dailyClearedOnce = prefs.dailyClearedOnce,
                hasPermission = hasPerm,
                reminderMinute = prefs.reminderMinute,
                askCount = prefs.notifAskCount,
                lastAskDay = prefs.notifAskLastDay,
                today = today,
            )
        ) {
            prefs.notifAskCount += 1
            prefs.notifAskLastDay = today
            analytics.event(Analytics.NOTIF_ASK, mapOf("result" to "shown"))
            _uiState.update { it.copy(showNotifAskSheet = true) }
        }
    }

    fun confirmNotifAsk(requestSystemPerm: () -> Unit) {
        feedback.tap()
        analytics.event(Analytics.NOTIF_ASK, mapOf("result" to "yes"))
        prefs.notificationsOn = true
        _uiState.update { it.copy(showNotifAskSheet = false) }
        requestSystemPerm()
    }

    fun dismissNotifAsk() {
        feedback.tap()
        analytics.event(Analytics.NOTIF_ASK, mapOf("result" to "no"))
        _uiState.update { it.copy(showNotifAskSheet = false) }
    }

    fun setReminderTime(minute: Int) {
        prefs.reminderMinute = minute
        val enabled = minute != WinBackScheduler.REMINDER_OFF_MINUTE
        prefs.notificationsOn = enabled
        feedback.tap()
        analytics.event(Analytics.REMINDER_TIME_SET, mapOf("minute" to minute))
        WinBackScheduler.reschedule(getApplication(), prefs, analytics)
        _uiState.update {
            refreshHome(it).copy(
                notificationsOn = prefs.notificationsOn,
                reminderMinute = prefs.reminderMinute,
                systemNotificationsAllowed = WinBackScheduler.hasSystemPermission(getApplication()),
            )
        }
    }

    fun onReminderOpened(kind: String) {
        analytics.event(Analytics.REMINDER_OPENED, mapOf("kind" to kind))
    }

    fun toggleNotifications() {
        prefs.notificationsOn = !prefs.notificationsOn
        feedback.tap()
        logSettingChange("reminders", prefs.notificationsOn)
        WinBackScheduler.reschedule(getApplication(), prefs, analytics)
        _uiState.update {
            refreshHome(it).copy(
                notificationsOn = prefs.notificationsOn,
                systemNotificationsAllowed = WinBackScheduler.hasSystemPermission(getApplication()),
            )
        }
    }

    fun tapUpdateBanner() {
        analytics.event(Analytics.UPDATE_TAP)
        if (updateHost.isUpdateDownloaded) updateHost.completeUpdate()
        else updateHost.startUpdate(activityRef)
    }

    // ----- debug hooks & settings --------------------------------------------------------

    fun debugAutoTap() {
        if (!BuildConfig.DEBUG) return
        val id = engine?.getHintArrowId() ?: return
        onArrowTapped(id)
    }

    fun debugWrongTap() {
        if (!BuildConfig.DEBUG) return
        val e = engine ?: return
        val stuck = e.board.activeArrows.firstOrNull { !CollisionDetector.canArrowEscape(it, e.board) } ?: return
        onArrowTapped(stuck.id)
    }

    fun debugNextGarden() {
        if (!BuildConfig.DEBUG) return
        val current = engine?.takeIf { mode == RunMode.LEVEL }?.levelNumber ?: prefs.currentLevel
        val next = Gardens.ALL.firstOrNull { it.firstLevel > current } ?: return
        prefs.currentLevel = maxOf(prefs.currentLevel, next.firstLevel)
        startLevel(next.firstLevel)
    }

    fun debugSkipFive() {
        if (!BuildConfig.DEBUG) return
        val current = engine?.takeIf { mode == RunMode.LEVEL }?.levelNumber ?: prefs.currentLevel
        val target = (current / 5 + 1) * 5
        prefs.currentLevel = maxOf(prefs.currentLevel, target)
        startLevel(target)
    }

    fun onShared() {
        feedback.tap()
        analytics.event(Analytics.SHARE_RESULT)
    }

    fun toggleSound() {
        prefs.soundOn = !prefs.soundOn
        music.setSoundOn(prefs.soundOn)
        if (!prefs.soundOn) voicePlayer.stop()
        if (inForeground) music.setPlaying(true)
        logSettingChange("sound", prefs.soundOn)
        _uiState.update { it.copy(soundOn = prefs.soundOn) }
    }

    fun toggleMusic() {
        prefs.musicOn = !prefs.musicOn
        music.setMusicOn(prefs.musicOn)
        if (inForeground) music.setPlaying(true)
        logSettingChange("music", prefs.musicOn)
        _uiState.update { it.copy(musicOn = prefs.musicOn) }
    }

    fun toggleVoice() {
        prefs.voiceOn = !prefs.voiceOn
        if (!prefs.voiceOn) {
            voicePlayer.stop()
        } else {
            feedback.tap()
        }
        logSettingChange("voice", prefs.voiceOn)
        _uiState.update { it.copy(voiceOn = prefs.voiceOn) }
    }

    fun toggleHaptics() {
        prefs.hapticsOn = !prefs.hapticsOn
        if (prefs.hapticsOn) feedback.tap()
        logSettingChange("haptics", prefs.hapticsOn)
        _uiState.update { it.copy(hapticsOn = prefs.hapticsOn) }
    }

    fun toggleReduceMotion() {
        prefs.reduceMotion = !prefs.reduceMotion
        feedback.tap()
        logSettingChange("reduce_motion", prefs.reduceMotion)
        _uiState.update { it.copy(reduceMotion = prefs.reduceMotion) }
    }

    fun toggleLargerText() {
        prefs.largerText = !prefs.largerText
        feedback.tap()
        logSettingChange("larger_text", prefs.largerText)
        _uiState.update { it.copy(largerText = prefs.largerText) }
    }

    fun onSystemMotionChanged(off: Boolean) {
        _uiState.update { if (it.systemReduceMotion == off) it else it.copy(systemReduceMotion = off) }
    }

    fun onWindowClassChanged(windowClassName: String) {
        if (lastWindowClassProp == windowClassName) return
        lastWindowClassProp = windowClassName
        analytics.setUserProperty(Analytics.PROP_WINDOW_CLASS, windowClassName)
    }

    private fun logSettingChange(setting: String, enabled: Boolean) {
        analytics.event(
            Analytics.SETTINGS_CHANGE,
            mapOf(
                "setting" to setting,
                "value" to if (enabled) 1 else 0,
                "session" to prefs.sessionCount,
            ),
        )
    }

    fun consumeToast() = _uiState.update { it.copy(toast = null) }
    private fun toast(msg: String) = _uiState.update { it.copy(toast = msg, toastSeq = it.toastSeq + 1) }

    // ----- state assembly -----------------------------------------------------------------

    private fun refreshStoreAndHub() {
        _uiState.update {
            refreshHome(it).copy(
                adsRemoved = prefs.adsRemoved,
                billingAvailable = billingHost.available,
                removeAdsPrice = billingHost.removeAdsPrice,
                storePacks = billingHost.sellablePacks,
            )
        }
    }

    private fun gameState(s: GameUiState): GameUiState {
        val e = engine ?: return s
        val isDaily = mode == RunMode.DAILY
        val garden = Gardens.forLevel(e.levelNumber)
        val bumping = e.board.activeArrows.any { it.state == ArrowState.BLOCKED }
        val maxRevives = adsConfig.maxRevivesPerBoard()
        val failed = e.isFailed && !bumping
        return s.copy(
            mode = mode,
            board = e.board,
            boardSeq = boardSeq,
            palette = if (isDaily) Palettes.DAILY else Palettes.forGarden(garden.index),
            arrowStyle = ArrowStyles.byId(prefs.selectedArrowStyle),
            level = e.levelNumber,
            gardenNameRes = garden.nameRes,
            gardenIndex = garden.index,
            gardenTier = garden.tier,
            gardenPosition = garden.positionOf(e.levelNumber),
            gardenSize = if (garden.isEndless) 0 else garden.levelCount,
            dailyNumber = if (isDaily) DailyBloom.numberFor(dailyDate) else 0,
            difficulty = difficulty,
            totalArrows = e.totalArrowsCount,
            remainingArrows = e.remainingArrowsCount,
            heartsLeft = e.heartsLeft,
            maxHeartsThisRun = Scoring.MAX_HEARTS + e.bonusHearts,
            combo = e.combo,
            failed = failed,
            revivesUsed = e.revivesUsed,
            maxRevives = maxRevives,
            canRevive = failed && e.revivesUsed < maxRevives,
            rewardedAvailable = adHost.rewardedReady || adHost.rewardedLoading,
            hintBank = prefs.hintBank,
            coins = prefs.coins,
        )
    }

    private fun refreshHome(s: GameUiState): GameUiState {
        val todayDate = LocalDate.now()
        val today = todayDate.toEpochDay()
        val questDay = ensureQuestDay()
        val e = engine
        val saved = e != null && !e.isLevelCompleted && !e.isFailed && e.escapeOrder.isNotEmpty()
        val current = prefs.currentLevel
        val garden = Gardens.forLevel(current)
        val stars = prefs.bestStars()
        val gardenStars = if (garden.isEndless) 0 else (garden.firstLevel..garden.lastLevel).sumOf { stars[it] ?: 0 }
        val dailyDone = prefs.lastDailyDay == today
        val streak = StreakRules.current(prefs.lastDailyDay, today, prefs.dailyStreak, prefs.streakShieldUsed)
        val streakState = StreakRules.state(prefs.lastDailyDay, today, prefs.dailyStreak, prefs.streakShieldUsed, prefs.streakRepairDay)
        val repairDayEpoch = if (streakState == StreakRules.StreakState.REPAIRABLE) today - 1L else null
        if (streakState == StreakRules.StreakState.REPAIRABLE && repairOfferLoggedDay != today) {
            repairOfferLoggedDay = today
            analytics.event(Analytics.STREAK_REPAIR_OFFERED, mapOf("streak" to prefs.dailyStreak))
        }

        val questDefs = Quests.forDay(questDay)
        val questProg = parseQuestProgress()
        val mask = prefs.questClaimedMask
        val questStates = questDefs.mapIndexed { idx, q ->
            QuestProgress(q, questProg.getOrElse(idx) { 0 }, (mask and (1 shl idx)) != 0)
        }
        val achClaimed = prefs.achievementsClaimedCsv.split(",").mapNotNull { it.trim().takeIf(String::isNotEmpty) }.toSet()
        val achStates = Achievements.evaluate(
            claimedIds = achClaimed,
            levelsCleared = prefs.levelsCleared,
            highestLevel = maxOf(prefs.highestCleared, current - 1),
            perfectClears = prefs.perfectClears,
            arrowsEscaped = prefs.arrowsEscaped,
            bestCombo = prefs.bestCombo,
            bestStreak = prefs.bestStreak,
        )

        val nowMs = System.currentTimeMillis()
        val cdHours = adsConfig.luckyChestCooldownHours()
        val chestReady = LuckyChestTimer.isReady(nowMs, prefs.luckyChestLastClaimMs, cdHours)
        val chestRem = LuckyChestTimer.remainingMs(nowMs, prefs.luckyChestLastClaimMs, cdHours)

        val hasSysNotif = WinBackScheduler.hasSystemPermission(getApplication())
        val showNotif = NotifCardRules.shouldShowHomeCard(
            dailyClearedOnce = prefs.dailyClearedOnce,
            hasPermission = hasSysNotif,
            notificationsOn = prefs.notificationsOn,
            dismissed = prefs.notifCardDismissed,
            firstOpenDay = prefs.firstOpenDay,
            today = today,
            shownCount = prefs.notifCardShownCount,
            lastCardDay = prefs.notifCardLastDay,
        )
        val showRate = ReviewRules.shouldShowHomeCard(
            enabled = adsConfig.reviewPromptEnabled(),
            hasRated = reviewPrompter.hasRated(today),
            firstOpenDay = prefs.firstOpenDay,
            sessionCount = prefs.sessionCount,
            gamesPlayed = prefs.gamesPlayed,
            shownCount = prefs.homeRateCardShownCount,
            lastCardDay = prefs.homeRateCardLastDay,
            today = today,
        )

        val reveal = HomeReveal.of(prefs.levelsCleared, prefs.highestCleared)
        val preview = when {
            reveal.dayZero -> null
            saved && mode == RunMode.LEVEL && e != null -> cropBoardForPreview(e.board)
            prefetchedLevel?.first == current -> {
                val c = cropBoardForPreview(prefetchedLevel!!.second)
                previewBoardCache = current to c
                c
            }
            previewBoardCache?.first == current -> previewBoardCache!!.second
            else -> {
                prefetchNextLevel(current)
                null
            }
        }

        return s.copy(
            currentLevel = current,
            highestCleared = prefs.highestCleared,
            reveal = reveal,
            tabsRevealedSeen = prefs.tabsRevealedSeen,
            cardsRevealedSeen = prefs.cardsRevealedSeen,
            hero = heroController.ui,
            nextBoardPreview = preview,
            hasSavedRun = saved,
            savedRunMode = if (saved) mode else null,
            savedRunLevel = e?.levelNumber ?: current,
            bestStars = stars,
            claimedChests = prefs.claimedChestsCsv.split(",").mapNotNull { it.trim().takeIf(String::isNotEmpty) }.toSet(),
            coins = prefs.coins,
            hintBank = prefs.hintBank,
            unlockedStyles = prefs.unlockedStyles(),
            selectedStyleId = prefs.selectedArrowStyle,
            arrowStyle = ArrowStyles.byId(prefs.selectedArrowStyle),
            gardenNameRes = if (s.screen == Screen.GAME) s.gardenNameRes else garden.nameRes,
            gardenIndex = if (s.screen == Screen.GAME) s.gardenIndex else garden.index,
            gardenTier = if (s.screen == Screen.GAME) s.gardenTier else garden.tier,
            gardenPosition = if (s.screen == Screen.GAME) s.gardenPosition else garden.positionOf(current),
            gardenSize = if (s.screen == Screen.GAME) s.gardenSize else if (garden.isEndless) 0 else garden.levelCount,
            gardenStars = gardenStars,
            gardenMaxStars = if (garden.isEndless) 0 else garden.levelCount * Scoring.MAX_STARS,
            palette = if (s.screen == Screen.GAME) s.palette else Palettes.forGarden(garden.index),
            dailyHistory = prefs.dailyHistory(),
            dailyShieldDays = prefs.dailyShieldDays(),
            dailyNumber = if (s.screen == Screen.GAME && s.mode == RunMode.DAILY) s.dailyNumber else DailyBloom.numberFor(todayDate),
            dailyDoneToday = dailyDone,
            dailyStarsToday = if (dailyDone) prefs.dailyStars else 0,
            dailyBlockedToday = if (dailyDone) prefs.dailyBlockedTaps else 0,
            dailyHintsToday = if (dailyDone) prefs.dailyHints else 0,
            dailyArrows = dailyArrowsFor(todayDate),
            dailyStreak = streak,
            bestStreak = prefs.bestStreak,
            streakShieldReady = StreakRules.shieldAvailable(streak, prefs.streakShieldUsed),
            streakState = streakState,
            repairDayEpoch = repairDayEpoch,
            dailyClearedOnce = prefs.dailyClearedOnce,
            reminderMinute = prefs.reminderMinute,
            usualReminderHour = WinBackScheduler.usualHour(prefs.playHoursCsv),
            levelsCleared = prefs.levelsCleared,
            perfectClears = prefs.perfectClears,
            bestCombo = prefs.bestCombo,
            arrowsEscaped = prefs.arrowsEscaped,
            totalRevivesUsed = prefs.totalRevivesUsed,
            quests = questStates,
            achievements = achStates,
            luckyChestReady = chestReady,
            luckyChestRemainingMs = chestRem,
            showHomeRateCard = showRate,
            showNotifCard = showNotif,
            adsRemoved = prefs.adsRemoved,
            billingAvailable = billingHost.available,
            removeAdsPrice = billingHost.removeAdsPrice,
            storePacks = billingHost.sellablePacks,
        )
    }

    private fun dailyArrowsFor(date: LocalDate): Int {
        val seed = DailyBloom.seedFor(date)
        dailyArrowsCache?.let { if (it.first == seed) return it.second }
        val n = DailyBloom.board(date).totalArrows
        dailyArrowsCache = seed to n
        return n
    }

    // ----- resume -------------------------------------------------------------------------

    private fun saveRun() {
        val e = engine ?: return
        if (e.isLevelCompleted || e.isFailed || _uiState.value.outcome != null) { prefs.savedRun = null; return }
        prefs.savedRun = RunCodec.encode(
            SavedRun(
                mode = mode,
                level = e.levelNumber,
                dateSeed = if (mode == RunMode.DAILY) DailyBloom.seedFor(dailyDate) else 0L,
                escapeOrder = e.escapeOrder,
                blockedTaps = e.blockedTaps,
                hintsUsed = e.hintsUsed,
            )
        )
    }

    private fun restoreSavedRun() {
        val run = RunCodec.decode(prefs.savedRun) ?: return
        val today = LocalDate.now()
        if (run.mode == RunMode.DAILY && run.dateSeed != DailyBloom.seedFor(today)) { prefs.savedRun = null; return }
        val board = if (run.mode == RunMode.DAILY) DailyBloom.board(today) else PuzzleGenerator.generateLevel(run.level)
        val e = GameEngine(board, if (run.mode == RunMode.DAILY) PuzzleGenerator.DAILY_LEVEL_NUMBER else run.level)
        val fullBoardDifficulty = PuzzleStats.difficultyOf(board)
        e.restore(run.escapeOrder, run.blockedTaps, run.hintsUsed)
        if (e.isLevelCompleted || e.isFailed || e.escapeOrder.isEmpty()) { prefs.savedRun = null; return }
        mode = run.mode
        dailyDate = today
        engine = e
        boardSeq++
        difficulty = fullBoardDifficulty
        _uiState.update { gameState(it).copy(hintsRemaining = (HINTS_PER_BOARD - run.hintsUsed).coerceAtLeast(0)) }
    }

    fun onHeroPressed(arrowId: Int?) {
        if (arrowId == null) return
        if (!heroController.isInteractiveArrow(arrowId)) return
        music.pressTick()
        feedback.tick()
    }

    fun onHeroTap(arrowId: Int) {
        val nowMs = SystemClock.elapsedRealtime()
        val outcome = heroController.tap(
            arrowId = arrowId,
            heroPraised = prefs.heroPraised,
            nowMs = nowMs,
        )
        when (outcome) {
            is HeroTapOutcome.Escaped -> {
                if (!heroTapLogged) {
                    heroTapLogged = true
                    analytics.event(
                        Analytics.HERO_BOARD_TAP,
                        mapOf(
                            "ms_since_open" to (nowMs - appOpenElapsedMs).coerceAtLeast(0L),
                            "result" to "escaped",
                        ),
                    )
                }
                music.escapeNote(outcome.combo, outcome.arrowHeadCol, outcome.boardCols)
                music.petalPuff()
                feedback.tick()
                _uiState.update { it.copy(hero = outcome.ui) }
                outcome.praiseLine?.let { line ->
                    prefs.heroPraised = true
                    decideVoiceBucketIfNeeded(atPraiseMoment = true)
                    val played = voicePlayer.play(line.voiceKey, line.take)
                    analytics.event(
                        Analytics.PRAISE_SHOWN,
                        mapOf(
                            "kind" to line.kind.analyticsValue,
                            "line" to line.voiceKey,
                            "tier" to line.tier,
                            "voice" to if (played) 1 else 0,
                            "level" to 0,
                        ),
                    )
                    val seqNow = outcome.ui.praise?.seq ?: 0L
                    heroPraiseJob?.cancel()
                    heroPraiseJob = viewModelScope.launch {
                        delay(HeroBoardController.HERO_PRAISE_MS)
                        val cleared = heroController.clearPraise(seqNow)
                        _uiState.update { it.copy(hero = cleared) }
                    }
                }
                if (outcome.isCompleted) {
                    val reduceMotionNow = _uiState.value.reduceMotion || _uiState.value.systemReduceMotion
                    val cascadeMs = if (reduceMotionNow) REDUCE_MOTION_COMPLETE_DELAY_MS else COMPLETE_DELAY_MS
                    heroResetJob?.cancel()
                    heroResetJob = viewModelScope.launch {
                        delay(cascadeMs + HeroBoardController.RESET_AFTER_CASCADE_MS)
                        val resetUi = heroController.resetAfterClear()
                        _uiState.update { it.copy(hero = resetUi) }
                    }
                }
            }

            is HeroTapOutcome.Blocked -> {
                if (!heroTapLogged) {
                    heroTapLogged = true
                    analytics.event(
                        Analytics.HERO_BOARD_TAP,
                        mapOf(
                            "ms_since_open" to (nowMs - appOpenElapsedMs).coerceAtLeast(0L),
                            "result" to "blocked",
                        ),
                    )
                }
                music.blockedThud()
                feedback.double()
                _uiState.update { it.copy(hero = outcome.ui) }
                heroCaptionJob?.cancel()
                heroCaptionJob = viewModelScope.launch {
                    delay(HeroBoardController.BLOCKED_CAPTION_MS)
                    val cleared = heroController.clearBlockedCaption()
                    _uiState.update { it.copy(hero = cleared) }
                }
            }

            HeroTapOutcome.Ignored -> Unit
        }
    }

    fun markRevealStageSeen(stage: String) {
        val level = maxOf(prefs.levelsCleared, prefs.highestCleared)
        when (stage) {
            "tabs" -> {
                if (prefs.tabsRevealedSeen) return
                prefs.tabsRevealedSeen = true
                analytics.event(Analytics.HOME_REVEAL, mapOf("stage" to "tabs", "level" to level))
                _uiState.update { it.copy(tabsRevealedSeen = true) }
            }
            "daily_chest" -> {
                if (prefs.cardsRevealedSeen) return
                prefs.cardsRevealedSeen = true
                analytics.event(Analytics.HOME_REVEAL, mapOf("stage" to "daily_chest", "level" to level))
                _uiState.update { it.copy(cardsRevealedSeen = true) }
            }
        }
    }

    fun onHeroBoardEscape(firstEver: Boolean, level: Int = 1) {
        val line = praiseDirector.onHeroEscape(firstEver, SystemClock.elapsedRealtime()) ?: return
        emitChainOrHeroPraise(line, level)
    }

    private fun emitChainOrHeroPraise(line: PraiseLine, level: Int) {
        val text = praiseTextFor(line.voiceKey)
        praiseSeq++
        val seqNow = praiseSeq
        _uiState.update { it.copy(praise = PraiseUi(text, seqNow)) }
        praiseClearJob?.cancel()
        praiseClearJob = viewModelScope.launch {
            delay(PRAISE_DISPLAY_MS)
            _uiState.update { if (it.praise?.seq == seqNow) it.copy(praise = null) else it }
        }
        playPraiseAudioAndLog(line, level)
    }

    private fun playPraiseAudioAndLog(line: PraiseLine, level: Int) {
        decideVoiceBucketIfNeeded(atPraiseMoment = true)
        val played = voicePlayer.play(line.voiceKey, line.take)
        analytics.event(
            Analytics.PRAISE_SHOWN,
            mapOf(
                "kind" to line.kind.analyticsValue,
                "line" to line.voiceKey,
                "tier" to line.tier,
                "voice" to if (played) 1 else 0,
                "level" to level,
            ),
        )
    }

    private fun decideVoiceBucketIfNeeded(atPraiseMoment: Boolean) {
        if (prefs.voiceBucket.isNotEmpty()) return
        val rcActivated = AdsConfig.remoteConfigActivated
        if (!isUpgradeInstall && !rcActivated && !atPraiseMoment) return
        val decision = decideVoiceDefault(
            isUpgrade = isUpgradeInstall,
            rcActivated = rcActivated,
            rcValue = adsConfig.voiceDefault(),
        )
        prefs.voiceBucket = decision.bucket
        if (!prefs.hasExplicitVoiceSetting) {
            prefs.voiceOn = decision.voiceOn
            _uiState.update { it.copy(voiceOn = decision.voiceOn) }
        }
        analytics.setUserProperty(Analytics.PROP_VOICE_BUCKET, decision.bucket)
        AdsConfig.removeActivationListener(rcActivationListener)
    }

    @StringRes
    private fun praiseResForKey(voiceKey: String): Int = when (voiceKey) {
        "nice" -> R.string.praise_nice
        "great" -> R.string.praise_great
        "excellent" -> R.string.praise_excellent
        "awesome" -> R.string.praise_awesome
        "unstoppable" -> R.string.praise_unstoppable
        "fabulous" -> R.string.praise_fabulous
        "great_job" -> R.string.praise_great_job
        "well_done" -> R.string.praise_well_done
        "you_did_it" -> R.string.praise_you_did_it
        "brilliant" -> R.string.praise_brilliant
        "on_a_roll" -> R.string.praise_on_a_roll
        "amazing_streak" -> R.string.praise_amazing_streak
        "what_a_comeback" -> R.string.praise_what_a_comeback
        "full_bloom" -> R.string.praise_full_bloom
        "so_close" -> R.string.praise_so_close
        else -> R.string.praise_nice
    }

    private fun praiseTextFor(voiceKey: String): String =
        getApplication<Application>().getString(praiseResForKey(voiceKey))

    companion object {
        private const val COMPLETE_DELAY_MS = 900L
        private const val REDUCE_MOTION_COMPLETE_DELAY_MS = 400L
        private const val HINT_MS = 4000L
        private const val PRAISE_DISPLAY_MS = 1600L
    }
}
