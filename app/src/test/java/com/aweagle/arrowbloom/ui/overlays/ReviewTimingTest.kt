package com.aweagle.arrowbloom.ui.overlays

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewTimingTest {

    @Test
    fun reviewEvaluatesOnlyOnClose_neverDuringChoreographyOrFailSheet() {
        assertFalse(
            ReviewTimingRules.evaluateOnClose(
                phase = ReviewTimingRules.Phase.DURING_CHOREOGRAPHY,
                enabled = true,
                hasRated = false,
                firstOpenDay = 100L,
                lastPromptDay = 0L,
                today = 105L,
                gamesPlayed = 5,
                levelWon = true,
                levelId = 5,
                perfectClear = true,
                dailyWon = false,
            ).first,
        )
        assertFalse(
            ReviewTimingRules.evaluateOnClose(
                phase = ReviewTimingRules.Phase.FAIL_SHEET,
                enabled = true,
                hasRated = false,
                firstOpenDay = 100L,
                lastPromptDay = 0L,
                today = 105L,
                gamesPlayed = 5,
                levelWon = false,
                levelId = 5,
                perfectClear = false,
                dailyWon = false,
            ).first,
        )
        assertTrue(
            ReviewTimingRules.evaluateOnClose(
                phase = ReviewTimingRules.Phase.ON_CELEBRATION_CLOSE,
                enabled = true,
                hasRated = false,
                firstOpenDay = 100L,
                lastPromptDay = 0L,
                today = 105L,
                gamesPlayed = 5,
                levelWon = true,
                levelId = 5,
                perfectClear = true,
                dailyWon = false,
            ).first,
        )
    }
}
