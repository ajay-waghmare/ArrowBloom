package com.aweagle.arrowbloom.analytics

import android.content.Context

/**
 * Single telemetry seam. Ships strictly as [NoOpAnalytics] in offline-safe builds.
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

        fun create(context: Context): Analytics = NoOpAnalytics

        fun flagString(enabled: Boolean): String = if (enabled) "1" else "0"
    }
}

object NoOpAnalytics : Analytics {
    override fun event(name: String, params: Map<String, Any?>) = Unit
}
