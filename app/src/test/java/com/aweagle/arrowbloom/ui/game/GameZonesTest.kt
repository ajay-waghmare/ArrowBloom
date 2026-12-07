package com.aweagle.arrowbloom.ui.game

import com.aweagle.arrowbloom.ui.PraiseUi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameZonesTest {

    @Test
    fun coachZoneExistsOnlyOnCoachBoardsAndStaysReservedForWholeBoard() {
        val normalBoard = GameZonesRules.nextCoachZoneState(currentBoardHasZone = false, coachNowPresent = false)
        assertFalse(normalBoard)

        val l1Start = GameZonesRules.nextCoachZoneState(currentBoardHasZone = false, coachNowPresent = true)
        assertTrue(l1Start)

        val l1AfterEscape = GameZonesRules.nextCoachZoneState(currentBoardHasZone = l1Start, coachNowPresent = false)
        assertTrue(l1AfterEscape)
    }

    @Test
    fun newPraiseReplacesOldAndEmptyWhenNull() {
        val first = PraiseUi("Nice!", seq = 1L)
        val second = PraiseUi("Brilliant!", seq = 2L)
        assertEquals(first, GameZonesRules.resolvePraise(first))
        assertEquals(second, GameZonesRules.resolvePraise(second))
        assertTrue(GameZonesRules.isPraiseVisible(second))

        assertNull(GameZonesRules.resolvePraise(null))
        assertFalse(GameZonesRules.isPraiseVisible(null))
    }
}
