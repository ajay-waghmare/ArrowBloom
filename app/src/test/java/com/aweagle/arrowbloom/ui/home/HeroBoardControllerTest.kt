package com.aweagle.arrowbloom.ui.home

import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.engagement.PraiseDirector
import com.aweagle.arrowbloom.engine.ArrowState
import com.aweagle.arrowbloom.testutil.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroBoardControllerTest {

    @Test
    fun startsWithOneBloomAndThreeArrows() {
        val ctrl = HeroBoardController()
        val arrow0 = ctrl.ui.board.getArrowById(0)
        assertNotNull(arrow0)
        assertEquals(ArrowState.ESCAPED, arrow0!!.state)
        assertEquals(3, ctrl.ui.board.activeArrows.size)
        assertEquals(HeroBoardController.INITIAL_TAP_MARKER, ctrl.ui.tapMarker)
        assertEquals(HeroBoardController.INITIAL_HINT_ARROW_ID, ctrl.ui.hintArrowId)
    }

    @Test
    fun arrowOneIsBlockedUntilArrowTwoGoes() {
        val ctrl = HeroBoardController()
        val r1 = ctrl.tap(arrowId = 1, heroPraised = false, nowMs = 100L)
        assertTrue(r1 is HeroTapOutcome.Blocked)
        assertEquals(2, (r1 as HeroTapOutcome.Blocked).ui.blockedEvent?.blockerId)

        val r2 = ctrl.tap(arrowId = 2, heroPraised = false, nowMs = 200L)
        assertTrue(r2 is HeroTapOutcome.Escaped)

        val r3 = ctrl.tap(arrowId = 1, heroPraised = true, nowMs = 300L)
        assertTrue(r3 is HeroTapOutcome.Escaped)
    }

    @Test
    fun neverFails() {
        val ctrl = HeroBoardController()
        repeat(10) { i ->
            val res = ctrl.tap(arrowId = 1, heroPraised = true, nowMs = 100L + i * 50L)
            assertTrue("Expected Blocked on tap $i", res is HeroTapOutcome.Blocked)
        }
        assertEquals(3, ctrl.ui.board.activeArrows.size)
        val recovery = ctrl.tap(arrowId = 2, heroPraised = true, nowMs = 2000L)
        assertTrue(recovery is HeroTapOutcome.Escaped)
    }

    @Test
    fun resetsAfterClear() {
        val ctrl = HeroBoardController()
        assertTrue(ctrl.tap(2, heroPraised = true, nowMs = 100L) is HeroTapOutcome.Escaped)
        assertTrue(ctrl.tap(3, heroPraised = true, nowMs = 200L) is HeroTapOutcome.Escaped)
        val last = ctrl.tap(1, heroPraised = true, nowMs = 300L)
        assertTrue(last is HeroTapOutcome.Escaped && last.isCompleted)

        val reset = ctrl.resetAfterClear()
        assertEquals(HeroBoardController.HERO_BOARD, reset.board)
        assertNull(reset.tapMarker)
        assertEquals(HeroBoardController.INITIAL_HINT_ARROW_ID, reset.hintArrowId)
    }

    @Test
    fun praiseOnlyOnFirstEverEscape() {
        val ctrl = HeroBoardController(PraiseDirector())
        val first = ctrl.tap(2, heroPraised = false, nowMs = 100L) as HeroTapOutcome.Escaped
        assertNotNull(first.praiseLine)
        assertNotNull(first.ui.praise)

        val second = ctrl.tap(3, heroPraised = true, nowMs = 5000L) as HeroTapOutcome.Escaped
        assertNull(second.praiseLine)
    }

    @Test
    fun touchesNoProgress() {
        val prefs = Prefs(FakeSharedPreferences())
        val arrowsBefore = prefs.arrowsEscaped
        val clearedBefore = prefs.levelsCleared
        val questProgBefore = prefs.questProgressCsv

        val ctrl = HeroBoardController()
        ctrl.tap(2, heroPraised = false, nowMs = 100L)
        ctrl.tap(3, heroPraised = true, nowMs = 200L)
        ctrl.tap(1, heroPraised = true, nowMs = 300L)
        ctrl.resetAfterClear()

        assertEquals(arrowsBefore, prefs.arrowsEscaped)
        assertEquals(clearedBefore, prefs.levelsCleared)
        assertEquals(questProgBefore, prefs.questProgressCsv)
    }
}
