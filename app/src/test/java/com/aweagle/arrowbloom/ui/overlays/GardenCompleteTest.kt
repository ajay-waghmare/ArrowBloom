package com.aweagle.arrowbloom.ui.overlays

import com.aweagle.arrowbloom.engine.Gardens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenCompleteTest {

    @Test
    fun onlyFirstCrossingOfLastLevel_claimsEarnedChests_andHandlesEndless() {
        val meadow = Gardens.forLevel(20)
        val fullStars = (1..20).associateWith { 5 }

        // Level 19 does not trigger.
        assertNull(GardenCompleteRules.check(19, 18, meadow, fullStars, emptySet()))
        // Replay after already crossing level 20 does not trigger.
        assertNull(GardenCompleteRules.check(20, 20, meadow, fullStars, emptySet()))

        val res = GardenCompleteRules.check(20, 19, meadow, fullStars, claimedThresholdsInGarden = setOf(15, 30))
        assertNotNull(res)
        assertEquals(listOf(50, 80, 100), res!!.claimedChests.map { it.threshold })
        assertEquals(100, res.highestChestOpened)
        assertEquals(180 + 260 + 400, res.totalClaimedCoins)
        assertEquals(2 + 2 + 4, res.totalClaimedHints)

        val lastStructured = Gardens.forLevel(Gardens.CAMPAIGN_LEVELS)
        val endlessRes = GardenCompleteRules.check(
            clearedLevel = Gardens.CAMPAIGN_LEVELS,
            prevHighestCleared = Gardens.CAMPAIGN_LEVELS - 1,
            garden = lastStructured,
            bestStarsAfterClear = mapOf(Gardens.CAMPAIGN_LEVELS to 5),
            claimedThresholdsInGarden = emptySet(),
        )!!
        assertTrue(endlessRes.isEndlessNext)
        assertNull(endlessRes.nextGardenNameRes)
    }
}
