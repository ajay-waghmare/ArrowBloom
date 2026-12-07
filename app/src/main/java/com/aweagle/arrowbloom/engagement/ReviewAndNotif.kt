package com.aweagle.arrowbloom.engagement

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.analytics.Analytics
import com.aweagle.arrowbloom.daily.DailyBloom
import com.aweagle.arrowbloom.data.Prefs
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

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
        if (!levelWon || !perfectClear) return false to null
        return when {
            dailyWon -> true to Moment.DAILY_BLOOM
            levelId >= 2 -> true to Moment.PERFECT_CLEAR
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
        // Offline 1.0.2 omits Play Core Review SDK; Home Rate Card uses direct Play Store Intent.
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
        dailyClearedOnce: Boolean,
        hasPermission: Boolean,
        notificationsOn: Boolean,
        dismissed: Boolean,
        firstOpenDay: Long,
        today: Long,
        shownCount: Int,
        lastCardDay: Long,
    ): Boolean {
        if (!dailyClearedOnce) return false
        if (hasPermission || !notificationsOn || dismissed) return false
        if (firstOpenDay <= 0L || today <= firstOpenDay) return false
        if (shownCount >= 3) return false
        if (lastCardDay > 0L && (today - lastCardDay) < 2L) return false
        return true
    }
}

object NotifAskRules {
    const val MAX_ASKS = 3
    const val MIN_GAP_DAYS = 7L

    fun shouldShow(
        dailyClearedOnce: Boolean,
        hasPermission: Boolean,
        reminderMinute: Int,
        askCount: Int,
        lastAskDay: Long,
        today: Long,
    ): Boolean {
        if (!dailyClearedOnce || hasPermission) return false
        if (reminderMinute == WinBackScheduler.REMINDER_OFF_MINUTE) return false
        if (askCount >= MAX_ASKS) return false
        if (lastAskDay > 0L && (today - lastAskDay) < MIN_GAP_DAYS) return false
        return true
    }
}

object ReturnGiftRules {
    const val MIN_DAYS_AWAY = 3L
    const val RETURN_HINTS = 1

    fun daysAwayForGift(lastActiveDay: Long, today: Long, returnGiftDay: Long): Int? {
        if (lastActiveDay <= 0L || today <= lastActiveDay) return null
        val diff = today - lastActiveDay
        if (diff < MIN_DAYS_AWAY || returnGiftDay == today) return null
        return diff.toInt()
    }
}

object NotificationChannels {
    const val WINBACK_ID = "winback"
    const val NEWS_ID = "news"

    fun ensureAll(context: Context) = Unit
}

data class PlannedNotice(
    val kind: Kind,
    val triggerAtMillis: Long,
    val titleRes: Int,
    val textRes: Int,
    val streakArg: Int = 0,
    val dailyNumberArg: Int = 0,
    val variant: String = "A",
) {
    enum class Kind(val requestCode: Int) { DAILY_CHALLENGE(2001), STREAK_GUARD(2002), WIN_BACK(2003) }
}

object WinBackScheduler {
    private const val DEFAULT_HOUR = 19
    const val REMINDER_USUAL_MINUTE = -1
    const val REMINDER_OFF_MINUTE = -2

    fun hasSystemPermission(context: Context): Boolean = true

    fun usualHour(csv: String): Int {
        val hours = csv.split(",").mapNotNull { it.trim().toIntOrNull() }
        if (hours.size < 3) return DEFAULT_HOUR
        val freq = hours.groupingBy { it.coerceIn(9, 21) }.eachCount()
        return freq.maxByOrNull { it.value }?.key ?: DEFAULT_HOUR
    }

    fun resolvedTime(reminderMinute: Int, playHoursCsv: String): Pair<Int, Int>? {
        if (reminderMinute == REMINDER_OFF_MINUTE) return null
        return if (reminderMinute in 0 until 24 * 60) {
            (reminderMinute / 60) to (reminderMinute % 60)
        } else {
            usualHour(playHoursCsv) to 0
        }
    }

    fun plan(
        notificationsOn: Boolean,
        hasPermission: Boolean,
        reminderMinute: Int,
        playHoursCsv: String,
        dailyStreak: Int,
        lastDailyDay: Long,
        reminderVariant: String = "A",
        nowMs: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<PlannedNotice> {
        if (!notificationsOn || !hasPermission) return emptyList()
        val (hour, minute) = resolvedTime(reminderMinute, playHoursCsv) ?: return emptyList()
        val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        val tomorrow = today.plusDays(1)
        val winBackDay = today.plusDays(3)
        val tomorrowAt = tomorrow.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
        val winBackAt = winBackDay.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
        val tomorrowDailyNumber = DailyBloom.numberFor(tomorrow)

        val nextNotice = if (dailyStreak >= 3 && lastDailyDay == today.toEpochDay()) {
            PlannedNotice(
                kind = PlannedNotice.Kind.STREAK_GUARD,
                triggerAtMillis = tomorrowAt,
                titleRes = R.string.notif_streak_title,
                textRes = R.string.notif_streak_text,
                streakArg = dailyStreak,
                dailyNumberArg = tomorrowDailyNumber,
                variant = reminderVariant,
            )
        } else {
            PlannedNotice(
                kind = PlannedNotice.Kind.DAILY_CHALLENGE,
                triggerAtMillis = tomorrowAt,
                titleRes = R.string.notif_daily_title,
                textRes = if (dailyStreak >= 2) R.string.notif_daily_text_streak else R.string.notif_daily_text,
                streakArg = dailyStreak,
                dailyNumberArg = tomorrowDailyNumber,
                variant = reminderVariant,
            )
        }

        val winBack = PlannedNotice(
            kind = PlannedNotice.Kind.WIN_BACK,
            triggerAtMillis = winBackAt,
            titleRes = R.string.notif_winback_title,
            textRes = R.string.notif_winback_text,
            dailyNumberArg = DailyBloom.numberFor(winBackDay),
            variant = reminderVariant,
        )

        return listOf(nextNotice, winBack)
    }

    fun reschedule(context: Context, prefs: Prefs, analytics: Analytics? = null, nowMs: Long = System.currentTimeMillis()) = Unit

    fun cancelAll(context: Context) = Unit
}

object WinBackReceiver {
    const val EXTRA_FROM_REMINDER = "from_reminder"
}
