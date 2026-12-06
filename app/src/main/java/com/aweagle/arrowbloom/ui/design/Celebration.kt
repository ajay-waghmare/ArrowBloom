package com.aweagle.arrowbloom.ui.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.PetalGold
import com.aweagle.arrowbloom.ui.theme.PetalPink
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class PetalSpec(
    val xDp: Float,
    val yDp: Float,
    val hDp: Float,
    val rotDeg: Float,
    val color: Color,
    val phaseRad: Float,
)

private val BURST_PETALS = listOf(
    PetalSpec(34f, 60f, 7f, -28f, PetalPink, 0.0f),
    PetalSpec(70f, 132f, 5f, 42f, PetalGold, 1.1f),
    PetalSpec(22f, 176f, 6f, 12f, Color.White, 2.2f),
    PetalSpec(48f, 226f, 8f, -60f, Color(0xFFFFC2D4), 3.3f),
    PetalSpec(326f, 58f, 6f, 30f, Color.White, 0.7f),
    PetalSpec(298f, 134f, 7f, -42f, PetalPink, 1.8f),
    PetalSpec(342f, 196f, 5f, 64f, PetalGold, 2.9f),
    PetalSpec(318f, 232f, 8f, 18f, Color(0xFFFFC2D4), 4.0f),
    PetalSpec(24f, 304f, 6f, 74f, PetalGold, 1.4f),
    PetalSpec(338f, 318f, 7f, -18f, Color.White, 2.5f),
    PetalSpec(40f, 396f, 8f, 38f, PetalPink, 3.6f),
    PetalSpec(324f, 408f, 6f, -70f, PetalGold, 4.7f),
    PetalSpec(20f, 474f, 7f, 16f, Color.White, 0.4f),
    PetalSpec(342f, 490f, 8f, -36f, PetalPink, 1.9f),
    PetalSpec(100f, 96f, 4f, 54f, Color(0xFFFFE3EC), 2.7f),
    PetalSpec(262f, 100f, 5f, -12f, Color(0xFFFFC2D4), 5.1f),
)

private fun buildTeardropPath(hPx: Float): Path = Path().apply {
    moveTo(0f, hPx)
    cubicTo(-hPx * 0.95f, hPx * 0.15f, -hPx * 0.7f, -hPx, 0f, -hPx)
    cubicTo(hPx * 0.7f, -hPx, hPx * 0.95f, hPx * 0.15f, 0f, hPx)
    close()
}

private fun DrawScope.drawDecoFlowerAt(cx: Float, cy: Float, r: Float, rotDeg: Float, petalColor: Color, coreColor: Color, alpha: Float) {
    rotate(rotDeg, pivot = Offset(cx, cy)) {
        val pc = petalColor.copy(alpha = alpha)
        val rx = r * 0.37f
        val ry = r * 0.54f
        repeat(5) { i ->
            rotate(i * 72f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = pc,
                    topLeft = Offset(cx - rx, cy - r * 0.5f - ry),
                    size = Size(rx * 2f, ry * 2f),
                )
            }
        }
        drawCircle(color = coreColor.copy(alpha = alpha), radius = r * 0.3f, center = Offset(cx, cy))
    }
}

@Composable
fun CelebrationBackground(
    modifier: Modifier = Modifier,
    center: DpOffset = DpOffset(180.dp, 380.dp),
    theme: GardenTheme = LocalGardenTheme.current,
) {
    val reduceMotion = LocalComfort.current.reduceMotion
    val raysSpinState = if (!reduceMotion) {
        val inf = rememberInfiniteTransition(label = "celRays")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing)),
            label = "raysAngle",
        )
    } else {
        null
    }
    val petalWaveState = if (!reduceMotion) {
        val inf = rememberInfiniteTransition(label = "celPetals")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
            label = "petalPhase",
        )
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .drawWithCache {
                val bgBrush = Brush.verticalGradient(
                    0f to theme.celebrationTop,
                    0.40f to theme.accent,
                    1f to theme.celebrationDeep,
                )
                val cx = (center.x.toPx() / 360.dp.toPx()) * size.width
                val cy = center.y.toPx()
                val glowR = 200.dp.toPx()
                val glowBrush = Brush.radialGradient(
                    0f to Color.White.copy(alpha = 0.26f),
                    0.55f to Color.White.copy(alpha = 0.06f),
                    1f to Color.White.copy(alpha = 0f),
                    center = Offset(cx, cy),
                    radius = glowR,
                )
                val rxOdd = 40.dp.toPx()
                val rxEven = 54.dp.toPx()
                val ryPx = 260.dp.toPx()
                val rayTopOffset = 260.dp.toPx()
                val driftMax = 12.dp.toPx()
                val widthScale = size.width / 360.dp.toPx()
                val dpScale = density

                val cachedPaths = BURST_PETALS.map { spec ->
                    buildTeardropPath(spec.hDp * dpScale)
                }

                onDrawBehind {
                    drawRect(brush = bgBrush)

                    val spin = raysSpinState?.value ?: 0f
                    repeat(12) { i ->
                        val rx = if (i % 2 == 1) rxOdd else rxEven
                        val alpha = if (i % 2 == 1) 0.04f else 0.065f
                        rotate(i * 30f + 15f + spin, pivot = Offset(cx, cy)) {
                            drawOval(
                                color = Color.White.copy(alpha = alpha),
                                topLeft = Offset(cx - rx, cy - rayTopOffset - ryPx),
                                size = Size(rx * 2f, ryPx * 2f),
                            )
                        }
                    }

                    drawCircle(brush = glowBrush, radius = glowR, center = Offset(cx, cy))

                    val wave = petalWaveState?.value ?: 0f
                    BURST_PETALS.forEachIndexed { idx, spec ->
                        val sVal = if (reduceMotion) 0f else sin((wave + spec.phaseRad).toDouble()).toFloat()
                        val cVal = if (reduceMotion) 0f else cos((wave + spec.phaseRad).toDouble()).toFloat()
                        val px = spec.xDp * dpScale * widthScale
                        val py = spec.yDp * dpScale + ((sVal + 1f) * 0.5f) * driftMax
                        translate(px, py) {
                            rotate(spec.rotDeg + 6f * cVal, pivot = Offset.Zero) {
                                drawPath(cachedPaths[idx], spec.color)
                            }
                        }
                    }

                    val drift1 = if (reduceMotion) 0f else sin(wave.toDouble()).toFloat() * (driftMax * 0.5f)
                    val sway1 = if (reduceMotion) 0f else cos(wave.toDouble()).toFloat() * 6f
                    drawDecoFlowerAt(
                        cx = 36f * dpScale * widthScale,
                        cy = 128f * dpScale + drift1,
                        r = 13f * dpScale,
                        rotDeg = 8f + sway1,
                        petalColor = Color.White,
                        coreColor = PetalGold,
                        alpha = 0.9f,
                    )
                    val drift2 = if (reduceMotion) 0f else sin((wave + 2.1f).toDouble()).toFloat() * (driftMax * 0.5f)
                    val sway2 = if (reduceMotion) 0f else cos((wave + 2.1f).toDouble()).toFloat() * 6f
                    drawDecoFlowerAt(
                        cx = 330f * dpScale * widthScale,
                        cy = 270f * dpScale + drift2,
                        r = 11f * dpScale,
                        rotDeg = 30f + sway2,
                        petalColor = Color.White,
                        coreColor = PetalGold,
                        alpha = 0.85f,
                    )
                }
            },
    )
}

private data class SprinkleItem(val xDp: Float, val yDp: Float, val hDp: Float, val rotDeg: Float, val color: Color)

private val SPRINKLE_PETALS = listOf(
    SprinkleItem(44f, 10f, 6f, -30f, PetalPink),
    SprinkleItem(318f, 8f, 7f, 36f, PetalGold),
    SprinkleItem(22f, 58f, 5f, 62f, PetalGold),
    SprinkleItem(340f, 64f, 6f, -48f, PetalPink),
    SprinkleItem(112f, 92f, 5f, 20f, Color(0xFFFFB3CA)),
    SprinkleItem(258f, 94f, 5f, -24f, PetalGold),
)

@Composable
fun PetalSprinkle(
    modifier: Modifier = Modifier,
    trigger: Long,
    staticPreview: Boolean = false,
) {
    val reduceMotion = LocalComfort.current.reduceMotion
    val burst = remember { Animatable(if (staticPreview) 1f else 0f) }
    val alpha = remember { Animatable(if (staticPreview) 1f else 0f) }

    LaunchedEffect(trigger, reduceMotion) {
        if (trigger <= 0L) return@LaunchedEffect
        if (reduceMotion) {
            burst.snapTo(1f)
            alpha.snapTo(0f)
            alpha.animateTo(1f, tween(150))
            alpha.animateTo(0f, tween(150))
        } else {
            burst.snapTo(0f)
            alpha.snapTo(1f)
            burst.animateTo(1f, tween(400))
            alpha.animateTo(0f, tween(600))
        }
    }

    Box(
        modifier = modifier
            .offset(y = (-14).dp)
            .size(width = 360.dp, height = 100.dp)
            .drawWithCache {
                val dpScale = density
                val widthScale = size.width / 360.dp.toPx()
                val heightScale = size.height / 100.dp.toPx()
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val paths = SPRINKLE_PETALS.map { buildTeardropPath(it.hDp * dpScale) }

                onDrawBehind {
                    val a = alpha.value
                    if (a <= 0.001f) return@onDrawBehind
                    val t = burst.value.coerceIn(0f, 1f)
                    SPRINKLE_PETALS.forEachIndexed { idx, spec ->
                        val targetX = spec.xDp * dpScale * widthScale
                        val targetY = spec.yDp * dpScale * heightScale
                        val x = cx + (targetX - cx) * t
                        val y = cy + (targetY - cy) * t
                        translate(x, y) {
                            rotate(spec.rotDeg, pivot = Offset.Zero) {
                                drawPath(paths[idx], spec.color.copy(alpha = a))
                            }
                        }
                    }
                    val f1x = cx + (300f * dpScale * widthScale - cx) * t
                    val f1y = cy + (90f * dpScale * heightScale - cy) * t
                    drawDecoFlowerAt(f1x, f1y, 9f * dpScale, 10f, PetalPink, PetalGold, a)
                    val f2x = cx + (62f * dpScale * widthScale - cx) * t
                    val f2y = cy + (86f * dpScale * heightScale - cy) * t
                    drawDecoFlowerAt(f2x, f2y, 8f * dpScale, 30f, Color(0xFFFFB3CA), PetalGold, a)
                }
            },
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Celebration - Meadow")
@Composable
private fun CelebrationMeadowPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.MEADOW.theme()) {
        Box {
            CelebrationBackground(center = DpOffset(180.dp, 300.dp))
            PetalSprinkle(trigger = 0L, staticPreview = true)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Celebration - Lagoon")
@Composable
private fun CelebrationLagoonPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.LAGOON.theme()) {
        CelebrationBackground(center = DpOffset(180.dp, 300.dp))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Celebration - Reduce Motion")
@Composable
private fun CelebrationReduceMotionPreview() {
    CompositionLocalProvider(
        LocalGardenTheme provides Palettes.MEADOW.theme(),
        LocalComfort provides Comfort(largerText = false, reduceMotion = true),
    ) {
        CelebrationBackground(center = DpOffset(180.dp, 300.dp))
    }
}
