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
        assertEquals(2001, Gardens.ALL.size)
        assertEquals(0, Gardens.forLevel(1).index)
        assertEquals(0, Gardens.forLevel(20).index)
        assertEquals(1, Gardens.forLevel(21).index)
        assertEquals(99, Gardens.forLevel(2000).index)
        assertEquals(100, Gardens.forLevel(2001).index)
        assertEquals(249, Gardens.forLevel(5000).index)
        assertEquals(1999, Gardens.forLevel(40_000).index)
        assertEquals(Gardens.ALL.last().index, Gardens.forLevel(40_001).index)
        assertEquals(Gardens.ALL.last().index, Gardens.forLevel(Int.MAX_VALUE).index)
        assertEquals(0, Gardens.forLevel(0).index)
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
        val sampled = (1..2050) + (2051..40_050 step 7) + listOf(39_999, 40_000, 40_001)
        for (level in sampled) {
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

    /** Levels 1–2,000 shipped in 1.0.x; the 40,000-level journey (9 Dec 2026) must not change one of them. */
    @Test fun levels1to2000_areUnchangedByThe40kJourney() {
        val all = (1..2000).joinToString("\n") { Gardens.configFor(it).toString() }
        val sha = java.security.MessageDigest.getInstance("SHA-256").digest(all.toByteArray())
            .joinToString("") { "%02x".format(it) }
        assertEquals(GOLDEN_1_TO_2000, sha)
    }

    /** Each 10-garden season eases in and climbs; values stay inside what gardens 5–99 already ship with. */
    @Test fun seasons_easeInThenClimb_withinShippedRanges() {
        for (index in 100 until Gardens.TOTAL_STRUCTURED_GARDENS) {
            val g = Gardens.ALL[index]
            assertEquals(index * 20 + 1, g.firstLevel)
            assertTrue("cols $index", g.colsStart in 11..13 && g.colsEnd in 12..14 && g.colsEnd >= g.colsStart)
            assertTrue("length $index", g.minLength in 3..4 && g.maxLengthStart in 9..14 && g.maxLengthEnd in 12..18)
            assertTrue("fill $index", g.fillStart in 0.86f..0.93f && g.fillEnd in 0.89f..0.95f)
            assertTrue("attempts $index", g.attempts in 4..6)
            assertTrue("straightness $index", g.straightness in 0.25f..0.42f)
        }
        val breather = Gardens.configFor(2_001 + 10)
        val peak = Gardens.configFor(2_001 + 9 * 20 + 10)
        assertTrue("season peak " + peak.maxLength + " > breather " + breather.maxLength, peak.maxLength > breather.maxLength)
        assertTrue(peak.cols >= breather.cols)
    }

    private companion object {
        const val GOLDEN_1_TO_2000 = "a0172c66935d091682dda0f51bacaba467417aa2b8cb2bbc55bc22fab296fc74"
    }
}
