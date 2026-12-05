package com.aweagle.arrowbloom.engagement

import android.content.Context
import com.aweagle.arrowbloom.R
import kotlin.random.Random

enum class QuestType {
    CLEAR_LEVELS,
    ESCAPE_ARROWS,
    PERFECT_CLEARS,
    REACH_COMBO,
    DAILY_BLOOM,
}

data class Quest(
    val type: QuestType,
    val target: Int,
    val rewardCoins: Int,
    val rewardHints: Int = 0,
) {
    fun describe(context: Context): String = when (type) {
        QuestType.CLEAR_LEVELS -> context.getString(R.string.quest_clear_levels, target)
        QuestType.ESCAPE_ARROWS -> context.getString(R.string.quest_escape_arrows, target)
        QuestType.PERFECT_CLEARS -> context.getString(R.string.quest_perfect_clears, target)
        QuestType.REACH_COMBO -> context.getString(R.string.quest_reach_combo, target)
        QuestType.DAILY_BLOOM -> context.getString(R.string.quest_daily_bloom)
    }
}

data class QuestProgress(
    val quest: Quest,
    val progress: Int,
    val claimed: Boolean,
) {
    val done: Boolean get() = progress >= quest.target
    val fraction: Float get() = (progress.toFloat() / quest.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    val claimable: Boolean get() = done && !claimed
}

object Quests {
    const val COUNT = 3

    /** Deterministic daily quest set from [epochDay]. */
    fun forDay(epochDay: Long): List<Quest> {
        val rng = Random(epochDay * 1_000_003L + 37L)
        val builders: List<(Random) -> Quest> = listOf(
            { r -> Quest(QuestType.CLEAR_LEVELS, 2 + r.nextInt(3), rewardCoins = 110) },
            { r -> Quest(QuestType.ESCAPE_ARROWS, 35 + r.nextInt(5) * 15, rewardCoins = 95) },
            { r -> Quest(QuestType.PERFECT_CLEARS, 1 + r.nextInt(2), rewardCoins = 140, rewardHints = 1) },
            { r -> Quest(QuestType.REACH_COMBO, 5 + r.nextInt(5), rewardCoins = 120) },
            { Quest(QuestType.DAILY_BLOOM, 1, rewardCoins = 130, rewardHints = 1) },
        )
        return builders.shuffled(rng).take(COUNT).map { it(rng) }
    }
}
