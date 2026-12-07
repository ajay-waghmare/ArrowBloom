package com.aweagle.arrowbloom.ui.hubs

import com.aweagle.arrowbloom.achievement.AchievementState
import com.aweagle.arrowbloom.engagement.QuestProgress
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

data class ClaimAllSummary(
    val claimedIndices: List<Int>,
    val totalCoins: Int,
    val totalHints: Int,
    val nextClaimedMask: Int,
)

/**
 * Pure helpers for Quests, Calendar milestones, and Reminder time formatting (S6 §3.2–3.6).
 */
object QuestClaimRules {

    private val MILESTONES = listOf(7, 30, 100)

    fun claimAllSummary(quests: List<QuestProgress>, currentMask: Int): ClaimAllSummary {
        var nextMask = currentMask
        var coins = 0
        var hints = 0
        val indices = mutableListOf<Int>()
        quests.forEachIndexed { idx, qp ->
            val bit = 1 shl idx
            if (qp.claimable && (currentMask and bit) == 0) {
                nextMask = nextMask or bit
                coins += qp.quest.rewardCoins
                hints += qp.quest.rewardHints
                indices.add(idx)
            }
        }
        return ClaimAllSummary(
            claimedIndices = indices,
            totalCoins = coins,
            totalHints = hints,
            nextClaimedMask = nextMask,
        )
    }

    fun nextAchievement(achievements: List<AchievementState>): AchievementState? =
        achievements
            .filter { !it.claimed }
            .maxByOrNull { if (it.claimable) 2f else it.fraction }

    fun nextMilestone(streak: Int): Int? = MILESTONES.firstOrNull { it > streak }

    fun formatTime(hour: Int, minute: Int, locale: Locale = Locale.getDefault()): String {
        val t = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        return t.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))
    }
}
