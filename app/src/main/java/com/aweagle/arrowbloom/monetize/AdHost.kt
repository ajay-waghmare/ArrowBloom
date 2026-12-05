package com.aweagle.arrowbloom.monetize

import android.os.Handler
import android.os.Looper
import android.util.Log

/** Abstraction over rewarded + interstitial ads so ViewModel/UI stay unit-testable. */
interface AdHost {
    val adsRemoved: Boolean
    val rewardedReady: Boolean get() = true
    val rewardedLoading: Boolean get() = false
    val rewardedCanRequest: Boolean get() = true
    fun preloadRewarded(trigger: String = "near_offer") {}
    fun preloadInterstitial(trigger: String = "level_end") {}
    var onRewardedReadyChanged: ((Boolean) -> Unit)?
        get() = null
        set(_) {}

    fun showRewarded(onReward: () -> Unit, onFail: () -> Unit = {}, onShown: () -> Unit = {})
    fun maybeShowInterstitial(onDone: () -> Unit = {}) {}
    fun openAdInspector(onComplete: (error: String?) -> Unit = {}) {}
}

class FakeAdHost(private val adsRemovedProvider: () -> Boolean) : AdHost {
    private val main = Handler(Looper.getMainLooper())
    override val adsRemoved: Boolean get() = adsRemovedProvider()
    override val rewardedReady: Boolean get() = true
    override var onRewardedReadyChanged: ((Boolean) -> Unit)? = null

    override fun showRewarded(onReward: () -> Unit, onFail: () -> Unit, onShown: () -> Unit) {
        Log.d(TAG, "showRewarded (TEST) — simulating watched video")
        onShown()
        main.postDelayed({ onReward() }, 450L)
    }

    override fun maybeShowInterstitial(onDone: () -> Unit) {
        onDone()
    }

    companion object {
        private const val TAG = "FakeAdHost"
    }
}
