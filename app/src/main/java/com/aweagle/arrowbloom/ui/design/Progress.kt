package com.aweagle.arrowbloom.ui.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.SurfaceBorder

@Composable
fun BloomProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = LocalGardenTheme.current.accent,
) {
    val pct by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = bloomTween(600),
        label = "bloomBar",
    )
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(shape)
            .background(SurfaceBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(pct)
                .clip(shape)
                .background(color),
        )
    }
}

@Composable
fun GoldProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    val pct by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = bloomTween(600),
        label = "goldBar",
    )
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.25f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(pct)
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xFFFFD866),
                        1f to Color(0xFFFFB400),
                    ),
                ),
        )
    }
}

@Composable
fun ProgressRing(
    fraction: Float,
    size: Dp = 64.dp,
    label: String,
    modifier: Modifier = Modifier,
) {
    val accent = LocalGardenTheme.current.accent
    val pct by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = bloomTween(600),
        label = "ringArc",
    )
    val labelSp = with(LocalDensity.current) { (size * 0.24f).toSp() }

    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val strokePx = 7.dp.toPx()
                val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
                val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                onDrawBehind {
                    drawArc(
                        color = SurfaceBorder,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx),
                    )
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = 360f * pct,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = Ink,
            style = TextStyle(
                fontFamily = NunitoBlack,
                fontWeight = FontWeight.Black,
                fontSize = labelSp,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}

@Preview(showBackground = true, name = "Progress - Meadow")
@Composable
private fun ProgressMeadowPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.MEADOW.theme()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BloomProgressBar(0.65f)
            Box(Modifier.background(LocalGardenTheme.current.accent).padding(8.dp)) {
                GoldProgressBar(0.8f)
            }
            ProgressRing(0.75f, label = "15/20")
        }
    }
}

@Preview(showBackground = true, name = "Progress - Lagoon")
@Composable
private fun ProgressLagoonPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.LAGOON.theme()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BloomProgressBar(0.45f)
            ProgressRing(0.3f, label = "6/20")
        }
    }
}

@Preview(showBackground = true, name = "Progress - Reduce Motion")
@Composable
private fun ProgressReduceMotionPreview() {
    CompositionLocalProvider(
        LocalGardenTheme provides Palettes.MEADOW.theme(),
        LocalComfort provides Comfort(largerText = false, reduceMotion = true),
    ) {
        ProgressRing(0.5f, label = "10/20")
    }
}
