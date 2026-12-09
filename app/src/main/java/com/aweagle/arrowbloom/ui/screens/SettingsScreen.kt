package com.aweagle.arrowbloom.ui.screens

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings as SystemSettings
import android.widget.Toast
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MotionPhotosOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.engagement.WinBackScheduler
import com.aweagle.arrowbloom.ui.GameUiState
import com.aweagle.arrowbloom.ui.GameViewModel
import com.aweagle.arrowbloom.ui.IconButton
import com.aweagle.arrowbloom.ui.design.BloomToggle
import com.aweagle.arrowbloom.ui.design.GhostButton
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.design.NunitoBlack
import com.aweagle.arrowbloom.ui.design.SettingsRow
import com.aweagle.arrowbloom.ui.design.bloomTouchTarget
import com.aweagle.arrowbloom.ui.design.gardenScreenGround
import com.aweagle.arrowbloom.ui.design.theme
import com.aweagle.arrowbloom.ui.hubs.QuestClaimRules
import com.aweagle.arrowbloom.ui.theme.ArrowBloomTheme
import com.aweagle.arrowbloom.ui.theme.Ink
import com.aweagle.arrowbloom.ui.theme.Palettes
import com.aweagle.arrowbloom.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: GameUiState,
    vm: GameViewModel,
    scrollState: ScrollState = rememberScrollState(),
) {
    val context = LocalContext.current
    var showHowTo by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        SettingsContent(
            state = state,
            scrollState = scrollState,
            onBack = { vm.feedback.tap(); vm.closeSettings() },
            onToggleSound = { vm.toggleSound() },
            onToggleMusic = { vm.toggleMusic() },
            onToggleVoice = { vm.toggleVoice() },
            onToggleHaptics = { vm.toggleHaptics() },
            onToggleReduceMotion = { vm.toggleReduceMotion() },
            onToggleLargerText = { vm.toggleLargerText() },
            onReminderClick = {
                if (!state.systemNotificationsAllowed) {
                    openAppNotificationSettings(context)
                } else {
                    vm.feedback.tap()
                    showTimePicker = true
                }
            },
            onOpenBlockedNotifSettings = { openAppNotificationSettings(context) },
            onHowToPlay = { vm.feedback.tap(); showHowTo = true },
            onLanguage = {
                vm.feedback.tap()
                runCatching {
                    context.startActivity(
                        Intent(SystemSettings.ACTION_APP_LOCALE_SETTINGS, "package:${context.packageName}".toUri())
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }.onFailure { Toast.makeText(context, R.string.could_not_open_link, Toast.LENGTH_SHORT).show() }
            },
            onRate = {
                vm.feedback.tap()
                val opened = runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, "market://details?id=${context.packageName.removeSuffix(".debug")}".toUri())
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                    true
                }.getOrDefault(false)
                if (!opened) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, BuildConfig.STORE_URL.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.onFailure { Toast.makeText(context, R.string.could_not_open_link, Toast.LENGTH_SHORT).show() }
                }
            },
            onPrivacy = {
                vm.feedback.tap()
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, BuildConfig.PRIVACY_POLICY_URL.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }.onFailure { Toast.makeText(context, R.string.could_not_open_link, Toast.LENGTH_SHORT).show() }
            },
        )
        if (showHowTo) HowToPlayDialog(onDismiss = { showHowTo = false })
        if (showTimePicker) {
            val initH = if (state.reminderMinute >= 0) (state.reminderMinute / 60).coerceIn(0, 23) else state.usualReminderHour.coerceIn(0, 23)
            val initM = if (state.reminderMinute >= 0) (state.reminderMinute % 60).coerceIn(0, 59) else 0
            val pickerState = rememberTimePickerState(initialHour = initH, initialMinute = initM)
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                containerColor = Color.White,
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            vm.setReminderTime(pickerState.hour * 60 + pickerState.minute)
                            showTimePicker = false
                        },
                    ) {
                        Text(stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    GhostButton(
                        text = stringResource(R.string.settings_reminder_off),
                        onClick = {
                            vm.setReminderTime(WinBackScheduler.REMINDER_OFF_MINUTE)
                            showTimePicker = false
                        },
                    )
                },
                text = {
                    TimePicker(state = pickerState)
                },
            )
        }
    }
}

@Composable
private fun SettingsContent(
    state: GameUiState,
    scrollState: ScrollState = rememberScrollState(),
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleReduceMotion: () -> Unit,
    onToggleLargerText: () -> Unit,
    onReminderClick: () -> Unit,
    onOpenBlockedNotifSettings: () -> Unit,
    onHowToPlay: () -> Unit,
    onLanguage: () -> Unit,
    onRate: () -> Unit,
    onPrivacy: () -> Unit,
) {
    val theme = LocalGardenTheme.current
    val showNew = !state.settingsNewSeen
    val locale = Locale.getDefault()
    val languageLabel = locale.getDisplayLanguage(locale).replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(locale) else it.toString()
    }
    val reduceMotionEffective = state.systemReduceMotion || state.reduceMotion

    Box(
        modifier = Modifier
            .fillMaxSize()
            .gardenScreenGround(theme)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 8.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.bloomTouchTarget()) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = stringResource(R.string.back), tint = theme.accent, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.settings),
                color = Ink,
                fontFamily = NunitoBlack,
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp),
        ) {
            SectionLabel(stringResource(R.string.settings_section_sound), theme.accent)
            SettingsRow(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                label = stringResource(R.string.sound),
                trailing = { BloomToggle(checked = state.soundOn, onCheckedChange = null) },
                onClick = onToggleSound,
                toggleChecked = state.soundOn,
            )
            SettingsRow(
                icon = Icons.Filled.MusicNote,
                label = stringResource(R.string.music),
                trailing = { BloomToggle(checked = state.musicOn, onCheckedChange = null) },
                onClick = onToggleMusic,
                toggleChecked = state.musicOn,
            )
            SettingsRow(
                icon = Icons.Filled.RecordVoiceOver,
                label = stringResource(R.string.settings_voice_praise),
                isNew = showNew,
                subtitle = if (!state.soundOn) stringResource(R.string.settings_voice_needs_sound) else null,
                enabled = state.soundOn,
                trailing = {
                    BloomToggle(
                        checked = state.soundOn && state.voiceOn,
                        onCheckedChange = null,
                        enabled = state.soundOn,
                    )
                },
                onClick = onToggleVoice,
                toggleChecked = state.soundOn && state.voiceOn,
            )

            Spacer(Modifier.height(18.dp))
            SectionLabel(stringResource(R.string.settings_section_comfort), theme.accent)
            SettingsRow(
                icon = Icons.Filled.Vibration,
                label = stringResource(R.string.haptics),
                trailing = { BloomToggle(checked = state.hapticsOn, onCheckedChange = null) },
                onClick = onToggleHaptics,
                toggleChecked = state.hapticsOn,
            )
            SettingsRow(
                icon = Icons.Filled.MotionPhotosOff,
                label = stringResource(R.string.settings_reduce_motion),
                isNew = showNew,
                subtitle = if (state.systemReduceMotion) stringResource(R.string.settings_on_in_system) else null,
                enabled = !state.systemReduceMotion,
                trailing = {
                    BloomToggle(
                        checked = reduceMotionEffective,
                        onCheckedChange = null,
                        enabled = !state.systemReduceMotion,
                    )
                },
                onClick = onToggleReduceMotion,
                toggleChecked = reduceMotionEffective,
            )
            SettingsRow(
                icon = Icons.Filled.FormatSize,
                label = stringResource(R.string.settings_larger_text),
                isNew = showNew,
                trailing = { BloomToggle(checked = state.largerText, onCheckedChange = null) },
                onClick = onToggleLargerText,
                toggleChecked = state.largerText,
            )

            Spacer(Modifier.height(18.dp))
            SectionLabel(stringResource(R.string.section_reminders), theme.accent)
            val remindersActive = state.notificationsOn && state.systemNotificationsAllowed && state.reminderMinute != WinBackScheduler.REMINDER_OFF_MINUTE
            val reminderValue = if (!remindersActive) {
                stringResource(R.string.settings_reminder_off)
            } else {
                val h = if (state.reminderMinute >= 0) (state.reminderMinute / 60).coerceIn(0, 23) else state.usualReminderHour.coerceIn(0, 23)
                val m = if (state.reminderMinute >= 0) (state.reminderMinute % 60).coerceIn(0, 59) else 0
                QuestClaimRules.formatTime(h, m, locale)
            }
            SettingsRow(
                icon = Icons.Filled.Notifications,
                label = stringResource(R.string.daily_reminders),
                value = reminderValue,
                onClick = onReminderClick,
            )
            if (!state.systemNotificationsAllowed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onOpenBlockedNotifSettings)
                        .padding(start = 4.dp, top = 8.dp, bottom = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = stringResource(R.string.notif_blocked_hint),
                        color = theme.accent,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            SectionLabel(stringResource(R.string.settings_section_help_more), theme.accent)
            SettingsRow(
                icon = Icons.Filled.School,
                label = stringResource(R.string.how_to_play),
                onClick = onHowToPlay,
            )
            if (Build.VERSION.SDK_INT >= 33) {
                SettingsRow(
                    icon = Icons.Filled.Language,
                    label = stringResource(R.string.language),
                    value = languageLabel,
                    onClick = onLanguage,
                )
            }
            SettingsRow(
                icon = Icons.Filled.StarRate,
                label = stringResource(R.string.rate_app),
                onClick = onRate,
            )
            SettingsRow(
                icon = Icons.Filled.PrivacyTip,
                label = stringResource(R.string.privacy_policy),
                onClick = onPrivacy,
            )

            Spacer(Modifier.height(20.dp))
            if (!BuildConfig.ANALYTICS_ENABLED && !BuildConfig.ADS_ENABLED) {
                Text(
                    text = stringResource(R.string.offline_note),
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(
                text = stringResource(R.string.version_footer, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
            )
        }
        }
    }
}

private fun openAppNotificationSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(SystemSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(SystemSettings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

@Composable
private fun SectionLabel(text: String, accent: Color) {
    Text(
        text = text.uppercase(Locale.getDefault()),
        color = accent,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "Settings - Meadow")
@Composable
private fun SettingsMeadowPreview() {
    ArrowBloomTheme {
        androidx.compose.runtime.CompositionLocalProvider(LocalGardenTheme provides Palettes.MEADOW.theme()) {
            SettingsContent(
                state = GameUiState(),
                onBack = {},
                onToggleSound = {},
                onToggleMusic = {},
                onToggleVoice = {},
                onToggleHaptics = {},
                onToggleReduceMotion = {},
                onToggleLargerText = {},
                onReminderClick = {},
                onOpenBlockedNotifSettings = {},
                onHowToPlay = {},
                onLanguage = {},
                onRate = {},
                onPrivacy = {},
            )
        }
    }
}
