package com.aweagle.arrowbloom.monetize

/**
 * Pure Just-In-Time (intent-triggered) ad preload & CTA rules for Arrow Bloom (`AB-BUG-01`).
 *
 * Mirrors `BlockBloom` `vc50`: removes blind lifecycle preloads (`resume_board`, `game_start`,
 * `after_show`) that waste matched requests on players who never reach an ad offer, and warms
 * Rewarded / Interstitial ads only on genuine near-offer intent signals (3–15s ahead of show).
 */
object AdPreloadRules {

    /** Warm Rewarded when active board drops to 1 heart left and a revive chance remains. */
    const val NEAR_FAIL_HEARTS = 1

    /** Warm Rewarded when <= 3 arrows remain so Victory 2x Coins is ready before finishBoard(). */
    const val NEAR_WIN_ARROWS = 3

    /** Protect FTUE (first 2 boards) before ever requesting or showing between-board Interstitials. */
    const val MIN_GAMES_FOR_INTERSTITIAL = 3

    fun shouldPreloadRewardedOnNearFail(
        adsEnabled: Boolean,
        heartsLeft: Int,
        canRevive: Boolean,
        alreadyReady: Boolean,
        currentlyLoading: Boolean,
    ): Boolean {
        if (!adsEnabled || !canRevive || alreadyReady || currentlyLoading) return false
        return heartsLeft <= NEAR_FAIL_HEARTS
    }

    fun shouldPreloadRewardedNearWin(
        adsEnabled: Boolean,
        remainingArrows: Int,
        wonAlready: Boolean,
        alreadyReady: Boolean,
        currentlyLoading: Boolean,
    ): Boolean {
        if (!adsEnabled || wonAlready || alreadyReady || currentlyLoading) return false
        return remainingArrows in 1..NEAR_WIN_ARROWS
    }

    fun shouldShowRewardedButton(
        adsActive: Boolean,
        rewardedReady: Boolean,
        rewardedLoading: Boolean,
        canAttemptLoad: Boolean,
    ): Boolean {
        if (!adsActive) return false
        return rewardedReady || rewardedLoading || canAttemptLoad
    }

    fun shouldPreloadInterstitialAtEnd(
        adsEnabled: Boolean,
        adsRemoved: Boolean,
        interstitialEnabled: Boolean,
        gamesPlayed: Int,
        rewardedWatchedThisRun: Boolean,
        canRevivePending: Boolean,
        nowMs: Long,
        lastFullScreenAdMs: Long,
        minGapS: Long,
    ): Boolean {
        if (!adsEnabled || adsRemoved || !interstitialEnabled) return false
        if (gamesPlayed < MIN_GAMES_FOR_INTERSTITIAL) return false
        if (rewardedWatchedThisRun || canRevivePending) return false
        if (lastFullScreenAdMs > 0L && minGapS > 0L && (nowMs - lastFullScreenAdMs) < minGapS * 1000L) {
            return false
        }
        return true
    }
}
