package com.aweagle.arrowbloom.engagement

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.aweagle.arrowbloom.MainActivity
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.analytics.Analytics
import com.aweagle.arrowbloom.daily.DailyBloom
import com.aweagle.arrowbloom.data.Prefs
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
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
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onComplete(false)
            return
        }
        val mgr = runCatching { ReviewManagerFactory.create(context.applicationContext) }.getOrNull() ?: run {
            onComplete(false)
            return
        }
        mgr.requestReviewFlow().addOnSuccessListener { info ->
            mgr.launchReviewFlow(activity, info).addOnCompleteListener {
                sp.edit().putLong(KEY_LAST_DAY, today).apply()
                onComplete(true)
            }
        }.addOnFailureListener {
            onComplete(false)
        }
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

    fun ensureAll(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        runCatching {
            if (nm.getNotificationChannel(WINBACK_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(WINBACK_ID, context.getString(R.string.notif_channel_reminders), NotificationManager.IMPORTANCE_DEFAULT)
                        .apply { description = context.getString(R.string.notif_channel_reminders_desc) }
                )
            }
            if (nm.getNotificationChannel(NEWS_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(NEWS_ID, context.getString(R.string.notif_channel_news), NotificationManager.IMPORTANCE_DEFAULT)
                        .apply { description = context.getString(R.string.notif_channel_news_desc) }
                )
            }
        }
    }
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

    fun hasSystemPermission(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        return true
    }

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

    fun reschedule(context: Context, prefs: Prefs, analytics: Analytics? = null, nowMs: Long = System.currentTimeMillis()) {
        val app = context.applicationContext
        NotificationChannels.ensureAll(app)
        cancelAll(app)
        val notices = plan(
            notificationsOn = prefs.notificationsOn,
            hasPermission = hasSystemPermission(app),
            reminderMinute = prefs.reminderMinute,
            playHoursCsv = prefs.playHoursCsv,
            dailyStreak = prefs.dailyStreak,
            lastDailyDay = prefs.lastDailyDay,
            reminderVariant = prefs.lastReminderVariant,
            nowMs = nowMs,
            zone = ZoneId.systemDefault(),
        )
        if (notices.isEmpty()) return

        val am = app.getSystemService(AlarmManager::class.java) ?: return
        for (n in notices) {
            runCatching { am.set(AlarmManager.RTC_WAKEUP, n.triggerAtMillis, pending(app, n)) }
        }
        val sig = notices.joinToString(";") { "${it.kind.name}:${it.triggerAtMillis / 3_600_000L}" }
        if (sig != prefs.lastReminderPlanSig) {
            prefs.lastReminderPlanSig = sig
            for (n in notices) {
                analytics?.event(Analytics.REMINDER_SCHEDULED, mapOf("kind" to n.kind.name, "streak" to prefs.dailyStreak))
            }
        }
    }

    fun cancelAll(context: Context) {
        val app = context.applicationContext
        val am = app.getSystemService(AlarmManager::class.java) ?: return
        for (k in PlannedNotice.Kind.entries) {
            runCatching { am.cancel(pending(app, PlannedNotice(k, 0L, 0, 0))) }
        }
    }

    private fun pending(context: Context, p: PlannedNotice): PendingIntent {
        val intent = Intent(context, WinBackReceiver::class.java)
            .putExtra(WinBackReceiver.EXTRA_KIND, p.kind.name)
            .putExtra(WinBackReceiver.EXTRA_TITLE_RES, p.titleRes)
            .putExtra(WinBackReceiver.EXTRA_TEXT_RES, p.textRes)
            .putExtra(WinBackReceiver.EXTRA_STREAK_ARG, p.streakArg)
            .putExtra(WinBackReceiver.EXTRA_DAILY_NUM_ARG, p.dailyNumberArg)
        return PendingIntent.getBroadcast(context, p.kind.requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}

class WinBackReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = Prefs(context)
        if (!prefs.notificationsOn || prefs.reminderMinute == WinBackScheduler.REMINDER_OFF_MINUTE || !WinBackScheduler.hasSystemPermission(context)) return
        NotificationChannels.ensureAll(context)
        val kind = intent.getStringExtra(EXTRA_KIND) ?: PlannedNotice.Kind.WIN_BACK.name
        val titleRes = intent.getIntExtra(EXTRA_TITLE_RES, R.string.app_name)
        val textRes = intent.getIntExtra(EXTRA_TEXT_RES, R.string.notif_daily_text)
        val streak = intent.getIntExtra(EXTRA_STREAK_ARG, 0)
        val dailyNum = intent.getIntExtra(EXTRA_DAILY_NUM_ARG, 0).takeIf { it > 0 } ?: DailyBloom.numberFor(LocalDate.now())
        val title = runCatching {
            when (titleRes) {
                R.string.notif_streak_title -> context.getString(titleRes, streak)
                R.string.notif_daily_title -> context.getString(titleRes, dailyNum)
                else -> context.getString(titleRes)
            }
        }.getOrDefault(context.getString(R.string.app_name))
        val text = runCatching {
            when (textRes) {
                R.string.notif_daily_text_streak -> context.getString(textRes, streak)
                else -> context.getString(textRes)
            }
        }.getOrDefault(context.getString(R.string.notif_daily_text))
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(EXTRA_FROM_REMINDER, kind),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notif = NotificationCompat.Builder(context, NotificationChannels.WINBACK_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setColor(0xFF237A4B.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val ok = try {
            NotificationManagerCompat.from(context).notify(kind.hashCode(), notif)
            true
        } catch (_: SecurityException) {
            false
        }
        if (ok) Analytics.create(context).event(Analytics.REMINDER_SHOWN, mapOf("kind" to kind))
    }

    companion object {
        const val EXTRA_KIND = "kind"
        const val EXTRA_TITLE_RES = "title_res"
        const val EXTRA_TEXT_RES = "text_res"
        const val EXTRA_STREAK_ARG = "streak_arg"
        const val EXTRA_DAILY_NUM_ARG = "daily_num_arg"
        const val EXTRA_FROM_REMINDER = "from_reminder"
    }
}

class WinBackBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val prefs = Prefs(context)
        if (!prefs.notificationsOn) return
        WinBackScheduler.reschedule(context, prefs, analytics = null)
    }
}

class BloomMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        NotificationChannels.ensureAll(this)
        if (!WinBackScheduler.hasSystemPermission(this)) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val title = message.notification?.title ?: message.data["title"] ?: getString(R.string.app_name)
        val body = message.notification?.body ?: message.data["body"] ?: getString(R.string.notif_daily_text)
        val open = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(WinBackReceiver.EXTRA_FROM_REMINDER, "fcm"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notif = NotificationCompat.Builder(this, NotificationChannels.NEWS_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setColor(0xFF237A4B.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(this).notify((System.currentTimeMillis() and 0x7FFF).toInt(), notif)
        } catch (_: SecurityException) {
            // Permission revoked mid-flight; skip quietly.
        }
    }
}
