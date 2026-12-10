package com.aweagle.arrowbloom.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.components.ArrowCanvas
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.game.CoachZone
import com.aweagle.arrowbloom.ui.game.GameDock
import com.aweagle.arrowbloom.ui.game.GameScreenWide
import com.aweagle.arrowbloom.ui.game.GameTopBar
import com.aweagle.arrowbloom.ui.game.GameZonesRules
import com.aweagle.arrowbloom.ui.game.PraiseZone
import com.aweagle.arrowbloom.ui.game.StatusRow
import com.aweagle.arrowbloom.ui.layout.GameLayoutMode
import com.aweagle.arrowbloom.ui.layout.GameLayoutSelector
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.overlays.CelebrationOverlay
import com.aweagle.arrowbloom.ui.overlays.FailSheetOverlay
import com.aweagle.arrowbloom.ui.overlays.GardenCompleteOverlay
import com.aweagle.arrowbloom.ui.overlays.HintOfferSheet
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Game screen grid (S5 §3.3): top bar, status row, optional coach zone, board straight on the
 * Direction A garden ground, praise zone under it, and icon-only round dock.
 */
@Composable
fun GameScreen(state: GameUiState, vm: GameViewModel) {
    val theme = LocalGardenTheme.current
    val accent = theme.accent
    val reduceMotion = LocalComfort.current.reduceMotion
    val config = LocalConfiguration.current
    val wc = LocalWindowClass.current
    val compactHeight = config.screenHeightDp < 700
    val splitShort = config.screenHeightDp < 480
    val layoutMode = GameLayoutSelector.select(wc, config.screenHeightDp)
    val density = LocalDensity.current

    val shakeX = remember(state.boardSeq) { Animatable(0f) }
    LaunchedEffect(state.blockedEvent?.seq, reduceMotion) {
        if (state.blockedEvent == null) return@LaunchedEffect
        if (reduceMotion) {
            shakeX.snapTo(0f)
            return@LaunchedEffect
        }
        val dpPx = with(density) { 1.dp.toPx() }
        shakeX.snapTo(0f)
        shakeX.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 240
                0f at 0
                (6f * dpPx) at 40
                (-6f * dpPx) at 80
                (4f * dpPx) at 120
                (-4f * dpPx) at 160
                (2f * dpPx) at 200
                0f at 240
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .gardenScreenGround(theme),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (layoutMode == GameLayoutMode.WIDE_LANDSCAPE) {
            GameScreenWide(state = state, vm = vm, shakeXPx = shakeX.value)
        } else {
            val colMod = if (layoutMode == GameLayoutMode.MEDIUM_OR_PORTRAIT_TABLET) {
                Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
            } else {
                Modifier.fillMaxSize()
            }
            Column(
                modifier = colMod
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal)),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GameTopBar(
                    state = state,
                    onBack = { vm.feedback.tap(); vm.goHome() },
                    onSettings = { vm.feedback.tap(); vm.openSettings() },
                    onDebugNextGarden = { vm.debugNextGarden() },
                    onDebugSkipFive = { vm.debugSkipFive() },
                )

                StatusRow(
                    state = state,
                    onDebugAutoTap = { vm.debugAutoTap() },
                    onDebugWrongTap = { vm.debugWrongTap() },
                )

                if (state.hasCoachZone && !splitShort) {
                    CoachZone(coach = state.coach)
                }

                if (state.isLoadingBoard) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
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
                        val boardEnter = remember(state.boardSeq) { Animatable(if (reduceMotion || state.boardSeq <= 1L) 1f else 0f) }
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
                                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp)
                                .graphicsLayer {
                                    val t = boardEnter.value
                                    val s = 0.96f + 0.04f * t
                                    scaleX = s
                                    scaleY = s
                                    alpha = t
                                }
                                .offset { IntOffset(shakeX.value.roundToInt(), 0) }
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

                            if (splitShort) {
                                var splitStripVisible by remember(state.praise?.seq) {
                                    mutableStateOf(GameZonesRules.isPraiseVisible(state.praise))
                                }
                                LaunchedEffect(state.praise?.seq) {
                                    if (GameZonesRules.isPraiseVisible(state.praise)) {
                                        splitStripVisible = true
                                        delay(1200L)
                                        splitStripVisible = false
                                    } else {
                                        splitStripVisible = false
                                    }
                                }
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = splitStripVisible && state.praise != null,
                                    enter = fadeIn(tween(150)),
                                    exit = fadeOut(tween(150)),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 6.dp),
                                ) {
                                    state.praise?.let { p ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Ink.copy(alpha = 0.88f),
                                        ) {
                                            Text(
                                                text = p.text,
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!splitShort) {
                    PraiseZone(
                        praise = state.praise,
                        zoneHeight = if (compactHeight) 56.dp else 72.dp,
                        wordMaxSize = if (compactHeight) 38.dp else 46.dp,
                    )
                    Spacer(Modifier.height(if (compactHeight) 8.dp else 10.dp))
                }

                val dockCircle = when {
                    layoutMode == GameLayoutMode.MEDIUM_OR_PORTRAIT_TABLET -> 72.dp
                    compactHeight -> 56.dp
                    else -> 64.dp
                }
                GameDock(
                    state = state,
                    vm = vm,
                    circleSize = dockCircle,
                    bottomPadding = if (splitShort) 8.dp else 18.dp,
                )
            }
        }

        if (state.showHintOfferDialog) HintOfferSheet(state, vm)
        if (state.failed && state.outcome == null) FailSheetOverlay(state, vm)

        var lastOutcome by remember { mutableStateOf(state.outcome) }
        if (state.outcome != null) {
            lastOutcome = state.outcome
        }
        val slideDownPx = with(density) { 24.dp.toPx().roundToInt() }
        AnimatedVisibility(
            visible = state.outcome != null,
            enter = EnterTransition.None,
            exit = if (reduceMotion) {
                fadeOut(tween(150))
            } else {
                slideOutVertically(tween(280)) { slideDownPx } + fadeOut(tween(280))
            },
        ) {
            val showing = state.outcome ?: lastOutcome
            if (showing != null) {
                val interactive = state.outcome != null
                val gardenDone = showing.gardenComplete
                if (gardenDone != null) {
                    GardenCompleteOverlay(
                        outcome = showing,
                        gc = gardenDone,
                        vm = vm,
                        interactive = interactive,
                    )
                } else {
                    CelebrationOverlay(
                        outcome = showing,
                        state = state,
                        vm = vm,
                        interactive = interactive,
                    )
                }
            }
        }
    }
}
