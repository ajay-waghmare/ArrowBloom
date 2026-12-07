package com.aweagle.arrowbloom.ui.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.design.SoftPill
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.TextSecondary

@Composable
fun HintOfferSheet(
    state: GameUiState,
    vm: GameViewModel,
) {
    val accent = LocalGardenTheme.current.accent
    BackHandler { vm.dismissHintOfferDialog() }

    val isExpanded = LocalWindowClass.current.width == WidthClass.EXPANDED
    val sheetShape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink.copy(alpha = 0.50f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { vm.dismissHintOfferDialog() },
            ),
        contentAlignment = if (isExpanded) Alignment.Center else Alignment.BottomCenter,
    ) {
        Surface(
            shape = sheetShape,
            color = Color.White,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .then(
                    if (isExpanded) Modifier.padding(24.dp)
                    else Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                )
                .shadow(
                    elevation = 24.dp,
                    shape = sheetShape,
                    ambientColor = Ink.copy(alpha = 0.24f),
                    spotColor = Ink.copy(alpha = 0.24f),
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.need_hints_title),
                    color = Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.need_hints_body),
                    color = TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (state.reveal.adOffers && BuildConfig.ADS_ENABLED) {
                        PrimaryPill(
                            text = if (state.adBusy) {
                                stringResource(R.string.ad_loading_wait)
                            } else {
                                stringResource(R.string.watch_ad_hints)
                            },
                            leading = Icons.Filled.PlayCircle,
                            enabled = !state.adBusy,
                            onClick = { vm.watchAdForHints() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp),
                        )
                    }
                    SoftPill(
                        text = stringResource(R.string.buy_hint_coins, Economy.HINT_COIN_COST),
                        enabled = !state.adBusy && state.coins >= Economy.HINT_COIN_COST,
                        onClick = { vm.buyHintWithCoins() },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                GhostButton(
                    text = stringResource(R.string.not_now),
                    onClick = { vm.dismissHintOfferDialog() },
                )
            }
        }
    }
}
