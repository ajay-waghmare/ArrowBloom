package com.aweagle.arrowbloom.monetize

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPreloadAndBannerRulesTest {

    @Test
    fun nearFailPreload_triggersOnlyAtLastHeartWithReviveAvailable() {
        assertFalse(
            AdPreloadRules.shouldPreloadRewardedOnNearFail(
                adsEnabled = true,
                heartsLeft = 2,
                canRevive = true,
                alreadyReady = false,
                currentlyLoading = false,
            )
        )
        assertTrue(
            AdPreloadRules.shouldPreloadRewardedOnNearFail(
                adsEnabled = true,
                heartsLeft = 1,
                canRevive = true,
                alreadyReady = false,
                currentlyLoading = false,
            )
        )
        assertFalse(
            AdPreloadRules.shouldPreloadRewardedOnNearFail(
                adsEnabled = true,
                heartsLeft = 1,
                canRevive = false,
                alreadyReady = false,
                currentlyLoading = false,
            )
        )
        assertFalse(
            AdPreloadRules.shouldPreloadRewardedOnNearFail(
                adsEnabled = true,
                heartsLeft = 1,
                canRevive = true,
                alreadyReady = true,
                currentlyLoading = false,
            )
        )
    }

    @Test
    fun nearWinPreload_triggersOnlyWhenThreeOrFewerArrowsRemain() {
        assertFalse(AdPreloadRules.shouldPreloadRewardedNearWin(true, 4, false, false, false))
        assertTrue(AdPreloadRules.shouldPreloadRewardedNearWin(true, 3, false, false, false))
        assertTrue(AdPreloadRules.shouldPreloadRewardedNearWin(true, 1, false, false, false))
        assertFalse(AdPreloadRules.shouldPreloadRewardedNearWin(true, 0, true, false, false))
        assertFalse(AdPreloadRules.shouldPreloadRewardedNearWin(true, 2, false, false, true))
    }

    @Test
    fun interstitialPreload_protectsFtueAndRewardedRuns() {
        assertFalse(
            AdPreloadRules.shouldPreloadInterstitialAtEnd(
                adsEnabled = true,
                adsRemoved = false,
                interstitialEnabled = true,
                gamesPlayed = 2,
                rewardedWatchedThisRun = false,
                canRevivePending = false,
                nowMs = 1_000_000L,
                lastFullScreenAdMs = 0L,
                minGapS = 150L,
            )
        )
        assertFalse(
            AdPreloadRules.shouldPreloadInterstitialAtEnd(
                adsEnabled = true,
                adsRemoved = false,
                interstitialEnabled = true,
                gamesPlayed = 4,
                rewardedWatchedThisRun = true,
                canRevivePending = false,
                nowMs = 1_000_000L,
                lastFullScreenAdMs = 0L,
                minGapS = 150L,
            )
        )
        assertTrue(
            AdPreloadRules.shouldPreloadInterstitialAtEnd(
                adsEnabled = true,
                adsRemoved = false,
                interstitialEnabled = true,
                gamesPlayed = 3,
                rewardedWatchedThisRun = false,
                canRevivePending = false,
                nowMs = 1_000_000L,
                lastFullScreenAdMs = 500_000L,
                minGapS = 150L,
            )
        )
    }

    @Test
    fun bannerRules_escalateCooldown30m2h6hAndResetOnLoad() {
        val now = 10_000_000L
        var state = BannerRules.BackoffState()
        repeat(3) { state = BannerRules.onFailed(now, state.consecutiveFailures, state.cooldownLevel) }
        assertEquals(1, state.cooldownLevel)
        assertEquals(now + BannerRules.NO_FILL_COOLDOWN_MS, state.cooldownUntilMs)
        assertTrue(BannerRules.isSuppressed(now + 60_000L, state.cooldownUntilMs))

        repeat(3) { state = BannerRules.onFailed(now + 100, state.consecutiveFailures, state.cooldownLevel) }
        assertEquals(2, state.cooldownLevel)
        assertEquals(now + 100 + BannerRules.COOLDOWN_L2_MS, state.cooldownUntilMs)

        repeat(3) { state = BannerRules.onFailed(now + 200, state.consecutiveFailures, state.cooldownLevel) }
        assertEquals(3, state.cooldownLevel)
        assertEquals(now + 200 + BannerRules.MAX_COOLDOWN_MS, state.cooldownUntilMs)

        // Caps at 6h
        repeat(3) { state = BannerRules.onFailed(now + 300, state.consecutiveFailures, state.cooldownLevel) }
        assertEquals(3, state.cooldownLevel)

        // Clock jump backwards (> 6h ahead) releases cleanly
        assertFalse(BannerRules.isSuppressed(0L, state.cooldownUntilMs))

        // Resets on next fill
        val reset = BannerRules.onLoaded()
        assertEquals(0, reset.cooldownLevel)
        assertEquals(0, reset.consecutiveFailures)
        assertEquals(0L, reset.cooldownUntilMs)
    }
}
