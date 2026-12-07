package com.aweagle.arrowbloom.ui.overlays

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Resources
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.engine.Scoring
import com.aweagle.arrowbloom.engagement.PraiseDirector
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.Outcome
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.board.ClearedGardenBoard
import com.aweagle.arrowbloom.ui.design.BloomProgressBar
import com.aweagle.arrowbloom.ui.design.CelebrationBackground
import com.aweagle.arrowbloom.ui.design.ChestIcon
import com.aweagle.arrowbloom.ui.design.GardenTheme
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.OutlineOnColour
import com.aweagle.arrowbloom.ui.design.PetalSprinkle
import com.aweagle.arrowbloom.ui.design.StarArc
import com.aweagle.arrowbloom.ui.design.TextAction
import com.aweagle.arrowbloom.ui.design.WhitePill
import com.aweagle.arrowbloom.ui.design.WordArt
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.shareText
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val TIMELINE_END_MS = 1850f
private val CoinAmountBrown = Color(0xFF8A5A00)
private val NewBestBg = Color(0xFFE3F4E8)
private val NewBestFg = Color(0xFF237A4B)
internal val CelebrationTextShadow = Shadow(
    color = Color(0xFF051428).copy(alpha = 0.35f),
    offset = Offset(0f, 2f),
    blurRadius = 4f,
)

@Composable
internal fun SetLightStatusBar(lightIcons: Boolean) {
    val view = LocalView.current
    val context = LocalContext.current
    DisposableEffect(view, context, lightIcons) {
        val window = context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prev = controller?.isAppearanceLightStatusBars
        if (controller != null) {
            controller.isAppearanceLightStatusBars = lightIcons
        }
        onDispose {
            if (controller != null && prev != null) {
                controller.isAppearanceLightStatusBars = prev
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
internal fun GoldCoinGlyph(size: Dp, modifier: Modifier = Modifier) {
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
fun CelebrationOverlay(
    outcome: Outcome,
    state: GameUiState,
    vm: GameViewModel,
    interactive: Boolean = true,
) {
    val theme = LocalGardenTheme.current
    val reduceMotion = LocalComfort.current.reduceMotion
    val wc = LocalWindowClass.current
    val twoColWide = wc.width == WidthClass.EXPANDED && wc.landscape
    val context = LocalContext.current
    val res = context.resources
    val scope = rememberCoroutineScope()

    SetLightStatusBar(lightIcons = false)

    val shownAtMs = remember(outcome.mode, outcome.level, outcome.dailyNumber) {
        SystemClock.elapsedRealtime()
    }
    fun elapsedMs(): Long = (SystemClock.elapsedRealtime() - shownAtMs).coerceAtLeast(0L)

    if (interactive) {
        BackHandler {
            vm.logCelebrationAction(if (outcome.mode == RunMode.LEVEL) "next" else "home", elapsedMs())
            if (outcome.mode == RunMode.LEVEL) vm.nextLevel() else vm.goHome()
        }
    }

    val lastStarMs = remember(outcome.stars) {
        if (outcome.stars > 0) 450f + (outcome.stars - 1) * 120f else 350f
    }
    val cardStartMs = lastStarMs + 100f
    val countStartMs = cardStartMs + 200f
    val buttonsStartMs = cardStartMs + 300f

    val timelineMs = remember(outcome.mode, outcome.level, outcome.dailyNumber) {
        Animatable(if (reduceMotion) TIMELINE_END_MS else 0f)
    }
    val reduceFade = remember(outcome.mode, outcome.level, outcome.dailyNumber) {
        Animatable(if (reduceMotion) 0f else 1f)
    }

    var skipped by remember(outcome.mode, outcome.level, outcome.dailyNumber) { mutableStateOf(reduceMotion) }
    var landedStarsFired by remember(outcome.mode, outcome.level, outcome.dailyNumber) { mutableIntStateOf(0) }
    var motifFired by remember(outcome.mode, outcome.level, outcome.dailyNumber) { mutableStateOf(false) }
    var sprinkleTrigger by remember(outcome.mode, outcome.level, outcome.dailyNumber) { mutableLongStateOf(0L) }
    var coinTicksFired by remember(outcome.mode, outcome.level, outcome.dailyNumber) { mutableIntStateOf(0) }
    var coinClinkFired by remember(outcome.mode, outcome.level, outcome.dailyNumber) { mutableStateOf(false) }

    val baseCoins = remember(outcome.mode, outcome.level, outcome.dailyNumber) { outcome.coinsEarned }
    val doubledExtraCoins = remember(outcome.coinsDoubled, outcome.coinsEarned) {
        if (outcome.coinsDoubled) (outcome.coinsEarned - baseCoins).coerceAtLeast(0) else 0
    }
    val doubleProgress = remember(outcome.mode, outcome.level, outcome.dailyNumber) { Animatable(0f) }
    LaunchedEffect(outcome.coinsDoubled) {
        if (!outcome.coinsDoubled) return@LaunchedEffect
        if (reduceMotion) {
            doubleProgress.snapTo(1f)
            vm.music.coinClink()
        } else {
            doubleProgress.snapTo(0f)
            doubleProgress.animateTo(1f, tween(500, easing = LinearEasing))
            vm.music.coinClink()
        }
    }

    LaunchedEffect(outcome.mode, outcome.level, outcome.dailyNumber, reduceMotion) {
        if (reduceMotion) {
            timelineMs.snapTo(TIMELINE_END_MS)
            reduceFade.snapTo(0f)
            reduceFade.animateTo(1f, tween(150))
            if (landedStarsFired == 0) {
                landedStarsFired = outcome.stars.coerceAtLeast(1)
                if (outcome.mode == RunMode.DAILY && !outcome.isRepair && !motifFired) {
                    motifFired = true
                    vm.music.bloomMotif()
                }
                if (outcome.stars > 0) vm.music.starChime(0)
            }
        } else {
            timelineMs.animateTo(TIMELINE_END_MS, tween(TIMELINE_END_MS.toInt(), easing = LinearEasing))
        }
    }

    val t = timelineMs.value
    val bgAlpha = if (reduceMotion) reduceFade.value else (t / 250f).coerceIn(0f, 1f)
    val chipProgress = if (reduceMotion) reduceFade.value else ((t - 150f) / 180f).coerceIn(0f, 1f)
    val wordVisible = reduceMotion || t >= 200f
    val filledLanded = if (reduceMotion) {
        outcome.stars
    } else if (t < 450f) {
        0
    } else {
        (((t - 450f) / 120f).toInt() + 1).coerceIn(0, outcome.stars)
    }

    LaunchedEffect(filledLanded, t >= 200f, t >= countStartMs) {
        if (!skipped) {
            if (t >= 200f && sprinkleTrigger == 0L) {
                sprinkleTrigger = shownAtMs.coerceAtLeast(1L)
                if (outcome.mode == RunMode.DAILY && !outcome.isRepair && !motifFired) {
                    motifFired = true
                    vm.music.bloomMotif()
                }
            }
            while (landedStarsFired < filledLanded) {
                val starIdx = landedStarsFired
                landedStarsFired += 1
                vm.music.starChime(starIdx)
                vm.feedback.tick()
            }
            if (baseCoins > 0 && t >= countStartMs) {
                val frac = ((t - countStartMs) / 600f).coerceIn(0f, 1f)
                val targetTicks = (frac * 12f).toInt().coerceAtMost(12)
                if (targetTicks > coinTicksFired && frac < 1f) {
                    coinTicksFired = targetTicks
                    vm.music.coinTick()
                }
                if (frac >= 1f && !coinClinkFired) {
                    coinClinkFired = true
                    vm.music.coinClink()
                }
            }
        }
    }

    val starArcLanded = if (reduceMotion || skipped || t >= lastStarMs + 100f) Scoring.MAX_STARS else filledLanded
    val checksAlpha = if (reduceMotion) reduceFade.value else ((t - cardStartMs) / 220f).coerceIn(0f, 1f)
    val cardProgress = if (reduceMotion) reduceFade.value else ((t - cardStartMs) / 300f).coerceIn(0f, 1f)
    val countFrac = if (reduceMotion || skipped) 1f else ((t - countStartMs) / 600f).coerceIn(0f, 1f)
    val displayedCoins = (baseCoins * countFrac).roundToInt() + (doubledExtraCoins * doubleProgress.value).roundToInt()
    val barProgressFrac = if (reduceMotion || skipped) 1f else ((t - countStartMs) / 500f).coerceIn(0f, 1f)
    val buttonsAlpha = if (reduceMotion) reduceFade.value else ((t - buttonsStartMs) / 220f).coerceIn(0f, 1f)

    val milestonePulse = if (!reduceMotion && outcome.streakMilestone != null && t in countStartMs..(countStartMs + 500f)) {
        val p = ((t - countStartMs) / 500f).coerceIn(0f, 1f)
        val tri = if (p < 0.5f) p * 2f else (1f - p) * 2f
        1f + 0.3f * tri
    } else {
        1f
    }

    val skipOnTap = {
        if (!skipped && interactive) {
            skipped = true
            scope.launch { timelineMs.snapTo(TIMELINE_END_MS) }
            vm.logCelebrationAction("skip", elapsedMs())
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (interactive) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = skipOnTap,
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        val center = DpOffset(maxWidth / 2f, (maxHeight * 0.423f).coerceAtMost(330.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(bgAlpha)
                .background(
                    Brush.verticalGradient(
                        0f to theme.celebrationTop,
                        0.40f to theme.accent,
                        1f to theme.celebrationDeep,
                    ),
                ),
        ) {
            CelebrationBackground(
                modifier = Modifier.fillMaxSize(),
                center = center,
                theme = theme,
            )
        }

        val checkParts = remember(outcome.checks) {
            outcome.checks.map { kind ->
                when (kind) {
                    CheckKind.FIRST_BLOOM -> R.string.check_first_bloom
                    CheckKind.NO_HEARTS_LOST -> R.string.no_hearts_lost
                    CheckKind.NO_HINTS -> R.string.check_no_hints
                }
            }
        }

        if (twoColWide) {
            Row(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(40.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CelebrationHeaderContent(
                        outcome = outcome,
                        chipProgress = chipProgress,
                        sprinkleTrigger = sprinkleTrigger,
                        wordVisible = wordVisible,
                        skipped = skipped,
                        starArcLanded = starArcLanded,
                        checkParts = checkParts,
                        checksAlpha = checksAlpha,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        contentAlignment = Alignment.Center,
                    ) {
                        CelebrationWhiteCard(
                            outcome = outcome,
                            state = state,
                            theme = theme,
                            res = res,
                            cardProgress = cardProgress,
                            displayedCoins = displayedCoins,
                            barProgressFrac = barProgressFrac,
                            milestonePulse = milestonePulse,
                            maxCardHeight = maxHeight,
                            maxCardWidth = maxWidth,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    CelebrationFooterContent(
                        outcome = outcome,
                        state = state,
                        vm = vm,
                        context = context,
                        interactive = interactive,
                        buttonsAlpha = buttonsAlpha,
                        baseCoins = baseCoins,
                        elapsedMs = ::elapsedMs,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal))
                    .padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CelebrationHeaderContent(
                    outcome = outcome,
                    chipProgress = chipProgress,
                    sprinkleTrigger = sprinkleTrigger,
                    wordVisible = wordVisible,
                    skipped = skipped,
                    starArcLanded = starArcLanded,
                    checkParts = checkParts,
                    checksAlpha = checksAlpha,
                )

                Spacer(Modifier.height(12.dp))

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    CelebrationWhiteCard(
                        outcome = outcome,
                        state = state,
                        theme = theme,
                        res = res,
                        cardProgress = cardProgress,
                        displayedCoins = displayedCoins,
                        barProgressFrac = barProgressFrac,
                        milestonePulse = milestonePulse,
                        maxCardHeight = maxHeight,
                        maxCardWidth = maxWidth,
                    )
                }

                Spacer(Modifier.weight(1f).defaultMinSize(minHeight = 12.dp))

                CelebrationFooterContent(
                    outcome = outcome,
                    state = state,
                    vm = vm,
                    context = context,
                    interactive = interactive,
                    buttonsAlpha = buttonsAlpha,
                    baseCoins = baseCoins,
                    elapsedMs = ::elapsedMs,
                )
            }
        }
    }
}

@Composable
private fun CelebrationHeaderContent(
    outcome: Outcome,
    chipProgress: Float,
    sprinkleTrigger: Long,
    wordVisible: Boolean,
    skipped: Boolean,
    starArcLanded: Int,
    checkParts: List<Int>,
    checksAlpha: Float,
) {
    val chipLabel = if (outcome.mode == RunMode.DAILY) {
        stringResource(R.string.daily_number, outcome.dailyNumber)
    } else {
        stringResource(R.string.cel_chip_level, stringResource(outcome.gardenNameRes), outcome.level)
    }
    Box(
        modifier = Modifier
            .graphicsLayer {
                alpha = chipProgress
                translationY = (-8.dp.toPx()) * (1f - chipProgress)
            }
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF081C5C).copy(alpha = 0.20f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = chipLabel,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(shadow = CelebrationTextShadow),
        )
    }

    Spacer(Modifier.height(4.dp))

    Box(contentAlignment = Alignment.TopCenter) {
        PetalSprinkle(trigger = sprinkleTrigger)
        if (outcome.praiseText.isNotEmpty() && wordVisible) {
            WordArt(
                text = outcome.praiseText,
                maxSize = 58.dp,
                announce = true,
                animateOnEnter = !skipped,
            )
        } else {
            Spacer(Modifier.height(58.dp))
        }
    }

    Box(modifier = Modifier.offset(y = (-14).dp)) {
        StarArc(
            filled = outcome.stars,
            landed = starArcLanded,
            scale = 0.8f,
        )
    }

    if (checkParts.isNotEmpty() || (outcome.mode == RunMode.DAILY && outcome.usedShield)) {
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier.alpha(checksAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (checkParts.isNotEmpty()) {
                val line = checkParts.map { resId -> stringResource(resId) }.joinToString(" · ")
                Text(
                    text = line,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    style = TextStyle(shadow = CelebrationTextShadow),
                )
            }
            if (outcome.mode == RunMode.DAILY && outcome.usedShield) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.shield_used),
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    style = TextStyle(shadow = CelebrationTextShadow),
                )
            }
        }
    }
}

@Composable
private fun CelebrationWhiteCard(
    outcome: Outcome,
    state: GameUiState,
    theme: GardenTheme,
    res: Resources,
    cardProgress: Float,
    displayedCoins: Int,
    barProgressFrac: Float,
    milestonePulse: Float,
    maxCardHeight: Dp,
    maxCardWidth: Dp,
) {
    val cardShape = RoundedCornerShape(26.dp)
    Surface(
        shape = cardShape,
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = cardProgress
                translationY = 16.dp.toPx() * (1f - cardProgress)
            }
            .shadow(
                elevation = 16.dp,
                shape = cardShape,
                ambientColor = Color(0xFF081C3C).copy(alpha = 0.30f),
                spotColor = Color(0xFF081C3C).copy(alpha = 0.30f),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val cols = state.board.cols.coerceAtLeast(1)
            val rows = state.board.rows.coerceAtLeast(1)
            val maxBoardHeight = (maxCardHeight - 134.dp).coerceIn(110.dp, 260.dp)
            val maxInnerW = min(276.dp, (maxCardWidth - 56.dp).coerceAtLeast(120.dp))
            val maxInnerH = (maxBoardHeight - 24.dp).coerceAtLeast(80.dp)
            val cellDp = min(36.dp, min(maxInnerW / cols, maxInnerH / rows))
            val panelW = cellDp * cols + 24.dp
            val panelH = cellDp * rows + 24.dp

            ClearedGardenBoard(
                board = state.board,
                bloomRadius = 0.36f,
                modifier = Modifier.size(width = panelW, height = panelH),
            )

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GoldCoinGlyph(size = 30.dp)
                Text(
                    text = "+$displayedCoins",
                    color = CoinAmountBrown,
                    fontFamily = NunitoBlack,
                    fontWeight = FontWeight.Black,
                    fontSize = 30.sp,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                if (outcome.isNewBest && outcome.mode == RunMode.LEVEL) {
                    Row(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NewBestBg)
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = NewBestFg,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.new_best),
                            color = NewBestFg,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            if (outcome.mode == RunMode.LEVEL && outcome.chestTarget != null) {
                val target = outcome.chestTarget
                val beforeFrac = outcome.chestBefore.toFloat() / target.toFloat()
                val afterFrac = outcome.chestAfter.toFloat() / target.toFloat()
                val barFrac = (beforeFrac + (afterFrac - beforeFrac) * barProgressFrac).coerceIn(0f, 1f)
                val remaining = (target - outcome.chestAfter).coerceAtLeast(0)
                val ready = outcome.chestAfter >= target
                val gardenTitle = stringResource(outcome.gardenNameRes)
                val labelText = if (ready) {
                    stringResource(R.string.chest_ready_garden, gardenTitle)
                } else {
                    stringResource(R.string.chest_to_garden, remaining, gardenTitle)
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ChestIcon(size = 22.dp, open = ready)
                    Text(
                        text = labelText,
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${outcome.chestAfter}/$target★",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
                Spacer(Modifier.height(8.dp))
                BloomProgressBar(fraction = barFrac, color = theme.accent)
            } else if (outcome.mode == RunMode.DAILY) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFF7A00),
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                scaleX = milestonePulse
                                scaleY = milestonePulse
                            },
                    )
                    val streakLine = if (outcome.streakMilestone != null) {
                        stringResource(R.string.streak_milestone, outcome.streakMilestone)
                    } else {
                        res.getQuantityString(R.plurals.streak_days, outcome.streak, outcome.streak)
                    }
                    Text(
                        text = streakLine,
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (outcome.streakMilestone == null) {
                        val nextM = PraiseDirector.STREAK_MILESTONES.firstOrNull { it > outcome.streak }
                        if (nextM != null) {
                            Text(
                                text = stringResource(R.string.streak_next_milestone, nextM),
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CelebrationFooterContent(
    outcome: Outcome,
    state: GameUiState,
    vm: GameViewModel,
    context: Context,
    interactive: Boolean,
    buttonsAlpha: Float,
    baseCoins: Int,
    elapsedMs: () -> Long,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(buttonsAlpha),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            outcome.mode == RunMode.DAILY && !outcome.isRepair -> {
                WhitePill(
                    text = stringResource(R.string.share),
                    leading = Icons.Filled.Share,
                    enabled = interactive,
                    onClick = {
                        vm.logCelebrationAction("share", elapsedMs())
                        vm.onShared()
                        outcome.shareText?.let { shareText(context, it) }
                    },
                )
            }
            outcome.mode == RunMode.DAILY && outcome.isRepair -> {
                WhitePill(
                    text = stringResource(R.string.nav_home),
                    leading = Icons.Filled.Home,
                    enabled = interactive,
                    onClick = {
                        vm.logCelebrationAction("home", elapsedMs())
                        vm.feedback.tap()
                        vm.goHome()
                    },
                )
            }
            else -> {
                val nextLabel = if (outcome.firstClearEver) {
                    stringResource(R.string.level_n, outcome.level + 1)
                } else {
                    stringResource(R.string.next_level)
                }
                WhitePill(
                    text = nextLabel,
                    leading = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    enabled = interactive,
                    onClick = {
                        vm.logCelebrationAction("next", elapsedMs())
                        vm.feedback.tap()
                        vm.nextLevel()
                    },
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        val showX2 = X2ChipRules.shouldShow(
            adOffers = state.reveal.adOffers,
            adsEnabled = BuildConfig.ADS_ENABLED,
            rewardedReady = state.rewardedAvailable,
            coinsEarned = baseCoins,
            coinsDoubled = outcome.coinsDoubled,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showX2) {
                OutlineOnColour(
                    text = stringResource(R.string.x2_coins_chip),
                    leading = Icons.Filled.PlayCircle,
                    enabled = interactive && !state.adBusy,
                    onClick = {
                        vm.logCelebrationAction("x2", elapsedMs())
                        vm.watchAdToDoubleWinCoins()
                    },
                )
            }
            if (outcome.mode == RunMode.DAILY) {
                TextAction(
                    text = stringResource(R.string.nav_calendar),
                    leading = Icons.Filled.CalendarMonth,
                    enabled = interactive,
                    onClick = {
                        vm.logCelebrationAction("home", elapsedMs())
                        vm.feedback.tap()
                        vm.goHomeToTab(Screen.CALENDAR)
                    },
                )
                if (outcome.isRepair) {
                    TextAction(
                        text = stringResource(R.string.replay),
                        leading = Icons.Filled.Refresh,
                        enabled = interactive,
                        onClick = {
                            vm.logCelebrationAction("replay", elapsedMs())
                            vm.feedback.tap()
                            vm.replay()
                        },
                    )
                } else {
                    TextAction(
                        text = stringResource(R.string.nav_home),
                        leading = Icons.Filled.Home,
                        enabled = interactive,
                        onClick = {
                            vm.logCelebrationAction("home", elapsedMs())
                            vm.feedback.tap()
                            vm.goHome()
                        },
                    )
                }
            } else {
                TextAction(
                    text = stringResource(R.string.replay),
                    leading = Icons.Filled.Refresh,
                    enabled = interactive,
                    onClick = {
                        vm.logCelebrationAction("replay", elapsedMs())
                        vm.feedback.tap()
                        vm.replay()
                    },
                )
                TextAction(
                    text = stringResource(R.string.nav_home),
                    leading = Icons.Filled.Home,
                    enabled = interactive,
                    onClick = {
                        vm.logCelebrationAction("home", elapsedMs())
                        vm.feedback.tap()
                        vm.goHome()
                    },
                )
            }
        }
    }
}
