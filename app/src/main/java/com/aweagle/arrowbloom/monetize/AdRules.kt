package com.aweagle.arrowbloom.monetize

import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

/** Pure lifecycle rules for Rewarded ads (55m cache freshness, 60s failure backoff). */
object RewardedRules {
    const val MAX_AD_AGE_MS = 55 * 60 * 1000L
    const val BACKOFF_DELAY_MS = 60 * 1000L

    fun fresh(ageMs: Long): Boolean = ageMs < MAX_AD_AGE_MS
    fun backoffOver(now: Long, lastFail: Long): Boolean = lastFail <= 0L || (now - lastFail) >= BACKOFF_DELAY_MS
}

/** Pure retry backoff rules for Interstitial ads (when Remote Config enables them). */
object InterstitialRules {
    fun retryAllowed(now: Long, lastFail: Long, consecutiveFailures: Int): Boolean {
        if (lastFail <= 0L || consecutiveFailures <= 0) return true
        val waitMs = when {
            consecutiveFailures == 1 -> 30_000L
            consecutiveFailures == 2 -> 120_000L
            else -> 600_000L
        }
        return (now - lastFail) >= waitMs
    }
}

/** Pure exponential backoff rules for Banner NO_FILL cooldown (`30m -> 2h -> 6h` capped after 3 misses). */
object BannerRules {
    const val MAX_CONSECUTIVE_FAILURES = 3
    const val NO_FILL_COOLDOWN_MS = 30 * 60_000L
    const val COOLDOWN_L2_MS = 2 * 60 * 60_000L
    const val MAX_COOLDOWN_MS = 6 * 60 * 60_000L
    const val MAX_COOLDOWN_LEVEL = 3

    data class BackoffState(
        val consecutiveFailures: Int = 0,
        val cooldownUntilMs: Long = 0L,
        val cooldownLevel: Int = 0,
    )

    /** Escalating cooldown duration for [level]: 1 -> 30m, 2 -> 2h, 3+ -> 6h. */
    fun cooldownDurationMs(level: Int): Long = when {
        level <= 1 -> NO_FILL_COOLDOWN_MS
        level == 2 -> COOLDOWN_L2_MS
        else -> MAX_COOLDOWN_MS
    }

    fun isSuppressed(nowMs: Long, cooldownUntilMs: Long): Boolean {
        if (cooldownUntilMs <= 0L) return false
        if (cooldownUntilMs - nowMs > MAX_COOLDOWN_MS) return false
        return nowMs < cooldownUntilMs
    }

    fun onLoaded(): BackoffState = BackoffState(0, 0L, 0)

    @JvmOverloads
    fun onFailed(nowMs: Long, currentFailures: Int, currentCooldownLevel: Int = 0): BackoffState {
        val level = currentCooldownLevel.coerceAtLeast(0)
        val next = currentFailures.coerceAtLeast(0) + 1
        return if (next >= MAX_CONSECUTIVE_FAILURES) {
            val nextLevel = (level + 1).coerceAtMost(MAX_COOLDOWN_LEVEL)
            BackoffState(0, nowMs + cooldownDurationMs(nextLevel), nextLevel)
        } else {
            BackoffState(next, 0L, level)
        }
    }
}

/** Remote Config keys & safe defaults. Banner/Interstitial default OFF for Rewarded-first retention. */
object AdsRules {
    const val KEY_BANNER = "ads_banner_enabled"
    const val KEY_INTERSTITIAL = "ads_interstitial_enabled"
    const val KEY_INTERSTITIAL_INTERVAL = "ads_interstitial_interval"
    const val KEY_INTERSTITIAL_MIN_GAP_S = "ads_interstitial_min_gap_s"
    const val KEY_MAX_REVIVES_PER_BOARD = "ads_max_revives_per_board"
    const val KEY_LUCKY_CHEST_COOLDOWN_HOURS = "lucky_chest_cooldown_hours"
    const val KEY_REWARDED_FALLBACK_GRANT = "ads_rewarded_fallback_grant"
    const val KEY_MEDIATION_ENABLED = "ads_mediation_enabled"
    const val KEY_REMINDER_MODE = "reminder_mode"
    const val KEY_REMINDER_VARIANT = "reminder_variant"
    const val KEY_REVIEW_PROMPT_ENABLED = "review_prompt_enabled"
    const val KEY_REVIEW_MIN_DAYS = "review_min_days"
    const val KEY_MIN_VERSION = "min_supported_version_code"
    const val KEY_VOICE_DEFAULT = "voice_default"

    const val DEFAULT_BANNER = false
    const val DEFAULT_INTERSTITIAL = false
    const val DEFAULT_INTERSTITIAL_INTERVAL = 4
    const val DEFAULT_INTERSTITIAL_MIN_GAP_S = 150L
    const val DEFAULT_MAX_REVIVES_PER_BOARD = 3
    const val DEFAULT_LUCKY_CHEST_COOLDOWN_HOURS = 1L
    const val DEFAULT_REWARDED_FALLBACK_GRANT = false
    const val DEFAULT_MEDIATION_ENABLED = true
    const val DEFAULT_REMINDER_MODE = "streak_winback"
    const val DEFAULT_REMINDER_VARIANT = "A"
    const val DEFAULT_REVIEW_PROMPT_ENABLED = true
    const val DEFAULT_REVIEW_MIN_DAYS = 5L
    const val DEFAULT_MIN_VERSION = 1L
    const val DEFAULT_VOICE_DEFAULT = true
}

class AdsConfig {
    private fun rc(): FirebaseRemoteConfig? = runCatching {
        if (FirebaseApp.getApps(appContext ?: return null).isEmpty()) null else FirebaseRemoteConfig.getInstance()
    }.getOrNull()

    fun mediationEnabled(): Boolean = readBool(AdsRules.KEY_MEDIATION_ENABLED, AdsRules.DEFAULT_MEDIATION_ENABLED)
    fun bannerEnabled(): Boolean = readBool(AdsRules.KEY_BANNER, AdsRules.DEFAULT_BANNER)
    fun interstitialEnabled(): Boolean = readBool(AdsRules.KEY_INTERSTITIAL, AdsRules.DEFAULT_INTERSTITIAL)
    fun rewardedFallbackGrant(): Boolean = readBool(AdsRules.KEY_REWARDED_FALLBACK_GRANT, AdsRules.DEFAULT_REWARDED_FALLBACK_GRANT)
    fun reviewPromptEnabled(): Boolean = readBool(AdsRules.KEY_REVIEW_PROMPT_ENABLED, AdsRules.DEFAULT_REVIEW_PROMPT_ENABLED)
    fun voiceDefault(): Boolean = readBool(AdsRules.KEY_VOICE_DEFAULT, AdsRules.DEFAULT_VOICE_DEFAULT)

    fun maxRevivesPerBoard(): Int = readLong(AdsRules.KEY_MAX_REVIVES_PER_BOARD, AdsRules.DEFAULT_MAX_REVIVES_PER_BOARD.toLong()).toInt().coerceIn(1, 5)
    fun luckyChestCooldownHours(): Long = readLong(AdsRules.KEY_LUCKY_CHEST_COOLDOWN_HOURS, AdsRules.DEFAULT_LUCKY_CHEST_COOLDOWN_HOURS).coerceAtLeast(1L)
    fun reviewMinDays(): Long = readLong(AdsRules.KEY_REVIEW_MIN_DAYS, AdsRules.DEFAULT_REVIEW_MIN_DAYS).coerceAtLeast(1L)
    fun minSupportedVersionCode(): Int = readLong(AdsRules.KEY_MIN_VERSION, AdsRules.DEFAULT_MIN_VERSION).toInt().coerceAtLeast(1)
    fun reminderMode(): String = readStr(AdsRules.KEY_REMINDER_MODE, AdsRules.DEFAULT_REMINDER_MODE)
    fun reminderVariant(): String = readStr(AdsRules.KEY_REMINDER_VARIANT, AdsRules.DEFAULT_REMINDER_VARIANT)

    private fun readBool(key: String, fallback: Boolean): Boolean =
        runCatching { rc()?.getBoolean(key) ?: fallback }.getOrDefault(fallback)

    private fun readLong(key: String, fallback: Long): Long =
        runCatching {
            val v = rc()?.getLong(key) ?: return fallback
            if (v > 0L) v else fallback
        }.getOrDefault(fallback)

    private fun readStr(key: String, fallback: String): String =
        runCatching { rc()?.getString(key)?.takeIf(String::isNotBlank) ?: fallback }.getOrDefault(fallback)

    companion object {
        @Volatile
        var appContext: android.content.Context? = null

        @Volatile
        var remoteConfigActivated: Boolean = false
            private set

        private val activationListeners = java.util.concurrent.CopyOnWriteArrayList<() -> Unit>()

        fun addActivationListener(listener: () -> Unit) {
            activationListeners.add(listener)
            if (remoteConfigActivated) listener()
        }

        fun removeActivationListener(listener: () -> Unit) {
            activationListeners.remove(listener)
        }

        fun markRemoteConfigActivated() {
            remoteConfigActivated = true
            for (listener in activationListeners) listener()
        }
    }
}
