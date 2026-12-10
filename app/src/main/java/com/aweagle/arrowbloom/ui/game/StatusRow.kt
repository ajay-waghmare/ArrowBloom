package com.aweagle.arrowbloom.ui.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.graphicsLayer
import com.aweagle.arrowbloom.ui.home.CoachTarget
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.design.BloomChip
import com.aweagle.arrowbloom.ui.design.ChipStyle
import com.aweagle.arrowbloom.ui.design.HeartsRow
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.MiniFlower
import com.aweagle.arrowbloom.ui.theme.PetalGold
import kotlinx.coroutines.delay

private val PRAISE_CHAIN_TIERS = setOf(3, 5, 8, 12, 16)

@Composable
fun StatusRow(
    state: GameUiState,
    onDebugAutoTap: () -> Unit,
    onDebugWrongTap: () -> Unit,
) {
    val accent = LocalGardenTheme.current.accent
    val comfort = LocalComfort.current
    val compactChain = comfort.largerText || LocalDensity.current.fontScale >= 1.3f || state.maxHeartsThisRun > 3

    var breakIdx by remember(state.boardSeq) { mutableIntStateOf(-1) }
    var lastBreakSeq by remember(state.boardSeq) { mutableLongStateOf(-1L) }
    var lastHearts by remember(state.boardSeq) { mutableIntStateOf(state.heartsLeft) }
    LaunchedEffect(state.blockedEvent?.seq, state.heartsLeft) {
        val seq = state.blockedEvent?.seq
        if (seq != null && seq != lastBreakSeq && state.heartsLeft < lastHearts) {
            lastBreakSeq = seq
            breakIdx = state.heartsLeft
        } else if (state.heartsLeft > lastHearts) {
            breakIdx = -1
        }
        lastHearts = state.heartsLeft
    }

    var popTrigger by remember(state.boardSeq) { mutableIntStateOf(0) }
    var prevCombo by remember(state.boardSeq) { mutableIntStateOf(0) }
    LaunchedEffect(state.combo, comfort.reduceMotion) {
        val increased = state.combo > prevCombo
        prevCombo = state.combo
        if (increased && state.combo > 0 && !comfort.reduceMotion) {
            popTrigger++
            if (state.combo in PRAISE_CHAIN_TIERS) {
                delay(200L)
                popTrigger++
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .padding(start = 10.dp, end = 10.dp, top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            ArrowsLeftChip(
                remainingArrows = state.remainingArrows,
                accent = accent,
                onDebugAutoTap = onDebugAutoTap,
            )
        }

        Box(
            modifier = Modifier.padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            HeartsRow(
                full = state.heartsLeft,
                of = state.maxHeartsThisRun.coerceIn(3, 5),
                size = 26.dp,
                breakingIndex = breakIdx,
                glowFrom = state.heartGlow?.from ?: -1,
                glowSeq = state.heartGlow?.seq ?: 0L,
                modifier = Modifier
                    .statusDebugLongPress(onDebugWrongTap)
                    .coachPulse(state.coach?.target == CoachTarget.HEARTS),
            )
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            ChainStatusChip(
                state = state,
                compactChain = compactChain,
                reduceMotion = comfort.reduceMotion,
                popTrigger = popTrigger,
            )
        }
    }
}

@Composable
fun StatusRowLeftAligned(
    state: GameUiState,
    onDebugAutoTap: () -> Unit,
    onDebugWrongTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalGardenTheme.current.accent
    val comfort = LocalComfort.current
    val compactChain = comfort.largerText || LocalDensity.current.fontScale >= 1.3f || state.maxHeartsThisRun > 3

    var breakIdx by remember(state.boardSeq) { mutableIntStateOf(-1) }
    var lastBreakSeq by remember(state.boardSeq) { mutableLongStateOf(-1L) }
    var lastHearts by remember(state.boardSeq) { mutableIntStateOf(state.heartsLeft) }
    LaunchedEffect(state.blockedEvent?.seq, state.heartsLeft) {
        val seq = state.blockedEvent?.seq
        if (seq != null && seq != lastBreakSeq && state.heartsLeft < lastHearts) {
            lastBreakSeq = seq
            breakIdx = state.heartsLeft
        } else if (state.heartsLeft > lastHearts) {
            breakIdx = -1
        }
        lastHearts = state.heartsLeft
    }

    var popTrigger by remember(state.boardSeq) { mutableIntStateOf(0) }
    var prevCombo by remember(state.boardSeq) { mutableIntStateOf(0) }
    LaunchedEffect(state.combo, comfort.reduceMotion) {
        val increased = state.combo > prevCombo
        prevCombo = state.combo
        if (increased && state.combo > 0 && !comfort.reduceMotion) {
            popTrigger++
            if (state.combo in PRAISE_CHAIN_TIERS) {
                delay(200L)
                popTrigger++
            }
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeartsRow(
            full = state.heartsLeft,
            of = state.maxHeartsThisRun.coerceIn(3, 5),
            size = 40.dp,
            breakingIndex = breakIdx,
            glowFrom = state.heartGlow?.from ?: -1,
            glowSeq = state.heartGlow?.seq ?: 0L,
            modifier = Modifier
                .statusDebugLongPress(onDebugWrongTap)
                .coachPulse(state.coach?.target == CoachTarget.HEARTS),
        )
        ArrowsLeftChip(
            remainingArrows = state.remainingArrows,
            accent = accent,
            onDebugAutoTap = onDebugAutoTap,
            minHeight = 48.dp,
            iconSize = 22.dp,
            fontSize = 18.sp,
        )
        ChainStatusChip(
            state = state,
            compactChain = compactChain,
            reduceMotion = comfort.reduceMotion,
            popTrigger = popTrigger,
            minHeight = 48.dp,
            fontSize = 18.sp,
        )
    }
}

@Composable
private fun ArrowsLeftChip(
    remainingArrows: Int,
    accent: Color,
    onDebugAutoTap: () -> Unit,
    minHeight: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    fontSize: TextUnit = 16.sp,
) {
    val res = LocalContext.current.resources
    val arrowsDesc = res.getQuantityString(R.plurals.arrows_left, remainingArrows, remainingArrows)
    BloomChip(
        style = ChipStyle.Normal,
        minWidth = 72.dp,
        leading = {
            Icon(
                imageVector = Icons.Filled.NorthEast,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(iconSize),
            )
        },
        text = remainingArrows.toString(),
        modifier = Modifier
            .defaultMinSize(minHeight = minHeight)
            .clearAndSetSemantics { contentDescription = arrowsDesc }
            .statusDebugLongPress(onDebugAutoTap),
    ) { fgColor ->
        Text(
            text = remainingArrows.toString(),
            color = fgColor,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun ChainStatusChip(
    state: GameUiState,
    compactChain: Boolean,
    reduceMotion: Boolean,
    popTrigger: Int,
    minHeight: Dp = 40.dp,
    fontSize: TextUnit = 16.sp,
) {
    if (state.tutorial) {
        BloomChip(
            style = ChipStyle.Normal,
            text = stringResource(R.string.difficulty_easy),
            modifier = Modifier.defaultMinSize(minHeight = minHeight),
        )
        return
    }
    val hot = state.combo > 0
    val chipDesc = stringResource(R.string.a11y_chain, state.combo)
    val fullLabel = if (compactChain) "×${state.combo}" else stringResource(R.string.combo_chip, state.combo)
    BloomChip(
        style = if (hot) ChipStyle.Hot else ChipStyle.Muted,
        leading = {
            MiniFlower(
                size = 16.dp,
                petal = if (hot) Color.White else Color(0xFF9BA5B8),
                core = if (hot) PetalGold else Color(0xFFD5DAE4),
            )
        },
        text = fullLabel,
        popTrigger = popTrigger,
        modifier = Modifier
            .defaultMinSize(minHeight = minHeight)
            .clearAndSetSemantics { contentDescription = chipDesc },
    ) { fgColor ->
        if (hot && !reduceMotion) {
            AnimatedContent(
                targetState = fullLabel,
                transitionSpec = {
                    ContentTransform(
                        targetContentEnter = slideInVertically(tween(160)) { it / 2 } + fadeIn(tween(160)),
                        initialContentExit = slideOutVertically(tween(160)) { -it / 2 } + fadeOut(tween(120)),
                    )
                },
                label = "chainRoll",
            ) { labelText ->
                Text(
                    text = labelText,
                    color = fgColor,
                    fontSize = fontSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        } else {
            Text(
                text = fullLabel,
                color = fgColor,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }
    }
}

private fun Modifier.statusDebugLongPress(action: () -> Unit): Modifier =
    if (BuildConfig.DEBUG) pointerInput(Unit) { detectTapGestures(onLongPress = { action() }) } else this

/** FTU guide (10 Dec 2026): a gentle pulse on what a coach tip points at; none under Reduce motion. */
@Composable
private fun Modifier.coachPulse(active: Boolean): Modifier {
    if (!active || LocalComfort.current.reduceMotion) return this
    val transition = rememberInfiniteTransition(label = "coachPulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "coachPulseScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
