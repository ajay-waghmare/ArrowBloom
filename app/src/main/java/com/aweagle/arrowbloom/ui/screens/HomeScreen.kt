package com.aweagle.arrowbloom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
    var showHowTo by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .gardenScreenGround(theme),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "capsules") {
                HomeCapsuleRow(state, vm)
            }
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
                    modifier = Modifier.navigationBarsPadding(),
                )
            }
        }

        if (showHowTo) HowToPlayDialog(onDismiss = { showHowTo = false })
    }
}
