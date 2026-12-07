package com.aweagle.arrowbloom.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.aweagle.arrowbloom.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Single telemetry seam. Ships [FirebaseAnalyticsHost] only when [BuildConfig.ANALYTICS_ENABLED]
 * AND Firebase is configured (`google-services.json` present); otherwise fails gracefully to no-op.
 */
interface Analytics {
    fun event(name: String, params: Map<String, Any?> = emptyMap())
    fun recordError(t: Throwable) {}
    fun setUserProperty(key: String, value: String) {}

    companion object {
        const val LEVEL_START = "level_start"
        const val LEVEL_COMPLETE = "level_complete"
        const val LEVEL_FAILED = "level_failed"
        const val DAILY_START = "daily_start"
        const val DAILY_COMPLETE = "daily_complete"
        const val FIRST_ESCAPE = "first_escape"
        const val BLOCKED_TAP = "blocked_tap"
        const val HINT_USED = "hint_used"
        const val UNDO = "undo"
        const val SHARE_RESULT = "share_result"

        // Engagement, Monetization, Notifications & Lifecycle (Block Bloom v1.20.3 parity)
        const val TUTORIAL_BEGIN = "tutorial_begin"
        const val TUTORIAL_COMPLETE = "tutorial_complete"
        const val FIRST_CLEAR = "first_clear"
        const val GAME_START = "game_start"
        const val GAME_OVER = "game_over"
        const val REVIVE_OFFERED = "revive_offered"
        const val REVIVE_USED = "revive_used"
        const val REWARDED_OFFER = "rewarded_offer"
        const val AD_ADAPTER_INIT = "ad_adapter_init"
        const val AD_REQUESTED = "ad_requested"
        const val AD_LOADED = "ad_loaded"
        const val AD_FAILED_TO_LOAD = "ad_failed_to_load"
        const val AD_SHOWN = "ad_shown"
        const val AD_REWARD_EARNED = "ad_reward_earned"
        const val LUCKY_CHEST_CLAIMED = "lucky_chest_claimed"
        const val QUEST_CLAIMED = "quest_claimed"
        const val ACHIEVEMENT_CLAIMED = "achievement_claimed"
        const val STREAK_CLAIMED = "streak_claimed"
        const val REVIEW_PROMPT = "review_prompt"
        const val NOTIFICATION_PERMISSION = "notification_permission"
        const val NOTIF_CARD = "notif_card"
        const val REMINDER_SCHEDULED = "reminder_scheduled"
        const val REMINDER_SHOWN = "reminder_shown"
        const val REMINDER_OPENED = "reminder_opened"
        const val UPDATE_AVAILABLE = "update_available"
        const val UPDATE_TAP = "update_tap"
        const val PURCHASE_RESULT = "purchase_result"
        const val SETTINGS_CHANGE = "settings_change"
        const val PRAISE_SHOWN = "praise_shown"
        const val PROP_VOICE_BUCKET = "voice_bucket"
        const val PROP_WINDOW_CLASS = "window_class"
        const val BOARD_ZOOM = "board_zoom"
        const val HERO_BOARD_TAP = "hero_board_tap"
        const val HOME_REVEAL = "home_reveal"
        const val IDLE_GLOW_SHOWN = "idle_glow_shown"
        const val STREAK_REPAIR_OFFERED = "streak_repair_offered"
        const val STREAK_REPAIRED = "streak_repaired"
        const val NOTIF_ASK = "notif_ask"
        const val REMINDER_TIME_SET = "reminder_time_set"
        const val RETURN_GIFT = "return_gift"
        const val QUEST_CLAIM_ALL = "quest_claim_all"
        const val SHOP_PREVIEW = "shop_preview"
        const val CELEBRATION_SHOWN = "celebration_shown"
        const val CELEBRATION_ACTION = "celebration_action"
        const val FAIL_SHEET_ACTION = "fail_sheet_action"
        const val MERCY_HINT_USED = "mercy_hint_used"

        fun create(context: Context): Analytics =
            if (BuildConfig.ANALYTICS_ENABLED && hasFirebase(context)) FirebaseAnalyticsHost(context) else NoOpAnalytics

        fun hasFirebase(context: Context): Boolean = runCatching {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty()
        }.getOrDefault(false)

        fun flagString(enabled: Boolean): String = if (enabled) "1" else "0"

        internal fun debugLog(name: String, params: Map<String, Any?>) {
            if (!BuildConfig.DEBUG) return
            runCatching { Log.i("ArrowAnalytics", "$name $params") }
        }
    }
}

object NoOpAnalytics : Analytics {
    override fun event(name: String, params: Map<String, Any?>) {
        Analytics.debugLog(name, params)
    }

    override fun setUserProperty(key: String, value: String) {
        Analytics.debugLog("user_property", mapOf(key to value))
    }
}

class FirebaseAnalyticsHost(context: Context) : Analytics {
    private val fa = runCatching { FirebaseAnalytics.getInstance(context.applicationContext) }.getOrNull()
    private val crash = runCatching { FirebaseCrashlytics.getInstance() }.getOrNull()

    override fun event(name: String, params: Map<String, Any?>) {
        Analytics.debugLog(name, params)
        runCatching { fa?.logEvent(name, params.toBundle()) }
    }

    override fun recordError(t: Throwable) {
        runCatching { crash?.recordException(t) }
    }

    override fun setUserProperty(key: String, value: String) {
        Analytics.debugLog("user_property", mapOf(key to value))
        runCatching {
            fa?.setUserProperty(key, value)
            crash?.setCustomKey(key, value)
        }
    }

    private fun Map<String, Any?>.toBundle(): Bundle = Bundle().apply {
        for ((k, v) in this@toBundle) when (v) {
            null -> {}
            is String -> putString(k, v)
            is Int -> putLong(k, v.toLong())
            is Long -> putLong(k, v)
            is Float -> putDouble(k, v.toDouble())
            is Double -> putDouble(k, v)
            is Boolean -> putLong(k, if (v) 1L else 0L)
            else -> putString(k, v.toString())
        }
    }
}
