package com.aweagle.arrowbloom.ui.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.home.CoachTarget
import com.aweagle.arrowbloom.ui.design.RoundAction

@Composable
fun GameDock(
    state: GameUiState,
    vm: GameViewModel,
    circleSize: Dp = 64.dp,
    spacing: Dp = 36.dp,
    centered: Boolean = true,
    bottomPadding: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    val res = LocalContext.current.resources
    val reduceMotion = LocalComfort.current.reduceMotion
    val totalHints = state.hintsRemaining + state.hintBank
    val hintDesc = if (state.mercyHintReady) {
        stringResource(R.string.tip_mercy)
    } else {
        res.getQuantityString(R.plurals.a11y_hint_button, totalHints, totalHints)
    }
    val freeBadge = if (state.mercyHintReady) stringResource(R.string.hint_free_badge) else null
    // FTU guide: the Level 3 hint tip makes the bulb glow and pulse like the idle nudge.
    val hintTip = state.coach?.target == CoachTarget.HINT
    val hintGlowing = state.hintArrowId != null || state.idleGlow || state.mercyHintReady || hintTip

    val pulseScale = if ((state.idleGlow || hintTip) && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "idleHintPulse")
        val s by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
            label = "idleScale",
        )
        s
    } else {
        1f
    }

    Row(
        modifier = modifier
            .then(if (centered) Modifier.fillMaxWidth() else Modifier)
            .padding(bottom = bottomPadding),
        horizontalArrangement = Arrangement.spacedBy(
            spacing,
            if (centered) Alignment.CenterHorizontally else Alignment.Start,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundAction(
            icon = Icons.Filled.Lightbulb,
            contentDescription = hintDesc,
            onClick = { vm.hint() },
            badge = if (freeBadge == null) totalHints else null,
            badgeText = freeBadge,
            glowing = hintGlowing,
            circleSize = circleSize,
            modifier = Modifier.graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            },
        )
        RoundAction(
            icon = Icons.Filled.Tag,
            contentDescription = stringResource(R.string.grid),
            onClick = { vm.toggleGrid() },
            glowing = state.showGrid,
            circleSize = circleSize,
        )
        RoundAction(
            icon = Icons.Filled.Refresh,
            contentDescription = stringResource(R.string.restart),
            onClick = { vm.restart() },
            circleSize = circleSize,
        )
    }
}
