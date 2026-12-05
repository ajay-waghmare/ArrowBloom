package com.aweagle.arrowbloom.engagement

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.aweagle.arrowbloom.analytics.Analytics
import com.aweagle.arrowbloom.data.Prefs
import java.time.LocalDate

/** Day-1+ review & Home Play Store card rules (inherits Block Bloom vc49 fixes). */
object ReviewRules {
    const val HOME_CARD_MIN_SESSIONS = 2
    const val HOME_CARD_MAX_SHOWS = 5
    const val HOME_CARD_MIN_GAP_DAYS = 3L
    const val RATED_COOLDOWN_DAYS = 45L

    enum class Moment(val value: String) {
        PERFECT_CLEAR("perfect_clear"),
        LEVEL_WIN("level_win"),
        DAILY_BLOOM("daily_bloom"),
        RETURNING_MILESTONE("returning_milestone"),
    }

    fun evaluate(
        enabled: Boolean,
        hasRated: Boolean,
        firstOpenDay: Long,
        lastPromptDay: Long,
        today: Long,
        gamesPlayed: Int,
        levelWon: Boolean,
        levelId: Int,
        perfectClear: Boolean,
        dailyWon: Boolean,
        minDays: Long = 5L,
    ): Pair<Boolean, Moment?> {
        if (!enabled || hasRated) return false to null
        if (firstOpenDay <= 0L || today <= firstOpenDay) return false to null
        if (lastPromptDay > 0L && (today - lastPromptDay) < minDays.coerceAtLeast(1L)) return false to null
        if (gamesPlayed < 3) return false to null
        return when {
            perfectClear && levelId >= 2 -> true to Moment.PERFECT_CLEAR
            levelWon && levelId >= 2 -> true to Moment.LEVEL_WIN
            dailyWon -> true to Moment.DAILY_BLOOM
            gamesPlayed >= 5 && levelWon -> true to Moment.RETURNING_MILESTONE
            else -> false to null
        }
    }

    fun shouldShowHomeCard(
        enabled: Boolean,
        hasRated: Boolean,
        firstOpenDay: Long,
        sessionCount: Int,
        gamesPlayed: Int,
        shownCount: Int,
        lastCardDay: Long,
        today: Long,
    ): Boolean {
        if (!enabled || hasRated) return false
        if (firstOpenDay <= 0L || today <= firstOpenDay) return false
        if (sessionCount < HOME_CARD_MIN_SESSIONS || gamesPlayed < 3) return false
        if (shownCount >= HOME_CARD_MAX_SHOWS) return false
        if (lastCardDay > 0L && (today - lastCardDay) < HOME_CARD_MIN_GAP_DAYS) return false
        return true
    }
}

class ReviewPrompter(private val context: Context) {
    private val sp = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun hasRated(today: Long = LocalDate.now().toEpochDay()): Boolean {
        if (!sp.getBoolean(KEY_RATED, false)) return false
        val day = sp.getLong(KEY_RATED_DAY, 0L)
        if (day <= 0L) return true
        return (today - day) < ReviewRules.RATED_COOLDOWN_DAYS
    }

    fun lastLaunchDay(): Long = sp.getLong(KEY_LAST_DAY, 0L)

    fun markRated(today: Long = LocalDate.now().toEpochDay()) {
        sp.edit().putBoolean(KEY_RATED, true).putLong(KEY_RATED_DAY, today).apply()
    }

    fun launchInAppReview(activity: Activity?, today: Long = LocalDate.now().toEpochDay(), onComplete: (Boolean) -> Unit = {}) {
        // Offline 1.0.1 omits Play Core Review SDK; Home Rate Card uses direct Play Store Intent.
        onComplete(false)
    }

    fun openPlayStore(activity: Activity?, storeUrl: String): Boolean {
        val host = activity ?: context
        val pkg = context.packageName.removeSuffix(".debug")
        val launched = runCatching {
            host.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
                    .apply { if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            )
            true
        }.getOrElse {
            runCatching {
                host.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(storeUrl))
                        .apply { if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                )
                true
            }.getOrDefault(false)
        }
        if (launched) markRated()
        return launched
    }

    companion object {
        private const val PREF_NAME = "arrow_review_prompter"
        private const val KEY_RATED = "has_rated"
        private const val KEY_RATED_DAY = "rated_day"
        private const val KEY_LAST_DAY = "last_launch_day"
    }
}

object NotifCardRules {
    fun shouldShowHomeCard(
        hasPermission: Boolean,
        notificationsOn: Boolean,
        dismissed: Boolean,
        firstOpenDay: Long,
        today: Long,
        shownCount: Int,
        lastCardDay: Long,
    ): Boolean {
        if (hasPermission || !notificationsOn || dismissed) return false
        if (firstOpenDay <= 0L || today <= firstOpenDay) return false
        if (shownCount >= 3) return false
        if (lastCardDay > 0L && (today - lastCardDay) < 2L) return false
        return true
    }
}

/** Offline no-op stub: reminders/FCM stay disabled until 1.1.0 ships notification permissions. */
object WinBackScheduler {
    fun hasSystemPermission(context: Context): Boolean = true
    fun reschedule(context: Context, prefs: Prefs, analytics: Analytics? = null, nowMs: Long = System.currentTimeMillis()) = Unit
    fun cancelAll(context: Context) = Unit
}
