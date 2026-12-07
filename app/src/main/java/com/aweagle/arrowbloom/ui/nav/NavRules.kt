package com.aweagle.arrowbloom.ui.nav

import com.aweagle.arrowbloom.ui.Screen

enum class TransitionKind {
    HUB_CROSSFADE,
    SLIDE_FORWARD,
    SLIDE_BACK,
    SETTINGS_UP,
    SETTINGS_DOWN,
    FADE_150,
}

data class ToastOffsetSpec(
    val bottomDp: Int,
    val includeNavInset: Boolean = true,
)

private fun Screen.isHub(): Boolean =
    this == Screen.HOME || this == Screen.GARDENS || this == Screen.CALENDAR || this == Screen.QUESTS || this == Screen.SHOP

/** Pure transition table rule (S5 §3.1). */
fun transitionFor(from: Screen, to: Screen, reduceMotion: Boolean): TransitionKind {
    if (reduceMotion) return TransitionKind.FADE_150
    if (to == Screen.SETTINGS) return TransitionKind.SETTINGS_UP
    if (from == Screen.SETTINGS) return TransitionKind.SETTINGS_DOWN
    if (from.isHub() && to == Screen.GAME) return TransitionKind.SLIDE_FORWARD
    if (from == Screen.GAME && to.isHub()) return TransitionKind.SLIDE_BACK
    return TransitionKind.HUB_CROSSFADE
}

/** Pure bottom offset rule for [GlobalToastHost] (S5 §3.2). */
fun toastOffsetFor(screen: Screen, tabsShown: Boolean): ToastOffsetSpec = when (screen) {
    Screen.GAME -> ToastOffsetSpec(bottomDp = 18 + 64 + 16, includeNavInset = true)
    Screen.SETTINGS -> ToastOffsetSpec(bottomDp = 24, includeNavInset = true)
    else -> ToastOffsetSpec(bottomDp = if (tabsShown) 96 + 12 else 24, includeNavInset = true)
}
