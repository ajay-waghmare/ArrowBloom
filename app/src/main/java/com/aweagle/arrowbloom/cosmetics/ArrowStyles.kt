package com.aweagle.arrowbloom.cosmetics

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.theme.Ink

/**
 * Unlockable ink & petal trail styles for arrows on the board.
 */
data class ArrowStyle(
    val id: String,
    @StringRes val nameRes: Int,
    val coinCost: Int,
    val strokeColor: Color,
    val tipTint: Color,
    val strokeScale: Float = 1f,
)

object ArrowStyles {
    val INK = ArrowStyle("INK", R.string.style_ink, 0, Ink, Ink)
    val BAMBOO = ArrowStyle("BAMBOO", R.string.style_bamboo, 250, Color(0xFF174E31), Color(0xFF288855))
    val SAKURA = ArrowStyle("SAKURA", R.string.style_sakura, 400, Color(0xFF6B1D45), Color(0xFFD93F87))
    val AMBER = ArrowStyle("AMBER", R.string.style_amber, 550, Color(0xFF5A3409), Color(0xFFD97706))
    val AMETHYST = ArrowStyle("AMETHYST", R.string.style_amethyst, 750, Color(0xFF3E2478), Color(0xFF7C3AED))
    val MOONLIGHT = ArrowStyle("MOONLIGHT", R.string.style_moonlight, 1000, Color(0xFF1E3A5F), Color(0xFF2563EB))

    val ALL: List<ArrowStyle> = listOf(INK, BAMBOO, SAKURA, AMBER, AMETHYST, MOONLIGHT)

    fun byId(id: String): ArrowStyle = ALL.firstOrNull { it.id == id } ?: INK
}
