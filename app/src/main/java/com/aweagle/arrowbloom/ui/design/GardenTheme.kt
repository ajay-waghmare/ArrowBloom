package com.aweagle.arrowbloom.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.ui.theme.GardenPalette
import com.aweagle.arrowbloom.ui.theme.Palettes
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/**
 * Blends [a] toward [b] in sRGB (`t = 1` gives [a], `t = 0` gives [b]), returning an opaque color
 * matching the design kit's channel-rounded tones.
 */
fun mix(a: Color, t: Float, b: Color = Color.White): Color {
    val w = t.coerceIn(0f, 1f).toDouble()
    val inv = 1.0 - w
    val sa = a.convert(ColorSpaces.Srgb)
    val sb = b.convert(ColorSpaces.Srgb)
    val r = ((sa.red * 255.0) * w + (sb.red * 255.0) * inv).roundToInt().coerceIn(0, 255)
    val g = ((sa.green * 255.0) * w + (sb.green * 255.0) * inv).roundToInt().coerceIn(0, 255)
    val bl = ((sa.blue * 255.0) * w + (sb.blue * 255.0) * inv).roundToInt().coerceIn(0, 255)
    return Color(r, g, bl, 255)
}

private val CELEBRATION_DEEP_ANCHOR = Color(0xFF0B1640)

@Immutable
data class GardenTheme(
    val tintTop: Color,
    val tintBottom: Color,
    val accent: Color,
    val pageTop: Color,
    val hairline: Color,
    val celebrationTop: Color,
    val celebrationDeep: Color,
    val petals: List<Color>,
)

private val themeCache = ConcurrentHashMap<GardenPalette, GardenTheme>()

fun GardenPalette.theme(): GardenTheme = themeCache.getOrPut(this) {
    GardenTheme(
        tintTop = bgTop,
        tintBottom = bgBottom,
        accent = accent,
        pageTop = mix(bgTop, 0.6f),
        hairline = mix(accent, 0.16f),
        celebrationTop = mix(accent, 0.90f),
        celebrationDeep = mix(accent, 0.80f, CELEBRATION_DEEP_ANCHOR),
        petals = petals,
    )
}

val LocalGardenTheme = staticCompositionLocalOf { Palettes.MEADOW.theme() }

val BloomShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** Direction A page ground: vertical gradient from [GardenTheme.pageTop] to white at 55% height. */
fun Modifier.gardenScreenGround(theme: GardenTheme): Modifier = background(
    Brush.verticalGradient(
        0f to theme.pageTop,
        0.55f to Color.White,
        1f to Color.White,
    ),
)
