package com.aweagle.arrowbloom.ui.game

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.engine.Difficulty
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.bloomTouchTarget
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.theme.Ink

@Composable
fun GameTopBar(
    state: GameUiState,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onDebugNextGarden: () -> Unit,
    onDebugSkipFive: () -> Unit,
) {
    val accent = LocalGardenTheme.current.accent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .bloomTouchTarget()
                .pressable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                contentDescription = stringResource(R.string.home),
                tint = accent,
                modifier = Modifier.size(26.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val title = if (state.mode == RunMode.DAILY) {
                stringResource(R.string.daily_number, state.dailyNumber)
            } else {
                stringResource(R.string.level_n, state.level)
            }
            val hardSuffix = if (state.difficulty.ordinal >= Difficulty.HARD.ordinal) {
                " · ${stringResource(difficultyLabelRes(state.difficulty))}"
            } else {
                ""
            }
            val subtitle = when {
                state.mode == RunMode.DAILY -> stringResource(R.string.daily_same_for_everyone_short)
                state.gardenSize > 0 -> stringResource(
                    R.string.level_in_garden,
                    stringResource(state.gardenNameRes),
                    state.gardenPosition,
                    state.gardenSize,
                ) + hardSuffix
                else -> stringResource(state.gardenNameRes) + hardSuffix
            }
            Text(
                text = title,
                color = Ink,
                fontFamily = NunitoBlack,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.debugLongPress(onDebugNextGarden),
            )
            Text(
                text = subtitle,
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.debugLongPress(onDebugSkipFive),
            )
        }

        Box(
            modifier = Modifier
                .bloomTouchTarget()
                .pressable(onClick = onSettings),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.settings),
                tint = accent,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

private fun difficultyLabelRes(d: Difficulty): Int = when (d) {
    Difficulty.EASY -> R.string.difficulty_easy
    Difficulty.NORMAL -> R.string.difficulty_normal
    Difficulty.HARD -> R.string.difficulty_hard
    Difficulty.EXPERT -> R.string.difficulty_expert
    Difficulty.MASTER -> R.string.difficulty_master
    Difficulty.GRANDMASTER -> R.string.difficulty_grandmaster
}

private fun Modifier.debugLongPress(action: () -> Unit): Modifier =
    if (BuildConfig.DEBUG) pointerInput(Unit) { detectTapGestures(onLongPress = { action() }) } else this
