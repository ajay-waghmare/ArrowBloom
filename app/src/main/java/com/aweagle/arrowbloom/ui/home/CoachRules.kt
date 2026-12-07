package com.aweagle.arrowbloom.ui.home

import androidx.annotation.StringRes
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.RunMode

data class CoachUi(
    @StringRes val title: Int,
    @StringRes val body: Int,
    val seq: Int,
)

/**
 * Pure coaching rules for Level 1 and the one-time blocked lesson (S4 §3.4).
 */
object CoachRules {

    const val BLOCKED_LESSON_HIDE_MS = 5000L

    fun initialCoach(mode: RunMode, level: Int, coached: Boolean, seq: Int): CoachUi? =
        if (mode == RunMode.LEVEL && !coached && level == 1) {
            CoachUi(R.string.coach_l1_title, R.string.coach_l1_body, seq)
        } else {
            null
        }

    /** Hides any showing coach (Level 1 coach or one-time blocked lesson) after an escape. */
    fun onEscape(): CoachUi? = null

    /** Shows the blocked lesson at most once on campaign Level boards, never on Daily boards. */
    fun onBlocked(mode: RunMode, blockedTaught: Boolean, seq: Int): CoachUi? =
        if (mode == RunMode.LEVEL && !blockedTaught) {
            CoachUi(R.string.coach_blocked_title, R.string.coach_blocked_body, seq)
        } else {
            null
        }
}
