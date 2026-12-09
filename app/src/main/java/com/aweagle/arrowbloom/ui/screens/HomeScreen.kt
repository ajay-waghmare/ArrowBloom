package com.aweagle.arrowbloom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.home.ContextualHomeCard
import com.aweagle.arrowbloom.ui.home.DailyAndChestPair
import com.aweagle.arrowbloom.ui.home.DayZeroHome
import com.aweagle.arrowbloom.ui.home.GardenCard
import com.aweagle.arrowbloom.ui.home.HomeCapsuleRow
import com.aweagle.arrowbloom.ui.home.HomeStatsRow
import com.aweagle.arrowbloom.ui.home.QuestsHomeCard
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass

@Composable
fun HomeScreen(
    state: GameUiState,
    vm: GameViewModel,
    onRequestNotifications: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
) {
    if (state.reveal.dayZero) {
        DayZeroHome(state, vm)
        return
    }

    val theme = LocalGardenTheme.current
    val wc = LocalWindowClass.current
    var showHowTo by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .gardenScreenGround(theme)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        val maxColWidth = if (wc.width == WidthClass.EXPANDED) 1120.dp else 640.dp
        val navInsetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val bottomContentPad = if (wc.width == WidthClass.EXPANDED) 36.dp else 100.dp + navInsetBottom

        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = maxColWidth)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = bottomContentPad),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "capsules") {
                HomeCapsuleRow(state, vm)
            }

            if (wc.width == WidthClass.EXPANDED) {
                item(key = "expanded_columns") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            GardenCard(state, vm)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (state.reveal.dailyAndChest) {
                                DailyAndChestPair(state, vm)
                            }
                            if (state.reveal.tabs) {
                                QuestsHomeCard(state, vm)
                            }
                            if (state.updateAvailable || state.showNotifCard || state.showHomeRateCard) {
                                ContextualHomeCard(state, vm, onRequestNotifications)
                            }
                            HomeStatsRow(state)
                            GhostButton(
                                text = stringResource(R.string.how_to_play),
                                onClick = {
                                    vm.feedback.tap()
                                    showHowTo = true
                                },
                            )
                        }
                    }
                }
            } else {
                item(key = "garden") {
                    GardenCard(state, vm)
                }
                if (state.reveal.dailyAndChest) {
                    item(key = "daily_and_chest") {
                        DailyAndChestPair(state, vm)
                    }
                }
                if (state.reveal.tabs) {
                    item(key = "quests") {
                        QuestsHomeCard(state, vm)
                    }
                }
                if (state.updateAvailable || state.showNotifCard || state.showHomeRateCard) {
                    item(key = "contextual") {
                        ContextualHomeCard(state, vm, onRequestNotifications)
                    }
                }
                item(key = "stats") {
                    HomeStatsRow(state)
                }
                item(key = "how_to_play") {
                    GhostButton(
                        text = stringResource(R.string.how_to_play),
                        onClick = {
                            vm.feedback.tap()
                            showHowTo = true
                        },
                    )
                }
            }
        }

        if (showHowTo) {
            HowToPlayDialog(onDismiss = { showHowTo = false })
        }
    }
}
