package com.aweagle.arrowbloom

import android.app.Application
import android.content.Context
import android.provider.Settings
import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.monetize.AdsConfig
import com.aweagle.arrowbloom.ui.home.V11PrefsMigration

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
    }
}
