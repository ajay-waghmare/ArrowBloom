package com.aweagle.arrowbloom.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.data.StreakRules
import com.aweagle.arrowbloom.engagement.Quests
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.BloomProgressBar
import com.aweagle.arrowbloom.ui.design.CapsulePill
import com.aweagle.arrowbloom.ui.design.ChestIcon
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.GoldCoinGlyph
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.SoftPill
import com.aweagle.arrowbloom.ui.design.bloomTouchTarget
import com.aweagle.arrowbloom.ui.design.mix
import com.aweagle.arrowbloom.ui.design.bloomTween
import com.aweagle.arrowbloom.ui.design.theme
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.theme.GoldText
import com.aweagle.arrowbloom.ui.theme.HeartRed
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.PetalGold
import com.aweagle.arrowbloom.ui.theme.StarGold
import com.aweagle.arrowbloom.ui.theme.SurfaceBorder
import com.aweagle.arrowbloom.ui.theme.TextMuted
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeCapsuleRow(state: GameUiState, vm: GameViewModel) {
    val res = LocalContext.current.resources
    val accent = LocalGardenTheme.current.accent
    val reduceMotion = LocalComfort.current.reduceMotion

    val coinsAnim by animateIntAsState(
        targetValue = state.coins,
        animationSpec = if (reduceMotion) tween(0) else tween(450, easing = FastOutSlowInEasing),
        label = "homeCoins",
    )
    val hintsAnim by animateIntAsState(
        targetValue = state.hintBank,
        animationSpec = if (reduceMotion) tween(0) else tween(450, easing = FastOutSlowInEasing),
        label = "homeHints",
    )
    val coinsText = remember(coinsAnim) { NumberFormat.getIntegerInstance().format(coinsAnim) }

    val coinsA11y = res.getQuantityString(R.plurals.a11y_coins, state.coins, state.coins)
    val hintsA11y = res.getQuantityString(R.plurals.a11y_hints, state.hintBank, state.hintBank)
    val streakA11y = res.getQuantityString(R.plurals.streak_days, state.dailyStreak, state.dailyStreak)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CapsulePill(
                icon = {
                    GoldCoinGlyph(size = 18.dp)
                },
                text = coinsText,
                onClick = { vm.selectTab(Screen.SHOP) },
                modifier = Modifier.clearAndSetSemantics { contentDescription = coinsA11y },
            )
            CapsulePill(
                icon = {
                    Icon(
                        Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                },
                text = hintsAnim.toString(),
                onClick = { vm.selectTab(Screen.SHOP) },
                modifier = Modifier.clearAndSetSemantics { contentDescription = hintsA11y },
            )
            if (state.reveal.dailyAndChest && state.dailyStreak > 0) {
                CapsulePill(
                    icon = {
                        Icon(
                            Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = HeartRed,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    text = state.dailyStreak.toString(),
                    onClick = { vm.selectTab(Screen.CALENDAR) },
                    modifier = Modifier.clearAndSetSemantics { contentDescription = streakA11y },
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .bloomTouchTarget()
                .pressable {
                    vm.feedback.tap()
                    vm.openSettings()
                },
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

@Composable
fun DailyAndChestPair(state: GameUiState, vm: GameViewModel) {
    val reduceMotion = LocalComfort.current.reduceMotion
    val res = LocalContext.current.resources
    val firstReveal = !state.cardsRevealedSeen && !reduceMotion

    val card1Rise = remember(state.cardsRevealedSeen) { Animatable(if (firstReveal) 1f else 0f) }
    val card2Rise = remember(state.cardsRevealedSeen) { Animatable(if (firstReveal) 1f else 0f) }
    val chestWobble = remember { Animatable(0f) }

    LaunchedEffect(state.reveal.dailyAndChest, state.cardsRevealedSeen, reduceMotion) {
        if (state.reveal.dailyAndChest && !state.cardsRevealedSeen) {
            if (!reduceMotion) {
                launch {
                    card1Rise.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                }
                launch {
                    delay(90L)
                    card2Rise.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    repeat(2) {
                        chestWobble.animateTo(-6f, tween(90))
                        chestWobble.animateTo(6f, tween(90))
                    }
                    chestWobble.animateTo(0f, tween(80))
                }
                delay(460L)
            } else {
                card1Rise.snapTo(0f)
                card2Rise.snapTo(0f)
            }
            vm.markRevealStageSeen("daily_chest")
        }
    }

    LaunchedEffect(state.luckyChestReady, reduceMotion) {
        if (state.luckyChestReady && !reduceMotion) {
            while (true) {
                delay(6000L)
                repeat(2) {
                    chestWobble.animateTo(-5f, tween(90))
                    chestWobble.animateTo(5f, tween(90))
                }
                chestWobble.animateTo(0f, tween(80))
            }
        } else {
            chestWobble.snapTo(0f)
        }
    }

    var nowTickMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var elapsedSinceRefMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(state.luckyChestReady, state.luckyChestRemainingMs) {
        nowTickMs = System.currentTimeMillis()
        elapsedSinceRefMs = 0L
        if (!state.luckyChestReady && state.luckyChestRemainingMs > 0L) {
            while (true) {
                delay(60_000L)
                elapsedSinceRefMs = (System.currentTimeMillis() - nowTickMs).coerceAtLeast(0L)
            }
        }
    }

    val dailyTheme = remember { Palettes.DAILY.theme() }
    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Left: Daily Bloom card (weight 1.08f)
        Surface(
            shape = shape,
            color = Color.White,
            border = BorderStroke(1.dp, dailyTheme.hairline),
            modifier = Modifier
                .weight(1.08f)
                .fillMaxHeight()
                .graphicsLayer {
                    translationY = card1Rise.value * 24.dp.toPx()
                    alpha = 1f - card1Rise.value * 0.9f
                }
                .shadow(
                    elevation = 8.dp,
                    shape = shape,
                    ambientColor = dailyTheme.accent.copy(alpha = CARD_AMBIENT_ALPHA),
                    spotColor = dailyTheme.accent.copy(alpha = CARD_SPOT_ALPHA),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(mix(dailyTheme.tintTop, 0.72f), Color.White),
                            start = Offset.Zero,
                            end = Offset(180f, 520f),
                        ),
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.daily_number, state.dailyNumber).uppercase(),
                        color = dailyTheme.accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(10.dp))
                    if (state.dailyStreak > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = HeartRed,
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = state.dailyStreak.toString(),
                                color = Ink,
                                fontFamily = NunitoBlack,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                            Text(
                                text = res.getQuantityString(R.plurals.streak_days_label, state.dailyStreak),
                                color = Ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (state.streakShieldReady) {
                                Icon(
                                    Icons.Filled.Shield,
                                    contentDescription = stringResource(R.string.a11y_shield_ready),
                                    tint = dailyTheme.accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = dailyTheme.accent.copy(alpha = 0.55f),
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = if (state.streakState == StreakRules.StreakState.REPAIRABLE) {
                                    stringResource(R.string.streak_repair_line)
                                } else {
                                    stringResource(R.string.streak_start)
                                },
                                color = TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                val resumingDaily = state.hasSavedRun && state.savedRunMode == RunMode.DAILY
                val showLucky2x = state.luckyChestReady && state.reveal.adOffers && BuildConfig.ADS_ENABLED && state.rewardedReady
                CompositionLocalProvider(LocalGardenTheme provides dailyTheme) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (state.dailyDoneToday) {
                            SoftPill(
                                text = stringResource(R.string.daily_done_stars, state.dailyStarsToday),
                                onClick = { vm.selectTab(Screen.CALENDAR) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        } else {
                            val pillShape = RoundedCornerShape(24.dp)
                            Button(
                                onClick = {
                                    vm.feedback.tap()
                                    if (resumingDaily) vm.playOrContinue() else vm.startDaily()
                                },
                                shape = pillShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = dailyTheme.accent,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .shadow(
                                        elevation = 10.dp,
                                        shape = pillShape,
                                        ambientColor = dailyTheme.accent.copy(alpha = 0.24f),
                                        spotColor = dailyTheme.accent.copy(alpha = 0.24f),
                                    ),
                            ) {
                                Text(
                                    text = if (resumingDaily) stringResource(R.string.continue_run) else stringResource(R.string.daily_play_short),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        if (showLucky2x) {
                            Spacer(Modifier.height(34.dp))
                        }
                    }
                }
            }
        }

        // Right: Lucky Chest card (weight 1f)
        val goldAccent = LocalGardenTheme.current.accent
        Surface(
            shape = shape,
            color = Color.White,
            border = BorderStroke(1.dp, mix(LuckyGold, 0.30f)),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .graphicsLayer {
                    translationY = card2Rise.value * 24.dp.toPx()
                    alpha = 1f - card2Rise.value * 0.9f
                }
                .shadow(
                    elevation = 8.dp,
                    shape = shape,
                    ambientColor = goldAccent.copy(alpha = CARD_AMBIENT_ALPHA),
                    spotColor = goldAccent.copy(alpha = CARD_SPOT_ALPHA),
                ),
        ) {
            // A warm gold wash, the chest's own colour, so this card reads as a card on the white page
            // and pairs with the Daily card's pink wash (Claude, 9 Dec 2026: it was white on white).
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(mix(LuckyGold, 0.26f), Color.White),
                            start = Offset.Zero,
                            end = Offset(180f, 520f),
                        ),
                    )
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.lucky_chest_short).uppercase(),
                    color = GoldText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                if (state.luckyChestReady) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .drawBehind {
                                drawCircle(
                                    color = PetalGold.copy(alpha = 0.20f),
                                    radius = size.minDimension * 0.52f,
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        ChestIcon(
                            size = 38.dp,
                            open = false,
                            modifier = Modifier.rotate(chestWobble.value),
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedButton(
                            onClick = { vm.claimLuckyChest(doubled = false) },
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(2.dp, GoldText),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = GoldText,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.lucky_open),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (state.reveal.adOffers && BuildConfig.ADS_ENABLED && state.rewardedReady) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 34.dp)
                                    .alpha(if (state.adBusy) 0.4f else 1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .pressable(enabled = !state.adBusy) {
                                        vm.claimLuckyChest(doubled = true)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.lucky_open_2x),
                                    color = GoldText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    val remaining = (state.luckyChestRemainingMs - elapsedSinceRefMs).coerceAtLeast(0L)
                    val cooldownMs = 3_600_000L
                    val ringFrac = (1f - remaining.toFloat() / cooldownMs).coerceIn(0.05f, 1f)
                    val mins = ((remaining + 59_999L) / 60_000L).toInt().coerceAtLeast(1)

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .drawBehind {
                                val strokePx = 4.dp.toPx()
                                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                                drawArc(
                                    color = SurfaceBorder,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(strokePx),
                                )
                                drawArc(
                                    color = GoldText,
                                    startAngle = -90f,
                                    sweepAngle = 360f * ringFrac,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(strokePx, cap = StrokeCap.Round),
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        ChestIcon(size = 34.dp, open = false, modifier = Modifier.alpha(0.7f))
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.lucky_chest_wait, mins),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
fun QuestsHomeCard(state: GameUiState, vm: GameViewModel) {
    val accent = LocalGardenTheme.current.accent
    val context = LocalContext.current
    val doneCount = state.quests.count { it.done }
    val anyClaimable = state.quests.any { it.claimable }
    val firstUnfinished = state.quests.firstOrNull { !it.done }

    BloomCard(
        padding = 16.dp,
        modifier = Modifier.pressable { vm.selectTab(Screen.QUESTS) },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.quests_today),
                color = Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            if (anyClaimable) {
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
            }
            Text(
                text = stringResource(R.string.quests_done_of, doneCount, Quests.COUNT),
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }
        Spacer(Modifier.height(10.dp))
        BloomProgressBar(fraction = firstUnfinished?.fraction ?: 1f)
        Spacer(Modifier.height(8.dp))
        if (firstUnfinished != null) {
            Text(
                text = "${firstUnfinished.quest.describe(context)} · ${firstUnfinished.progress}/${firstUnfinished.quest.target}",
                color = TextSecondary,
                fontSize = 14.sp,
            )
        } else {
            Text(
                text = stringResource(R.string.quests_all_done),
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun ContextualHomeCard(
    state: GameUiState,
    vm: GameViewModel,
    onRequestNotifications: () -> Unit,
) {
    val accent = LocalGardenTheme.current.accent
    when {
        state.updateAvailable -> {
            val actionText = stringResource(
                if (state.updateDownloaded) R.string.update_banner_ready else R.string.update_banner_avail,
            )
            ContextualCardFrame(
                icon = Icons.Filled.SystemUpdate,
                iconTint = accent,
                title = actionText,
                body = null,
                primaryLabel = actionText,
                onPrimary = { vm.tapUpdateBanner() },
                onDismiss = null,
            )
        }

        state.showNotifCard -> {
            ContextualCardFrame(
                icon = Icons.Filled.NotificationsActive,
                iconTint = accent,
                title = stringResource(R.string.notif_card_title),
                body = stringResource(R.string.notif_card_body),
                primaryLabel = stringResource(R.string.notif_card_allow),
                onPrimary = onRequestNotifications,
                onDismiss = { vm.dismissNotifCard() },
            )
        }

        state.showHomeRateCard -> {
            ContextualCardFrame(
                icon = Icons.Filled.StarRate,
                iconTint = StarGold,
                title = stringResource(R.string.rate_card_title),
                body = stringResource(R.string.rate_card_body),
                primaryLabel = stringResource(R.string.rate_card_cta),
                onPrimary = { vm.rateAppOnStore() },
                onDismiss = { vm.dismissHomeRateCard() },
            )
        }
    }
}

@Composable
private fun ContextualCardFrame(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    body: String?,
    primaryLabel: String,
    onPrimary: () -> Unit,
    onDismiss: (() -> Unit)?,
) {
    val accent = LocalGardenTheme.current.accent
    BloomCard(padding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                if (body != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(body, color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SoftPill(
                text = primaryLabel,
                onClick = onPrimary,
                modifier = Modifier.weight(1f),
            )
            if (onDismiss != null) {
                GhostButton(
                    text = stringResource(R.string.not_now),
                    onClick = onDismiss,
                )
            }
        }
    }
}

@Composable
fun HomeStatsRow(state: GameUiState) {
    val accent = LocalGardenTheme.current.accent
    val dailyAccent = Palettes.DAILY.accent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HomeStatCard(
            value = state.levelsCleared.toString(),
            label = stringResource(R.string.stats_levels),
            color = accent,
            modifier = Modifier.weight(1f),
        )
        HomeStatCard(
            value = state.perfectClears.toString(),
            label = stringResource(R.string.stats_perfect),
            color = GoldText,
            modifier = Modifier.weight(1f),
        )
        HomeStatCard(
            value = if (state.bestCombo > 0) "×${state.bestCombo}" else "—",
            label = stringResource(R.string.stats_combo),
            color = dailyAccent,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HomeStatCard(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    BloomCard(padding = 12.dp, modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = value,
                color = color,
                fontFamily = NunitoBlack,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Home card shadows: 0.08 vanished on a white page on real phones (Claude, 9 Dec 2026). */
private const val CARD_AMBIENT_ALPHA = 0.10f
private const val CARD_SPOT_ALPHA = 0.18f

/** The Lucky Chest colour (PetalGold), for its card wash and border. */
private val LuckyGold = Color(0xFFFFC94D)
