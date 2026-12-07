package com.aweagle.arrowbloom.ui.layout

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Material window width buckets (S8 §3.1) kept pure of Android framework types so layout rules
 * can be verified directly by fast JVM unit tests.
 */
enum class WidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

data class WindowClass(
    val width: WidthClass,
    val landscape: Boolean,
) {
    val analyticsName: String
        get() = when (width) {
            WidthClass.COMPACT -> "compact"
            WidthClass.MEDIUM -> "medium"
            WidthClass.EXPANDED -> "expanded"
        }

    companion object {
        fun of(widthDp: Int, heightDp: Int): WindowClass {
            val w = when {
                widthDp < 600 -> WidthClass.COMPACT
                widthDp < 840 -> WidthClass.MEDIUM
                else -> WidthClass.EXPANDED
            }
            return WindowClass(width = w, landscape = widthDp > heightDp)
        }
    }
}

val LocalWindowClass = staticCompositionLocalOf {
    WindowClass(WidthClass.COMPACT, landscape = false)
}

/**
 * Pure runtime orientation decision (S8 §3.4 item 1):
 * phones (`sw < 600 dp`) stay locked to portrait while tablets / unfolded foldables rotate freely.
 */
object OrientationRule {
    /** Matches `ActivityInfo.SCREEN_ORIENTATION_PORTRAIT`. */
    const val PORTRAIT = 1

    /** Matches `ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED`. */
    const val UNSPECIFIED = -1

    fun orientationFor(smallestWidthDp: Int): Int =
        if (smallestWidthDp < 600) PORTRAIT else UNSPECIFIED
}

enum class GameLayoutMode {
    PHONE,
    MEDIUM_OR_PORTRAIT_TABLET,
    WIDE_LANDSCAPE,
}

object GameLayoutSelector {
    fun select(wc: WindowClass, compactSplitHeightDp: Int): GameLayoutMode = when {
        wc.width == WidthClass.EXPANDED && wc.landscape && compactSplitHeightDp >= 480 -> GameLayoutMode.WIDE_LANDSCAPE
        wc.width != WidthClass.COMPACT -> GameLayoutMode.MEDIUM_OR_PORTRAIT_TABLET
        else -> GameLayoutMode.PHONE
    }
}
