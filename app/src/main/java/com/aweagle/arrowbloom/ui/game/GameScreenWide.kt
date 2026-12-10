package com.aweagle.arrowbloom.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.engagement.PraiseDirector
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.components.ArrowCanvas
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.BloomProgressBar
import com.aweagle.arrowbloom.ui.design.ChestIcon
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.bloomTouchTarget
import com.aweagle.arrowbloom.ui.overlays.chestRowModel
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * EXPANDED landscape game screen layout (`img/tablet.png`, S8 §3.2): board and praise left, level
 * header, hearts/chips, chest/streak card, and left-aligned dock right.
 */
@Composable
fun GameScreenWide(
    state: GameUiState,
    vm: GameViewModel,
    shakeXPx: Float,
) {
    val theme = LocalGardenTheme.current
    val accent = theme.accent
    val reduceMotion = LocalComfort.current.reduceMotion
    val res = LocalContext.current.resources

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal)),
    ) {
        val totalW = maxWidth
        val gapBetweenCols = if (totalW >= 1060.dp) 80.dp else 40.dp
        val startMargin = if (totalW >= 1060.dp) 80.dp else 48.dp
        val endMargin = if (totalW >= 1060.dp) 70.dp else 36.dp
        val boardWidth = if (totalW >= 1060.dp) {
            (totalW * 0.42f).coerceIn(500.dp, 640.dp)
        } else {
            (totalW * 0.42f).coerceIn(340.dp, (totalW - startMargin - gapBetweenCols - endMargin - 320.dp).coerceAtLeast(340.dp))
        }

        // Top bar: Back (left) and gear (right), 48 dp buttons with 30 dp icons, padding 14 / 22 dp.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .bloomTouchTarget()
                    .pressable { vm.feedback.tap(); vm.goHome() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                    contentDescription = stringResource(R.string.home),
                    tint = accent,
                    modifier = Modifier.size(30.dp),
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
                    tint = accent,
                    modifier = Modifier.size(30.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = startMargin, end = endMargin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: Board column
            Column(
                modifier = Modifier
                    .width(boardWidth)
                    .fillMaxHeight()
                    .padding(top = 58.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (state.hasCoachZone) {
                    CoachZone(coach = state.coach)
                }

                if (state.isLoadingBoard) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = accent)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.loading_board),
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                } else {
                    key(state.boardSeq) {
                        val boardEnter = remember(state.boardSeq) {
                            Animatable(if (reduceMotion || state.boardSeq <= 1L) 1f else 0f)
                        }
                        LaunchedEffect(state.boardSeq, reduceMotion) {
                            if (reduceMotion || state.boardSeq <= 1L) {
                                boardEnter.snapTo(1f)
                            } else {
                                boardEnter.animateTo(1f, tween(220))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .graphicsLayer {
                                    val t = boardEnter.value
                                    val s = 0.96f + 0.04f * t
                                    scaleX = s
                                    scaleY = s
                                    alpha = t
                                }
                                .offset { IntOffset(shakeXPx.roundToInt(), 0) }
                                .pointerInput(state.boardSeq) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                        vm.onGameInteraction()
                                    }
                                },
                        ) {
                            ArrowCanvas(
                                board = state.board,
                                palette = state.palette,
                                arrowStyle = state.arrowStyle,
                                escapeEvent = state.escapeEvent,
                                blockedEvent = state.blockedEvent,
                                hintArrowId = state.hintArrowId,
                                guidedArrowId = state.guidedArrowId,
                                guideHandArrowId = state.guideHandArrowId,
                                tapMarker = state.coachTapMarker,
                                showGrid = state.showGrid,
                                contentDescription = stringResource(
                                    R.string.a11y_board,
                                    state.board.rows,
                                    state.board.cols,
                                    state.remainingArrows,
                                ),
                                onArrowTapped = vm::onArrowTapped,
                                onArrowPressed = vm::onArrowPressed,
                                onZoomOverThreshold = { maxScale -> vm.onBoardZoomThreshold(state.level, maxScale) },
                                onCascadeTapSkip = vm::skipClearCascade,
                                boardSeq = state.boardSeq,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                PraiseZone(
                    praise = state.praise,
                    zoneHeight = 84.dp,
                    wordMaxSize = 56.dp,
                )
            }

            Spacer(Modifier.width(gapBetweenCols))

            // Right: Info column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                val isDaily = state.mode == RunMode.DAILY
                val isEndless = !isDaily && state.gardenSize <= 0

                val k2Text = when {
                    isDaily -> stringResource(R.string.daily_bloom).uppercase()
                    isEndless -> stringResource(R.string.garden_endless_label).uppercase()
                    else -> stringResource(R.string.garden_label, state.gardenIndex + 1, stringResource(state.gardenNameRes)).uppercase()
                }
                Text(
                    text = k2Text,
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.08.sp,
                )

                Spacer(Modifier.height(4.dp))

                val titleText = if (isDaily) {
                    stringResource(R.string.daily_number, state.dailyNumber)
                } else {
                    stringResource(R.string.level_n, state.level)
                }
                Text(
                    text = titleText,
                    color = Ink,
                    fontFamily = NunitoBlack,
                    fontWeight = FontWeight.Black,
                    fontSize = 46.sp,
                    lineHeight = 50.sp,
                    modifier = if (BuildConfig.DEBUG) {
                        Modifier.pointerInput(Unit) { detectTapGestures(onLongPress = { vm.debugNextGarden() }) }
                    } else {
                        Modifier
                    },
                )

                val subText = when {
                    isDaily -> stringResource(R.string.daily_same_for_everyone_short)
                    isEndless -> stringResource(state.gardenNameRes)
                    else -> stringResource(
                        R.string.tablet_level_sub,
                        state.gardenPosition,
                        state.gardenSize,
                        state.gardenStars,
                        state.gardenMaxStars,
                    )
                }
                Text(
                    text = subText,
                    color = TextSecondary,
                    fontSize = 18.sp,
                    modifier = if (BuildConfig.DEBUG) {
                        Modifier.pointerInput(Unit) { detectTapGestures(onLongPress = { vm.debugSkipFive() }) }
                    } else {
                        Modifier
                    },
                )

                Spacer(Modifier.height(26.dp))

                StatusRowLeftAligned(
                    state = state,
                    onDebugAutoTap = { vm.debugAutoTap() },
                    onDebugWrongTap = { vm.debugWrongTap() },
                )

                Spacer(Modifier.height(20.dp))

                if (!isDaily && !isEndless) {
                    val claimedInGarden = state.claimedChests.mapNotNull { key ->
                        val parts = key.split(':')
                        if (parts.size == 2 && parts[0].toIntOrNull() == state.gardenIndex) parts[1].toIntOrNull() else null
                    }.toSet()
                    val chest = chestRowModel(state.gardenStars, claimedInGarden)
                    if (chest != null) {
                        BloomCard(padding = 16.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ChestIcon(size = 30.dp, open = chest.ready)
                                val gName = stringResource(state.gardenNameRes)
                                Text(
                                    text = if (chest.ready) {
                                        stringResource(R.string.chest_ready_garden, gName)
                                    } else {
                                        stringResource(R.string.chest_to_garden, chest.remaining, gName)
                                    },
                                    color = Ink,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    // Ready: only the target, never "52/15★" (same fix as Celebration; 9 Dec 2026).
                                    text = if (chest.ready) "${chest.target}★" else "${chest.stars}/${chest.target}★",
                                    color = TextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            BloomProgressBar(
                                fraction = (chest.stars.toFloat() / chest.target.toFloat()).coerceIn(0f, 1f),
                                color = accent,
                            )
                        }
                        Spacer(Modifier.height(40.dp))
                    } else {
                        Spacer(Modifier.height(14.dp))
                    }
                } else if (isDaily) {
                    BloomCard(padding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFFF7A00),
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = res.getQuantityString(R.plurals.streak_days, state.dailyStreak, state.dailyStreak),
                                color = Ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            val nextM = PraiseDirector.STREAK_MILESTONES.firstOrNull { it > state.dailyStreak }
                            if (nextM != null) {
                                Text(
                                    text = stringResource(R.string.streak_next_milestone, nextM),
                                    color = TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(40.dp))
                } else {
                    Spacer(Modifier.height(14.dp))
                }

                GameDock(
                    state = state,
                    vm = vm,
                    circleSize = 64.dp,
                    spacing = 40.dp,
                    centered = false,
                    bottomPadding = 0.dp,
                )
            }
        }
    }
}
