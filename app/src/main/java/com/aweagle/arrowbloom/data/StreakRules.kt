package com.aweagle.arrowbloom.data

/**
 * Daily Bloom streak rules, pure so they are unit-tested.
 *
 * A day counts when the Daily Bloom is completed. Once a streak reaches [SHIELD_MIN_STREAK],
 * one missed day is forgiven; the shield is spent on use and comes back only after the streak
 * resets and climbs to the threshold again. Below [SHIELD_MIN_STREAK] (or when the shield is
 * spent), a single missed day can still be repaired by clearing yesterday before local midnight.
 */
object StreakRules {

    const val SHIELD_MIN_STREAK = 7

    enum class StreakState { NONE, ACTIVE, SHIELDED, REPAIRABLE, BROKEN }

    data class Outcome(val streak: Int, val usedShield: Boolean, val resetShield: Boolean)

    fun shieldAvailable(streak: Int, shieldUsed: Boolean): Boolean = !shieldUsed && streak >= SHIELD_MIN_STREAK

    /**
     * @param lastDay epoch day of the last completed Daily Bloom, or -1 if never.
     * @return null when today is already counted; otherwise the new streak.
     */
    fun advance(lastDay: Long, today: Long, streak: Int, shieldUsed: Boolean): Outcome? {
        if (lastDay == today) return null
        val gap = if (lastDay < 0) Long.MAX_VALUE else today - lastDay
        return when {
            gap == 1L -> Outcome(streak + 1, usedShield = false, resetShield = false)
            gap == 2L && shieldAvailable(streak, shieldUsed) -> Outcome(streak + 1, usedShield = true, resetShield = false)
            else -> Outcome(1, usedShield = false, resetShield = true)
        }
    }

    /** The streak as it stands today without completing anything: broken if two days passed (one with a shield). */
    fun current(lastDay: Long, today: Long, streak: Int, shieldUsed: Boolean): Int {
        if (lastDay < 0) return 0
        val gap = today - lastDay
        return when {
            gap <= 1L -> streak
            gap == 2L && shieldAvailable(streak, shieldUsed) -> streak
            else -> 0
        }
    }

    /** Where the streak stands today before anything is played (S6 §3.5). */
    fun state(
        lastDay: Long,
        today: Long,
        streak: Int,
        shieldUsed: Boolean,
        repairUsedForDay: Long,
    ): StreakState {
        if (lastDay < 0 || streak <= 0) return StreakState.NONE
        val gap = today - lastDay
        return when {
            gap <= 1L -> StreakState.ACTIVE
            gap == 2L && shieldAvailable(streak, shieldUsed) -> StreakState.SHIELDED
            gap == 2L && repairUsedForDay != today - 1L -> StreakState.REPAIRABLE
            else -> StreakState.BROKEN
        }
    }

    /** Clearing yesterday's board today keeps the streak: yesterday counts, then today can count too. */
    fun repair(lastDay: Long, today: Long, streak: Int): Outcome {
        if (lastDay < 0 || streak <= 0 || today - lastDay != 2L) {
            return Outcome(streak = 1, usedShield = false, resetShield = true)
        }
        return Outcome(streak = streak + 1, usedShield = false, resetShield = false)
    }
}
