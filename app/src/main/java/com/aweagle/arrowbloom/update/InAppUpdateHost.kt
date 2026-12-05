package com.aweagle.arrowbloom.update

import android.app.Activity
import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

interface InAppUpdateHost {
    val isUpdateAvailable: Boolean
    val isUpdateDownloaded: Boolean
    fun checkForUpdates(onStatusChanged: (isAvailable: Boolean, isDownloaded: Boolean) -> Unit)
    fun startUpdate(activity: Activity?, onComplete: () -> Unit = {})
    fun completeUpdate()
    fun destroy()
}

object NoOpInAppUpdateHost : InAppUpdateHost {
    override val isUpdateAvailable = false
    override val isUpdateDownloaded = false
    override fun checkForUpdates(onStatusChanged: (Boolean, Boolean) -> Unit) = Unit
    override fun startUpdate(activity: Activity?, onComplete: () -> Unit) = onComplete()
    override fun completeUpdate() = Unit
    override fun destroy() = Unit
}

class PlayInAppUpdateHost(context: Context) : InAppUpdateHost {
    private var mgr: AppUpdateManager? = null
    private var info: AppUpdateInfo? = null
    override var isUpdateAvailable: Boolean = false
        private set
    override var isUpdateDownloaded: Boolean = false
        private set
    private var cb: ((Boolean, Boolean) -> Unit)? = null

    private val listener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            isUpdateDownloaded = true
            isUpdateAvailable = true
            cb?.invoke(true, true)
        }
    }

    init {
        runCatching {
            AppUpdateManagerFactory.create(context.applicationContext).also {
                mgr = it
                it.registerListener(listener)
            }
        }
    }

    override fun checkForUpdates(onStatusChanged: (Boolean, Boolean) -> Unit) {
        cb = onStatusChanged
        val m = mgr ?: return
        runCatching {
            m.appUpdateInfo.addOnSuccessListener { appInfo ->
                info = appInfo
                val avail = appInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    appInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                val down = appInfo.installStatus() == InstallStatus.DOWNLOADED
                isUpdateAvailable = avail || down
                isUpdateDownloaded = down
                onStatusChanged(isUpdateAvailable, isUpdateDownloaded)
            }
        }
    }

    override fun startUpdate(activity: Activity?, onComplete: () -> Unit) {
        val m = mgr ?: run { onComplete(); return }
        val i = info ?: run { onComplete(); return }
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onComplete()
            return
        }
        runCatching {
            m.startUpdateFlowForResult(i, activity, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(), 9021)
        }
        onComplete()
    }

    override fun completeUpdate() {
        runCatching { mgr?.completeUpdate() }
    }

    override fun destroy() {
        runCatching { mgr?.unregisterListener(listener) }
        cb = null
    }
}
