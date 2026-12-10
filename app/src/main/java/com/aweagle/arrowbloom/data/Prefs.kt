package com.aweagle.arrowbloom.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.aweagle.arrowbloom.engine.Scoring

/**
 * Every persisted value of the game, in one SharedPreferences file. The internal constructor
 * takes any [SharedPreferences], so the rules that read and write these values are tested on
 * the JVM with an in-memory fake. Nothing here leaves the device.
 */
class Prefs internal constructor(private val sp: SharedPreferences) {

    constructor(context: Context) : this(context.getSharedPreferences(FILE, Context.MODE_PRIVATE))

    // ----- Journey progress -----------------------------------------------

    /** The level the player is on (the first not yet cleared, or the one being replayed). */
    var currentLevel: Int
        get() = sp.getInt(KEY_LEVEL, 1).coerceAtLeast(1)
        set(value) = sp.edit { putInt(KEY_LEVEL, value.coerceAtLeast(1)) }

    /** Highest level ever cleared; 0 until the first clear. */
    var highestCleared: Int
        get() = sp.getInt(KEY_HIGHEST, 0)
        set(value) = sp.edit { putInt(KEY_HIGHEST, value.coerceAtLeast(0)) }

    /** Best stars per level, as "level:stars" pairs. */
    var bestStarsCsv: String
        get() = sp.getString(KEY_STARS, "") ?: ""
        set(value) = sp.edit { putString(KEY_STARS, value) }

    fun bestStars(): Map<Int, Int> =
        bestStarsCsv.split(",").mapNotNull { part ->
            val kv = part.split(":")
            val level = kv.getOrNull(0)?.trim()?.toIntOrNull() ?: return@mapNotNull null
            val stars = kv.getOrNull(1)?.trim()?.toIntOrNull() ?: return@mapNotNull null
            level to stars.coerceIn(0, Scoring.MAX_STARS)
        }.toMap()

    /** Records [stars] for [level] if better than before; returns true when it was. */
    fun recordStars(level: Int, stars: Int): Boolean {
        val all = bestStars().toMutableMap()
        val previous = all[level] ?: 0
        if (stars <= previous) return false
        all[level] = stars
        bestStarsCsv = all.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        return true
    }

    // ----- Daily Bloom + streak --------------------------------------------

    /** Epoch day of the last completed Daily Bloom, or -1. */
    var lastDailyDay: Long
        get() = sp.getLong(KEY_DAILY_DAY, -1L)
        set(value) = sp.edit { putLong(KEY_DAILY_DAY, value) }

    var dailyStars: Int
        get() = sp.getInt(KEY_DAILY_STARS, 0)
        set(value) = sp.edit { putInt(KEY_DAILY_STARS, value.coerceIn(0, Scoring.MAX_STARS)) }

    var dailyBlockedTaps: Int
        get() = sp.getInt(KEY_DAILY_BLOCKED, 0)
        set(value) = sp.edit { putInt(KEY_DAILY_BLOCKED, value.coerceAtLeast(0)) }

    /** Hints used on the best Daily Bloom run of the day (each costs a star). */
    var dailyHints: Int
        get() = sp.getInt(KEY_DAILY_HINTS, 0)
        set(value) = sp.edit { putInt(KEY_DAILY_HINTS, value.coerceAtLeast(0)) }

    var dailyStreak: Int
        get() = sp.getInt(KEY_STREAK, 0)
        set(value) = sp.edit { putInt(KEY_STREAK, value.coerceAtLeast(0)) }

    var bestStreak: Int
        get() = sp.getInt(KEY_BEST_STREAK, 0)
        set(value) = sp.edit { putInt(KEY_BEST_STREAK, value.coerceAtLeast(0)) }

    var streakShieldUsed: Boolean
        get() = sp.getBoolean(KEY_SHIELD_USED, false)
        set(value) = sp.edit { putBoolean(KEY_SHIELD_USED, value) }

    // ----- Lifetime statistics -----------------------------------------------

    var levelsCleared: Int
        get() = sp.getInt(KEY_LEVELS_CLEARED, 0)
        set(value) = sp.edit { putInt(KEY_LEVELS_CLEARED, value.coerceAtLeast(0)) }

    var arrowsEscaped: Int
        get() = sp.getInt(KEY_ARROWS, 0)
        set(value) = sp.edit { putInt(KEY_ARROWS, value.coerceAtLeast(0)) }

    var bestCombo: Int
        get() = sp.getInt(KEY_BEST_COMBO, 0)
        set(value) = sp.edit { putInt(KEY_BEST_COMBO, value.coerceAtLeast(0)) }

    var perfectClears: Int
        get() = sp.getInt(KEY_PERFECT, 0)
        set(value) = sp.edit { putInt(KEY_PERFECT, value.coerceAtLeast(0)) }

    // ----- Economy, Chests, Styles & Calendar -------------------------------

    var coins: Int
        get() = sp.getInt(KEY_COINS, 100)
        set(value) = sp.edit { putInt(KEY_COINS, value.coerceAtLeast(0)) }

    /** Bonus hints banked from Star Chests, Quests, Rewarded Ads, or Shop. */
    var hintBank: Int
        get() = sp.getInt(KEY_HINT_BANK, 2)
        set(value) = sp.edit { putInt(KEY_HINT_BANK, value.coerceAtLeast(0)) }

    var selectedArrowStyle: String
        get() = sp.getString(KEY_STYLE_SELECTED, "INK") ?: "INK"
        set(value) = sp.edit { putString(KEY_STYLE_SELECTED, value) }

    var unlockedStylesCsv: String
        get() = sp.getString(KEY_STYLES_UNLOCKED, "INK") ?: "INK"
        set(value) = sp.edit { putString(KEY_STYLES_UNLOCKED, value) }

    fun unlockedStyles(): Set<String> =
        unlockedStylesCsv.split(",").mapNotNull { it.trim().takeIf(String::isNotEmpty) }.toSet() + "INK"

    fun unlockStyle(id: String) {
        val set = unlockedStyles() + id
        unlockedStylesCsv = set.joinToString(",")
    }

    var claimedChestsCsv: String
        get() = sp.getString(KEY_CHESTS_CLAIMED, "") ?: ""
        set(value) = sp.edit { putString(KEY_CHESTS_CLAIMED, value) }

    fun isChestClaimed(gardenIndex: Int, starThreshold: Int): Boolean =
        "$gardenIndex:$starThreshold" in claimedChestsCsv.split(",")

    fun markChestClaimed(gardenIndex: Int, starThreshold: Int) {
        val key = "$gardenIndex:$starThreshold"
        val cur = claimedChestsCsv.split(",").mapNotNull { it.trim().takeIf(String::isNotEmpty) }.toMutableSet()
        if (cur.add(key)) claimedChestsCsv = cur.joinToString(",")
    }

    /** History of completed Daily Blooms: "epochDay:stars" pairs for the Monthly Calendar. */
    var dailyHistoryCsv: String
        get() = sp.getString(KEY_DAILY_HISTORY, "") ?: ""
        set(value) = sp.edit { putString(KEY_DAILY_HISTORY, value) }

    fun dailyHistory(): Map<Long, Int> =
        dailyHistoryCsv.split(",").mapNotNull { part ->
            val kv = part.split(":")
            val d = kv.getOrNull(0)?.trim()?.toLongOrNull() ?: return@mapNotNull null
            val s = kv.getOrNull(1)?.trim()?.toIntOrNull() ?: return@mapNotNull null
            d to s.coerceIn(1, Scoring.MAX_STARS)
        }.toMap()

    fun recordDailyHistory(epochDay: Long, stars: Int) {
        val map = dailyHistory().toMutableMap()
        val prev = map[epochDay] ?: 0
        if (stars > prev) {
            map[epochDay] = stars.coerceIn(1, Scoring.MAX_STARS)
            dailyHistoryCsv = map.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        }
    }

    var dailyShieldDaysCsv: String
        get() = sp.getString(KEY_DAILY_SHIELD_DAYS, "") ?: ""
        set(value) = sp.edit { putString(KEY_DAILY_SHIELD_DAYS, value) }

    fun dailyShieldDays(): Set<Long> =
        dailyShieldDaysCsv.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()

    fun recordDailyShieldDay(epochDay: Long) {
        val days = dailyShieldDays().toMutableSet()
        if (days.add(epochDay)) {
            dailyShieldDaysCsv = days.sorted().joinToString(",")
        }
    }

    // ----- Daily Quests, Lucky Chest & Achievements --------------------------

    var questEpochDay: Long
        get() = sp.getLong(KEY_QUEST_DAY, -1L)
        set(value) = sp.edit { putLong(KEY_QUEST_DAY, value) }

    var questProgressCsv: String
        get() = sp.getString(KEY_QUEST_PROG, "0,0,0") ?: "0,0,0"
        set(value) = sp.edit { putString(KEY_QUEST_PROG, value) }

    var questClaimedMask: Int
        get() = sp.getInt(KEY_QUEST_MASK, 0)
        set(value) = sp.edit { putInt(KEY_QUEST_MASK, value.coerceAtLeast(0)) }

    var achievementsClaimedCsv: String
        get() = sp.getString(KEY_ACH_CLAIMED, "") ?: ""
        set(value) = sp.edit { putString(KEY_ACH_CLAIMED, value) }

    var luckyChestLastClaimMs: Long
        get() = sp.getLong(KEY_CHEST_LAST_MS, 0L)
        set(value) = sp.edit { putLong(KEY_CHEST_LAST_MS, value.coerceAtLeast(0L)) }

    // ----- Engagement, Notifications, Ads & Analytics Metadata ---------------

    var firstOpenDay: Long
        get() = sp.getLong(KEY_FIRST_OPEN_DAY, 0L)
        set(value) = sp.edit { putLong(KEY_FIRST_OPEN_DAY, value.coerceAtLeast(0L)) }

    var sessionCount: Int
        get() = sp.getInt(KEY_SESSION_COUNT, 0)
        set(value) = sp.edit { putInt(KEY_SESSION_COUNT, value.coerceAtLeast(0)) }

    var gamesPlayed: Int
        get() = sp.getInt(KEY_GAMES_PLAYED, 0)
        set(value) = sp.edit { putInt(KEY_GAMES_PLAYED, value.coerceAtLeast(0)) }

    var adsRemoved: Boolean
        get() = sp.getBoolean(KEY_ADS_REMOVED, false)
        set(value) = sp.edit { putBoolean(KEY_ADS_REMOVED, value) }

    var bannerConsecutiveFailures: Int
        get() = sp.getInt(KEY_BANNER_FAILS, 0)
        set(value) = sp.edit { putInt(KEY_BANNER_FAILS, value.coerceAtLeast(0)) }

    var bannerCooldownUntilMs: Long
        get() = sp.getLong(KEY_BANNER_COOLDOWN_MS, 0L)
        set(value) = sp.edit { putLong(KEY_BANNER_COOLDOWN_MS, value.coerceAtLeast(0L)) }

    var bannerCooldownLevel: Int
        get() = sp.getInt(KEY_BANNER_COOLDOWN_LEVEL, 0)
        set(value) = sp.edit { putInt(KEY_BANNER_COOLDOWN_LEVEL, value.coerceAtLeast(0)) }

    var notificationsOn: Boolean
        get() = sp.getBoolean(KEY_NOTIF_ON, true)
        set(value) = sp.edit { putBoolean(KEY_NOTIF_ON, value) }

    var notifCardShownCount: Int
        get() = sp.getInt(KEY_NOTIF_CARD_SHOWN, 0)
        set(value) = sp.edit { putInt(KEY_NOTIF_CARD_SHOWN, value.coerceAtLeast(0)) }

    var notifCardLastDay: Long
        get() = sp.getLong(KEY_NOTIF_CARD_DAY, 0L)
        set(value) = sp.edit { putLong(KEY_NOTIF_CARD_DAY, value.coerceAtLeast(0L)) }

    var notifCardDismissed: Boolean
        get() = sp.getBoolean(KEY_NOTIF_CARD_DISMISSED, false)
        set(value) = sp.edit { putBoolean(KEY_NOTIF_CARD_DISMISSED, value) }

    var homeRateCardShownCount: Int
        get() = sp.getInt(KEY_RATE_CARD_SHOWN, 0)
        set(value) = sp.edit { putInt(KEY_RATE_CARD_SHOWN, value.coerceAtLeast(0)) }

    var homeRateCardLastDay: Long
        get() = sp.getLong(KEY_RATE_CARD_DAY, 0L)
        set(value) = sp.edit { putLong(KEY_RATE_CARD_DAY, value.coerceAtLeast(0L)) }

    var playHoursCsv: String
        get() = sp.getString(KEY_PLAY_HOURS, "") ?: ""
        set(value) = sp.edit { putString(KEY_PLAY_HOURS, value) }

    var lastReminderMode: String
        get() = sp.getString(KEY_REMINDER_MODE, "streak_winback") ?: "streak_winback"
        set(value) = sp.edit { putString(KEY_REMINDER_MODE, value) }

    var lastReminderVariant: String
        get() = sp.getString(KEY_REMINDER_VARIANT, "A") ?: "A"
        set(value) = sp.edit { putString(KEY_REMINDER_VARIANT, value) }

    var lastReminderPlanSig: String
        get() = sp.getString(KEY_REMINDER_SIG, "") ?: ""
        set(value) = sp.edit { putString(KEY_REMINDER_SIG, value) }

    var totalRevivesUsed: Int
        get() = sp.getInt(KEY_TOTAL_REVIVES, 0)
        set(value) = sp.edit { putInt(KEY_TOTAL_REVIVES, value.coerceAtLeast(0)) }

    var totalRewardedAdsWatched: Int
        get() = sp.getInt(KEY_TOTAL_REWARDED, 0)
        set(value) = sp.edit { putInt(KEY_TOTAL_REWARDED, value.coerceAtLeast(0)) }

    // ----- Settings ----------------------------------------------------------

    var soundOn: Boolean
        get() = sp.getBoolean(KEY_SOUND, true)
        set(value) = sp.edit { putBoolean(KEY_SOUND, value) }

    var musicOn: Boolean
        get() = sp.getBoolean(KEY_MUSIC, true)
        set(value) = sp.edit { putBoolean(KEY_MUSIC, value) }

    var hapticsOn: Boolean
        get() = sp.getBoolean(KEY_HAPTICS, true)
        set(value) = sp.edit { putBoolean(KEY_HAPTICS, value) }

    var reduceMotion: Boolean
        get() = sp.getBoolean(KEY_REDUCE_MOTION, false)
        set(value) = sp.edit { putBoolean(KEY_REDUCE_MOTION, value) }

    var largerText: Boolean
        get() = sp.getBoolean(KEY_LARGER_TEXT, false)
        set(value) = sp.edit { putBoolean(KEY_LARGER_TEXT, value) }

    var voiceOn: Boolean
        get() = sp.getBoolean(KEY_VOICE_ON, true)
        set(value) = sp.edit { putBoolean(KEY_VOICE_ON, value) }

    var voiceBucket: String
        get() = sp.getString(KEY_VOICE_BUCKET, "") ?: ""
        set(value) = sp.edit { putString(KEY_VOICE_BUCKET, value) }

    val hasExplicitVoiceSetting: Boolean
        get() = sp.contains(KEY_VOICE_ON)

    var settingsNewSeen: Boolean
        get() = sp.getBoolean(KEY_SETTINGS_NEW_SEEN, false)
        set(value) = sp.edit { putBoolean(KEY_SETTINGS_NEW_SEEN, value) }

    var heroPraised: Boolean
        get() = sp.getBoolean(KEY_HERO_PRAISED, false)
        set(value) = sp.edit { putBoolean(KEY_HERO_PRAISED, value) }

    var blockedTaught: Boolean
        get() = sp.getBoolean(KEY_BLOCKED_TAUGHT, false)
        set(value) = sp.edit { putBoolean(KEY_BLOCKED_TAUGHT, value) }

    /** FTU guide (10 Dec 2026): the Level 2 hearts tip has been shown once. */
    var heartsTaught: Boolean
        get() = sp.getBoolean(KEY_FTU_HEARTS_TAUGHT, false)
        set(value) = sp.edit { putBoolean(KEY_FTU_HEARTS_TAUGHT, value) }

    /** FTU guide (10 Dec 2026): the Level 3 hint-bulb tip has been shown once. */
    var hintTaught: Boolean
        get() = sp.getBoolean(KEY_FTU_HINT_TAUGHT, false)
        set(value) = sp.edit { putBoolean(KEY_FTU_HINT_TAUGHT, value) }

    var tabsRevealedSeen: Boolean
        get() = sp.getBoolean(KEY_TABS_REVEALED_SEEN, false)
        set(value) = sp.edit { putBoolean(KEY_TABS_REVEALED_SEEN, value) }

    var cardsRevealedSeen: Boolean
        get() = sp.getBoolean(KEY_CARDS_REVEALED_SEEN, false)
        set(value) = sp.edit { putBoolean(KEY_CARDS_REVEALED_SEEN, value) }

    var uiV11Migrated: Boolean
        get() = sp.getBoolean(KEY_UI_V11_MIGRATED, false)
        set(value) = sp.edit { putBoolean(KEY_UI_V11_MIGRATED, value) }

    var reminderMinute: Int
        get() = sp.getInt(KEY_REMINDER_MINUTE, -1)
        set(value) = sp.edit { putInt(KEY_REMINDER_MINUTE, value) }

    var streakRepairDay: Long
        get() = sp.getLong(KEY_STREAK_REPAIR_DAY, -1L)
        set(value) = sp.edit { putLong(KEY_STREAK_REPAIR_DAY, value) }

    var dailyClearedOnce: Boolean
        get() = sp.getBoolean(KEY_DAILY_CLEARED_ONCE, false)
        set(value) = sp.edit { putBoolean(KEY_DAILY_CLEARED_ONCE, value) }

    var notifAskCount: Int
        get() = sp.getInt(KEY_NOTIF_ASK_COUNT, 0)
        set(value) = sp.edit { putInt(KEY_NOTIF_ASK_COUNT, value.coerceAtLeast(0)) }

    var notifAskLastDay: Long
        get() = sp.getLong(KEY_NOTIF_ASK_LAST_DAY, 0L)
        set(value) = sp.edit { putLong(KEY_NOTIF_ASK_LAST_DAY, value.coerceAtLeast(0L)) }

    var lastActiveDay: Long
        get() = sp.getLong(KEY_LAST_ACTIVE_DAY, 0L)
        set(value) = sp.edit { putLong(KEY_LAST_ACTIVE_DAY, value.coerceAtLeast(0L)) }

    var returnGiftDay: Long
        get() = sp.getLong(KEY_RETURN_GIFT_DAY, 0L)
        set(value) = sp.edit { putLong(KEY_RETURN_GIFT_DAY, value.coerceAtLeast(0L)) }

    var questNotifiedMask: Int
        get() = sp.getInt(KEY_QUEST_NOTIFIED_MASK, 0)
        set(value) = sp.edit { putInt(KEY_QUEST_NOTIFIED_MASK, value.coerceAtLeast(0)) }

    var failKey: String
        get() = sp.getString(KEY_FAIL_KEY, "") ?: ""
        set(value) = sp.edit { putString(KEY_FAIL_KEY, value) }

    var failCount: Int
        get() = sp.getInt(KEY_FAIL_COUNT, 0)
        set(value) = sp.edit { putInt(KEY_FAIL_COUNT, value.coerceAtLeast(0)) }

    /** Faint cell grid behind the arrows (the # button on the game screen). */
    var gridOn: Boolean
        get() = sp.getBoolean(KEY_GRID, false)
        set(value) = sp.edit { putBoolean(KEY_GRID, value) }

    /** The first-level coaching has been seen through to a completed board. */
    var coached: Boolean
        get() = sp.getBoolean(KEY_COACHED, false)
        set(value) = sp.edit { putBoolean(KEY_COACHED, value) }

    // ----- Resume ------------------------------------------------------------

    /** The in-progress run (see [RunCodec]), or null. */
    var savedRun: String?
        get() = sp.getString(KEY_RUN, null)
        set(value) = sp.edit { if (value == null) remove(KEY_RUN) else putString(KEY_RUN, value) }

    companion object {
        const val FILE = "arrow_bloom_prefs"
        // "saved_level" is the key the scaffold used; kept so the first testers keep their level.
        private const val KEY_LEVEL = "saved_level"
        private const val KEY_HIGHEST = "highest_cleared"
        private const val KEY_STARS = "best_stars"
        private const val KEY_DAILY_DAY = "daily_last_day"
        private const val KEY_DAILY_STARS = "daily_stars"
        private const val KEY_DAILY_BLOCKED = "daily_blocked"
        private const val KEY_DAILY_HINTS = "daily_hints"
        private const val KEY_STREAK = "daily_streak"
        private const val KEY_BEST_STREAK = "best_streak"
        private const val KEY_SHIELD_USED = "streak_shield_used"
        private const val KEY_LEVELS_CLEARED = "levels_cleared"
        private const val KEY_ARROWS = "arrows_escaped"
        private const val KEY_BEST_COMBO = "best_combo"
        private const val KEY_PERFECT = "perfect_clears"
        private const val KEY_SOUND = "sound_on"
        private const val KEY_MUSIC = "music_on"
        private const val KEY_HAPTICS = "haptics_on"
        private const val KEY_COACHED = "coached"
        private const val KEY_GRID = "grid_on"
        private const val KEY_RUN = "saved_run"
        private const val KEY_COINS = "coins"
        private const val KEY_HINT_BANK = "hint_bank"
        private const val KEY_STYLE_SELECTED = "style_selected"
        private const val KEY_STYLES_UNLOCKED = "styles_unlocked"
        private const val KEY_CHESTS_CLAIMED = "chests_claimed"
        private const val KEY_DAILY_HISTORY = "daily_history"
        private const val KEY_QUEST_DAY = "quest_day"
        private const val KEY_QUEST_PROG = "quest_prog"
        private const val KEY_QUEST_MASK = "quest_mask"
        private const val KEY_ACH_CLAIMED = "ach_claimed"
        private const val KEY_CHEST_LAST_MS = "chest_last_ms"
        private const val KEY_FIRST_OPEN_DAY = "first_open_day"
        private const val KEY_SESSION_COUNT = "session_count"
        private const val KEY_GAMES_PLAYED = "games_played"
        private const val KEY_ADS_REMOVED = "ads_removed"
        private const val KEY_BANNER_FAILS = "banner_fails"
        private const val KEY_BANNER_COOLDOWN_MS = "banner_cooldown_ms"
        private const val KEY_BANNER_COOLDOWN_LEVEL = "banner_cooldown_level"
        private const val KEY_NOTIF_ON = "notifications_on"
        private const val KEY_NOTIF_CARD_SHOWN = "notif_card_shown"
        private const val KEY_NOTIF_CARD_DAY = "notif_card_day"
        private const val KEY_NOTIF_CARD_DISMISSED = "notif_card_dismissed"
        private const val KEY_RATE_CARD_SHOWN = "rate_card_shown"
        private const val KEY_RATE_CARD_DAY = "rate_card_day"
        private const val KEY_PLAY_HOURS = "play_hours"
        private const val KEY_REMINDER_MODE = "reminder_mode"
        private const val KEY_REMINDER_VARIANT = "reminder_variant"
        private const val KEY_REMINDER_SIG = "reminder_sig"
        private const val KEY_TOTAL_REVIVES = "total_revives"
        private const val KEY_TOTAL_REWARDED = "total_rewarded"
        private const val KEY_REDUCE_MOTION = "reduce_motion"
        private const val KEY_LARGER_TEXT = "larger_text"
        private const val KEY_VOICE_ON = "voice_on"
        private const val KEY_VOICE_BUCKET = "voice_bucket"
        private const val KEY_SETTINGS_NEW_SEEN = "settings_new_seen"
        private const val KEY_HERO_PRAISED = "hero_praised"
        private const val KEY_BLOCKED_TAUGHT = "blocked_taught"
        private const val KEY_TABS_REVEALED_SEEN = "tabs_revealed_seen"
        private const val KEY_CARDS_REVEALED_SEEN = "cards_revealed_seen"
        private const val KEY_UI_V11_MIGRATED = "ui_v11_migrated"
        private const val KEY_DAILY_SHIELD_DAYS = "daily_shield_days"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_STREAK_REPAIR_DAY = "streak_repair_day"
        private const val KEY_DAILY_CLEARED_ONCE = "daily_cleared_once"
        private const val KEY_NOTIF_ASK_COUNT = "notif_ask_count"
        private const val KEY_NOTIF_ASK_LAST_DAY = "notif_ask_last_day"
        private const val KEY_LAST_ACTIVE_DAY = "last_active_day"
        private const val KEY_RETURN_GIFT_DAY = "return_gift_day"
        private const val KEY_QUEST_NOTIFIED_MASK = "quest_notified_mask"
        private const val KEY_FAIL_KEY = "fail_key"
        private const val KEY_FAIL_COUNT = "fail_count"
        private const val KEY_FTU_HEARTS_TAUGHT = "ftu_hearts_taught"
        private const val KEY_FTU_HINT_TAUGHT = "ftu_hint_taught"
    }
}
