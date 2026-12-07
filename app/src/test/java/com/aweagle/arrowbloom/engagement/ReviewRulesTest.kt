package com.aweagle.arrowbloom.engagement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewRulesTest {

    @Test
    fun onlyFiveStarFromLevelTwoOrDaily_neverFourStarOrLevelOneOrFail() {
        val (fiveStarL2, m1) = ReviewRules.evaluate(
            enabled = true,
            hasRated = false,
            firstOpenDay = 100L,
            lastPromptDay = 0L,
            today = 102L,
            gamesPlayed = 5,
            levelWon = true,
            levelId = 2,
            perfectClear = true,
            dailyWon = false,
        )
        assertTrue(fiveStarL2)
        assertEquals(ReviewRules.Moment.PERFECT_CLEAR, m1)

        val (fiveStarDaily, m2) = ReviewRules.evaluate(
            enabled = true,
            hasRated = false,
            firstOpenDay = 100L,
            lastPromptDay = 0L,
            today = 102L,
            gamesPlayed = 5,
            levelWon = true,
            levelId = 0,
            perfectClear = true,
            dailyWon = true,
        )
        assertTrue(fiveStarDaily)
        assertEquals(ReviewRules.Moment.DAILY_BLOOM, m2)

        val (fourStar, _) = ReviewRules.evaluate(
            enabled = true,
            hasRated = false,
            firstOpenDay = 100L,
            lastPromptDay = 0L,
            today = 102L,
            gamesPlayed = 5,
            levelWon = true,
            levelId = 10,
            perfectClear = false,
            dailyWon = false,
        )
        assertFalse(fourStar)

        val (levelOne, _) = ReviewRules.evaluate(
            enabled = true,
            hasRated = false,
            firstOpenDay = 100L,
            lastPromptDay = 0L,
            today = 102L,
            gamesPlayed = 5,
            levelWon = true,
            levelId = 1,
            perfectClear = true,
            dailyWon = false,
        )
        assertFalse(levelOne)

        val (failed, _) = ReviewRules.evaluate(
            enabled = true,
            hasRated = false,
            firstOpenDay = 100L,
            lastPromptDay = 0L,
            today = 102L,
            gamesPlayed = 5,
            levelWon = false,
            levelId = 10,
            perfectClear = true,
            dailyWon = false,
        )
        assertFalse(failed)
    }
}
