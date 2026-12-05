package com.aweagle.arrowbloom.monetize

/**
 * Pure cooldown math for the Lucky Bloom Chest (hourly free coins + optional 2x rewarded video).
 */
object LuckyChestTimer {

    const val DEFAULT_COOLDOWN_HOURS = 1L

    fun cooldownMs(cooldownHours: Long = DEFAULT_COOLDOWN_HOURS): Long =
        cooldownHours.coerceAtLeast(1L) * 3_600_000L

    fun isReady(nowMs: Long, lastClaimMs: Long, cooldownHours: Long = DEFAULT_COOLDOWN_HOURS): Boolean {
        if (lastClaimMs <= 0L) return true
        return (nowMs - lastClaimMs) >= cooldownMs(cooldownHours)
    }

    fun remainingMs(nowMs: Long, lastClaimMs: Long, cooldownHours: Long = DEFAULT_COOLDOWN_HOURS): Long {
        if (lastClaimMs <= 0L) return 0L
        return (cooldownMs(cooldownHours) - (nowMs - lastClaimMs)).coerceAtLeast(0L)
    }
}
