package com.aweagle.arrowbloom.data

import com.aweagle.arrowbloom.engine.Difficulty
import com.aweagle.arrowbloom.engine.Scoring

/**
 * Pure progression economy: coin payouts, star chest thresholds, and revive/hint costs.
 */
object Economy {

    const val REVIVE_COIN_COST = 150
    const val HINT_COIN_COST = 80
    const val DAILY_ARCHIVE_COIN_COST = 100
    const val COINS_AD_TOP_UP = 120

    val STAR_CHEST_THRESHOLDS = listOf(15, 30, 50, 80, 100)

    fun coinsForClear(level: Int, stars: Int, difficulty: Difficulty, isDaily: Boolean): Int {
        val base = when {
            isDaily -> 60
            level >= 1000 -> 35
            level >= 300 -> 28
            level >= 100 -> 22
            else -> 15
        }
        val starBonus = stars.coerceIn(1, Scoring.MAX_STARS) * 4
        val perfectBonus = if (stars == Scoring.MAX_STARS) 12 else 0
        val diffBonus = when (difficulty) {
            Difficulty.EASY -> 0
            Difficulty.NORMAL -> 4
            Difficulty.HARD -> 8
            Difficulty.EXPERT -> 14
            Difficulty.MASTER -> 20
            Difficulty.GRANDMASTER -> 28
        }
        return base + starBonus + perfectBonus + diffBonus
    }

    fun starChestRewardCoins(threshold: Int): Int = when (threshold) {
        15 -> 80
        30 -> 120
        50 -> 180
        80 -> 260
        100 -> 400
        else -> 100
    }

    fun starChestRewardHints(threshold: Int): Int = when (threshold) {
        15 -> 1
        30 -> 1
        50 -> 2
        80 -> 2
        100 -> 4
        else -> 1
    }
}
