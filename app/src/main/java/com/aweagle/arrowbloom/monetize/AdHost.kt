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

/** Offline host used in 1.0.1 closed-testing builds (no ad SDK, no network requests). */
object NoOpAdHost : AdHost {
    override val adsRemoved: Boolean = true
    override val rewardedReady: Boolean = false
    override fun showRewarded(onReward: () -> Unit, onFail: () -> Unit, onShown: () -> Unit) = onFail()
    override fun maybeShowInterstitial(onDone: () -> Unit) = onDone()
}

data class StorePack(
    val id: String,
    val hints: Int,
    val coins: Int,
    val priceLabel: String,
)

object Products {
    const val REMOVE_ADS = "remove_ads"
    val PACKS = listOf(
        StorePack("hint_pack_small", hints = 5, coins = 100, priceLabel = "$0.99"),
        StorePack("hint_pack_large", hints = 20, coins = 500, priceLabel = "$2.99"),
        StorePack("garden_starter", hints = 12, coins = 1500, priceLabel = "$4.99"),
    )
}

interface BillingHost {
    val available: Boolean
    val removeAdsPrice: String? get() = null
    val sellablePacks: List<StorePack> get() = emptyList()
    fun purchaseRemoveAds(onComplete: (Boolean) -> Unit)
    fun purchasePack(pack: StorePack, onComplete: (Boolean) -> Unit)
}

object NoOpBillingHost : BillingHost {
    override val available: Boolean = false
    override fun purchaseRemoveAds(onComplete: (Boolean) -> Unit) = onComplete(false)
    override fun purchasePack(pack: StorePack, onComplete: (Boolean) -> Unit) = onComplete(false)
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
