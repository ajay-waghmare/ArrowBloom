package com.aweagle.arrowbloom.ui.overlays

import android.content.Context
import android.content.res.Configuration
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.Outcome
import com.aweagle.arrowbloom.ui.design.CelebrationBackground
import com.aweagle.arrowbloom.ui.design.ChestIcon
import com.aweagle.arrowbloom.ui.design.GardenTheme
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.MiniFlower
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.TextAction
import com.aweagle.arrowbloom.ui.design.WhitePill
import com.aweagle.arrowbloom.ui.design.WordArt
import com.aweagle.arrowbloom.ui.design.theme
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.shareText
import com.aweagle.arrowbloom.ui.theme.Leaf
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.PetalGold
import com.aweagle.arrowbloom.ui.theme.Stem
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import java.util.Locale

private val BED_FLOWER_PINKS = listOf(
    Color(0xFFFF8FB1),
    Color(0xFFFF6E9D),
    Color(0xFFFFB3CA),
)
private val ChestBrown = Color(0xFF8A5A00)

@Composable
fun GardenCompleteOverlay(
    outcome: Outcome,
    gc: GardenCompleteUi,
    vm: GameViewModel,
    interactive: Boolean = true,
) {
    val theme = LocalGardenTheme.current
    val wc = LocalWindowClass.current
    val twoColWide = wc.width == WidthClass.EXPANDED && wc.landscape
    val context = LocalContext.current
    val shownAtMs = remember(outcome.level, gc.gardenIndex) { SystemClock.elapsedRealtime() }
    fun elapsedMs(): Long = (SystemClock.elapsedRealtime() - shownAtMs).coerceAtLeast(0L)

    SetLightStatusBar(lightIcons = false)

    if (interactive) {
        BackHandler {
            vm.logCelebrationAction("next", elapsedMs())
            vm.nextLevel()
        }
    }

    val gardenTitle = stringResource(gc.gardenNameRes)
    val nextTheme = remember(gc.nextGardenIndex) {
        gc.nextGardenIndex?.let { Palettes.forGarden(it).theme() } ?: theme
    }
    val nextGardenTitle = gc.nextGardenNameRes?.let { stringResource(it) } ?: gardenTitle

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val center = DpOffset(maxWidth / 2f, (maxHeight * 0.423f).coerceAtMost(330.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to theme.celebrationTop,
                        0.40f to theme.accent,
                        1f to theme.celebrationDeep,
                    ),
                ),
        ) {
            CelebrationBackground(
                modifier = Modifier.fillMaxSize(),
                center = center,
                theme = theme,
            )
        }

        if (twoColWide) {
            Row(
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(40.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GardenHeaderAndBed(
                        outcome = outcome,
                        gc = gc,
                        gardenTitle = gardenTitle,
                        theme = theme,
                        maxBedWidth = 420.dp,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GardenNextAndActions(
                        gc = gc,
                        nextTheme = nextTheme,
                        nextGardenTitle = nextGardenTitle,
                        vm = vm,
                        context = context,
                        interactive = interactive,
                        elapsedMs = ::elapsedMs,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal))
                    .verticalScroll(rememberScrollState())
                    .padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val maxW = min(452.dp, this@BoxWithConstraints.maxWidth)
                GardenHeaderAndBed(
                    outcome = outcome,
                    gc = gc,
                    gardenTitle = gardenTitle,
                    theme = theme,
                    maxBedWidth = maxW,
                )
                Spacer(Modifier.height(12.dp))
                GardenNextAndActions(
                    gc = gc,
                    nextTheme = nextTheme,
                    nextGardenTitle = nextGardenTitle,
                    vm = vm,
                    context = context,
                    interactive = interactive,
                    elapsedMs = ::elapsedMs,
                )
            }
        }
    }
}

@Composable
private fun GardenHeaderAndBed(
    outcome: Outcome,
    gc: GardenCompleteUi,
    gardenTitle: String,
    theme: GardenTheme,
    maxBedWidth: Dp,
) {
    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF081C5C).copy(alpha = 0.20f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiniFlower(size = 16.dp, petal = Color.White, core = PetalGold)
        Text(
            text = stringResource(R.string.garden_label, gc.gardenIndex + 1, gardenTitle),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            style = TextStyle(shadow = CelebrationTextShadow),
        )
    }

    Spacer(Modifier.height(6.dp))

    if (outcome.praiseText.isNotEmpty()) {
        WordArt(
            text = outcome.praiseText,
            maxSize = 52.dp,
            announce = true,
        )
    }

    Spacer(Modifier.height(6.dp))

    Text(
        text = stringResource(R.string.garden_complete_line, gc.totalLevels, gc.totalLevels, gc.stars, gc.maxStars),
        color = Color.White,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        style = TextStyle(shadow = CelebrationTextShadow),
    )

    Spacer(Modifier.height(14.dp))

    val bedShape = RoundedCornerShape(24.dp)
    Surface(
        shape = bedShape,
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 40.dp,
                shape = bedShape,
                ambientColor = Color(0xFF081C3C).copy(alpha = 0.40f),
                spotColor = Color(0xFF081C3C).copy(alpha = 0.40f),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(theme.tintTop)
                .padding(vertical = 8.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            val maxCell = min(46.dp, (maxBedWidth - 60.dp) / 5f)
            val bedW = maxCell * 5
            val bedH = maxCell * 4
            Canvas(modifier = Modifier.size(width = bedW, height = bedH)) {
                val cellW = size.width / 5f
                val cellH = size.height / 4f
                val baseFlowerRadius = 14.dp.toPx()
                val stemStroke = 3.4.dp.toPx()
                for (idx in 0 until 20) {
                    val stars = gc.flowerStars.getOrElse(idx) { 0 }.coerceIn(0, 5)
                    val col = idx % 5
                    val row = idx / 5
                    val cx = (col + 0.5f) * cellW
                    val cy = (row + 0.44f) * cellH
                    val stemBottom = cy + cellH * 0.44f
                    drawLine(
                        color = Stem,
                        start = Offset(cx, cy),
                        end = Offset(cx, stemBottom),
                        strokeWidth = stemStroke,
                        cap = StrokeCap.Round,
                    )
                    val leafPath = Path().apply {
                        val midY = (cy + stemBottom) * 0.52f
                        val leafDir = if (idx % 2 == 0) 1f else -1f
                        moveTo(cx, midY)
                        quadraticBezierTo(cx + leafDir * cellW * 0.24f, midY - cellH * 0.14f, cx + leafDir * cellW * 0.28f, midY - cellH * 0.02f)
                        quadraticBezierTo(cx + leafDir * cellW * 0.12f, midY + cellH * 0.08f, cx, midY)
                        close()
                    }
                    drawPath(leafPath, color = Leaf)

                    val flowerScale = if (stars == 0) 0.45f else (0.6f + 0.08f * stars)
                    val radius = baseFlowerRadius * flowerScale
                    val petalColor = BED_FLOWER_PINKS[idx % BED_FLOWER_PINKS.size]
                    drawBedFlower(cx, cy, radius, petalColor, PetalGold, (idx * 17f) % 72f)
                }
            }
        }
    }
}

@Composable
private fun GardenNextAndActions(
    gc: GardenCompleteUi,
    nextTheme: GardenTheme,
    nextGardenTitle: String,
    vm: GameViewModel,
    context: Context,
    interactive: Boolean,
    elapsedMs: () -> Long,
) {
    if (gc.claimedChests.isNotEmpty() && gc.highestChestOpened != null) {
        val chestShape = RoundedCornerShape(22.dp)
        Surface(
            shape = chestShape,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = chestShape,
                    ambientColor = Color(0xFF081C3C).copy(alpha = 0.25f),
                    spotColor = Color(0xFF081C3C).copy(alpha = 0.25f),
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, top = 6.dp, end = 14.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChestIcon(size = 42.dp, open = true)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.chest_opened, gc.highestChestOpened),
                        color = ChestBrown,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.reward_coins_hints, gc.totalClaimedCoins, gc.totalClaimedHints),
                        color = ChestBrown,
                        fontFamily = NunitoBlack,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    val nextShape = RoundedCornerShape(22.dp)
    Surface(
        shape = nextShape,
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                nextTheme.tintTop,
                                nextTheme.petals.firstOrNull()?.copy(alpha = 0.35f) ?: nextTheme.tintBottom,
                            ),
                        ),
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.align(Alignment.TopEnd),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MiniFlower(
                        size = 18.dp,
                        petal = nextTheme.petals.getOrElse(1) { PetalGold }.copy(alpha = 0.55f),
                        core = PetalGold,
                    )
                    MiniFlower(
                        size = 24.dp,
                        petal = nextTheme.petals.firstOrNull()?.copy(alpha = 0.65f) ?: nextTheme.accent.copy(alpha = 0.45f),
                        core = PetalGold,
                    )
                }
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Text(
                        text = stringResource(R.string.next_garden),
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (gc.isEndlessNext) stringResource(R.string.garden_infinite) else nextGardenTitle,
                        color = nextTheme.accent,
                        fontFamily = NunitoBlack,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                    )
                }
            }
            Text(
                text = if (gc.isEndlessNext || gc.nextGardenFirstLevel == null || gc.nextGardenLastLevel == null) {
                    stringResource(R.string.garden_endless_next)
                } else {
                    stringResource(R.string.next_garden_line, gc.nextGardenFirstLevel, gc.nextGardenLastLevel)
                },
                color = TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }

    Spacer(Modifier.height(16.dp))

    val enterLabel = if (gc.isEndlessNext) {
        stringResource(R.string.next_level)
    } else {
        stringResource(R.string.enter_garden, nextGardenTitle)
    }
    CompositionLocalProvider(LocalGardenTheme provides nextTheme) {
        WhitePill(
            text = enterLabel,
            leading = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            enabled = interactive,
            onClick = {
                vm.logCelebrationAction("next", elapsedMs())
                vm.feedback.tap()
                vm.nextLevel()
            },
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }

    Spacer(Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextAction(
            text = stringResource(R.string.share),
            leading = Icons.Filled.Share,
            enabled = interactive,
            onClick = {
                vm.logCelebrationAction("share", elapsedMs())
                vm.onShared()
                val englishGarden = englishString(context, gc.gardenNameRes)
                shareText(
                    context,
                    "\uD83C\uDF38 I filled the $englishGarden garden in Arrow Bloom!\n${BuildConfig.STORE_URL}",
                )
            },
        )
        TextAction(
            text = stringResource(R.string.nav_home),
            leading = Icons.Filled.Home,
            enabled = interactive,
            onClick = {
                vm.logCelebrationAction("home", elapsedMs())
                vm.feedback.tap()
                vm.goHome()
            },
        )
    }
}

private fun DrawScope.drawBedFlower(
    cx: Float,
    cy: Float,
    radius: Float,
    petalColor: Color,
    coreColor: Color,
    rotDeg: Float,
) {
    rotate(rotDeg, pivot = Offset(cx, cy)) {
        val rx = radius * 0.38f
        val ry = radius * 0.56f
        repeat(5) { i ->
            rotate(i * 72f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = petalColor,
                    topLeft = Offset(cx - rx, cy - radius * 0.45f - ry),
                    size = Size(rx * 2f, ry * 2f),
                )
            }
        }
        drawCircle(color = coreColor, radius = radius * 0.30f, center = Offset(cx, cy))
    }
}

private fun englishString(context: Context, resId: Int): String = try {
    val cfg = Configuration(context.resources.configuration).apply { setLocale(Locale.ENGLISH) }
    context.createConfigurationContext(cfg).getString(resId)
} catch (_: Throwable) {
    context.getString(resId)
}
