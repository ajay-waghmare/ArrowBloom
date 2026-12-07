package com.aweagle.arrowbloom.ui.board

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureRulesTest {

    private val slop = 18f

    @Test
    fun downThenUpWithinSlop_meansTap() {
        val g = BoardGestureRules()
        g.onFirstPointerDown(100f, 100f, arrowId = 7)
        assertFalse(g.onMove(105f, 104f, slop, currentScale = 1f))
        assertEquals(7, g.onLastPointerUp(106f, 105f, slop, releaseArrowId = 7))
    }

    @Test
    fun downThenSecondFinger_meansNoTap() {
        val g = BoardGestureRules()
        g.onFirstPointerDown(100f, 100f, arrowId = 7)
        g.onMultiPointerDown()
        assertNull(g.pressedArrowId)
        assertNull(g.onLastPointerUp(100f, 100f, slop, releaseArrowId = 7))
    }

    @Test
    fun downThenMoveBeyondSlopAtOneX_meansNoTapAndNoPan() {
        val g = BoardGestureRules()
        g.onFirstPointerDown(100f, 100f, arrowId = 7)
        assertFalse(g.onMove(140f, 100f, slop, currentScale = 1f))
        assertNull(g.onLastPointerUp(140f, 100f, slop, releaseArrowId = 7))
    }

    @Test
    fun downThenMoveBeyondSlopAtTwoX_meansPanAndNoTap() {
        val g = BoardGestureRules()
        g.onFirstPointerDown(100f, 100f, arrowId = 7)
        assertTrue(g.onMove(140f, 100f, slop, currentScale = 2f))
        assertNull(g.onLastPointerUp(140f, 100f, slop, releaseArrowId = 7))
    }
}
