package com.aweagle.arrowbloom.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.theme.Scrim
import com.aweagle.arrowbloom.ui.theme.SurfaceSoft
import com.aweagle.arrowbloom.ui.theme.TextPrimary
import com.aweagle.arrowbloom.ui.theme.TextSecondary

/** Three short cards on a scrim. Restyled with [BloomCard] (S7 §2). */
@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    Box(
        Modifier
            .fillMaxSize()
            .background(Scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        BloomCard(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .padding(24.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            padding = 24.dp,
        ) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(R.string.how_to_play),
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                )
                Spacer(Modifier.height(14.dp))
                HowToStep("1", stringResource(R.string.htp_1_title), stringResource(R.string.htp_1_text))
                HowToStep("2", stringResource(R.string.htp_2_title), stringResource(R.string.htp_2_text))
                HowToStep("3", stringResource(R.string.htp_3_title), stringResource(R.string.htp_3_text))
                Spacer(Modifier.height(10.dp))
                PrimaryPill(text = stringResource(R.string.got_it), onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun HowToStep(number: String, title: String, text: String) {
    Row(Modifier.padding(bottom = 14.dp)) {
        Box(
            Modifier
                .size(28.dp)
                .background(SurfaceSoft, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(number, color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(text, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** "No hearts lost · 1 hint used" style summary of a cleared board that is not perfect. */
fun resultLine(res: android.content.res.Resources, heartsLost: Int, hintsUsed: Int): String = buildList {
    add(if (heartsLost == 0) res.getString(R.string.no_hearts_lost) else res.getQuantityString(R.plurals.blocked_taps, heartsLost, heartsLost))
    if (hintsUsed > 0) add(res.getQuantityString(R.plurals.hints_used, hintsUsed, hintsUsed))
}.joinToString(" · ")
