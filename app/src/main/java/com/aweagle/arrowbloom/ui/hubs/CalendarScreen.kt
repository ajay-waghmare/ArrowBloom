package com.aweagle.arrowbloom.ui.hubs

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.daily.DailyBloom
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.data.StreakRules
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.CapsulePill
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.MiniFlower
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.design.SoftPill
import com.aweagle.arrowbloom.ui.design.bloomTouchTarget
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.design.theme
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.shareText
import com.aweagle.arrowbloom.ui.theme.DotColor
import com.aweagle.arrowbloom.ui.theme.HeartRed
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.TextMuted
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val SHIELD_NAVY = Color(0xFF2B4C7E)

/**
 * Daily Bloom Almanac hub (S6 §3.2, F5): streak hero card, locale-aware month calendar with repair
 * day and shield history, legend, and selected past archive / repair actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    state: GameUiState,
    vm: GameViewModel,
    scrollState: ScrollState = rememberScrollState(),
) {
    val context = LocalContext.current
    val res = context.resources
    val locale = remember { Locale.getDefault() }
    val today = remember { LocalDate.now() }
    val minMonth = remember { YearMonth.from(DailyBloom.EPOCH) }
    val currentMonth = remember(today) { YearMonth.from(today) }
    var visibleMonth by remember { mutableStateOf(currentMonth) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val dailyTheme = remember { Palettes.DAILY.theme() }
    val accent = dailyTheme.accent

    val gridModel = remember(visibleMonth, locale, state.dailyHistory, state.dailyShieldDays, today, state.repairDayEpoch) {
        MonthGrid.of(
            yearMonth = visibleMonth,
            locale = locale,
            history = state.dailyHistory,
            today = today,
            repairDay = state.repairDayEpoch,
            shieldDays = state.dailyShieldDays,
        )
    }

    val monthFormatter = remember(locale) { DateTimeFormatter.ofPattern("LLLL yyyy", locale) }
    val dateFormatter = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) }
    val wc = LocalWindowClass.current
    val maxColWidth = if (wc.width == WidthClass.EXPANDED) 720.dp else 640.dp
    val dayCellHeight = if (wc.width == WidthClass.EXPANDED) 56.dp else 48.dp

    CompositionLocalProvider(LocalGardenTheme provides dailyTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .gardenScreenGround(dailyTheme)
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
                    text = stringResource(R.string.daily_bloom),
                    color = Ink,
                    fontFamily = NunitoBlack,
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f),
                )
                val shareInviteText = stringResource(R.string.share_invite)
                Box(
                    modifier = Modifier
                        .bloomTouchTarget()
                        .pressable {
                            vm.onShared()
                            val msg = if (state.dailyDoneToday) {
                                DailyBloom.shareText(
                                    number = state.dailyNumber,
                                    stars = state.dailyStarsToday,
                                    arrows = state.dailyArrows,
                                    blockedTaps = state.dailyBlockedToday,
                                    hintsUsed = state.dailyHintsToday,
                                    storeUrl = BuildConfig.STORE_URL,
                                    streak = state.dailyStreak,
                                )
                            } else {
                                "$shareInviteText ${BuildConfig.STORE_URL}"
                            }
                            shareText(context, msg)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.share),
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Streak hero card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(dailyTheme.tintTop, Color.White),
                                start = Offset.Zero,
                                end = Offset(260f, 600f),
                            ),
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (state.dailyStreak > 0) HeartRed else TextMuted,
                            modifier = Modifier.size(54.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = res.getQuantityString(R.plurals.streak_days, state.dailyStreak, state.dailyStreak),
                                color = Ink,
                                fontFamily = NunitoBlack,
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp,
                            )
                            val subText = when {
                                state.streakState == StreakRules.StreakState.REPAIRABLE -> stringResource(R.string.streak_repair_line)
                                state.dailyDoneToday -> stringResource(R.string.streak_done_today)
                                state.dailyStreak > 0 -> stringResource(R.string.streak_play_to_extend, state.dailyStreak + 1)
                                else -> stringResource(R.string.streak_start)
                            }
                            Text(
                                text = subText,
                                color = TextSecondary,
                                fontSize = 14.sp,
                            )
                        }
                    }

                    val milestone = QuestClaimRules.nextMilestone(state.dailyStreak)
                    if (state.streakShieldReady || milestone != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (state.streakShieldReady) {
                                CapsulePill(
                                    icon = {
                                        Icon(
                                            Icons.Filled.Shield,
                                            contentDescription = null,
                                            tint = SHIELD_NAVY,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    text = stringResource(R.string.shield_ready_pill),
                                    onClick = null,
                                )
                            }
                            if (milestone != null) {
                                Text(
                                    text = stringResource(R.string.streak_next_milestone, milestone),
                                    color = TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            // Month switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val canPrev = visibleMonth.isAfter(minMonth)
                val canNext = visibleMonth.isBefore(currentMonth)
                Box(
                    modifier = Modifier
                        .bloomTouchTarget()
                        .then(if (canPrev) Modifier.pressable { visibleMonth = visibleMonth.minusMonths(1) } else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.ChevronLeft,
                        contentDescription = stringResource(R.string.back),
                        tint = if (canPrev) Ink else DotColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Text(
                    text = visibleMonth.format(monthFormatter).replaceFirstChar { it.titlecase(locale) },
                    color = Ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
                Box(
                    modifier = Modifier
                        .bloomTouchTarget()
                        .then(if (canNext) Modifier.pressable { visibleMonth = visibleMonth.plusMonths(1) } else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = if (canNext) Ink else DotColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            // Month grid card
            BloomCard(padding = 10.dp) {
                Row(Modifier.fillMaxWidth()) {
                    gridModel.weekdayHeaders.forEach { dayLetter ->
                        Text(
                            text = dayLetter,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = TextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    gridModel.rows.forEach { week ->
                        Row(Modifier.fillMaxWidth()) {
                            week.forEach { cell ->
                                DayCellView(
                                    cell = cell,
                                    selected = cell.date != null && cell.date == selectedDate,
                                    accent = accent,
                                    formattedDate = cell.date?.format(dateFormatter) ?: "",
                                    cellHeight = dayCellHeight,
                                    onClick = {
                                        cell.date?.let { d ->
                                            selectedDate = if (d == selectedDate) null else d
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Legend
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    MiniFlower(size = 18.dp, petal = Palettes.DAILY.petals.first())
                    Text(stringResource(R.string.legend_cleared), color = TextSecondary, fontSize = 12.5.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = SHIELD_NAVY, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.legend_shield), color = TextSecondary, fontSize = 12.5.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        Modifier
                            .size(16.dp)
                            .drawBehind {
                                drawCircle(accent, style = Stroke(width = 2.5.dp.toPx()))
                            },
                    )
                    Text(stringResource(R.string.legend_today), color = TextSecondary, fontSize = 12.5.sp)
                }
            }

            // Today primary action
            if (state.dailyDoneToday) {
                SoftPill(
                    text = stringResource(R.string.daily_done_stars, state.dailyStarsToday),
                    onClick = { vm.startDaily(today) },
                )
            } else {
                PrimaryPill(
                    text = stringResource(R.string.daily_play_number, state.dailyNumber),
                    onClick = { vm.feedback.tap(); vm.startDaily(today) },
                )
            }

            // Selected missed past day card (Repair or Archive)
            val sel = selectedDate
            val selCell = gridModel.rows.flatten().firstOrNull { it.date == sel }
            if (sel != null && selCell != null && selCell.isTappablePast) {
                BloomCard(padding = 14.dp) {
                    Text(
                        text = sel.format(dateFormatter),
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(10.dp))
                    if (selCell.isRepairDay) {
                        PrimaryPill(
                            text = stringResource(R.string.streak_repair_play),
                            onClick = {
                                vm.feedback.tap()
                                vm.startDaily(sel, repair = true)
                            },
                        )
                    } else {
                        SoftPill(
                            text = stringResource(R.string.unlock_day_coins, Economy.DAILY_ARCHIVE_COIN_COST),
                            onClick = { vm.playArchivedDailyWithCoins(sel) },
                        )
                        if (state.reveal.adOffers && BuildConfig.ADS_ENABLED && state.rewardedReady) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !state.adBusy) { vm.playArchivedDailyWithAd(sel) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.unlock_day_ad),
                                    color = accent,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(
                Modifier
                    .then(if (wc.width == WidthClass.EXPANDED) Modifier.height(24.dp) else Modifier.navigationBarsPadding().height(100.dp)),
            )
        }
        }
    }
}

@Composable
private fun DayCellView(
    cell: MonthDayCell,
    selected: Boolean,
    accent: Color,
    formattedDate: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cellHeight: androidx.compose.ui.unit.Dp = 48.dp,
) {
    if (cell.date == null) {
        Spacer(modifier.height(cellHeight))
        return
    }

    val desc = when {
        cell.isCleared -> stringResource(R.string.a11y_day_cleared, formattedDate, cell.stars)
        cell.isShielded -> stringResource(R.string.a11y_day_shield, formattedDate)
        cell.isToday -> stringResource(R.string.a11y_day_today, formattedDate)
        else -> stringResource(R.string.a11y_day_missed, formattedDate)
    }

    Box(
        modifier = modifier
            .height(cellHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.12f) else Color.Transparent)
            .clearAndSetSemantics { contentDescription = desc }
            .then(if (cell.isInteractive) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        when {
            cell.isCleared -> MiniFlower(size = 30.dp, petal = Palettes.DAILY.petals.first())
            cell.isShielded -> Icon(Icons.Filled.Shield, contentDescription = null, tint = SHIELD_NAVY, modifier = Modifier.size(26.dp))
            cell.isToday -> Box(
                modifier = Modifier
                    .size(38.dp)
                    .drawBehind {
                        drawCircle(color = accent.copy(alpha = 0.14f), radius = size.minDimension / 2f)
                        drawCircle(color = accent, radius = size.minDimension / 2f - 2.dp.toPx(), style = Stroke(3.dp.toPx()))
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(cell.dayOfMonth.toString(), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
            cell.isRepairDay -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .drawBehind {
                            drawCircle(
                                color = accent,
                                style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))),
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(cell.dayOfMonth.toString(), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            else -> Text(
                text = cell.dayOfMonth.toString(),
                color = if (cell.isFuture || cell.isBeforeEpoch) DotColor else TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
