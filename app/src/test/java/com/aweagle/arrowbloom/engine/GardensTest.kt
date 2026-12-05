package com.aweagle.arrowbloom.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GardensTest {

    @Test fun gardens_coverEveryLevel_withoutGaps() {
        for (i in 1 until Gardens.ALL.size) {
            assertEquals(Gardens.ALL[i - 1].lastLevel + 1, Gardens.ALL[i].firstLevel)
        }
        assertEquals(1, Gardens.ALL.first().firstLevel)
        assertTrue(Gardens.ALL.last().isEndless)
        assertEquals(101, Gardens.ALL.size)
        assertEquals(0, Gardens.forLevel(1).index)
        assertEquals(0, Gardens.forLevel(20).index)
        assertEquals(1, Gardens.forLevel(21).index)
        assertEquals(99, Gardens.forLevel(2000).index)
        assertEquals(Gardens.ALL.last().index, Gardens.forLevel(5000).index)
    }

    @Test fun boards_growThroughTheJourney() {
        val first = Gardens.configFor(3)
        val mid = Gardens.configFor(97)
        val grand = Gardens.configFor(1997)
        assertTrue(mid.cols > first.cols)
        assertTrue(mid.rows > first.rows)
        assertTrue(grand.cols >= mid.cols)
        assertTrue(grand.maxLength > mid.maxLength)
        assertTrue(grand.inwardBias > mid.inwardBias)
    }

    @Test fun boards_arePortrait() {
        for (level in 1..2050) {
            val c = Gardens.configFor(level)
            assertTrue("level $level ${c.cols}x${c.rows}", c.rows > c.cols)
            assertTrue("level $level cols=${c.cols}", c.cols <= 15)
        }
    }

    @Test fun firstLevel_teachesTheTap() {
        val c = Gardens.configFor(1)
        assertTrue(c.freeOnly)
        assertEquals(BoardShape.RECT, c.shape)
        assertEquals(5, c.maxArrows)
    }

    @Test fun positionInGarden_isOneBased() {
        val g = Gardens.forLevel(25)
        assertEquals(5, g.positionOf(25))
        assertEquals(1, g.positionOf(21))
    }
}
