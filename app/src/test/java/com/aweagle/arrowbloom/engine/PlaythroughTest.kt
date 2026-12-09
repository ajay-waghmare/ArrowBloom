package com.aweagle.arrowbloom.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Plays whole levels the way a perfect player would (always the hinted arrow) and checks that every board
 * clears with five stars, no blocked tap and no dead end. The first 300 levels are played in full, then
 * one level in every 97 up to 40,000 and on into Infinite Bloom (Claude, 9 Dec 2026: the 40,000-level
 * journey; Ajay: "play games continuously").
 */
class PlaythroughTest {

    private fun playToTheEnd(level: Int) {
        val engine = GameEngine(PuzzleGenerator.generateLevel(level), levelNumber = level)
        val total = engine.totalArrowsCount
        var taps = 0
        while (!engine.isLevelCompleted) {
            val id = engine.getHintArrowId()
            assertNotNull("level $level: no hint with ${engine.remainingArrowsCount} arrows left", id)
            val result = engine.onArrowTapped(id!!)
            assertTrue("level $level: hinted arrow $id did not escape ($result)", result is TapResult.Escaped)
            taps++
            assertTrue("level $level: more taps than arrows", taps <= total)
        }
        assertEquals("level $level taps", total, taps)
        assertEquals("level $level stars", Scoring.MAX_STARS, engine.starsSoFar)
        assertEquals("level $level blocked", 0, engine.blockedTaps)
    }

    @Test fun first300Levels_playToTheEnd() {
        for (level in 1..300) playToTheEnd(level)
    }

    @Test fun journeySample_to40000_andInfiniteBloom_playsToTheEnd() {
        val levels = (301..40_000 step 97) + listOf(2_000, 2_001, 2_200, 2_201, 40_000, 40_001, 40_002, 41_000)
        for (level in levels) playToTheEnd(level)
    }
}
