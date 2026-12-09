package com.aweagle.arrowbloom.ui.hubs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.aweagle.arrowbloom.cosmetics.ArrowStyle
import com.aweagle.arrowbloom.cosmetics.ArrowStyles
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.ArrowState
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GridPos
import com.aweagle.arrowbloom.monetize.StorePack
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.components.ArrowCanvas
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.CapsulePill
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.GoldCoinGlyph
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.SoftPill
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.theme.GoldText
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.SurfaceBorder
import com.aweagle.arrowbloom.ui.theme.SurfaceSoft
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import java.text.NumberFormat

private val SHOP_PREVIEW_BOARD = Board(
    rows = 3,
    cols = 6,
    arrows = mapOf(
        1 to Arrow(1, GridPos(0, 2), Direction.LEFT, listOf(GridPos(0, 4), GridPos(0, 3), GridPos(0, 2)), state = ArrowState.ESCAPED),
        2 to Arrow(2, GridPos(1, 3), Direction.RIGHT, listOf(GridPos(2, 1), GridPos(1, 1), GridPos(1, 2), GridPos(1, 3))),
        3 to Arrow(3, GridPos(2, 5), Direction.DOWN, listOf(GridPos(0, 5), GridPos(1, 5), GridPos(2, 5))),
        4 to Arrow(4, GridPos(2, 2), Direction.UP, listOf(GridPos(2, 3), GridPos(2, 2))),
    ),
)

/**
 * Shop hub (S6 §3.4, F8): live 6x3 style preview, carousel without accidental purchases, honest
 * ad coins link, Play-loaded IAP support rows, and Restore purchases.
 */
@Composable
fun ShopScreen(
    state: GameUiState,
    vm: GameViewModel,
    scrollState: ScrollState = rememberScrollState(),
) {
    val res = LocalContext.current.resources
    val theme = LocalGardenTheme.current
    var previewStyle by remember(state.selectedStyleId) { mutableStateOf(state.arrowStyle) }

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
                text = stringResource(R.string.shop_title),
                color = Ink,
                fontFamily = NunitoBlack,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                modifier = Modifier.weight(1f),
            )
            CapsulePill(
                icon = { GoldCoinGlyph(size = 18.dp) },
                text = coinsFmt,
                onClick = null,
                modifier = Modifier.clearAndSetSemantics { contentDescription = coinsA11y },
            )
        }

        Text(
            text = stringResource(R.string.shop_styles).uppercase(),
            color = theme.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.08.sp,
        )

        // Preview card
        val owned = previewStyle.id in state.unlockedStyles
        val inUse = previewStyle.id == state.selectedStyleId
        val canAfford = state.coins >= previewStyle.coinCost

        BloomCard(padding = 12.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(146.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(previewStyle.tipTint.copy(alpha = 0.14f), Color.White)))
                    // Room for the hint glow's rings on the bottom row (cut off at 126/8 dp; Claude, 9 Dec 2026).
                    .padding(horizontal = 12.dp, vertical = 16.dp),
            ) {
                ArrowCanvas(
                    board = SHOP_PREVIEW_BOARD,
                    palette = state.palette,
                    arrowStyle = previewStyle,
                    escapeEvent = null,
                    blockedEvent = null,
                    hintArrowId = 3,
                    showGrid = false,
                    contentDescription = "",
                    onArrowTapped = {},
                    interactive = false,
                    showZoomPill = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(previewStyle.nameRes),
                        color = Ink,
                        fontFamily = NunitoBlack,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                    )
                    Text(
                        text = stringResource(R.string.shop_preview_line),
                        color = TextSecondary,
                        fontSize = 13.sp,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    val btnEnabled = when {
                        inUse -> false
                        owned -> true
                        else -> canAfford
                    }
                    Button(
                        onClick = { vm.selectOrUnlockStyle(previewStyle) },
                        enabled = btnEnabled,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = previewStyle.tipTint,
                            contentColor = Color.White,
                            disabledContainerColor = SurfaceSoft,
                            disabledContentColor = TextSecondary,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.widthIn(min = 118.dp, max = 146.dp).heightIn(min = 48.dp),
                    ) {
                        if (!owned) {
                            GoldCoinGlyph(size = 16.dp)
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = when {
                                inUse -> stringResource(R.string.shop_in_use)
                                owned -> stringResource(R.string.shop_use)
                                else -> NumberFormat.getIntegerInstance().format(previewStyle.coinCost)
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!owned && !canAfford) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.shop_need_more, previewStyle.coinCost - state.coins),
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }

        // Style carousel. A plain scrolling Row, not a LazyRow: the cards share one height through
        // IntrinsicSize.Max, and a lazy list cannot answer intrinsic measurements (it crashed the
        // Shop on open in ec695b6; Claude, 9 Dec 2026). Six styles, so nothing is lost by not being lazy.
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Max)
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ArrowStyles.ALL.forEach { st ->
                val isPreviewed = st.id == previewStyle.id
                val stOwned = st.id in state.unlockedStyles
                val stInUse = st.id == state.selectedStyleId
                val meadowGreen = Palettes.MEADOW.accent
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = if (isPreviewed) BorderStroke(3.dp, st.tipTint) else BorderStroke(1.dp, SurfaceBorder),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .width(104.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            vm.feedback.tap()
                            previewStyle = st
                            vm.onShopPreview(st)
                        },
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StyleArrowSwatch(st)
                        Text(
                            text = stringResource(st.nameRes),
                            color = Ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = when {
                                stInUse -> stringResource(R.string.shop_in_use)
                                stOwned -> stringResource(R.string.shop_use)
                                else -> NumberFormat.getIntegerInstance().format(st.coinCost)
                            },
                            color = if (stOwned) meadowGreen else GoldText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        if (state.reveal.adOffers && BuildConfig.ADS_ENABLED) {
            SoftPill(
                text = stringResource(R.string.shop_free_coins_row, Economy.COINS_AD_TOP_UP),
                leading = Icons.Filled.PlayCircle,
                enabled = !state.adBusy,
                onClick = { vm.watchAdForCoins() },
            )
        }

        if (state.billingAvailable) {
            Text(
                text = stringResource(R.string.shop_support).uppercase(),
                color = theme.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.08.sp,
            )
            BloomCard(padding = 12.dp) {
                if (state.adsRemoved) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.shop_ads_removed),
                            color = Palettes.MEADOW.accent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else if (state.removeAdsPrice != null) {
                    SupportRow(
                        title = stringResource(R.string.shop_remove_ads),
                        subtitle = null,
                        price = state.removeAdsPrice,
                        onClick = { vm.purchaseRemoveAds() },
                    )
                }

                state.storePacks.forEach { pack ->
                    SupportRow(
                        title = stringResource(packTitleRes(pack)),
                        subtitle = stringResource(R.string.pack_contents, pack.hints, pack.coins),
                        price = pack.priceLabel,
                        onClick = { vm.purchasePack(pack) },
                    )
                }
            }
        }

        // Nothing to restore in a build without Play Billing (the offline 1.0.x builds); hide the link there.
        if (BuildConfig.BILLING_ENABLED) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                GhostButton(
                    text = stringResource(R.string.shop_restore),
                    underlined = true,
                    onClick = { vm.restorePurchases() },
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
private fun StyleArrowSwatch(style: ArrowStyle) {
    Canvas(Modifier.size(34.dp)) {
        val stem = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.80f)
            lineTo(size.width * 0.22f, size.height * 0.34f)
            lineTo(size.width * 0.62f, size.height * 0.34f)
        }
        drawPath(stem, style.strokeColor, style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Butt, join = StrokeJoin.Miter))
        val head = Path().apply {
            moveTo(size.width * 0.86f, size.height * 0.34f)
            lineTo(size.width * 0.56f, size.height * 0.14f)
            lineTo(size.width * 0.56f, size.height * 0.54f)
            close()
        }
        drawPath(head, style.tipTint)
    }
}

@Composable
private fun SupportRow(
    title: String,
    subtitle: String?,
    price: String,
    onClick: () -> Unit,
) {
    val accent = LocalGardenTheme.current.accent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(subtitle, color = TextSecondary, fontSize = 13.sp)
            }
        }
        Text(
            text = price,
            color = accent,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

private fun packTitleRes(pack: StorePack): Int = when (pack.id) {
    "hint_pack_small" -> R.string.pack_hint_small
    "hint_pack_large" -> R.string.pack_hint_large
    else -> R.string.pack_garden_starter
}
