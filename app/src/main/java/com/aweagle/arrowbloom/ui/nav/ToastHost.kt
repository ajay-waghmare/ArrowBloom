package com.aweagle.arrowbloom.ui.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.theme.Ink
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Single global toast overlay drawn last over every screen, including Settings (S5 §3.2, S8 §3.3).
 */
@Composable
fun GlobalToastHost(state: GameUiState, vm: GameViewModel) {
    val reduceMotion = LocalComfort.current.reduceMotion
    val wc = LocalWindowClass.current
    val onRail = wc.width == WidthClass.EXPANDED && state.screen != Screen.GAME && state.screen != Screen.SETTINGS && state.reveal.tabs
    val offset = toastOffsetFor(state.screen, tabsShown = state.reveal.tabs && !onRail)
    val risePx = with(LocalDensity.current) { 12.dp.toPx().roundToInt() }

    LaunchedEffect(state.toastSeq) {
        if (state.toast != null) {
            delay(2200L)
            vm.consumeToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (onRail) Modifier.padding(start = 80.dp) else Modifier),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedVisibility(
            visible = state.toast != null,
            enter = if (reduceMotion) {
                fadeIn(tween(150))
            } else {
                fadeIn(tween(180)) + slideInVertically(tween(200)) { risePx }
            },
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .then(if (offset.includeNavInset) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 16.dp)
                .padding(bottom = offset.bottomDp.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Ink.copy(alpha = 0.92f),
                modifier = Modifier
                    .widthIn(max = if (wc.width == WidthClass.COMPACT) 328.dp else 420.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            ) {
                Text(
                    text = state.toast.orEmpty(),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}
