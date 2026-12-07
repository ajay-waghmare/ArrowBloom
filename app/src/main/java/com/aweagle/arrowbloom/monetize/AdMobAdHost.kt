package com.aweagle.arrowbloom.monetize

import android.app.Activity
import android.content.Context
import com.aweagle.arrowbloom.analytics.Analytics

/**
 * Offline-safe internal preview stub for [AdHost]. Zero Google Mobile Ads / UMP SDK dependencies.
 */
@Suppress("UNUSED_PARAMETER")
class AdMobAdHost(
    private val context: Context,
    private val adsRemovedProvider: () -> Boolean,
    private val interstitialWantedProvider: () -> Boolean = { false },
    private val analyticsProvider: () -> Analytics = { com.aweagle.arrowbloom.analytics.NoOpAnalytics },
    private val adsConfigProvider: () -> AdsConfig = { AdsConfig() },
) : AdHost {
    override val adsRemoved: Boolean get() = adsRemovedProvider()
    override val rewardedReady: Boolean get() = false
    override val rewardedLoading: Boolean get() = false
    override val rewardedCanRequest: Boolean get() = false

    var onFullScreenAdClosed: (() -> Unit)? = null
    override var onRewardedReadyChanged: ((Boolean) -> Unit)? = null

    fun start(activity: Activity?) = Unit
    fun bindActivity(activity: Activity?) = Unit

    override fun showRewarded(onReward: () -> Unit, onFail: () -> Unit, onShown: () -> Unit) {
        onFail()
    }
}
