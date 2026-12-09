package com.aweagle.arrowbloom.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.ui.PraiseUi
import com.aweagle.arrowbloom.ui.design.LocalComfort
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.PetalSprinkle
import com.aweagle.arrowbloom.ui.design.WordArt
import com.aweagle.arrowbloom.ui.design.bloomSpring
import com.aweagle.arrowbloom.ui.home.CoachUi
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun CoachZone(
    coach: CoachUi?,
    modifier: Modifier = Modifier,
) {
    val accent = LocalGardenTheme.current.accent
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = coach != null,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(200)),
        ) {
            if (coach != null) {
                Surface(
                    shape = shape,
                    color = Color.White,
                    border = BorderStroke(2.dp, accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 20.dp,
                            shape = shape,
                            ambientColor = accent.copy(alpha = 0.16f),
                            spotColor = accent.copy(alpha = 0.16f),
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(26.dp),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(coach.title),
                                color = Ink,
                                fontSize = 16.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(coach.body),
                                color = TextSecondary,
                                fontSize = 15.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PraiseZone(
    praise: PraiseUi?,
    zoneHeight: Dp,
    wordMaxSize: Dp,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalComfort.current.reduceMotion
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(zoneHeight)
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center,
    ) {
        if (GameZonesRules.isPraiseVisible(praise) && praise != null) {
            key(praise.seq) {
                val scaleAnim = remember { Animatable(if (reduceMotion) 1f else 0.6f) }
                val alphaAnim = remember { Animatable(0f) }
                val enterSpec = bloomSpring<Float>()

                LaunchedEffect(praise.seq, reduceMotion) {
                    if (reduceMotion) {
                        scaleAnim.snapTo(1f)
                        alphaAnim.animateTo(1f, tween(150))
                        delay(1100L)
                        alphaAnim.animateTo(0f, tween(150))
                    } else {
                        alphaAnim.snapTo(1f)
                        scaleAnim.animateTo(1f, enterSpec)
                        delay(1100L)
                        alphaAnim.animateTo(0f, tween(250))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth().height(zoneHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    PetalSprinkle(
                        trigger = praise.seq,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier.graphicsLayer {
                            rotationZ = -4f
                            scaleX = scaleAnim.value
                            scaleY = scaleAnim.value
                            alpha = alphaAnim.value
                        },
                    ) {
                        WordArt(
                            text = praise.text,
                            maxSize = wordMaxSize,
                            announce = false,
                            animateOnEnter = false,
                        )
                    }
                }
            }
        }
    }
}
