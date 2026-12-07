package com.aweagle.arrowbloom.update

import android.app.Activity
import android.content.Context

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

@Suppress("UNUSED_PARAMETER")
class PlayInAppUpdateHost(context: Context) : InAppUpdateHost by NoOpInAppUpdateHost
