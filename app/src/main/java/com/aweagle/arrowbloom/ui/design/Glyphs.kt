package com.aweagle.arrowbloom.ui.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.theme.HeartEmpty
import com.aweagle.arrowbloom.ui.theme.HeartRed
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.PetalGold
import com.aweagle.arrowbloom.ui.theme.PetalPink
import com.aweagle.arrowbloom.ui.theme.PraiseOrangeBottom
import com.aweagle.arrowbloom.ui.theme.PraiseOrangeTop
import com.aweagle.arrowbloom.ui.theme.WordArtRim
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.min

val PraiseOrange: Brush = Brush.verticalGradient(
    0f to PraiseOrangeTop,
    1f to PraiseOrangeBottom,
)

/** Pure sizing rule matching S1 spec table. */
fun wordArtSize(text: String, maxSize: Int = 58, maxWidth: Int = 330): Int {
    if (text.isEmpty()) return maxSize
    val fit = floor(maxWidth / (text.length * 0.58 + 0.7)).toInt()
    return min(maxSize, fit).coerceAtLeast(1)
}

@Composable
fun GoldCoinGlyph(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val rimWidth = (r * 0.14f).coerceAtLeast(1.5f)
        drawCircle(
            brush = Brush.verticalGradient(
                0f to Color(0xFFFFE577),
                1f to Color(0xFFFFB400),
            ),
            radius = r,
        )
        drawCircle(
            color = Color(0xFFD68800),
            radius = r - rimWidth * 0.5f,
            style = Stroke(width = rimWidth),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.42f),
            radius = r * 0.28f,
            center = Offset(r * 0.68f, r * 0.66f),
        )
    }
}

@Composable
fun WordArt(
    text: String,
    modifier: Modifier = Modifier,
    maxSize: Dp = 58.dp,
    maxWidth: Dp = 330.dp,
    rim: Color = WordArtRim,
    fill: Brush = PraiseOrange,
    announce: Boolean = false,
    animateOnEnter: Boolean = true,
) {
    val reduceMotion = LocalComfort.current.reduceMotion
    val density = LocalDensity.current
    val sizeInt = wordArtSize(text, maxSize.value.toInt(), maxWidth.value.toInt())
    val sizeDp = sizeInt.dp
    val fontSp = with(density) { sizeDp.toSp() }
    val sizePx = with(density) { sizeDp.toPx() }
    val shadowBlurPx = with(density) { 9.dp.toPx() }
    val shadowOffYPx = with(density) { 5.dp.toPx() }

    val scaleAnim = remember { Animatable(if (!animateOnEnter || reduceMotion) 1f else 0.6f) }
    val alphaAnim = remember { Animatable(if (!animateOnEnter) 1f else 0f) }
    LaunchedEffect(text, reduceMotion, animateOnEnter) {
        if (text.isEmpty()) {
            alphaAnim.snapTo(0f)
            return@LaunchedEffect
        }
        if (!animateOnEnter) {
            scaleAnim.snapTo(1f)
            alphaAnim.snapTo(1f)
            return@LaunchedEffect
        }
        if (reduceMotion) {
            scaleAnim.snapTo(1f)
            alphaAnim.snapTo(0f)
            alphaAnim.animateTo(1f, tween(150))
        } else {
            scaleAnim.snapTo(0.6f)
            alphaAnim.snapTo(0f)
            launch { alphaAnim.animateTo(1f, tween(120)) }
            scaleAnim.animateTo(1.08f, spring(dampingRatio = 0.5f, stiffness = 400f))
            scaleAnim.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 400f))
        }
    }

    val semModifier = if (announce && text.isNotEmpty()) {
        Modifier.clearAndSetSemantics {
            contentDescription = text
            liveRegion = LiveRegionMode.Polite
        }
    } else {
        Modifier.clearAndSetSemantics {}
    }

    val baseStyle = TextStyle(
        fontFamily = NunitoBlack,
        fontWeight = FontWeight.Black,
        fontSize = fontSp,
    )

    Box(
        modifier = modifier
            .then(semModifier)
            .graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
                alpha = alphaAnim.value
            },
        contentAlignment = Alignment.Center,
    ) {
        // Layer 1: Drop shadow + filled & stroked rim offset y +size * 0.075
        Text(
            text = text,
            style = baseStyle.copy(
                color = rim,
                shadow = Shadow(
                    color = Ink.copy(alpha = 0.22f),
                    offset = Offset(0f, shadowOffYPx),
                    blurRadius = shadowBlurPx,
                ),
            ),
            modifier = Modifier.offset(y = sizeDp * 0.075f),
        )
        Text(
            text = text,
            style = baseStyle.copy(
                color = rim,
                drawStyle = Stroke(width = sizePx * 0.24f, join = StrokeJoin.Round),
            ),
            modifier = Modifier.offset(y = sizeDp * 0.075f),
        )
        // Layer 2: Crisp white outer contour stroke
        Text(
            text = text,
            style = baseStyle.copy(
                color = Color.White,
                drawStyle = Stroke(width = sizePx * 0.15f, join = StrokeJoin.Round),
            ),
        )
        // Layer 3: Gradient orange fill
        Text(
            text = text,
            style = baseStyle.copy(brush = fill),
        )
    }
}

private const val HEART_D =
    "M12 20.5s-7.5-4.6-9.2-9.3C1.7 8 3.7 4.5 7.2 4.5c2 0 3.5 1.1 4.8 2.9 1.3-1.8 2.8-2.9 4.8-2.9 3.5 0 5.5 3.5 4.4 6.7-1.7 4.7-9.2 9.3-9.2 9.3z"
private const val HEART_LEFT_CLIP_D = "M-2 -2H12.6L10.7 8.4 13.3 11.8 10.9 15.4 12 26H-2z"
private const val HEART_RIGHT_CLIP_D = "M12.6 -2H26V26H12L10.9 15.4 13.3 11.8 10.7 8.4z"

@Composable
fun HeartsRow(
    full: Int,
    of: Int = 3,
    size: Dp = 26.dp,
    breakingIndex: Int = -1,
    glowFrom: Int = -1,
    glowSeq: Long = 0L,
    modifier: Modifier = Modifier,
    breakPreviewFraction: Float? = null,
) {
    val reduceMotion = LocalComfort.current.reduceMotion
    val desc = stringResource(R.string.a11y_hearts, full, of)
    var prevFull by remember { mutableIntStateOf(full) }
    val gainPulse = remember { Animatable(1f) }
    LaunchedEffect(full, reduceMotion) {
        if (full > prevFull && !reduceMotion) {
            gainPulse.snapTo(0f)
            gainPulse.animateTo(1.2f, tween(160))
            gainPulse.animateTo(1f, tween(140))
        } else {
            gainPulse.snapTo(1f)
        }
        prevFull = full
    }

    val breakAnim = remember { Animatable(0f) }
    LaunchedEffect(breakingIndex, reduceMotion) {
        if (breakingIndex >= 0 && breakPreviewFraction == null) {
            breakAnim.snapTo(0f)
            breakAnim.animateTo(1f, tween(if (reduceMotion) 150 else 320))
        } else {
            breakAnim.snapTo(0f)
        }
    }

    val reviveGlow = remember { Animatable(0f) }
    LaunchedEffect(glowFrom, glowSeq, reduceMotion) {
        if (glowFrom >= 0) {
            if (reduceMotion) {
                reviveGlow.snapTo(1f)
                kotlinx.coroutines.delay(600L)
                reviveGlow.snapTo(0f)
            } else {
                reviveGlow.snapTo(1f)
                reviveGlow.animateTo(0f, tween(600))
            }
        } else {
            reviveGlow.snapTo(0f)
        }
    }

    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = desc },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(of) { idx ->
            val isBreaking = idx == breakingIndex && (breakPreviewFraction != null || breakAnim.value < 0.99f)
            val breakProgress = if (idx == breakingIndex) (breakPreviewFraction ?: breakAnim.value) else 0f
            val alive = idx < full
            val gainScale = if (alive && idx >= prevFull - 1) gainPulse.value else 1f
            Box(
                modifier = Modifier
                    .size(size)
                    .drawWithCache {
                        val s = this.size.minDimension / 24f
                        val heartPath = PathParser().parsePathString(HEART_D).toPath()
                        val leftClip = PathParser().parsePathString(HEART_LEFT_CLIP_D).toPath()
                        val rightClip = PathParser().parsePathString(HEART_RIGHT_CLIP_D).toPath()
                        val glintCenter = Offset(7.4f, 8.4f)
                        val glintTopLeft = Offset(7.4f - 2.2f, 8.4f - 1.4f)
                        val glintSize = Size(4.4f, 2.8f)

                        onDrawBehind {
                            if (alive && glowFrom >= 0 && idx >= glowFrom && reviveGlow.value > 0.01f) {
                                val haloRad = this.size.minDimension / 2f + 8.dp.toPx()
                                drawCircle(
                                    color = PetalGold.copy(alpha = 0.40f * reviveGlow.value),
                                    radius = haloRad,
                                )
                            }
                            scale(s * gainScale, s * gainScale, pivot = Offset.Zero) {
                                if (isBreaking) {
                                    drawPath(heartPath, HeartEmpty)
                                    val t = breakProgress.coerceIn(0f, 1f)
                                    val fadeAlpha = if (reduceMotion) (1f - t) else (1f - (t - 0.65f).coerceAtLeast(0f) / 0.35f).coerceIn(0f, 1f)
                                    val spread = if (reduceMotion) 0f else t
                                    withTransform({
                                        translate(-2.4f * spread, 1.4f * spread)
                                        rotate(-16f * spread, pivot = Offset(11f, 20f))
                                    }) {
                                        clipPath(leftClip) {
                                            drawPath(heartPath, HeartRed.copy(alpha = fadeAlpha))
                                        }
                                    }
                                    withTransform({
                                        translate(2.4f * spread, 1.4f * spread)
                                        rotate(16f * spread, pivot = Offset(13f, 20f))
                                    }) {
                                        clipPath(rightClip) {
                                            drawPath(heartPath, HeartRed.copy(alpha = fadeAlpha))
                                        }
                                    }
                                    if (!reduceMotion && t > 0.05f) {
                                        val crackColor = HeartRed.copy(alpha = (1f - t * 0.4f).coerceIn(0f, 1f))
                                        drawLine(crackColor, Offset(2.6f, 3.2f), Offset(1f, 1f), strokeWidth = 1.7f, cap = StrokeCap.Round)
                                        drawLine(crackColor, Offset(21.4f, 3.2f), Offset(23f, 1f), strokeWidth = 1.7f, cap = StrokeCap.Round)
                                        drawLine(crackColor, Offset(12f, 1.6f), Offset(12f, -1f), strokeWidth = 1.7f, cap = StrokeCap.Round)
                                    }
                                } else {
                                    drawPath(heartPath, if (alive) HeartRed else HeartEmpty)
                                    if (alive) {
                                        rotate(-38f, pivot = glintCenter) {
                                            drawOval(
                                                color = Color.White.copy(alpha = 0.5f),
                                                topLeft = glintTopLeft,
                                                size = glintSize,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
            )
        }
    }
}

private const val STAR_D = "m12 2.8 2.8 5.9 6.4.8-4.7 4.4 1.2 6.4L12 17.2l-5.7 3.1 1.2-6.4-4.7-4.4 6.4-.8z"
private const val STAR_GLINT_D = "M8.3 9.6 10.6 9.3 11.7 6.9"

@Composable
fun StarArc(
    filled: Int,
    landed: Int = 5,
    scale: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalComfort.current.reduceMotion
    val desc = stringResource(R.string.a11y_stars, filled)
    val specs = remember {
        listOf(
            Triple(34, 16, -14f),
            Triple(42, 6, -7f),
            Triple(50, 0, 0f),
            Triple(42, 6, 7f),
            Triple(34, 16, 14f),
        )
    }

    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = desc },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Top,
    ) {
        specs.forEachIndexed { idx, (szDp, dyDp, rotDeg) ->
            val visible = idx < landed
            val isOn = idx < filled
            val anim = remember { Animatable(if (visible) 1f else 0f) }
            LaunchedEffect(visible, reduceMotion) {
                if (!visible) {
                    anim.snapTo(0f)
                } else if (reduceMotion) {
                    anim.animateTo(1f, tween(150))
                } else if (anim.value < 0.99f) {
                    anim.snapTo(0f)
                    anim.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                }
            }
            val drawScale = if (reduceMotion) 1f else anim.value
            val drawAlpha = if (reduceMotion) anim.value else if (visible) 1f else 0f

            Box(
                modifier = Modifier
                    .offset(y = (dyDp * scale).dp)
                    .size((szDp * scale).dp)
                    .graphicsLayer {
                        rotationZ = rotDeg
                        scaleX = drawScale
                        scaleY = drawScale
                        alpha = drawAlpha
                    }
                    .drawWithCache {
                        val s = this.size.minDimension / 24f
                        val starPath = PathParser().parsePathString(STAR_D).toPath()
                        val glintPath = PathParser().parsePathString(STAR_GLINT_D).toPath()
                        val fillBrush = if (isOn) {
                            Brush.verticalGradient(0f to Color(0xFFFFE766), 24f * s to Color(0xFFFFAE00))
                        } else {
                            Brush.verticalGradient(0f to Color(0xFFE9EDF5), 24f * s to Color(0xFFC9D0DE))
                        }
                        onDrawBehind {
                            scale(s, s, pivot = Offset.Zero) {
                                translate(0f, 1.3f) {
                                    drawPath(starPath, Color(0xFF0F2F86).copy(alpha = 0.35f))
                                }
                                drawPath(starPath, brush = fillBrush)
                                drawPath(
                                    starPath,
                                    color = Color.White,
                                    style = Stroke(width = 1.5f, join = StrokeJoin.Round),
                                )
                                drawPath(
                                    glintPath,
                                    color = Color.White.copy(alpha = 0.8f),
                                    style = Stroke(width = 1.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                                )
                            }
                        }
                    },
            )
        }
    }
}

private const val CHEST_BODY_D = "M3.5 11h17v7.5a2 2 0 0 1-2 2h-13a2 2 0 0 1-2-2z"
private const val CHEST_LID_D = "M3.5 11V9.6C3.5 6.6 7.3 4.5 12 4.5s8.5 2.1 8.5 5.1V11z"

@Composable
fun ChestIcon(
    size: Dp,
    open: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val lidDeg by animateFloatAsState(
        targetValue = if (open) -28f else 0f,
        animationSpec = bloomTween(240),
        label = "chestLid",
    )
    val effectiveLidDeg = if (LocalComfort.current.reduceMotion) (if (open) -28f else 0f) else lidDeg

    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val s = this.size.minDimension / 24f
                val bodyPath = PathParser().parsePathString(CHEST_BODY_D).toPath()
                val lidPath = PathParser().parsePathString(CHEST_LID_D).toPath()
                val bodyFill = Color(0xFFFFC94D)
                val lidFill = Color(0xFFFFB400)
                val outline = Color(0xFF7A4E00)

                onDrawBehind {
                    scale(s, s, pivot = Offset.Zero) {
                        rotate(effectiveLidDeg, pivot = Offset(3.5f, 11f)) {
                            drawPath(lidPath, lidFill)
                            drawPath(lidPath, outline, style = Stroke(width = 1.5f, join = StrokeJoin.Round))
                        }
                        drawPath(bodyPath, bodyFill)
                        drawPath(bodyPath, outline, style = Stroke(width = 1.5f, join = StrokeJoin.Round))
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(10f, 9.2f),
                            size = Size(4f, 5f),
                            cornerRadius = CornerRadius(1.2f, 1.2f),
                        )
                        drawRoundRect(
                            color = outline,
                            topLeft = Offset(10f, 9.2f),
                            size = Size(4f, 5f),
                            cornerRadius = CornerRadius(1.2f, 1.2f),
                            style = Stroke(width = 1.3f),
                        )
                    }
                }
            },
    )
}

@Composable
fun MiniFlower(
    size: Dp,
    petal: Color = PetalPink,
    core: Color = PetalGold,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension / 24f
        scale(s, s, pivot = Offset.Zero) {
            repeat(5) { i ->
                rotate(i * 72f, pivot = Offset(12f, 12f)) {
                    drawOval(
                        color = petal,
                        topLeft = Offset(12f - 3.9f, 6.7f - 5.5f),
                        size = Size(7.8f, 11f),
                    )
                }
            }
            drawCircle(color = core, radius = 3.3f, center = Offset(12f, 12f))
        }
    }
}

private const val GLYPH_STEM_D = "M5 20V10.5a2 2 0 0 1 2-2h6.5"
private const val GLYPH_HEAD_D = "M20.5 8.5 13.5 3.9v9.2z"

@Composable
fun ArrowGlyph(
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val s = this.size.minDimension / 24f
                val stem = PathParser().parsePathString(GLYPH_STEM_D).toPath()
                val head = PathParser().parsePathString(GLYPH_HEAD_D).toPath()
                onDrawBehind {
                    scale(s, s, pivot = Offset.Zero) {
                        drawPath(stem, color, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
                        drawPath(head, color)
                        drawPath(head, color, style = Stroke(width = 1.2f, join = StrokeJoin.Round))
                    }
                }
            },
    )
}

@Preview(showBackground = true, name = "Glyphs - Meadow")
@Composable
private fun GlyphsMeadowPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.MEADOW.theme()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            WordArt("Unstoppable!")
            HeartsRow(full = 2, of = 3, breakingIndex = 2, breakPreviewFraction = 0.5f)
            StarArc(filled = 4, landed = 5)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ChestIcon(36.dp, open = false)
                ChestIcon(36.dp, open = true)
                MiniFlower(24.dp)
                ArrowGlyph(24.dp, LocalGardenTheme.current.accent)
            }
        }
    }
}

@Preview(showBackground = true, name = "Glyphs - Lagoon")
@Composable
private fun GlyphsLagoonPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.LAGOON.theme()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            WordArt("Excellent!")
            StarArc(filled = 5, landed = 5)
        }
    }
}

@Preview(showBackground = true, name = "Glyphs - Reduce Motion")
@Composable
private fun GlyphsReduceMotionPreview() {
    CompositionLocalProvider(
        LocalGardenTheme provides Palettes.MEADOW.theme(),
        LocalComfort provides Comfort(largerText = false, reduceMotion = true),
    ) {
        WordArt("Nice!")
    }
}
