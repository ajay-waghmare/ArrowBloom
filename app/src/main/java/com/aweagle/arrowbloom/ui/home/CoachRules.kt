package com.aweagle.arrowbloom.ui.home

import androidx.annotation.StringRes
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.RunMode

/** What a coach tip points at on the game screen, so that element can pulse while the tip shows. */
enum class CoachTarget { NONE, ARROW, HEARTS, HINT }

data class CoachUi(
    @StringRes val title: Int,
    @StringRes val body: Int,
    val seq: Int,
    val target: CoachTarget = CoachTarget.NONE,
)

/**
 * Pure coaching rules: the first-time-user (FTU) guide and the one-time blocked lesson (S4 §3.4).
 *
 * FTU guide (Ajay, 10 Dec 2026: "FTU Guide"), never a blocking pop-up, always in the coach zone:
 * - Level 1: "Tap an arrow" with a hand tapping the right arrow; after the first escape "Nice! Clear every
 *   arrow"; the hand keeps showing the next arrow for the first [GUIDE_HAND_ESCAPES] escapes.
 * - Level 2, first time: the three hearts (the hearts pulse).
 * - Level 3, first time: the hint bulb (the bulb pulses).
 * - First blocked tap on a level board: the blocked lesson (unchanged).
 */
object CoachRules {

    const val BLOCKED_LESSON_HIDE_MS = 5000L

    /** Escapes during which the Level 1 hand keeps pointing at the next arrow. */
    const val GUIDE_HAND_ESCAPES = 3

    fun initialCoach(
        mode: RunMode,
        level: Int,
        coached: Boolean,
        seq: Int,
        heartsTaught: Boolean = true,
        hintTaught: Boolean = true,
    ): CoachUi? = when {
        mode != RunMode.LEVEL -> null
        level == 1 && !coached -> CoachUi(R.string.coach_l1_title, R.string.coach_l1_body, seq, CoachTarget.ARROW)
        level == 2 && !heartsTaught -> CoachUi(R.string.coach_hearts_title, R.string.coach_hearts_body, seq, CoachTarget.HEARTS)
        level == 3 && !hintTaught -> CoachUi(R.string.coach_hint_title, R.string.coach_hint_body, seq, CoachTarget.HINT)
        else -> null
    }

    /**
     * The coach after an escape. [escapedSoFar] counts this escape. Level 1's first tip becomes
     * "Nice! Clear every arrow", which stays for the first [GUIDE_HAND_ESCAPES] escapes; every other tip
     * (hearts, hint, blocked lesson) hides on the next escape.
     */
    fun onEscape(current: CoachUi?, escapedSoFar: Int, seq: Int): CoachUi? = when {
        current == null -> null
        current.title == R.string.coach_l1_title ->
            CoachUi(R.string.coach_l1b_title, R.string.coach_l1b_body, seq, CoachTarget.ARROW)
        current.title == R.string.coach_l1b_title && escapedSoFar < GUIDE_HAND_ESCAPES -> current
        else -> null
    }

    /** Whether the Level 1 hand shows: only with an arrow tip, and only for the first escapes. */
    fun showsHand(coach: CoachUi?, escapedSoFar: Int): Boolean =
        coach?.target == CoachTarget.ARROW && escapedSoFar < GUIDE_HAND_ESCAPES

    /** Using a hint answers the hint tip; any other tip stays. */
    fun onHintUsed(current: CoachUi?): CoachUi? =
        if (current?.target == CoachTarget.HINT) null else current

    /** Shows the blocked lesson at most once on campaign Level boards, never on Daily boards. */
    fun onBlocked(mode: RunMode, blockedTaught: Boolean, seq: Int): CoachUi? =
        if (mode == RunMode.LEVEL && !blockedTaught) {
            CoachUi(R.string.coach_blocked_title, R.string.coach_blocked_body, seq)
        } else {
            null
        }
}
