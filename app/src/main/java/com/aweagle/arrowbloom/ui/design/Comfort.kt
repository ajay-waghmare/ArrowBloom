package com.aweagle.arrowbloom.ui.design

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class Comfort(
    val largerText: Boolean,
    val reduceMotion: Boolean,
)

val LocalComfort = staticCompositionLocalOf {
    Comfort(largerText = false, reduceMotion = false)
}

/** True whenever either the in-app Reduce motion toggle is on or system animator scale is 0. */
fun effectiveReduceMotion(user: Boolean, systemScale: Float): Boolean = user || systemScale <= 0f

@Composable
fun <T> bloomSpring(
    dampingRatio: Float = Spring.DampingRatioMediumBouncy,
    stiffness: Float = Spring.StiffnessMedium,
): AnimationSpec<T> = if (LocalComfort.current.reduceMotion) {
    tween(durationMillis = 150)
} else {
    spring(dampingRatio = dampingRatio, stiffness = stiffness)
}

@Composable
fun <T> bloomTween(
    ms: Int,
    easing: Easing = FastOutSlowInEasing,
): AnimationSpec<T> = tween(
    durationMillis = if (LocalComfort.current.reduceMotion) 150 else ms,
    easing = easing,
)
