package com.aweagle.arrowbloom.ui.nav

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.screens.CalendarScreen
import com.aweagle.arrowbloom.ui.screens.GameScreen
import com.aweagle.arrowbloom.ui.screens.GardensScreen
import com.aweagle.arrowbloom.ui.screens.HomeScreen
import com.aweagle.arrowbloom.ui.screens.QuestsScreen
import com.aweagle.arrowbloom.ui.screens.SettingsScreen
import com.aweagle.arrowbloom.ui.screens.ShopScreen

/**
 * Top-level directional navigation host with hoisted saveable scroll states for every hub and
 * Settings (S5 §3.1).
 */
@Composable
fun AppNavHost(
    state: GameUiState,
    vm: GameViewModel,
    onRequestNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalComfort.current.reduceMotion
    val homeListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val gardensListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val calendarScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val questsScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val shopScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val settingsScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }

    AnimatedContent(
        targetState = state.screen,
        transitionSpec = {
            when (transitionFor(initialState, targetState, reduceMotion)) {
                TransitionKind.FADE_150 ->
                    fadeIn(tween(150)) togetherWith fadeOut(tween(150))

                TransitionKind.HUB_CROSSFADE ->
                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))

                TransitionKind.SLIDE_FORWARD -> ContentTransform(
                    targetContentEnter = slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it } +
                        fadeIn(tween(280)),
                    initialContentExit = slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it / 4 } +
                        fadeOut(tween(280)),
                )

                TransitionKind.SLIDE_BACK -> ContentTransform(
                    targetContentEnter = slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it / 4 } +
                        fadeIn(tween(280)),
                    initialContentExit = slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { it } +
                        fadeOut(tween(280)),
                )

                TransitionKind.SETTINGS_UP -> ContentTransform(
                    targetContentEnter = slideInVertically(tween(240, easing = FastOutSlowInEasing)) { (it * 0.08f).toInt() } +
                        fadeIn(tween(240)),
                    initialContentExit = fadeOut(tween(160)),
                )

                TransitionKind.SETTINGS_DOWN -> ContentTransform(
                    targetContentEnter = fadeIn(tween(200)),
                    initialContentExit = slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { (it * 0.08f).toInt() } +
                        fadeOut(tween(200)),
                )
            }
        },
        modifier = modifier,
        label = "appScreenTransition",
    ) { screen ->
        when (screen) {
            Screen.HOME -> HomeScreen(state, vm, onRequestNotifications = onRequestNotifications, listState = homeListState)
            Screen.GARDENS -> GardensScreen(state, vm, listState = gardensListState)
            Screen.CALENDAR -> CalendarScreen(state, vm, scrollState = calendarScroll)
            Screen.QUESTS -> QuestsScreen(state, vm, scrollState = questsScroll)
            Screen.SHOP -> ShopScreen(state, vm, scrollState = shopScroll)
            Screen.GAME -> GameScreen(state, vm)
            Screen.SETTINGS -> SettingsScreen(state, vm, scrollState = settingsScroll)
        }
    }
}
