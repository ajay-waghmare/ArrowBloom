package com.aweagle.arrowbloom.ui.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
    val res = LocalContext.current.resources
    val accent = LocalGardenTheme.current.accent
    val comfort = LocalComfort.current
    val compactChain = comfort.largerText || LocalDensity.current.fontScale >= 1.3f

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
            val arrowsDesc = res.getQuantityString(R.plurals.arrows_left, state.remainingArrows, state.remainingArrows)
            BloomChip(
                style = ChipStyle.Normal,
                leading = {
                    Icon(
                        imageVector = Icons.Filled.NorthEast,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                },
                text = state.remainingArrows.toString(),
                modifier = Modifier
                    .clearAndSetSemantics { contentDescription = arrowsDesc }
                    .statusDebugLongPress(onDebugAutoTap),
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
                modifier = Modifier.statusDebugLongPress(onDebugWrongTap),
            )
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd,
        ) {
            if (state.tutorial) {
                BloomChip(
                    style = ChipStyle.Normal,
                    text = stringResource(R.string.difficulty_easy),
                )
            } else {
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
                    modifier = Modifier.clearAndSetSemantics { contentDescription = chipDesc },
                ) { fgColor ->
                    if (hot && !comfort.reduceMotion) {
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
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    } else {
                        Text(
                            text = fullLabel,
                            color = fgColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.statusDebugLongPress(action: () -> Unit): Modifier =
    if (BuildConfig.DEBUG) pointerInput(Unit) { detectTapGestures(onLongPress = { action() }) } else this
