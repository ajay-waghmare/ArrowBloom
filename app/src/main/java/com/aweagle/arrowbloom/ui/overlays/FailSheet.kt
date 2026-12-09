package com.aweagle.arrowbloom.ui.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.GoldCoinGlyph
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.ProgressRing
import com.aweagle.arrowbloom.ui.design.SoftPill
import com.aweagle.arrowbloom.ui.design.WordArt
import com.aweagle.arrowbloom.ui.design.bloomSpring
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.theme.HeartRed
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.TextSecondary

private val PinkWordArtFill = Brush.verticalGradient(
    0f to Color(0xFFFFD0DE),
    1f to Color(0xFFE0457B),
)

@Composable
fun FailSheetOverlay(
    state: GameUiState,
    vm: GameViewModel,
) {
    val accent = LocalGardenTheme.current.accent
    val reduceMotion = LocalComfort.current.reduceMotion

    val cleared = (state.totalArrows - state.remainingArrows).coerceAtLeast(0)
    val total = state.totalArrows.coerceAtLeast(1)

    val appear = remember { Animatable(0f) }
    val springSpec = bloomSpring<Float>()
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            appear.snapTo(0f)
            appear.animateTo(1f, tween(150))
        } else {
            appear.snapTo(0f)
            appear.animateTo(1f, springSpec)
        }
    }

    BackHandler {
        vm.logFailSheetAction("home", cleared, total)
        vm.goHome()
    }

    val sheetShape = RoundedCornerShape(32.dp)
    val showReviveRow = FailSheetRules.shouldShowReviveRow(state.revivesUsed, state.maxRevives)
    val showAdButton = FailSheetRules.shouldShowAdRevive(
        adOffers = state.reveal.adOffers,
        adsEnabled = BuildConfig.ADS_ENABLED,
        revivesUsed = state.revivesUsed,
        maxRevives = state.maxRevives,
    )
    val canAffordCoins = FailSheetRules.canAffordCoinRevive(state.coins)

    val isExpanded = LocalWindowClass.current.width == WidthClass.EXPANDED
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink.copy(alpha = 0.50f * appear.value.coerceIn(0f, 1f)))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        contentAlignment = if (isExpanded) Alignment.Center else Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .then(if (isExpanded) Modifier.padding(24.dp) else Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 24.dp))
                .verticalScroll(rememberScrollState())
                .padding(top = 34.dp)
                .graphicsLayer {
                    alpha = appear.value.coerceIn(0f, 1f)
                    if (!reduceMotion && !isExpanded) {
                        translationY = 64.dp.toPx() * (1f - appear.value)
                    }
                },
            contentAlignment = Alignment.TopCenter,
        ) {
            Surface(
                shape = sheetShape,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 24.dp,
                        shape = sheetShape,
                        ambientColor = Ink.copy(alpha = 0.24f),
                        spotColor = Ink.copy(alpha = 0.24f),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, top = 26.dp, end = 20.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ProgressRing(
                        fraction = cleared.toFloat() / total.toFloat(),
                        size = 112.dp,
                        label = "$cleared/$total",
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.fail_cleared_of, cleared, total),
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    if (showReviveRow) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.fail_keep_progress),
                            color = TextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (showAdButton) {
                                Button(
                                    onClick = {
                                        vm.logFailSheetAction("revive_ad", cleared, total)
                                        vm.reviveWithAd()
                                    },
                                    enabled = !state.adBusy,
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent,
                                        contentColor = Color.White,
                                        disabledContainerColor = accent,
                                        disabledContentColor = Color.White,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 56.dp)
                                        .alpha(if (state.adBusy) 0.45f else 1f),
                                ) {
                                    Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (state.adBusy) {
                                            stringResource(R.string.ad_loading_wait)
                                        } else {
                                            stringResource(R.string.revive_ad_short)
                                        },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!state.adBusy) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                            }

                            val coinEnabled = !state.adBusy && canAffordCoins
                            val coinLabel = if (canAffordCoins) {
                                stringResource(R.string.revive_coins_short, Economy.REVIVE_COIN_COST)
                            } else {
                                stringResource(R.string.revive_need_coins, Economy.REVIVE_COIN_COST)
                            }
                            OutlinedButton(
                                onClick = {
                                    vm.logFailSheetAction("revive_coins", cleared, total)
                                    vm.reviveWithCoins()
                                },
                                enabled = coinEnabled,
                                shape = RoundedCornerShape(28.dp),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (coinEnabled) accent else TextSecondary.copy(alpha = 0.25f),
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (coinEnabled) accent.copy(alpha = 0.08f) else Color.White,
                                    contentColor = if (coinEnabled) Ink else TextSecondary,
                                    disabledContainerColor = Ink.copy(alpha = 0.05f),
                                    disabledContentColor = TextSecondary,
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .alpha(if (coinEnabled) 1f else 0.7f),
                            ) {
                                GoldCoinGlyph(size = 17.dp)
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = coinLabel,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    SoftPill(
                        text = stringResource(R.string.fail_retry),
                        onClick = {
                            vm.logFailSheetAction("retry", cleared, total)
                            vm.restart()
                        },
                    )
                    Spacer(Modifier.height(4.dp))
                    GhostButton(
                        text = stringResource(R.string.nav_home),
                        onClick = {
                            vm.logFailSheetAction("home", cleared, total)
                            vm.feedback.tap()
                            vm.goHome()
                        },
                    )
                    if (showReviveRow) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.revives_left, (state.maxRevives - state.revivesUsed).coerceAtLeast(0)),
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            WordArt(
                text = state.failPraise?.takeIf { it.isNotEmpty() } ?: "So close!",
                maxSize = 50.dp,
                fill = PinkWordArtFill,
                announce = true,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-34).dp),
            )
        }
    }
}
