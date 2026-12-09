package com.aweagle.arrowbloom.achievement

import androidx.annotation.StringRes
import com.aweagle.arrowbloom.R

enum class AchievementMetric {
    LEVELS_CLEARED,
    PERFECT_CLEARS,
    ARROWS_ESCAPED,
    BEST_COMBO,
    DAILY_STREAK,
    HIGHEST_LEVEL,
}

data class AchievementDef(
    val id: String,
    @StringRes val titleRes: Int,
    val metric: AchievementMetric,
    val target: Int,
    val rewardCoins: Int,
    val rewardHints: Int = 0,
)

data class AchievementState(
    val def: AchievementDef,
    val current: Int,
    val claimed: Boolean,
) {
    val unlocked: Boolean get() = current >= def.target
    val claimable: Boolean get() = unlocked && !claimed
    val fraction: Float get() = (current.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)
}

object Achievements {
    val ALL: List<AchievementDef> = listOf(
        AchievementDef("lvl_10", R.string.ach_lvl_10, AchievementMetric.LEVELS_CLEARED, 10, 100, 1),
        AchievementDef("lvl_50", R.string.ach_lvl_50, AchievementMetric.LEVELS_CLEARED, 50, 220, 2),
        AchievementDef("lvl_200", R.string.ach_lvl_200, AchievementMetric.LEVELS_CLEARED, 200, 450, 3),
        AchievementDef("lvl_500", R.string.ach_lvl_500, AchievementMetric.HIGHEST_LEVEL, 500, 750, 5),
        AchievementDef("lvl_1000", R.string.ach_lvl_1000, AchievementMetric.HIGHEST_LEVEL, 1000, 1200, 8),
        AchievementDef("lvl_2000", R.string.ach_lvl_2000, AchievementMetric.HIGHEST_LEVEL, 2000, 2500, 12),
        // The 40,000-level journey (9 Dec 2026): milestones past the original 2,000.
        AchievementDef("lvl_10000", R.string.ach_lvl_10000, AchievementMetric.HIGHEST_LEVEL, 10_000, 5000, 15),
        AchievementDef("lvl_20000", R.string.ach_lvl_20000, AchievementMetric.HIGHEST_LEVEL, 20_000, 8000, 20),
        AchievementDef("lvl_40000", R.string.ach_lvl_40000, AchievementMetric.HIGHEST_LEVEL, 40_000, 15000, 30),
        AchievementDef("perf_10", R.string.ach_perf_10, AchievementMetric.PERFECT_CLEARS, 10, 180, 1),
        AchievementDef("perf_50", R.string.ach_perf_50, AchievementMetric.PERFECT_CLEARS, 50, 420, 3),
        AchievementDef("arrow_500", R.string.ach_arrow_500, AchievementMetric.ARROWS_ESCAPED, 500, 140, 1),
        AchievementDef("arrow_5000", R.string.ach_arrow_5000, AchievementMetric.ARROWS_ESCAPED, 5000, 500, 4),
        AchievementDef("combo_10", R.string.ach_combo_10, AchievementMetric.BEST_COMBO, 10, 150, 1),
        AchievementDef("combo_25", R.string.ach_combo_25, AchievementMetric.BEST_COMBO, 25, 360, 2),
        AchievementDef("streak_7", R.string.ach_streak_7, AchievementMetric.DAILY_STREAK, 7, 250, 2),
        AchievementDef("streak_30", R.string.ach_streak_30, AchievementMetric.DAILY_STREAK, 30, 800, 5),
    )

    fun evaluate(
        claimedIds: Set<String>,
        levelsCleared: Int,
        highestLevel: Int,
        perfectClears: Int,
        arrowsEscaped: Int,
        bestCombo: Int,
        bestStreak: Int,
    ): List<AchievementState> = ALL.map { def ->
        val value = when (def.metric) {
            AchievementMetric.LEVELS_CLEARED -> levelsCleared
            AchievementMetric.PERFECT_CLEARS -> perfectClears
            AchievementMetric.ARROWS_ESCAPED -> arrowsEscaped
            AchievementMetric.BEST_COMBO -> bestCombo
            AchievementMetric.DAILY_STREAK -> bestStreak
            AchievementMetric.HIGHEST_LEVEL -> highestLevel
        }
        AchievementState(def = def, current = value, claimed = def.id in claimedIds)
    }
}
