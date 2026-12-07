package com.aweagle.arrowbloom.audio

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.Log

/**
 * Haptics (three discrete types: [tick], [double], [heavy], plus growing [escape] buzz).
 * Every call checks both the in-app Haptics switch ([hapticsOn]) and the system touch-feedback
 * setting (API 33+ via [VibrationAttributes.USAGE_TOUCH]; API <33 via [Settings.System]).
 */
class Feedback(
    context: Context,
    private val hapticsOn: () -> Boolean,
) {
    private val appCtx = context.applicationContext

    private val vibrator: Vibrator? = run {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = appCtx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private val touchAttributes: VibrationAttributes? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_TOUCH)
                .build()
        } else {
            null
        }
    }

    /** Crisp 10 ms / EFFECT_TICK: press, hint, star land, chain tier, chest, streak, UI buttons. */
    fun tick() {
        val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
        } else {
            VibrationEffect.createOneShot(10L, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        dispatch(effect)
    }

    /** Short double buzz (`0, 28, 50, 28`): blocked tap. */
    fun double() {
        dispatch(VibrationEffect.createWaveform(longArrayOf(0L, 28L, 50L, 28L), -1))
    }

    /** Heavy confirmation (`EFFECT_HEAVY_CLICK` / 60 ms): board clear & milestone wins. */
    fun heavy() {
        val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
        } else {
            VibrationEffect.createOneShot(60L, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        dispatch(effect)
    }

    /** Finger down on anything tappable: answers with [tick]. */
    fun press() = tick()

    fun tap() = tick()

    /** An arrow escaped; today's light buzz growing with the chain. */
    fun escape(combo: Int) {
        dispatch(
            VibrationEffect.createOneShot(
                HapticRules.escapeDurationMs(combo),
                VibrationEffect.DEFAULT_AMPLITUDE,
            ),
        )
    }

    /** A blocked tap: delegates to [double]. */
    fun blocked() = double()

    /** Board cleared: delegates to [heavy]. */
    fun complete() = heavy()

    private fun isAllowed(): Boolean {
        if (!hapticsOn()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            @Suppress("DEPRECATION")
            val enabled = runCatching {
                Settings.System.getInt(appCtx.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1)
            }.getOrDefault(1)
            if (enabled == 0) return false
        }
        return true
    }

    private fun dispatch(effect: VibrationEffect) {
        if (!isAllowed()) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                v.vibrate(effect, touchAttributes ?: return)
            } else {
                v.vibrate(effect)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "vibrate failed", t)
        }
    }

    companion object {
        private const val TAG = "Feedback"
    }
}
