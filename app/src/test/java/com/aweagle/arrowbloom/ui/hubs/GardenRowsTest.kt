package com.aweagle.arrowbloom.ui.hubs

import com.aweagle.arrowbloom.engine.Gardens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenRowsTest {

    @Test
    fun folding_nextLocked_moreCount_andEndless() {
        val mid = GardenRows.of(
            currentLevel = 47,
            bestStars = mapOf(1 to 5, 21 to 4, 41 to 5),
            claimedChests = setOf("0:15", "2:15"),
        )
        assertEquals(listOf(0, 1), mid.foldedCleared.map { it.garden.index })
        assertEquals(2, mid.current.garden.index)
        assertEquals(setOf(15), mid.current.claimedChests)
        assertNotNull(mid.nextLocked)
        assertEquals(3, mid.nextLocked!!.index)
        assertEquals(Gardens.TOTAL_STRUCTURED_GARDENS - 4, mid.moreCount)

        val endless = GardenRows.of(
            currentLevel = Gardens.CAMPAIGN_LEVELS + 10,
            bestStars = emptyMap(),
            claimedChests = emptySet(),
        )
        assertTrue(endless.current.garden.isEndless)
        assertNull(endless.nextLocked)
        assertEquals(0, endless.moreCount)
        assertEquals(Gardens.TOTAL_STRUCTURED_GARDENS, endless.foldedCleared.size)
    }
}
