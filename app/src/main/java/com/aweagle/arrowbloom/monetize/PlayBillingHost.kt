package com.aweagle.arrowbloom.monetize

import android.app.Activity
import android.content.Context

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
    fun restore(onDone: (Int) -> Unit) = onDone(0)
}

object NoOpBillingHost : BillingHost {
    override val available: Boolean = false
    override fun purchaseRemoveAds(onComplete: (Boolean) -> Unit) = onComplete(false)
    override fun purchasePack(pack: StorePack, onComplete: (Boolean) -> Unit) = onComplete(false)
    override fun restore(onDone: (Int) -> Unit) = onDone(0)
}

/**
 * Offline-safe internal preview stub for [BillingHost]. Zero Google Play Billing SDK dependencies.
 */
@Suppress("UNUSED_PARAMETER")
class PlayBillingHost(private val context: Context) : BillingHost {
    var onChanged: (() -> Unit)? = null
    var onRemoveAdsOwned: (() -> Unit)? = null
    var onPackRecovered: ((StorePack) -> Unit)? = null

    override val available: Boolean = false
    override fun purchaseRemoveAds(onComplete: (Boolean) -> Unit) = onComplete(false)
    override fun purchasePack(pack: StorePack, onComplete: (Boolean) -> Unit) = onComplete(false)
    override fun restore(onDone: (Int) -> Unit) = onDone(0)

    fun bindActivity(activity: Activity?) = Unit
    fun start(activity: Activity?) = Unit
}
