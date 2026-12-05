package com.aweagle.arrowbloom.monetize

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.analytics.Analytics
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Production AdMob integration for Arrow Bloom (`Mintegral`, `Meta`, `Vungle/Liftoff`, `AdMob`).
 *
 * Just-In-Time Show-Rate Discipline (`AB-BUG-01`):
 * - Zero blind lifecycle preloads (`onResume`, `game_start`, `resume_board`, `after_show`).
 * - Rewarded & Interstitial ads preload only on real gameplay/UI intent signals so match rates
 *   do not silently expire unseen while protecting main UI thread & full-screen lock invariants.
 */
class AdMobAdHost(
    private val context: Context,
    private val adsRemovedProvider: () -> Boolean,
    private val interstitialWantedProvider: () -> Boolean = { false },
    private val analyticsProvider: () -> Analytics = { com.aweagle.arrowbloom.analytics.NoOpAnalytics },
    private val adsConfigProvider: () -> AdsConfig = { AdsConfig() },
) : AdHost {

    override val adsRemoved: Boolean get() = adsRemovedProvider()
    var onFullScreenAdClosed: (() -> Unit)? = null
    override var onRewardedReadyChanged: ((Boolean) -> Unit)? = null

    override val rewardedLoading: Boolean get() = isRewardedLoading
    override val rewardedCanRequest: Boolean
        get() = BuildConfig.ADS_ENABLED &&
            isInitialized.get() &&
            (rewardedReady || RewardedRules.backoffOver(System.currentTimeMillis(), rewardedFailedAt))

    override val rewardedReady: Boolean
        get() {
            if (!isInitialized.get() || rewardedAd == null) return false
            val age = System.currentTimeMillis() - rewardedLoadedAt
            if (!RewardedRules.fresh(age)) {
                rewardedAd = null
                rewardedLoadedAt = 0L
                main.post { onRewardedReadyChanged?.invoke(false) }
                return false
            }
            return true
        }

    private var activityRef = WeakReference<Activity>(null)
    private var rewardedAd: RewardedAd? = null
    private var rewardedLoadedAt = 0L
    private var rewardedFailedAt = 0L
    private var interstitialAd: InterstitialAd? = null
    private var interstitialFailedAt = 0L
    private var interstitialFailures = 0
    private val initStarted = AtomicBoolean(false)
    private val isInitialized = AtomicBoolean(false)
    private val consentStarted = AtomicBoolean(false)
    private val isShowingFullScreenAd = AtomicBoolean(false)
    @Volatile private var fullScreenShowStartedAt = 0L
    private val main = Handler(Looper.getMainLooper())
    private var isRewardedLoading = false
    private var isInterstitialLoading = false

    private fun tryAcquireFullScreenShow(): Boolean {
        if (isShowingFullScreenAd.compareAndSet(false, true)) {
            fullScreenShowStartedAt = System.currentTimeMillis()
            return true
        }
        val elapsed = System.currentTimeMillis() - fullScreenShowStartedAt
        if (elapsed >= FULLSCREEN_LOCK_TIMEOUT_MS) {
            fullScreenShowStartedAt = System.currentTimeMillis()
            return true
        }
        return false
    }

    private fun isFullScreenShowActive(): Boolean {
        if (!isShowingFullScreenAd.get()) return false
        if (System.currentTimeMillis() - fullScreenShowStartedAt >= FULLSCREEN_LOCK_TIMEOUT_MS) {
            isShowingFullScreenAd.set(false)
            return false
        }
        return true
    }

    private class PendingRewarded(
        val onReward: () -> Unit,
        val onFail: () -> Unit,
        val onShown: () -> Unit,
        val timeoutRunnable: Runnable,
    )
    private var pendingRewarded: PendingRewarded? = null

    fun bindActivity(activity: Activity?) {
        activityRef = WeakReference(activity)
        if (activity == null) {
            pendingRewarded?.let {
                main.removeCallbacks(it.timeoutRunnable)
                it.onFail()
            }
            pendingRewarded = null
        }
    }

    /** Idempotent resume hook: gathers UMP consent and warms MobileAds off main thread. */
    fun start(activity: Activity) {
        bindActivity(activity)
        if (!BuildConfig.ADS_ENABLED) return
        initializeOnce()
        if (consentStarted.compareAndSet(false, true)) {
            runCatching {
                val consent = UserMessagingPlatform.getConsentInformation(context)
                consent.requestConsentInfoUpdate(
                    activity,
                    ConsentRequestParameters.Builder().build(),
                    { UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {} },
                    {},
                )
            }
        }
    }

    private fun initializeOnce() {
        if (!initStarted.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        Thread {
            runCatching {
                if (!adsConfigProvider().mediationEnabled()) {
                    MobileAds.disableMediationAdapterInitialization(appContext)
                }
                MobileAds.setRequestConfiguration(
                    RequestConfiguration.Builder()
                        .setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
                        .build()
                )
                MobileAds.initialize(appContext) { initStatus ->
                    for ((adapter, status) in initStatus.adapterStatusMap) {
                        analyticsProvider().event(
                            Analytics.AD_ADAPTER_INIT,
                            mapOf("adapter" to adapter, "state" to status.initializationState.name, "latency_ms" to status.latency),
                        )
                    }
                    isInitialized.set(true)
                    main.post { onRewardedReadyChanged?.invoke(rewardedAd != null) }
                }
            }.onFailure { Log.e(TAG, "AdMob init failed safely", it) }
        }.start()
    }

    override fun preloadRewarded(trigger: String) {
        if (!BuildConfig.ADS_ENABLED || !isInitialized.get()) return
        val now = System.currentTimeMillis()
        if (rewardedAd != null && !RewardedRules.fresh(now - rewardedLoadedAt)) {
            rewardedAd = null
            rewardedLoadedAt = 0L
            main.post { onRewardedReadyChanged?.invoke(false) }
        }
        if (rewardedAd != null || isRewardedLoading) return
        if (!RewardedRules.backoffOver(now, rewardedFailedAt)) return
        loadRewarded(trigger)
    }

    private fun loadRewarded(trigger: String) {
        if (!isInitialized.get() || rewardedAd != null || isRewardedLoading) return
        isRewardedLoading = true
        val t0 = System.currentTimeMillis()
        analyticsProvider().event(Analytics.AD_REQUESTED, mapOf("ad_format" to "rewarded", "trigger" to trigger))

        RewardedAd.load(
            context.applicationContext,
            BuildConfig.ADMOB_REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    val latency = System.currentTimeMillis() - t0
                    val source = ad.responseInfo.loadedAdapterResponseInfo?.adSourceName ?: "unknown"
                    analyticsProvider().event(
                        Analytics.AD_LOADED,
                        mapOf("ad_format" to "rewarded", "latency_ms" to latency, "ad_source" to source),
                    )
                    rewardedAd = ad
                    rewardedLoadedAt = System.currentTimeMillis()
                    rewardedFailedAt = 0L
                    isRewardedLoading = false
                    main.post { onRewardedReadyChanged?.invoke(true) }

                    pendingRewarded?.let { pending ->
                        main.removeCallbacks(pending.timeoutRunnable)
                        pendingRewarded = null
                        showLoadedRewarded(ad, pending.onReward, pending.onFail, pending.onShown)
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    analyticsProvider().event(
                        Analytics.AD_FAILED_TO_LOAD,
                        mapOf("ad_format" to "rewarded", "error_code" to error.code.toString(), "reason" to "code_${error.code}"),
                    )
                    rewardedAd = null
                    rewardedLoadedAt = 0L
                    rewardedFailedAt = System.currentTimeMillis()
                    isRewardedLoading = false
                    main.post { onRewardedReadyChanged?.invoke(false) }

                    pendingRewarded?.let { pending ->
                        main.removeCallbacks(pending.timeoutRunnable)
                        pendingRewarded = null
                        pending.onFail()
                    }
                }
            }
        )
    }

    override fun showRewarded(onReward: () -> Unit, onFail: () -> Unit, onShown: () -> Unit) {
        val activity = activityRef.get()
        if (!BuildConfig.ADS_ENABLED || activity == null || !isInitialized.get() || isFullScreenShowActive()) {
            onFail()
            return
        }
        val now = System.currentTimeMillis()
        if (rewardedAd != null && !RewardedRules.fresh(now - rewardedLoadedAt)) {
            rewardedAd = null
            rewardedLoadedAt = 0L
        }
        rewardedAd?.let { ad ->
            showLoadedRewarded(ad, onReward, onFail, onShown)
            return
        }

        if (!RewardedRules.backoffOver(now, rewardedFailedAt) && !isRewardedLoading) {
            onFail()
            return
        }

        pendingRewarded?.let { main.removeCallbacks(it.timeoutRunnable) }
        val timeout = Runnable {
            val p = pendingRewarded ?: return@Runnable
            pendingRewarded = null
            p.onFail()
        }
        pendingRewarded = PendingRewarded(onReward, onFail, onShown, timeout)
        main.postDelayed(timeout, ON_DEMAND_TIMEOUT_MS)
        loadRewarded("tap")
    }

    private fun showLoadedRewarded(ad: RewardedAd, onReward: () -> Unit, onFail: () -> Unit, onShown: () -> Unit) {
        val activity = activityRef.get() ?: run { onFail(); return }
        if (!tryAcquireFullScreenShow()) {
            onFail()
            return
        }
        rewardedAd = null
        rewardedLoadedAt = 0L
        main.post { onRewardedReadyChanged?.invoke(false) }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                analyticsProvider().event(Analytics.AD_SHOWN, mapOf("ad_format" to "rewarded"))
                onShown()
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd.set(false)
                onFullScreenAdClosed?.invoke()
            }

            override fun onAdFailedToShowFullScreenContent(e: AdError) {
                isShowingFullScreenAd.set(false)
                analyticsProvider().event(
                    Analytics.AD_FAILED_TO_LOAD,
                    mapOf("ad_format" to "rewarded_show", "error_code" to e.code.toString()),
                )
                rewardedFailedAt = System.currentTimeMillis()
                onFail()
            }
        }
        ad.show(activity) { item ->
            analyticsProvider().event(
                Analytics.AD_REWARD_EARNED,
                mapOf("ad_format" to "rewarded", "reward_type" to item.type, "amount" to item.amount),
            )
            onReward()
        }
    }

    override fun preloadInterstitial(trigger: String) {
        loadInterstitial(trigger)
    }

    override fun maybeShowInterstitial(onDone: () -> Unit) {
        if (!BuildConfig.ADS_ENABLED || adsRemoved || !interstitialWantedProvider()) {
            onDone()
            return
        }
        val activity = activityRef.get()
        val ad = interstitialAd
        if (ad == null || activity == null || !tryAcquireFullScreenShow()) {
            onDone()
            return
        }
        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                analyticsProvider().event(Analytics.AD_SHOWN, mapOf("ad_format" to "interstitial"))
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd.set(false)
                onFullScreenAdClosed?.invoke()
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(e: AdError) {
                isShowingFullScreenAd.set(false)
                analyticsProvider().event(
                    Analytics.AD_FAILED_TO_LOAD,
                    mapOf("ad_format" to "interstitial_show", "error_code" to e.code.toString()),
                )
                onDone()
            }
        }
        ad.show(activity)
    }

    private fun loadInterstitial(trigger: String) {
        if (!BuildConfig.ADS_ENABLED || !isInitialized.get() || adsRemoved || !interstitialWantedProvider() || interstitialAd != null || isInterstitialLoading) return
        val now = System.currentTimeMillis()
        if (!InterstitialRules.retryAllowed(now, interstitialFailedAt, interstitialFailures)) return
        isInterstitialLoading = true
        val t0 = System.currentTimeMillis()
        analyticsProvider().event(Analytics.AD_REQUESTED, mapOf("ad_format" to "interstitial", "trigger" to trigger))
        InterstitialAd.load(
            context.applicationContext,
            BuildConfig.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    val latency = System.currentTimeMillis() - t0
                    val source = ad.responseInfo.loadedAdapterResponseInfo?.adSourceName ?: "unknown"
                    analyticsProvider().event(
                        Analytics.AD_LOADED,
                        mapOf("ad_format" to "interstitial", "latency_ms" to latency, "ad_source" to source),
                    )
                    interstitialAd = ad
                    isInterstitialLoading = false
                    interstitialFailedAt = 0L
                    interstitialFailures = 0
                }

                override fun onAdFailedToLoad(e: LoadAdError) {
                    analyticsProvider().event(
                        Analytics.AD_FAILED_TO_LOAD,
                        mapOf("ad_format" to "interstitial", "error_code" to e.code.toString(), "reason" to "code_${e.code}"),
                    )
                    interstitialAd = null
                    isInterstitialLoading = false
                    interstitialFailedAt = System.currentTimeMillis()
                    interstitialFailures += 1
                }
            }
        )
    }

    override fun openAdInspector(onComplete: (error: String?) -> Unit) {
        val activity = activityRef.get() ?: run { onComplete("No active activity"); return }
        MobileAds.openAdInspector(activity) { err -> onComplete(err?.message) }
    }

    companion object {
        private const val TAG = "AdMobAdHost"
        private const val ON_DEMAND_TIMEOUT_MS = 8_000L
        private const val FULLSCREEN_LOCK_TIMEOUT_MS = 120_000L
    }
}
