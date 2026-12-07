package com.aweagle.arrowbloom.engagement

data class VoiceDefaultDecision(
    val voiceOn: Boolean,
    val bucket: String,
)

/**
 * Pure 50/50 Remote Config + legacy upgrade decision for `voice_on` and `voice_bucket` (S2 §3.6).
 *
 * - Upgrades (`sessionCount > 0`, `levelsCleared > 0`, or `firstOpenDay` before today at first
 *   1.1.0 launch) always keep voice on (`legacy`).
 * - New installs freeze once when Remote Config activates (`on` / `off`) or fall back to in-code
 *   `true` (`unassigned`) at the first praise moment if Remote Config has not activated yet.
 */
fun decideVoiceDefault(
    isUpgrade: Boolean,
    rcActivated: Boolean,
    rcValue: Boolean,
): VoiceDefaultDecision = when {
    isUpgrade -> VoiceDefaultDecision(voiceOn = true, bucket = "legacy")
    rcActivated -> VoiceDefaultDecision(voiceOn = rcValue, bucket = if (rcValue) "on" else "off")
    else -> VoiceDefaultDecision(voiceOn = true, bucket = "unassigned")
}
