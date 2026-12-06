package com.aweagle.arrowbloom.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.engine.Scoring
import com.aweagle.arrowbloom.ui.IconButton
import com.aweagle.arrowbloom.ui.design.BloomCard
import com.aweagle.arrowbloom.ui.design.BloomToggle
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.PrimaryPill
import com.aweagle.arrowbloom.ui.design.SettingsRow
import com.aweagle.arrowbloom.ui.design.SoftPill
import com.aweagle.arrowbloom.ui.design.bloomTouchTarget
import com.aweagle.arrowbloom.ui.theme.StarEmpty
import com.aweagle.arrowbloom.ui.theme.StarGold
import com.aweagle.arrowbloom.ui.theme.SurfaceCard
import com.aweagle.arrowbloom.ui.theme.TextPrimary
import com.aweagle.arrowbloom.ui.theme.TextSecondary

/** Transitional wrappers over [com.aweagle.arrowbloom.ui.design] until S4–S7 migrate all callers. */
@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    BloomCard(modifier = modifier, padding = 18.dp, content = content)
}

/** Screen title row with a 48 dp back button. */
@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack, modifier = Modifier.bloomTouchTarget()) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = TextPrimary)
        }
        Text(title, color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
    }
}

/** Five stars, [stars] of them lit, read by TalkBack as one phrase. */
@Composable
fun StarsRow(stars: Int, modifier: Modifier = Modifier, size: Dp = 20.dp, dimUnlit: Color = StarEmpty) {
    val desc = stringResource(R.string.a11y_stars, stars)
    Row(modifier.clearAndSetSemantics { contentDescription = desc }, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(Scoring.MAX_STARS) { i ->
            Icon(Icons.Filled.Star, contentDescription = null, tint = if (i < stars) StarGold else dimUnlit, modifier = Modifier.size(size))
        }
    }
}

/** A big number with a small label. */
@Composable
fun StatTile(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        modifier = modifier,
    ) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = accent, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(2.dp))
            Text(label, color = TextSecondary, fontSize = 12.sp, maxLines = 1)
        }
    }
}

/** The primary button wrapper preserving explicit container tint overrides (e.g. Daily Bloom). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.primary,
    leading: ImageVector? = null,
    enabled: Boolean = true,
) {
    val current = LocalGardenTheme.current
    val themed = remember(current, container) {
        if (current.accent == container) current else current.copy(accent = container)
    }
    CompositionLocalProvider(LocalGardenTheme provides themed) {
        PrimaryPill(text = text, onClick = onClick, modifier = modifier, leading = leading, enabled = enabled)
    }
}

/** Quiet secondary button wrapper over [SoftPill]. */
@Composable
fun SoftButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    SoftPill(text = text, onClick = onClick, modifier = modifier, enabled = enabled)
}

@Composable
fun ToggleRow(icon: ImageVector, label: String, checked: Boolean, onToggle: () -> Unit) {
    SettingsRow(
        icon = icon,
        label = label,
        trailing = { BloomToggle(checked = checked, onCheckedChange = null) },
        onClick = onToggle,
        toggleChecked = checked,
    )
}

@Composable
fun ActionRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    SettingsRow(icon = icon, label = label, onClick = onClick)
}
