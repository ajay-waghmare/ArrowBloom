package com.aweagle.arrowbloom.ui.hubs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.achievement.AchievementState
import com.aweagle.arrowbloom.engagement.QuestProgress
import com.aweagle.arrowbloom.engagement.QuestType
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.BloomProgressBar
import com.aweagle.arrowbloom.ui.design.CapsulePill
import com.aweagle.arrowbloom.ui.design.GoldCoinGlyph
import com.aweagle.arrowbloom.ui.design.GoldProgressBar
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.design.SegmentedTabs
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.design.theme
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.theme.GoldText
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.StarGold
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Quests and Achievements hub (S6 §3.3, F7).
 */
@Composable
fun QuestsScreen(
    state: GameUiState,
    vm: GameViewModel,
    scrollState: ScrollState = rememberScrollState(),
) {
    val context = LocalContext.current
    val res = context.resources
    val theme = LocalGardenTheme.current
    val meadowTheme = remember { Palettes.MEADOW.theme() }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var minuteTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            minuteTick = System.currentTimeMillis()
        }
    }
    val remainingToMidnight = remember(minuteTick) {
        val now = LocalDateTime.now()
        val midnight = LocalDate.now().plusDays(1).atStartOfDay()
        Duration.between(now, midnight).coerceAtLeast(Duration.ZERO)
    }
    val remHours = (remainingToMidnight.toMinutes() / 60).toInt()
    val remMins = (remainingToMidnight.toMinutes() % 60).toInt()

    val coinsFmt = remember(state.coins) { NumberFormat.getIntegerInstance().format(state.coins) }
    val coinsA11y = res.getQuantityString(R.plurals.a11y_coins, state.coins, state.coins)
    val wc = LocalWindowClass.current
    val maxColWidth = if (wc.width == WidthClass.EXPANDED) 720.dp else 640.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .gardenScreenGround(theme)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxColWidth)
                .fillMaxSize()
                .then(if (wc.width == WidthClass.EXPANDED) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.quests_title),
                color = Ink,
                fontFamily = NunitoBlack,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                modifier = Modifier.weight(1f),
            )
            CapsulePill(
                icon = { GoldCoinGlyph(size = 18.dp) },
                text = coinsFmt,
                onClick = { vm.selectTab(Screen.SHOP) },
                modifier = Modifier.clearAndSetSemantics { contentDescription = coinsA11y },
            )
        }

        SegmentedTabs(
            options = listOf(
                stringResource(R.string.quests_tab_today),
                stringResource(R.string.quests_tab_achievements),
            ),
            selected = selectedTab,
            onSelect = { selectedTab = it },
        )

        if (selectedTab == 0) {
            Text(
                text = stringResource(R.string.quests_refresh_in, remHours, remMins),
                color = TextSecondary,
                fontSize = 13.sp,
            )

            val claimableCount = state.quests.count { it.claimable }
            if (claimableCount >= 2) {
                CompositionLocalProvider(LocalGardenTheme provides meadowTheme) {
                    PrimaryPill(
                        text = stringResource(R.string.quests_claim_all),
                        onClick = { vm.claimAllQuests() },
                    )
                }
            }

            state.quests.forEachIndexed { idx, qp ->
                QuestRowCard(
                    qp = qp,
                    meadowTheme = meadowTheme,
                    showAd2x = state.reveal.adOffers && BuildConfig.ADS_ENABLED && state.rewardedReady,
                    adBusy = state.adBusy,
                    onClaim = { vm.claimQuest(idx, doubled = false) },
                    onClaim2x = { vm.claimQuest(idx, doubled = true) },
                )
            }

            val nextAch = remember(state.achievements) { QuestClaimRules.nextAchievement(state.achievements) }
            if (nextAch != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.achievement_next).uppercase(),
                    color = GoldText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.08.sp,
                )
                AchievementRowCard(
                    ach = nextAch,
                    meadowTheme = meadowTheme,
                    onClaim = { vm.claimAchievement(nextAch.def.id) },
                )
            }
        } else {
            state.achievements.forEach { ach ->
                AchievementRowCard(
                    ach = ach,
                    meadowTheme = meadowTheme,
                    onClaim = { vm.claimAchievement(ach.def.id) },
                )
            }
        }

        Spacer(
            Modifier
                .then(if (wc.width == WidthClass.EXPANDED) Modifier.height(24.dp) else Modifier.navigationBarsPadding().height(100.dp)),
        )
    }
    }
}

@Composable
private fun QuestRowCard(
    qp: QuestProgress,
    meadowTheme: com.aweagle.arrowbloom.ui.design.GardenTheme,
    showAd2x: Boolean,
    adBusy: Boolean,
    onClaim: () -> Unit,
    onClaim2x: () -> Unit,
) {
    val context = LocalContext.current
    val accent = LocalGardenTheme.current.accent
    val icon = when (qp.quest.type) {
        QuestType.CLEAR_LEVELS -> Icons.Filled.Flag
        QuestType.ESCAPE_ARROWS -> Icons.Filled.NorthEast
        QuestType.PERFECT_CLEARS -> Icons.Filled.Star
        QuestType.REACH_COMBO -> Icons.Filled.Bolt
        QuestType.DAILY_BLOOM -> Icons.Filled.CalendarMonth
    }

    BloomCard(padding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = qp.quest.describe(context),
                        color = Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${qp.progress.coerceAtMost(qp.quest.target)}/${qp.quest.target}",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                BloomProgressBar(
                    fraction = qp.fraction,
                    color = if (qp.done) meadowTheme.accent else accent,
                )
            }

            when {
                qp.claimed -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = meadowTheme.accent, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.claimed_label), color = meadowTheme.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                qp.claimable -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(
                            onClick = onClaim,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = meadowTheme.accent,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.widthIn(min = 84.dp, max = 112.dp).heightIn(min = 44.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.claim_free),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (showAd2x) {
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !adBusy, onClick = onClaim2x)
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.claim_2x_link),
                                    color = GoldText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(17.dp),
                        color = accent.copy(alpha = 0.08f),
                        modifier = Modifier.heightIn(min = 34.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            GoldCoinGlyph(size = 15.dp)
                            Text(qp.quest.rewardCoins.toString(), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            if (qp.quest.rewardHints > 0) {
                                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                                Text(qp.quest.rewardHints.toString(), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementRowCard(
    ach: AchievementState,
    meadowTheme: com.aweagle.arrowbloom.ui.design.GardenTheme,
    onClaim: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = if (ach.claimable) BorderStroke(2.dp, meadowTheme.accent) else null,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (ach.claimed) 0.7f else 1f),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(StarGold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldText, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(ach.def.titleRes),
                        color = Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            R.string.quests_done_of,
                            ach.current.coerceAtMost(ach.def.target),
                            ach.def.target,
                        ),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                GoldProgressBar(fraction = ach.fraction)
            }
            when {
                ach.claimed -> Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.claimed_label), tint = meadowTheme.accent)
                ach.claimable -> {
                    Button(
                        onClick = onClaim,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = meadowTheme.accent,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.widthIn(min = 82.dp, max = 108.dp).heightIn(min = 44.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.claim_free),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
