package com.aweagle.arrowbloom.daily

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyShareTextTest {

    @Test
    fun streakIncludedFromTwo_omittedAtZeroOrOne() {
        val withTwelve = DailyBloom.shareText(
            number = 48,
            stars = 5,
            arrows = 23,
            blockedTaps = 0,
            hintsUsed = 0,
            storeUrl = "https://example.test",
            streak = 12,
        )
        val firstLine12 = withTwelve.lineSequence().first()
        assertTrue(firstLine12 == "🌸 Arrow Bloom Daily #48 · 5★ · 12-day streak")

        val atTwo = DailyBloom.shareText(48, 4, 23, 1, 0, "https://example.test", streak = 2)
        assertTrue(atTwo.lineSequence().first() == "🌸 Arrow Bloom Daily #48 · 4★ · 2-day streak")

        val atOne = DailyBloom.shareText(48, 5, 23, 0, 0, "https://example.test", streak = 1)
        assertFalse(atOne.contains("-day streak"))

        val atZero = DailyBloom.shareText(48, 5, 23, 0, 0, "https://example.test", streak = 0)
        assertFalse(atZero.contains("-day streak"))
    }
}
