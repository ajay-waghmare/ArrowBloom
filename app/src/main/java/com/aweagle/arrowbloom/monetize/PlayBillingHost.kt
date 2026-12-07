package com.aweagle.arrowbloom.monetize

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import java.lang.ref.WeakReference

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
 * Play Billing v8 integration: stays safely dormant ([available] == false) until in-app products
 * exist on Google Play Console. Restores non-consumables and recovers unconsumed packs on launch.
 */
class PlayBillingHost(private val context: Context) : BillingHost, PurchasesUpdatedListener {
    var onChanged: (() -> Unit)? = null
    var onRemoveAdsOwned: (() -> Unit)? = null
    var onPackRecovered: ((StorePack) -> Unit)? = null

    private val main = Handler(Looper.getMainLooper())
    private var activityRef = WeakReference<Activity>(null)
    private var client: BillingClient? = null
    private var connecting = false
    private var details: Map<String, ProductDetails> = emptyMap()
    private var pendingRemoveAds: ((Boolean) -> Unit)? = null
    private var pendingPack: Pair<StorePack, (Boolean) -> Unit>? = null

    override val available: Boolean get() = details.isNotEmpty()
    override val removeAdsPrice: String?
        get() = details[Products.REMOVE_ADS]?.oneTimePurchaseOfferDetails?.formattedPrice
    override val sellablePacks: List<StorePack>
        get() = Products.PACKS.mapNotNull { p ->
            val label = details[p.id]?.oneTimePurchaseOfferDetails?.formattedPrice ?: return@mapNotNull null
            p.copy(priceLabel = label)
        }

    fun bindActivity(activity: Activity?) {
        activityRef = WeakReference(activity)
    }

    fun start(activity: Activity) {
        bindActivity(activity)
        if (client?.isReady == true || connecting) return
        connecting = true
        val c = client ?: BillingClient.newBuilder(context.applicationContext)
            .setListener(this)
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .build()
            .also { client = it }
        c.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                connecting = false
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryDetails()
                    restorePurchases()
                }
            }

            override fun onBillingServiceDisconnected() {
                connecting = false
            }
        })
    }

    private fun queryDetails() {
        val c = client ?: return
        val ids = listOf(Products.REMOVE_ADS) + Products.PACKS.map { it.id }
        val list = ids.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        c.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(list).build()) { res, result ->
            if (res.responseCode == BillingClient.BillingResponseCode.OK) {
                details = result.productDetailsList.associateBy { it.productId }
                main.post { onChanged?.invoke() }
            }
        }
    }

    private fun restorePurchases() {
        restore {}
    }

    override fun restore(onDone: (Int) -> Unit) {
        val c = client
        if (c == null || !c.isReady) {
            main.post { onDone(0) }
            return
        }
        val q = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        c.queryPurchasesAsync(q) { res, purchases ->
            if (res.responseCode != BillingClient.BillingResponseCode.OK) {
                main.post { onDone(0) }
                return@queryPurchasesAsync
            }
            var count = 0
            for (p in purchases) {
                if (p.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    count++
                    handlePurchase(p, recovering = true)
                }
            }
            main.post { onDone(count) }
        }
    }

    override fun purchaseRemoveAds(onComplete: (Boolean) -> Unit) {
        val activity = activityRef.get()
        val pd = details[Products.REMOVE_ADS]
        val c = client
        if (activity == null || pd == null || c == null || !c.isReady || pendingRemoveAds != null || pendingPack != null) {
            onComplete(false)
            return
        }
        pendingRemoveAds = onComplete
        launchBilling(c, activity, pd) { pendingRemoveAds?.invoke(false); pendingRemoveAds = null }
    }

    override fun purchasePack(pack: StorePack, onComplete: (Boolean) -> Unit) {
        val activity = activityRef.get()
        val pd = details[pack.id]
        val c = client
        if (activity == null || pd == null || c == null || !c.isReady || pendingRemoveAds != null || pendingPack != null) {
            onComplete(false)
            return
        }
        pendingPack = pack to onComplete
        launchBilling(c, activity, pd) { pendingPack?.second?.invoke(false); pendingPack = null }
    }

    private fun launchBilling(c: BillingClient, activity: Activity, pd: ProductDetails, onFail: () -> Unit) {
        val flow = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(pd).build())
            )
            .build()
        if (c.launchBillingFlow(activity, flow).responseCode != BillingClient.BillingResponseCode.OK) onFail()
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode != BillingClient.BillingResponseCode.OK || purchases.isNullOrEmpty()) {
            main.post {
                pendingRemoveAds?.invoke(false); pendingRemoveAds = null
                pendingPack?.second?.invoke(false); pendingPack = null
            }
            return
        }
        for (p in purchases) handlePurchase(p, recovering = false)
    }

    private fun handlePurchase(p: Purchase, recovering: Boolean) {
        if (p.purchaseState != Purchase.PurchaseState.PURCHASED) return
        val c = client ?: return
        if (Products.REMOVE_ADS in p.products) {
            if (!p.isAcknowledged) {
                c.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) {}
            }
            main.post {
                if (recovering) onRemoveAdsOwned?.invoke()
                else { pendingRemoveAds?.invoke(true); pendingRemoveAds = null }
            }
            return
        }
        val pack = Products.PACKS.firstOrNull { it.id in p.products } ?: return
        c.consumeAsync(ConsumeParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) { res, _ ->
            if (res.responseCode == BillingClient.BillingResponseCode.OK) {
                main.post {
                    if (recovering) onPackRecovered?.invoke(pack)
                    else { pendingPack?.second?.invoke(true); pendingPack = null }
                }
            } else if (!recovering) {
                main.post { pendingPack?.second?.invoke(false); pendingPack = null }
            }
        }
    }
}
