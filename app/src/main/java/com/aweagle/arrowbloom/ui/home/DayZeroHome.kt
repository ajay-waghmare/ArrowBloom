package com.aweagle.arrowbloom.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.Gardens
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.components.ArrowCanvas
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.MiniFlower
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.PetalSprinkle
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.design.WordArt
import com.aweagle.arrowbloom.ui.design.bloomTouchTarget
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.pressable
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import java.text.NumberFormat

/**
 * First-open Home (S4 §3.1 & §3.2): the live hero board sits front and center with zero clutter.
 */
@Composable
fun DayZeroHome(state: GameUiState, vm: GameViewModel) {
    val theme = LocalGardenTheme.current
    val reduceMotion = LocalComfort.current.reduceMotion
    val wc = LocalWindowClass.current
    val isExpanded = wc.width == WidthClass.EXPANDED
    val hero = state.hero
    val formattedLevels = remember { NumberFormat.getIntegerInstance().format(Gardens.CAMPAIGN_LEVELS) }
    val playLevel1Label = stringResource(R.string.play_level, 1)

    // Snapshot outgoing cleared board for smooth 600 ms crossfade back to HERO_BOARD.
    var prevClearedBoard by remember { mutableStateOf<Board?>(null) }
    LaunchedEffect(hero.board) {
        if (hero.board.isCompleted) {
            prevClearedBoard = hero.board
        }
    }

    // Settings sits at the top; the rest is one group centred in the space left, so a tall phone has no
    // empty bottom third (seen on a 1080x2400 emulator; Claude, 9 Dec 2026). Short screens still scroll.
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .gardenScreenGround(theme)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter,
    ) {
        val screenHeight = maxHeight
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .heightIn(min = screenHeight)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .bloomTouchTarget()
                    .pressable { vm.feedback.tap(); vm.openSettings() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.settings),
                    tint = theme.accent,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(4.dp))
        MiniFlower(size = 40.dp)
        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.brand_arrow),
                color = Ink,
                fontFamily = NunitoBlack,
                fontWeight = FontWeight.Black,
                fontSize = 44.sp,
                lineHeight = 44.sp,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.brand_bloom),
                color = theme.accent,
                fontFamily = NunitoBlack,
                fontWeight = FontWeight.Black,
                fontSize = 44.sp,
                lineHeight = 44.sp,
            )
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.tagline),
            color = TextSecondary,
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(20.dp))

        BloomCard(
            padding = 0.dp,
            modifier = Modifier.semantics {
                customActions = listOf(
                    CustomAccessibilityAction(playLevel1Label) {
                        vm.feedback.tap()
                        vm.playOrContinue()
                        true
                    },
                )
            },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, top = 12.dp, end = 10.dp, bottom = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Room round the 3-row board for the hint glow and its two rings: at 166 dp with 8 dp
                    // padding the rings were cut off by the rounded clip (Claude, 9 Dec 2026).
                    val boardHeight = if (isExpanded) 228.dp else 188.dp
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(boardHeight)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.verticalGradient(listOf(theme.tintTop, Color.White)))
                            .padding(horizontal = 12.dp, vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Crossfade(
                            targetState = hero.boardSeq,
                            animationSpec = tween(if (reduceMotion) 0 else 600),
                            label = "heroResetFade",
                        ) { seq ->
                            val active = seq == hero.boardSeq
                            val shownBoard = if (active) hero.board else (prevClearedBoard ?: hero.board)
                            ArrowCanvas(
                                board = shownBoard,
                                palette = Palettes.MEADOW,
                                escapeEvent = if (active) hero.escapeEvent else null,
                                blockedEvent = if (active) hero.blockedEvent else null,
                                hintArrowId = if (active) hero.hintArrowId else null,
                                showGrid = false,
                                contentDescription = stringResource(
                                    R.string.a11y_board,
                                    shownBoard.rows,
                                    shownBoard.cols,
                                    shownBoard.activeArrows.size,
                                ),
                                onArrowTapped = { id -> if (active) vm.onHeroTap(id) },
                                onArrowPressed = { id -> if (active) vm.onHeroPressed(id) },
                                tapMarker = if (active) hero.tapMarker else null,
                                interactive = active,
                                showZoomPill = false,
                                boardSeq = seq,
                                maxCellDp = if (isExpanded) 60.dp else 42.dp,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (hero.blockedCaption) {
                        Text(
                            text = stringResource(R.string.hero_caption_blocked),
                            color = Ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.hero_caption_title),
                            color = Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.hero_caption_body),
                            color = TextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = hero.praise != null,
                    enter = fadeIn(tween(if (reduceMotion) 0 else 150)),
                    exit = fadeOut(tween(if (reduceMotion) 0 else 220)),
                ) {
                    val praise = hero.praise
                    if (praise != null) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(166.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            PetalSprinkle(
                                trigger = praise.seq,
                                modifier = Modifier.matchParentSize(),
                            )
                            WordArt(
                                text = praise.text,
                                maxSize = 46.dp,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        PrimaryPill(
            text = playLevel1Label,
            leading = Icons.Filled.PlayArrow,
            onClick = {
                vm.feedback.tap()
                vm.playOrContinue()
            },
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.home_day0_footer, formattedLevels),
            color = TextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
        }

        Spacer(Modifier.height(28.dp))
    }
    }
}
