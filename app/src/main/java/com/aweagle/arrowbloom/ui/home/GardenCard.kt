package com.aweagle.arrowbloom.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.Screen
import com.aweagle.arrowbloom.ui.board.BoardPreview
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.BloomProgressBar
import com.aweagle.arrowbloom.ui.design.ChestIcon
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.design.ProgressRing
import com.aweagle.arrowbloom.ui.design.mix
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.TextSecondary

/**
 * Returning Home garden hero card (S4 §3.5 item 2): chapter title, progress ring, mini board
 * snapshot of the next level/run, next chest progress bar, and the main Play CTA.
 */
@Composable
fun GardenCard(state: GameUiState, vm: GameViewModel) {
    val theme = LocalGardenTheme.current
    val accent = theme.accent
    val isEndless = state.gardenSize <= 0

    val claimedInGarden = state.claimedChests
        .mapNotNull { key ->
            val parts = key.split(':')
            if (parts.size == 2 && parts[0].toIntOrNull() == state.gardenIndex) parts[1].toIntOrNull() else null
        }
        .toSet()
    val chestProgress = nextChestTarget(state.gardenStars, claimedInGarden, isEndless)

    BloomCard(padding = 0.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val narrowRingBelow = maxWidth < 245.dp
                val gardenLabel = if (isEndless) {
                    stringResource(R.string.garden_endless_label)
                } else {
                    stringResource(
                        R.string.garden_label,
                        state.gardenIndex + 1,
                        stringResource(state.gardenNameRes),
                    )
                }.uppercase()
                val ringDesc = stringResource(R.string.a11y_garden_stars, state.gardenStars, state.gardenMaxStars)
                val ringFrac = if (state.gardenMaxStars > 0) state.gardenStars.toFloat() / state.gardenMaxStars else 0f

                if (narrowRingBelow) {
                    Column(Modifier.fillMaxWidth()) {
                        GardenTextLines(
                            gardenLabel = gardenLabel,
                            accent = accent,
                            currentLevel = state.currentLevel,
                            isEndless = isEndless,
                            gardenPosition = state.gardenPosition,
                            gardenSize = state.gardenSize,
                        )
                        if (!isEndless) {
                            Spacer(Modifier.height(10.dp))
                            ProgressRing(
                                fraction = ringFrac,
                                size = 78.dp,
                                label = "${state.gardenStars}★",
                                modifier = Modifier.clearAndSetSemantics { contentDescription = ringDesc },
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            GardenTextLines(
                                gardenLabel = gardenLabel,
                                accent = accent,
                                currentLevel = state.currentLevel,
                                isEndless = isEndless,
                                gardenPosition = state.gardenPosition,
                                gardenSize = state.gardenSize,
                            )
                        }
                        if (!isEndless) {
                            Spacer(Modifier.width(12.dp))
                            ProgressRing(
                                fraction = ringFrac,
                                size = 78.dp,
                                label = "${state.gardenStars}★",
                                modifier = Modifier.clearAndSetSemantics { contentDescription = ringDesc },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            val wc = LocalWindowClass.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (wc.width == WidthClass.EXPANDED) 148.dp else 118.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(mix(theme.tintTop, 0.55f), Color.White)))
                    .clearAndSetSemantics {}
                    .pressable {
                        vm.feedback.tap()
                        vm.playOrContinue()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                val preview = state.nextBoardPreview
                if (preview != null) {
                    BoardPreview(
                        board = preview,
                        palette = state.palette,
                        arrowStyle = state.arrowStyle,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            if (chestProgress != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (chestProgress.ready) {
                                Modifier.pressable { vm.selectTab(Screen.GARDENS) }
                            } else {
                                Modifier
                            },
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ChestIcon(size = 26.dp, open = chestProgress.ready)
                    BloomProgressBar(
                        fraction = chestProgress.fraction,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (chestProgress.ready) {
                            stringResource(R.string.chest_ready)
                        } else {
                            stringResource(R.string.chest_to_go, (chestProgress.target - state.gardenStars).coerceAtLeast(1))
                        },
                        color = if (chestProgress.ready) accent else Ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    // The row opens Gardens when the chest is ready; the chevron says so (it looked like a
                    // label next to the Lucky Chest card; Claude, 9 Dec 2026). Decorative: the row has the text.
                    if (chestProgress.ready) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(14.dp))
            }

            val resumingLevel = state.hasSavedRun && state.savedRunMode == RunMode.LEVEL
            val ctaText = if (resumingLevel) {
                stringResource(R.string.continue_level, state.savedRunLevel)
            } else {
                stringResource(R.string.play_level, state.currentLevel)
            }
            PrimaryPill(
                text = ctaText,
                leading = Icons.Filled.PlayArrow,
                onClick = {
                    vm.feedback.tap()
                    vm.playOrContinue()
                },
            )
        }
    }
}

@Composable
private fun GardenTextLines(
    gardenLabel: String,
    accent: Color,
    currentLevel: Int,
    isEndless: Boolean,
    gardenPosition: Int,
    gardenSize: Int,
) {
    Text(
        text = gardenLabel,
        color = accent,
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.08.sp,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.level_n, currentLevel),
        color = Ink,
        fontFamily = NunitoBlack,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        lineHeight = 32.sp,
    )
    if (!isEndless) {
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.garden_position, gardenPosition, gardenSize),
            color = TextSecondary,
            fontSize = 14.sp,
        )
    }
}
