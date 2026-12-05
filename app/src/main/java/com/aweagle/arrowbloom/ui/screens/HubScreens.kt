package com.aweagle.arrowbloom.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.cosmetics.ArrowStyles
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.engine.Gardens
import com.aweagle.arrowbloom.engine.Scoring
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.components.PrimaryButton
import com.aweagle.arrowbloom.ui.components.SectionCard
import com.aweagle.arrowbloom.ui.components.SoftButton
import com.aweagle.arrowbloom.ui.components.StatTile
import com.aweagle.arrowbloom.ui.theme.GoldText
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.OnAccent
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.StarGold
import com.aweagle.arrowbloom.ui.theme.SurfaceBorder
import com.aweagle.arrowbloom.ui.theme.SurfaceCard
import com.aweagle.arrowbloom.ui.theme.SurfaceSoft
import com.aweagle.arrowbloom.ui.theme.TextMuted
import com.aweagle.arrowbloom.ui.theme.TextPrimary
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun ArrowBottomNav(current: Screen, accent: Color, questAlertCount: Int, onSelect: (Screen) -> Unit) {
    Surface(
        color = SurfaceCard,
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .border(1.dp, SurfaceBorder),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem(Icons.Filled.Home, stringResource(R.string.nav_home), current == Screen.HOME, accent) { onSelect(Screen.HOME) }
            NavItem(Icons.Filled.Explore, stringResource(R.string.nav_gardens), current == Screen.GARDENS, accent) { onSelect(Screen.GARDENS) }
            NavItem(Icons.Filled.CalendarMonth, stringResource(R.string.nav_calendar), current == Screen.CALENDAR, accent) { onSelect(Screen.CALENDAR) }
            NavItem(Icons.Filled.EmojiEvents, stringResource(R.string.nav_quests), current == Screen.QUESTS, accent, badge = questAlertCount) { onSelect(Screen.QUESTS) }
            NavItem(Icons.Filled.Storefront, stringResource(R.string.nav_shop), current == Screen.SHOP, accent) { onSelect(Screen.SHOP) }
        }
    }
}

@Composable
private fun NavItem(icon: ImageVector, label: String, selected: Boolean, accent: Color, badge: Int = 0, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Box {
            Icon(icon, contentDescription = label, tint = if (selected) accent else TextSecondary, modifier = Modifier.size(22.dp))
            if (badge > 0) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(14.dp).background(Color(0xFFE5484D), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(badge.coerceAtMost(9).toString(), color = OnAccent, fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) accent else TextSecondary)
    }
}

@Composable
fun GardensScreen(state: GameUiState, vm: GameViewModel) {
    val accent = state.palette.accent
    val gardens = remember { Gardens.ALL.dropLast(1) }
    val currentGardenIdx = remember(state.currentLevel) { Gardens.forLevel(state.currentLevel).index.coerceAtMost(gardens.lastIndex) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (currentGardenIdx - 1).coerceAtLeast(0))
    val scope = rememberCoroutineScope()
    var expandedGarden by remember { mutableStateOf(currentGardenIdx) }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.gardens_title), color = TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text(stringResource(R.string.gardens_subtitle, state.highestCleared), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
            SoftButton(stringResource(R.string.jump_current), onClick = {
                expandedGarden = currentGardenIdx
                scope.launch { listState.animateScrollToItem(currentGardenIdx) }
            }, modifier = Modifier.width(96.dp))
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(gardens, key = { it.index }) { g ->
                val gPalette = Palettes.forGarden(g.index)
                val unlocked = state.currentLevel >= g.firstLevel || g.index == 0
                val stars = (g.firstLevel..g.lastLevel).sumOf { state.bestStars[it] ?: 0 }
                val maxStars = g.levelCount * Scoring.MAX_STARS
                val isExpanded = expandedGarden == g.index

                SectionCard(Modifier.clickable(enabled = unlocked) { expandedGarden = if (isExpanded) -1 else g.index }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(12.dp).background(if (unlocked) gPalette.accent else TextMuted, CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${g.index + 1}. ${stringResource(g.nameRes)} · L${g.firstLevel}–${g.lastLevel}",
                                color = if (unlocked) TextPrimary else TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                            Text("Tier ${g.tier} · $stars / $maxStars ★", color = TextSecondary, fontSize = 12.sp)
                        }
                        if (!unlocked) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (unlocked) {
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Economy.STAR_CHEST_THRESHOLDS.forEach { thr ->
                                val key = "${g.index}:$thr"
                                val claimed = key in state.claimedChests
                                val ready = !claimed && stars >= thr
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                claimed -> SurfaceSoft
                                                ready -> gPalette.accent
                                                else -> SurfaceSoft.copy(alpha = 0.6f)
                                            }
                                        )
                                        .clickable(enabled = ready) { vm.claimStarChest(g.index, thr) }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        if (claimed) "✓$thr" else "${thr}★",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ready) OnAccent else if (claimed) gPalette.accent else TextMuted,
                                    )
                                }
                            }
                        }
                    }
                    if (isExpanded && unlocked) {
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (rowStart in g.firstLevel..g.lastLevel step 5) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (lvl in rowStart until (rowStart + 5).coerceAtMost(g.lastLevel + 1)) {
                                        val lvlUnlocked = lvl <= state.currentLevel
                                        val earnedStars = state.bestStars[lvl] ?: 0
                                        val isCur = lvl == state.currentLevel
                                        Box(
                                            Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isCur -> gPalette.accent
                                                        lvlUnlocked -> SurfaceSoft
                                                        else -> SurfaceCard
                                                    }
                                                )
                                                .border(1.dp, if (isCur) gPalette.accent else SurfaceBorder, RoundedCornerShape(10.dp))
                                                .clickable(enabled = lvlUnlocked) { vm.startLevel(lvl) }
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    lvl.toString(),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCur) OnAccent else if (lvlUnlocked) TextPrimary else TextMuted,
                                                )
                                                Text(
                                                    if (earnedStars > 0) "${earnedStars}★" else if (isCur) "▶" else "·",
                                                    fontSize = 10.sp,
                                                    color = if (isCur) OnAccent else if (earnedStars == 5) GoldText else TextSecondary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarScreen(state: GameUiState, vm: GameViewModel) {
    val ym = remember { YearMonth.now() }
    val today = remember { LocalDate.now() }
    val accent = Palettes.DAILY.accent
    var selectedDate by remember { mutableStateOf(today) }
    val daysInMonth = ym.lengthOfMonth()
    val firstOffset = (ym.atDay(1).dayOfWeek.value - 1) // Mon = 0 .. Sun = 6

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.calendar_title), color = TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text(stringResource(R.string.calendar_subtitle), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))

        SectionCard {
            Text("${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${ym.year}", fontWeight = FontWeight.Bold, color = accent, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(6.dp))
            val totalCells = firstOffset + daysInMonth
            val rows = (totalCells + 6) / 7
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (c in 0 until 7) {
                        val idx = r * 7 + c - firstOffset + 1
                        if (idx !in 1..daysInMonth) {
                            Spacer(Modifier.weight(1f))
                        } else {
                            val d = ym.atDay(idx)
                            val isFuture = d.isAfter(today)
                            val stars = state.dailyHistory[d.toEpochDay()] ?: 0
                            val isSel = d == selectedDate
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isSel -> accent
                                            stars > 0 -> accent.copy(alpha = 0.14f)
                                            else -> SurfaceSoft
                                        }
                                    )
                                    .clickable(enabled = !isFuture) { selectedDate = d }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(idx.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSel) OnAccent else if (isFuture) TextMuted else TextPrimary)
                                    Text(if (stars > 0) "${stars}★" else if (d == today) "•" else "", fontSize = 9.sp, color = if (isSel) OnAccent else GoldText)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            val selDone = (state.dailyHistory[selectedDate.toEpochDay()] ?: 0) > 0
            if (selectedDate == today || selDone) {
                PrimaryButton(
                    text = if (selDone) stringResource(R.string.daily_replay) else stringResource(R.string.daily_play),
                    leading = Icons.Filled.PlayArrow,
                    container = accent,
                    onClick = { vm.startDaily(selectedDate) },
                )
            } else if (BuildConfig.ADS_ENABLED) {
                PrimaryButton(
                    text = stringResource(R.string.unlock_day_ad),
                    leading = Icons.Filled.PlayCircle,
                    container = accent,
                    onClick = { vm.playArchivedDailyWithAd(selectedDate) },
                )
                Spacer(Modifier.height(8.dp))
                SoftButton(stringResource(R.string.unlock_day_coins, Economy.DAILY_ARCHIVE_COIN_COST), onClick = { vm.playArchivedDailyWithCoins(selectedDate) })
            } else {
                PrimaryButton(
                    text = stringResource(R.string.unlock_day_coins, Economy.DAILY_ARCHIVE_COIN_COST),
                    container = accent,
                    onClick = { vm.playArchivedDailyWithCoins(selectedDate) },
                )
            }
        }
        Spacer(Modifier.height(92.dp))
    }
}

@Composable
fun QuestsScreen(state: GameUiState, vm: GameViewModel) {
    val context = LocalContext.current
    val accent = state.palette.accent

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.quests_title), color = TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text(stringResource(R.string.quests_subtitle), color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile(state.levelsCleared.toString(), stringResource(R.string.stats_levels), accent, Modifier.weight(1f))
            StatTile(state.perfectClears.toString(), stringResource(R.string.stats_perfect), GoldText, Modifier.weight(1f))
            StatTile(if (state.bestCombo > 0) "×${state.bestCombo}" else "—", stringResource(R.string.stats_combo), Palettes.DAILY.accent, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))
        state.quests.forEachIndexed { idx, qp ->
            SectionCard(Modifier.padding(bottom = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(qp.quest.describe(context), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "${qp.progress.coerceAtMost(qp.quest.target)} / ${qp.quest.target} · +${qp.quest.rewardCoins} Coins" +
                                if (qp.quest.rewardHints > 0) " · +${qp.quest.rewardHints} Hint" else "",
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                    }
                    if (qp.claimed) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = accent)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { qp.fraction },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = accent,
                    trackColor = SurfaceSoft,
                )
                if (qp.claimable) {
                    Spacer(Modifier.height(10.dp))
                    if (BuildConfig.ADS_ENABLED) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SoftButton(stringResource(R.string.claim_free), onClick = { vm.claimQuest(idx, doubled = false) }, modifier = Modifier.weight(1f))
                            PrimaryButton(stringResource(R.string.claim_2x_ad), container = accent, onClick = { vm.claimQuest(idx, doubled = true) }, modifier = Modifier.weight(1f))
                        }
                    } else {
                        PrimaryButton(stringResource(R.string.claim_free), container = accent, onClick = { vm.claimQuest(idx, doubled = false) })
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.achievements_title), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        state.achievements.forEach { ach ->
            SectionCard(Modifier.padding(bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(ach.def.titleRes), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${ach.current.coerceAtMost(ach.def.target)} / ${ach.def.target} · +${ach.def.rewardCoins} Coins +${ach.def.rewardHints} Hints", color = TextSecondary, fontSize = 12.sp)
                    }
                    when {
                        ach.claimed -> Text(stringResource(R.string.claimed_label), color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        ach.claimable -> SoftButton(stringResource(R.string.claim_free), onClick = { vm.claimAchievement(ach.def.id) }, modifier = Modifier.width(88.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(92.dp))
    }
}

@Composable
fun ShopScreen(state: GameUiState, vm: GameViewModel) {
    val accent = state.palette.accent
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.shop_title), color = TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(12.dp), color = SurfaceCard, modifier = Modifier.border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))) {
                Text("${state.coins} Coins · ${state.hintBank} Hints", color = GoldText, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }
        Spacer(Modifier.height(12.dp))

        SectionCard {
            if (BuildConfig.ADS_ENABLED) {
                PrimaryButton(stringResource(R.string.shop_free_coins), leading = Icons.Filled.PlayCircle, container = accent, onClick = { vm.watchAdForCoins() })
                Spacer(Modifier.height(10.dp))
                SoftButton(stringResource(R.string.shop_buy_hint_coins, Economy.HINT_COIN_COST), onClick = { vm.buyHintWithCoins() })
            } else {
                PrimaryButton(stringResource(R.string.shop_buy_hint_coins, Economy.HINT_COIN_COST), container = accent, onClick = { vm.buyHintWithCoins() })
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(stringResource(R.string.shop_styles), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        ArrowStyles.ALL.forEach { st ->
            val owned = st.id in state.unlockedStyles
            val eq = st.id == state.selectedStyleId
            SectionCard(Modifier.padding(bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(26.dp).background(st.strokeColor, CircleShape).border(3.dp, st.tipTint, CircleShape))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(st.nameRes), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(if (owned) stringResource(R.string.equipped).takeIf { eq } ?: stringResource(R.string.equip) else "${st.coinCost} Coins", color = TextSecondary, fontSize = 12.sp)
                    }
                    SoftButton(
                        text = when {
                            eq -> stringResource(R.string.equipped)
                            owned -> stringResource(R.string.equip)
                            else -> "${st.coinCost}"
                        },
                        onClick = { vm.selectOrUnlockStyle(st) },
                        modifier = Modifier.width(104.dp),
                    )
                }
            }
        }

        if (state.billingAvailable) {
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.shop_iap_title), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            SectionCard {
                if (!state.adsRemoved && state.removeAdsPrice != null) {
                    PrimaryButton("${stringResource(R.string.shop_remove_ads)} · ${state.removeAdsPrice}", container = accent, onClick = { vm.purchaseRemoveAds() })
                    Spacer(Modifier.height(10.dp))
                }
                state.storePacks.forEach { pack ->
                    SoftButton("${pack.hints} Hints + ${pack.coins} Coins · ${pack.priceLabel}", onClick = { vm.purchasePack(pack) })
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        Spacer(Modifier.height(92.dp))
    }
}
