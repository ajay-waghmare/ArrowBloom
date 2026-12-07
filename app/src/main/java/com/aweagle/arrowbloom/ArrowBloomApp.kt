package com.aweagle.arrowbloom

import android.app.Application
import android.content.Context
import android.provider.Settings
import com.aweagle.arrowbloom.analytics.Analytics
import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.engagement.NotificationChannels
import com.aweagle.arrowbloom.monetize.AdsConfig
import com.aweagle.arrowbloom.monetize.AdsRules
import com.aweagle.arrowbloom.ui.home.V11PrefsMigration
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

object TestLab {
    const val SETTING = "firebase.test.lab"
    @Volatile
    private var cached: Boolean? = null

    fun isTestLabValue(value: String?): Boolean = value?.trim().equals("true", ignoreCase = true)

    fun isTestLab(context: Context): Boolean {
        cached?.let { return it }
        val res = runCatching {
            isTestLabValue(Settings.System.getString(context.applicationContext.contentResolver, SETTING))
        }.getOrDefault(false)
        cached = res
        return res
    }
}

class ArrowBloomApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AdsConfig.appContext = applicationContext
        V11PrefsMigration.applyTo(Prefs(this))
        NotificationChannels.ensureAll(this)
        if (!BuildConfig.ANALYTICS_ENABLED) return
        if (!Analytics.hasFirebase(this)) {
            runCatching { FirebaseApp.initializeApp(this) }
        }
        if (!Analytics.hasFirebase(this)) return

        val robot = TestLab.isTestLab(this)
        runCatching { FirebaseAnalytics.getInstance(this).setAnalyticsCollectionEnabled(!robot) }
        runCatching { FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true }
        runCatching { FirebasePerformance.getInstance().isPerformanceCollectionEnabled = !robot }

        runCatching {
            FirebaseRemoteConfig.getInstance().apply {
                setConfigSettingsAsync(
                    FirebaseRemoteConfigSettings.Builder()
                        .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L)
                        .build()
                )
                setDefaultsAsync(
                    mapOf(
                        AdsRules.KEY_BANNER to AdsRules.DEFAULT_BANNER,
                        AdsRules.KEY_INTERSTITIAL to AdsRules.DEFAULT_INTERSTITIAL,
                        AdsRules.KEY_INTERSTITIAL_INTERVAL to AdsRules.DEFAULT_INTERSTITIAL_INTERVAL,
                        AdsRules.KEY_INTERSTITIAL_MIN_GAP_S to AdsRules.DEFAULT_INTERSTITIAL_MIN_GAP_S,
                        AdsRules.KEY_MAX_REVIVES_PER_BOARD to AdsRules.DEFAULT_MAX_REVIVES_PER_BOARD,
                        AdsRules.KEY_LUCKY_CHEST_COOLDOWN_HOURS to AdsRules.DEFAULT_LUCKY_CHEST_COOLDOWN_HOURS,
                        AdsRules.KEY_REWARDED_FALLBACK_GRANT to AdsRules.DEFAULT_REWARDED_FALLBACK_GRANT,
                        AdsRules.KEY_MEDIATION_ENABLED to AdsRules.DEFAULT_MEDIATION_ENABLED,
                        AdsRules.KEY_REMINDER_MODE to AdsRules.DEFAULT_REMINDER_MODE,
                        AdsRules.KEY_REMINDER_VARIANT to AdsRules.DEFAULT_REMINDER_VARIANT,
                        AdsRules.KEY_REVIEW_PROMPT_ENABLED to AdsRules.DEFAULT_REVIEW_PROMPT_ENABLED,
                        AdsRules.KEY_REVIEW_MIN_DAYS to AdsRules.DEFAULT_REVIEW_MIN_DAYS,
                        AdsRules.KEY_MIN_VERSION to AdsRules.DEFAULT_MIN_VERSION,
                        AdsRules.KEY_VOICE_DEFAULT to AdsRules.DEFAULT_VOICE_DEFAULT,
                    )
                )
                fetchAndActivate().addOnCompleteListener { task ->
                    if (task.isSuccessful) AdsConfig.markRemoteConfigActivated()
                }
                addOnConfigUpdateListener(object : ConfigUpdateListener {
                    override fun onUpdate(configUpdate: ConfigUpdate) {
                        activate().addOnCompleteListener { task ->
                            if (task.isSuccessful) AdsConfig.markRemoteConfigActivated()
                        }
                    }
                    override fun onError(error: FirebaseRemoteConfigException) {}
                })
            }
        }
    }
}
