package com.aweagle.arrowbloom.ui.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.ui.Button
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.OnAccent
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.TextSecondary

/** Ensures every interactive element satisfies at least 48 dp in both axes. */
fun Modifier.bloomTouchTarget(): Modifier = defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)

@Composable
fun BloomCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalGardenTheme.current
    val accent = theme.accent
    val shape = RoundedCornerShape(20.dp)
    // The page fades to white at 55%, so below that a white card needs an edge of its own: a garden
    // hairline plus a firmer shadow (0.08 vanished on real phones; Claude, 9 Dec 2026).
    Surface(
        shape = shape,
        color = Color.White,
        border = BorderStroke(1.dp, theme.hairline),
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.10f),
                spotColor = accent.copy(alpha = 0.18f),
            ),
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

@Composable
fun CapsulePill(
    icon: @Composable () -> Unit,
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val accent = LocalGardenTheme.current.accent
    val pillModifier = Modifier
        .heightIn(min = 40.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(accent.copy(alpha = 0.08f))
        .padding(start = 9.dp, end = 13.dp, top = 6.dp, bottom = 6.dp)

    if (onClick != null) {
        Box(
            modifier = modifier
                .bloomTouchTarget()
                .pressable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = pillModifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                icon()
                Text(
                    text = text,
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }
    } else {
        Row(
            modifier = modifier.then(pillModifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            icon()
            Text(
                text = text,
                color = Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }
    }
}

@Composable
fun PrimaryPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    enabled: Boolean = true,
) {
    val accent = LocalGardenTheme.current.accent
    val shape = RoundedCornerShape(28.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = OnAccent,
            disabledContainerColor = accent,
            disabledContentColor = OnAccent,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 18.dp,
                        shape = shape,
                        ambientColor = accent.copy(alpha = 0.28f),
                        spotColor = accent.copy(alpha = 0.28f),
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SoftPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    enabled: Boolean = true,
) {
    val accent = LocalGardenTheme.current.accent
    val shape = RoundedCornerShape(24.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = accent.copy(alpha = 0.08f),
            contentColor = Ink,
            disabledContainerColor = accent.copy(alpha = 0.08f),
            disabledContentColor = Ink,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.4f),
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun OutlinePill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    enabled: Boolean = true,
) {
    val accent = LocalGardenTheme.current.accent
    val shape = RoundedCornerShape(24.dp)
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        border = BorderStroke(2.dp, accent),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = accent,
            disabledContainerColor = Color.White,
            disabledContentColor = accent,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.4f),
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    enabled: Boolean = true,
    underlined: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.textButtonColors(
            containerColor = Color.Transparent,
            contentColor = TextSecondary,
            disabledContentColor = TextSecondary,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.4f),
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            textDecoration = if (underlined) TextDecoration.Underline else null,
        )
    }
}

@Composable
fun WhitePill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    enabled: Boolean = true,
) {
    val accent = LocalGardenTheme.current.accent
    val shape = RoundedCornerShape(28.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = accent,
            disabledContainerColor = Color.White,
            disabledContentColor = accent,
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 22.dp,
                        shape = shape,
                        ambientColor = Color(0xFF081C3C).copy(alpha = 0.30f),
                        spotColor = Color(0xFF081C3C).copy(alpha = 0.30f),
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
}

@Composable
fun OutlineOnColour(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .bloomTouchTarget()
            .alpha(if (enabled) 1f else 0.4f)
            .pressable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White,
                disabledContentColor = Color.White,
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier.heightIn(min = 44.dp),
        ) {
            if (leading != null) {
                Icon(leading, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    enabled: Boolean = true,
) {
    val textShadow = Shadow(color = Color(0xFF051428).copy(alpha = 0.35f), offset = Offset(0f, 2f), blurRadius = 4f)
    Row(
        modifier = modifier
            .bloomTouchTarget()
            .clip(RoundedCornerShape(16.dp))
            .alpha(if (enabled) 1f else 0.4f)
            .pressable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
        }
        Text(
            text = text,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(shadow = textShadow),
        )
    }
}

@Composable
fun RoundAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Int? = null,
    badgeText: String? = null,
    glowing: Boolean = false,
    enabled: Boolean = true,
    circleSize: Dp = 64.dp,
) {
    val accent = LocalGardenTheme.current.accent
    val reduceMotion = LocalComfort.current.reduceMotion

    val haloAlpha = if (glowing && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "roundHalo")
        val anim by transition.animateFloat(
            initialValue = 0.6f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse),
            label = "haloAlpha",
        )
        anim
    } else {
        1f
    }

    Box(
        modifier = modifier
            .size(circleSize)
            .alpha(if (enabled) 1f else 0.4f)
            .drawBehind {
                if (glowing) {
                    val baseR = size.minDimension / 2f
                    drawCircle(
                        color = accent.copy(alpha = 0.06f * haloAlpha),
                        radius = baseR + 16.dp.toPx(),
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.13f * haloAlpha),
                        radius = baseR + 8.dp.toPx(),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .then(
                    if (enabled) {
                        Modifier.shadow(
                            elevation = 16.dp,
                            shape = CircleShape,
                            ambientColor = accent.copy(alpha = 0.16f),
                            spotColor = accent.copy(alpha = 0.16f),
                        )
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape)
                .background(Color.White)
                .semantics(mergeDescendants = true) {
                    this.contentDescription = contentDescription
                    role = Role.Button
                }
                .pressable(enabled = enabled, onClick = onClick)
                .drawBehind {
                    if (glowing) {
                        val sw = 3.dp.toPx()
                        drawCircle(
                            color = accent,
                            radius = size.minDimension / 2f - sw / 2f,
                            style = Stroke(width = sw),
                        )
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp),
            )
        }

        val labelBadge = badgeText ?: badge?.toString()
        if (labelBadge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-6).dp)
                    .defaultMinSize(minWidth = 26.dp, minHeight = 26.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.White)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelBadge,
                    color = Color.White,
                    fontSize = if (badgeText != null) 12.sp else 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Pills - Meadow")
@Composable
private fun PillsMeadowPreview() {
    androidx.compose.runtime.CompositionLocalProvider(LocalGardenTheme provides Palettes.MEADOW.theme()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BloomCard {
                PrimaryPill("Continue · Level 12", onClick = {})
                Spacer(Modifier.size(8.dp))
                SoftPill("Hint", onClick = {})
                Spacer(Modifier.size(8.dp))
                OutlinePill("Outline", onClick = {})
                GhostButton("Skip", onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                CapsulePill(icon = { Icon(Icons.Filled.Star, null, tint = Color(0xFFFFB400), modifier = Modifier.size(18.dp)) }, text = "240", onClick = {})
                RoundAction(Icons.Filled.Lightbulb, "Hint, 3 left", onClick = {}, badge = 3, glowing = true)
                RoundAction(Icons.Filled.Replay, "Restart", onClick = {})
            }
        }
    }
}

@Preview(showBackground = true, name = "Pills - Lagoon")
@Composable
private fun PillsLagoonPreview() {
    androidx.compose.runtime.CompositionLocalProvider(LocalGardenTheme provides Palettes.LAGOON.theme()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryPill("Play Level 47", leading = Icons.Filled.PlayArrow, onClick = {})
            RoundAction(Icons.Filled.Lightbulb, "Hint, 3 left", onClick = {}, badge = 3, glowing = true)
        }
    }
}

@Preview(showBackground = true, name = "Pills - Reduce Motion")
@Composable
private fun PillsReduceMotionPreview() {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalGardenTheme provides Palettes.MEADOW.theme(),
        LocalComfort provides Comfort(largerText = false, reduceMotion = true),
    ) {
        RoundAction(Icons.Filled.Lightbulb, "Hint, 3 left", onClick = {}, badge = 3, glowing = true)
    }
}
