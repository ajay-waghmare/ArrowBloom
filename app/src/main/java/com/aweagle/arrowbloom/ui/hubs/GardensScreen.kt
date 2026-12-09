package com.aweagle.arrowbloom.ui.hubs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.engine.Gardens
import com.aweagle.arrowbloom.engine.Scoring
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.BloomProgressBar
import com.aweagle.arrowbloom.ui.design.ChestIcon
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.MiniFlower
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.design.bloomTouchTarget
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.design.theme
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.theme.DotColor
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.PetalGold
import com.aweagle.arrowbloom.ui.theme.StarGold
import com.aweagle.arrowbloom.ui.theme.SurfaceBorder
import com.aweagle.arrowbloom.ui.theme.SurfaceSoft
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.NumberFormat

/**
 * Gardens map hub (S6 §3.1, F6): cleared chapters folded, current garden active with 5-chest track
 * and 5-column level tiles, next locked garden card, and collapsed future chapters.
 */
@Composable
fun GardensScreen(
    state: GameUiState,
    vm: GameViewModel,
    listState: LazyListState = rememberLazyListState(),
) {
    val theme = LocalGardenTheme.current
    val reduceMotion = LocalComfort.current.reduceMotion
    val density = LocalDensity.current

    val model = remember(state.currentLevel, state.bestStars, state.claimedChests) {
        GardenRows.of(state.currentLevel, state.bestStars, state.claimedChests)
    }

    var expandedClearedIdx by rememberSaveable { mutableIntStateOf(-1) }
    var showAllMore by rememberSaveable { mutableStateOf(false) }
    var lastAutoScrolledSeq by rememberSaveable { mutableLongStateOf(-1L) }

    LaunchedEffect(state.gardensAutoScrollSeq, model.foldedCleared.size, reduceMotion) {
        if (state.gardensAutoScrollSeq > 0L && state.gardensAutoScrollSeq != lastAutoScrolledSeq) {
            lastAutoScrolledSeq = state.gardensAutoScrollSeq
            val targetItemIdx = 1 + model.foldedCleared.size // 0 = header, then folded items
            val topOffsetPx = -with(density) { 8.dp.roundToPx() }
            if (reduceMotion) {
                listState.scrollToItem(targetItemIdx, topOffsetPx)
            } else {
                listState.animateScrollToItem(targetItemIdx, topOffsetPx)
            }
        }
    }

    val clearedFmt = remember(state.highestCleared) { NumberFormat.getIntegerInstance().format(state.highestCleared) }
    val totalFmt = remember { NumberFormat.getIntegerInstance().format(Gardens.CAMPAIGN_LEVELS) }
    val wc = LocalWindowClass.current
    val maxColWidth = if (wc.width == WidthClass.EXPANDED) 720.dp else 640.dp
    val navInsetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPad = if (wc.width == WidthClass.EXPANDED) 36.dp else 100.dp + navInsetBottom

    Box(
        modifier = Modifier
            .fillMaxSize()
            .gardenScreenGround(theme)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = maxColWidth)
                .fillMaxSize()
                .then(if (wc.width == WidthClass.EXPANDED) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = bottomPad),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.gardens_title),
                        color = Ink,
                        fontFamily = NunitoBlack,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                    )
                    Text(
                        text = stringResource(R.string.gardens_progress, clearedFmt, totalFmt),
                        color = TextSecondary,
                        fontSize = 14.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .bloomTouchTarget()
                        .pressable { vm.feedback.tap(); vm.openSettings() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.settings),
                        tint = theme.accent,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }

        items(model.foldedCleared, key = { "folded_${it.garden.index}" }) { entry ->
            val gPalette = Palettes.forGarden(entry.garden.index)
            val gTheme = remember(gPalette) { gPalette.theme() }
            val expanded = expandedClearedIdx == entry.garden.index
            val gName = stringResource(entry.garden.nameRes)

            CompositionLocalProvider(LocalGardenTheme provides gTheme) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            vm.feedback.tap()
                            expandedClearedIdx = if (expanded) -1 else entry.garden.index
                        },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(gTheme.tintTop, Color.White)))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MiniFlower(
                                size = 18.dp,
                                petal = gPalette.petals.first(),
                                core = PetalGold,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(
                                    R.string.garden_row,
                                    entry.garden.index + 1,
                                    gName,
                                    entry.garden.firstLevel,
                                    entry.garden.lastLevel,
                                ),
                                color = Ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = gTheme.accent,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${entry.stars}★",
                                color = gTheme.accent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(Modifier.padding(top = 12.dp)) {
                                GardenChestTrack(entry, onClaim = { thr -> vm.claimStarChest(entry.garden.index, thr) })
                                Spacer(Modifier.height(10.dp))
                                GardenLevelGrid(
                                    entry = entry,
                                    currentLevel = state.currentLevel,
                                    highestCleared = state.highestCleared,
                                    bestStars = state.bestStars,
                                    onPlay = vm::startLevel,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "current_garden") {
            val cur = model.current
            val gPalette = Palettes.forGarden(cur.garden.index)
            val gTheme = remember(gPalette) { gPalette.theme() }
            val shape = RoundedCornerShape(20.dp)

            CompositionLocalProvider(LocalGardenTheme provides gTheme) {
                Surface(
                    shape = shape,
                    color = Color.White,
                    border = BorderStroke(2.dp, gTheme.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, shape, ambientColor = gTheme.accent.copy(alpha = 0.12f), spotColor = gTheme.accent.copy(alpha = 0.12f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        if (cur.garden.isEndless) {
                            Text(
                                text = stringResource(R.string.garden_endless_label).uppercase(),
                                color = gTheme.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.08.sp,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.level_n, state.currentLevel),
                                color = Ink,
                                fontFamily = NunitoBlack,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                            )
                            Spacer(Modifier.height(12.dp))
                            PrimaryPill(
                                text = stringResource(R.string.play_level, state.currentLevel),
                                leading = Icons.Filled.PlayArrow,
                                onClick = { vm.startLevel(state.currentLevel) },
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.garden_current).uppercase(),
                                        color = gTheme.accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.08.sp,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.garden_row,
                                            cur.garden.index + 1,
                                            stringResource(cur.garden.nameRes),
                                            cur.garden.firstLevel,
                                            cur.garden.lastLevel,
                                        ),
                                        color = Ink,
                                        fontFamily = NunitoBlack,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${cur.stars}/${cur.maxStars}",
                                    color = Ink,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            GardenChestTrack(cur, onClaim = { thr -> vm.claimStarChest(cur.garden.index, thr) })
                            Spacer(Modifier.height(12.dp))
                            GardenLevelGrid(
                                entry = cur,
                                currentLevel = state.currentLevel,
                                highestCleared = state.highestCleared,
                                bestStars = state.bestStars,
                                onPlay = vm::startLevel,
                            )
                        }
                    }
                }
            }
        }

        model.nextLocked?.let { nextG ->
            item(key = "next_locked_${nextG.index}") {
                val nPalette = Palettes.forGarden(nextG.index)
                val nTheme = remember(nPalette) { nPalette.theme() }
                LockedGardenRow(nextG, nTheme.tintTop, nTheme.accent)
            }
        }

        if (model.moreCount > 0) {
            if (!showAllMore) {
                item(key = "show_more") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        GhostButton(
                            text = stringResource(R.string.gardens_show_more, model.moreCount),
                            onClick = { showAllMore = true },
                        )
                    }
                }
            } else {
                items(model.moreLocked, key = { "more_${it.index}" }) { locked ->
                    val lPalette = Palettes.forGarden(locked.index)
                    LockedGardenRow(locked, lPalette.bgTop, lPalette.accent)
                }
            }
        }
    }
    }
}

@Composable
private fun GardenChestTrack(
    entry: GardenRowEntry,
    onClaim: (Int) -> Unit,
) {
    val accent = LocalGardenTheme.current.accent
    val reduceMotion = LocalComfort.current.reduceMotion

    Box(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 19.dp, start = 20.dp, end = 20.dp),
        ) {
            BloomProgressBar(
                fraction = if (entry.maxStars > 0) entry.stars.toFloat() / entry.maxStars else 0f,
                color = accent,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Economy.STAR_CHEST_THRESHOLDS.forEach { thr ->
                val claimed = thr in entry.claimedChests
                val claimable = !claimed && entry.stars >= thr
                val bounce = remember { Animatable(1f) }
                LaunchedEffect(claimable, reduceMotion) {
                    if (claimable && !reduceMotion) {
                        while (true) {
                            bounce.animateTo(1.12f, tween(260))
                            bounce.animateTo(1f, tween(260))
                            delay(380L)
                        }
                    } else {
                        bounce.snapTo(1f)
                    }
                }
                val desc = if (claimable) stringResource(R.string.chest_ready) else stringResource(R.string.chest_to_go, (thr - entry.stars).coerceAtLeast(0))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clearAndSetSemantics { contentDescription = desc }
                        .then(if (claimable) Modifier.pressable { onClaim(thr) } else Modifier),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .drawBehind {
                                if (claimable) {
                                    drawCircle(PetalGold.copy(alpha = 0.25f), radius = 20.dp.toPx())
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (claimed) accent else Color.White,
                            border = if (claimed) null else BorderStroke(1.5.dp, SurfaceBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(36.dp)
                                .graphicsLayer {
                                    scaleX = bounce.value
                                    scaleY = bounce.value
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (claimed) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                } else {
                                    ChestIcon(size = 22.dp, open = claimable)
                                }
                            }
                        }
                    }
                    Text(
                        text = "${thr}★",
                        color = if (claimed || claimable) accent else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun GardenLevelGrid(
    entry: GardenRowEntry,
    currentLevel: Int,
    highestCleared: Int,
    bestStars: Map<Int, Int>,
    onPlay: (Int) -> Unit,
) {
    val accent = LocalGardenTheme.current.accent
    val levels = (entry.garden.firstLevel..entry.garden.lastLevel).toList()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        levels.chunked(5).forEach { rowLvls ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowLvls.forEach { lvl ->
                    val stars = bestStars[lvl] ?: 0
                    val unlocked = lvl <= currentLevel || lvl <= highestCleared + 1
                    val isCur = lvl == currentLevel
                    val desc = if (unlocked) {
                        stringResource(R.string.a11y_level_tile, lvl, stars)
                    } else {
                        stringResource(R.string.a11y_level_locked, lvl)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    isCur -> accent
                                    unlocked -> SurfaceSoft
                                    else -> Color.Transparent
                                },
                            )
                            .clearAndSetSemantics { contentDescription = desc }
                            .then(if (unlocked) Modifier.pressable { onPlay(lvl) } else Modifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = lvl.toString(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    isCur -> Color.White
                                    unlocked -> Ink
                                    else -> DotColor
                                },
                            )
                            if (isCur) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp),
                                )
                            } else if (stars > 0) {
                                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                    repeat(Scoring.MAX_STARS) { i ->
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = if (i < stars) StarGold else DotColor,
                                            modifier = Modifier.size(9.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LockedGardenRow(
    garden: com.aweagle.arrowbloom.engine.Garden,
    tintTop: Color,
    accent: Color,
) {
    BloomCard(padding = 0.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(tintTop, Color.White)))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        R.string.garden_row,
                        garden.index + 1,
                        stringResource(garden.nameRes),
                        garden.firstLevel,
                        garden.lastLevel,
                    ),
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.garden_opens_at, garden.firstLevel),
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
            }
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
