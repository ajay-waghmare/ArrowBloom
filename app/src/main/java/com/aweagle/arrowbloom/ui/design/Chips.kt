package com.aweagle.arrowbloom.ui.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.PetalGold
import com.aweagle.arrowbloom.ui.theme.TextSecondary

enum class ChipStyle { Normal, Hot, Muted }

@Composable
fun BloomChip(
    style: ChipStyle = ChipStyle.Normal,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    text: String,
    popTrigger: Int = 0,
    minWidth: Dp = 100.dp,
    textContent: (@Composable (Color) -> Unit)? = null,
) {
    val accent = LocalGardenTheme.current.accent
    val reduceMotion = LocalComfort.current.reduceMotion
    val shape = RoundedCornerShape(12.dp)

    val targetBg = when (style) {
        ChipStyle.Normal -> accent.copy(alpha = 0.08f)
        ChipStyle.Hot -> accent
        ChipStyle.Muted -> Ink.copy(alpha = 0.05f)
    }
    val targetFg = when (style) {
        ChipStyle.Normal -> Ink
        ChipStyle.Hot -> Color.White
        ChipStyle.Muted -> TextSecondary
    }
    val bgColor by animateColorAsState(targetBg, bloomTween(200), label = "chipBg")
    val fgColor by animateColorAsState(targetFg, bloomTween(200), label = "chipFg")

    val scale = remember { Animatable(1f) }
    LaunchedEffect(popTrigger, reduceMotion) {
        if (popTrigger > 0 && !reduceMotion) {
            scale.snapTo(1.15f)
            scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
        } else {
            scale.snapTo(1f)
        }
    }

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .defaultMinSize(minWidth = minWidth)
            .heightIn(min = 40.dp)
            .then(
                if (style == ChipStyle.Hot) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = shape,
                        ambientColor = accent.copy(alpha = 0.28f),
                        spotColor = accent.copy(alpha = 0.28f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(bgColor)
            .padding(horizontal = 11.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) leading()
        if (textContent != null) {
            textContent(fgColor)
        } else {
            Text(
                text = text,
                color = fgColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }
    }
}

@Preview(showBackground = true, name = "Chips - Meadow")
@Composable
private fun ChipsMeadowPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.MEADOW.theme()) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomChip(ChipStyle.Normal, leading = { ArrowGlyph(16.dp, LocalGardenTheme.current.accent) }, text = "5")
            BloomChip(ChipStyle.Hot, leading = { MiniFlower(16.dp, Color.White, PetalGold) }, text = "Chain ×4")
            BloomChip(ChipStyle.Muted, leading = { MiniFlower(16.dp, Color(0xFFC0C7D6), Color(0xFFD5DAE4)) }, text = "Chain ×0")
        }
    }
}

@Preview(showBackground = true, name = "Chips - Lagoon")
@Composable
private fun ChipsLagoonPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.LAGOON.theme()) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloomChip(ChipStyle.Hot, text = "Chain ×5")
            BloomChip(ChipStyle.Muted, text = "Chain ×0")
        }
    }
}

@Preview(showBackground = true, name = "Chips - Reduce Motion")
@Composable
private fun ChipsReduceMotionPreview() {
    CompositionLocalProvider(
        LocalGardenTheme provides Palettes.MEADOW.theme(),
        LocalComfort provides Comfort(largerText = false, reduceMotion = true),
    ) {
        BloomChip(ChipStyle.Hot, text = "Chain ×3", popTrigger = 1)
    }
}
