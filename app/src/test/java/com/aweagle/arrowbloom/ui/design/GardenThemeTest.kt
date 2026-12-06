package com.aweagle.arrowbloom.ui.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.aweagle.arrowbloom.ui.theme.Palettes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenThemeTest {

    @Test
    fun mix_endpointsReturnSourceColorsOpaque() {
        val a = Color(0xFF2563EB)
        val b = Color(0xFF0B1640)
        assertEquals(b, mix(a, 0f, b))
        assertEquals(a, mix(a, 1f, b))
        assertEquals(Color.White, mix(a, 0f))
    }

    @Test
    fun lagoonAndMeadow_matchKitTableExactly() {
        val lagoon = Palettes.LAGOON.theme()
        assertEquals(Color(0xFFEEF5FE), lagoon.pageTop)
        assertEquals(Color(0xFFDCE6FC), lagoon.hairline)
        assertEquals(Color(0xFF3B73ED), lagoon.celebrationTop)
        assertEquals(Color(0xFF2054C9), lagoon.celebrationDeep)

        val meadow = Palettes.MEADOW.theme()
        assertEquals(Color(0xFFF0F8F2), meadow.pageTop)
        assertEquals(Color(0xFFDCEAE2), meadow.hairline)
        assertEquals(Color(0xFF39875D), meadow.celebrationTop)
        assertEquals(Color(0xFF1E6649), meadow.celebrationDeep)
    }

    @Test
    fun allPalettesAndDaily_produceOpaqueDerivedColors() {
        val palettes = Palettes.ALL + Palettes.DAILY
        for (p in palettes) {
            val t = p.theme()
            assertEquals(1f, t.pageTop.alpha, 0.0001f)
            assertEquals(1f, t.hairline.alpha, 0.0001f)
            assertEquals(1f, t.celebrationTop.alpha, 0.0001f)
            assertEquals(1f, t.celebrationDeep.alpha, 0.0001f)
            val contrastOnWhite = 1.05f / (t.accent.luminance() + 0.05f)
            assertTrue("Expected >= 4.5:1 accent contrast on white for $p, got $contrastOnWhite", contrastOnWhite >= 4.5f)
        }
    }
}
