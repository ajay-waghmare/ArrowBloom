package com.aweagle.arrowbloom.ui.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.theme.HeartRed
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.SurfaceBorder
import com.aweagle.arrowbloom.ui.theme.TextMuted
import com.aweagle.arrowbloom.ui.theme.TextSecondary

@Composable
fun BloomToggle(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val accent = LocalGardenTheme.current.accent
    val trackColor by animateColorAsState(
        targetValue = if (checked) accent else SurfaceBorder,
        animationSpec = bloomTween(150),
        label = "toggleTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        animationSpec = bloomTween(150),
        label = "toggleThumb",
    )

    val visual: @Composable (Modifier) -> Unit = { boxMod ->
        Box(
            modifier = boxMod
                .size(width = 52.dp, height = 32.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .clip(RoundedCornerShape(16.dp))
                .background(trackColor),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(24.dp)
                    .shadow(1.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }

    if (onCheckedChange != null) {
        Box(
            modifier = modifier
                .bloomTouchTarget()
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                ),
            contentAlignment = Alignment.Center,
        ) {
            visual(Modifier)
        }
    } else {
        visual(modifier.clearAndSetSemantics {})
    }
}

@Composable
fun SegmentedTabs(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return
    val accent = LocalGardenTheme.current.accent
    val reduceMotion = LocalComfort.current.reduceMotion
    val safeSelected = selected.coerceIn(0, options.lastIndex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(accent.copy(alpha = 0.08f))
            .padding(4.dp),
    ) {
        val segWidth = maxWidth / options.size
        val indicatorOffset by animateDpAsState(
            targetValue = segWidth * safeSelected,
            animationSpec = bloomTween(if (reduceMotion) 0 else 200),
            label = "segSlide",
        )

        Box(
            modifier = Modifier
                .offset(x = if (reduceMotion) segWidth * safeSelected else indicatorOffset)
                .width(segWidth)
                .heightIn(min = 40.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = accent.copy(alpha = 0.16f),
                    spotColor = accent.copy(alpha = 0.16f),
                )
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White),
        )

        Row(Modifier.fillMaxWidth()) {
            options.forEachIndexed { idx, label ->
                val isSelected = idx == safeSelected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(idx) },
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Ink else TextSecondary,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    label: String,
    isNew: Boolean = false,
    value: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    toggleChecked: Boolean? = null,
) {
    val interactiveModifier = when {
        toggleChecked != null && onClick != null -> Modifier.toggleable(
            value = toggleChecked,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = { onClick() },
        )
        onClick != null -> Modifier.pressable(enabled = enabled, onClick = onClick)
        else -> Modifier
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .then(interactiveModifier)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier
                    .size(24.dp)
                    .alpha(if (enabled) 1f else 0.45f),
            )
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (enabled) 1f else 0.55f),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = label,
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isNew) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(HeartRed)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_new_badge),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }
            }
            if (!value.isNullOrBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = value,
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Spacer(Modifier.width(8.dp))
            when {
                trailing != null -> trailing()
                onClick != null -> Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextMuted)
            }
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = Ink.copy(alpha = 0.07f),
        )
    }
}

data class NavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String,
    val badgeCount: Int = 0,
)

@Composable
fun BloomNavBar(
    items: List<NavItem>,
    selected: Screen,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalGardenTheme.current.accent
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .drawBehind {
                drawLine(
                    color = Ink.copy(alpha = 0.06f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .defaultMinSize(minHeight = 72.dp)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val isActive = item.screen == selected
                val pillAlpha by animateFloatAsState(
                    targetValue = if (isActive) 0.12f else 0f,
                    animationSpec = bloomTween(150),
                    label = "navPill",
                )
                Column(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 68.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .semantics { this.selected = isActive }
                        .clickable(onClick = { onSelect(item.screen) })
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 64.dp, height = 34.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 58.dp, height = 32.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(accent.copy(alpha = pillAlpha)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = if (isActive) accent else TextSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        if (item.badgeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-3).dp, y = (-2).dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .padding(1.5.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = item.badgeCount.coerceAtMost(9).toString(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    lineHeight = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                                )
                            }
                        }
                    }
                    Text(
                        text = item.label,
                        color = if (isActive) accent else TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * 80 dp vertical navigation rail used on EXPANDED widths (S8 §3.3).
 */
@Composable
fun BloomNavRail(
    items: List<NavItem>,
    selected: Screen,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalGardenTheme.current.accent
    Column(
        modifier = modifier
            .width(80.dp)
            .fillMaxHeight()
            .background(Color.White)
            .drawBehind {
                drawLine(
                    color = Ink.copy(alpha = 0.06f),
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 16.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        items.forEach { item ->
            val isActive = item.screen == selected
            val pillAlpha by animateFloatAsState(
                targetValue = if (isActive) 0.12f else 0f,
                animationSpec = bloomTween(150),
                label = "railPill",
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .semantics { this.selected = isActive }
                    .clickable(onClick = { onSelect(item.screen) })
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier.size(width = 60.dp, height = 34.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 56.dp, height = 32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(accent.copy(alpha = pillAlpha)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (isActive) accent else TextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    if (item.badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-2).dp, y = (-2).dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(1.5.dp)
                                .clip(CircleShape)
                                .background(accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = item.badgeCount.coerceAtMost(9).toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                            )
                        }
                    }
                }
                Text(
                    text = item.label,
                    color = if (isActive) accent else TextSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Controls - Meadow")
@Composable
private fun ControlsMeadowPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.MEADOW.theme()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SegmentedTabs(listOf("Daily", "Stats"), selected = 0, onSelect = {})
            SettingsRow(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                label = "Voice praise",
                isNew = true,
                trailing = { BloomToggle(checked = true, onCheckedChange = null) },
                onClick = {},
                toggleChecked = true,
            )
            BloomNavBar(
                items = listOf(
                    NavItem(Screen.HOME, Icons.Filled.Home, "Home"),
                    NavItem(Screen.GARDENS, Icons.Filled.Explore, "Gardens"),
                    NavItem(Screen.CALENDAR, Icons.Filled.CalendarMonth, "Calendar"),
                    NavItem(Screen.QUESTS, Icons.Filled.EmojiEvents, "Quests", badgeCount = 1),
                    NavItem(Screen.SHOP, Icons.Filled.Store, "Shop"),
                ),
                selected = Screen.HOME,
                onSelect = {},
            )
        }
    }
}

@Preview(showBackground = true, name = "Controls - Lagoon")
@Composable
private fun ControlsLagoonPreview() {
    CompositionLocalProvider(LocalGardenTheme provides Palettes.LAGOON.theme()) {
        SegmentedTabs(listOf("All", "Shaped"), selected = 1, onSelect = {})
    }
}

@Preview(showBackground = true, name = "Controls - Reduce Motion")
@Composable
private fun ControlsReduceMotionPreview() {
    CompositionLocalProvider(
        LocalGardenTheme provides Palettes.MEADOW.theme(),
        LocalComfort provides Comfort(largerText = false, reduceMotion = true),
    ) {
        SegmentedTabs(listOf("All", "Shaped"), selected = 1, onSelect = {})
    }
}
