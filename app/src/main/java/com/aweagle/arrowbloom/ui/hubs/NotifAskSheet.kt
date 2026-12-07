package com.aweagle.arrowbloom.ui.hubs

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.design.CapsulePill
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.layout.LocalWindowClass
import com.aweagle.arrowbloom.ui.layout.WidthClass
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Scrim
import com.aweagle.arrowbloom.ui.theme.TextSecondary

/**
 * Post-first-Daily-clear notification permission sheet (S6 §3.6 item 1, F9).
 */
@Composable
fun NotifAskSheet(
    state: GameUiState,
    onRemindMe: () -> Unit,
    onNotNow: () -> Unit,
) {
    val accent = LocalGardenTheme.current.accent
    val timeLabel = remember(state.usualReminderHour, state.reminderMinute) {
        val (h, m) = if (state.reminderMinute >= 0) {
            (state.reminderMinute / 60) to (state.reminderMinute % 60)
        } else {
            state.usualReminderHour to 0
        }
        QuestClaimRules.formatTime(h, m)
    }

    val isExpanded = LocalWindowClass.current.width == WidthClass.EXPANDED
    val sheetShape = if (isExpanded) RoundedCornerShape(32.dp) else RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onNotNow,
            ),
        contentAlignment = if (isExpanded) Alignment.Center else Alignment.BottomCenter,
    ) {
        Surface(
            shape = sheetShape,
            color = Color.White,
            shadowElevation = 20.dp,
            modifier = Modifier
                .then(if (isExpanded) Modifier.padding(24.dp) else Modifier)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isExpanded) Modifier else Modifier.navigationBarsPadding())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.notif_ask_title),
                    color = Ink,
                    fontFamily = NunitoBlack,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    lineHeight = 27.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.notif_ask_body),
                    color = TextSecondary,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(14.dp))
                CapsulePill(
                    icon = {
                        Icon(
                            Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    text = timeLabel,
                    onClick = null,
                )

                Spacer(Modifier.height(18.dp))
                PrimaryPill(
                    text = stringResource(R.string.notif_ask_yes),
                    onClick = onRemindMe,
                )
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    GhostButton(
                        text = stringResource(R.string.not_now),
                        onClick = onNotNow,
                    )
                }
            }
        }
    }
}
