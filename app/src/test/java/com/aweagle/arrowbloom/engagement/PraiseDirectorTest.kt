package com.aweagle.arrowbloom.engagement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PraiseDirectorTest {

    @Test
    fun chainLineAtEachTier() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        val p1 = d.onChain(combo = 3, completesBoard = false, nowMs = 0L)
        assertEquals("Nice!", p1?.text)
        assertEquals("nice", p1?.voiceKey)

        val p2 = d.onChain(combo = 5, completesBoard = false, nowMs = 3000L)
        assertEquals("Great!", p2?.text)
        assertEquals("great", p2?.voiceKey)

        val p3 = d.onChain(combo = 8, completesBoard = false, nowMs = 6000L)
        assertEquals("Excellent!", p3?.text)
        assertEquals("excellent", p3?.voiceKey)
    }

    @Test
    fun noSecondLineWithin2499ms_butAt2500ms() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertNotNull(d.onChain(combo = 3, completesBoard = false, nowMs = 1000L))
        assertNull(d.onChain(combo = 5, completesBoard = false, nowMs = 3499L))
        assertEquals(3500L, d.nextDueAtMs())
        assertNull(d.due(3499L))
        val due = d.due(3500L)
        assertEquals("Great!", due?.text)
        assertNull(d.nextDueAtMs())
    }

    @Test
    fun newerChainLineReplacesWaiting() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertNotNull(d.onChain(combo = 3, completesBoard = false, nowMs = 0L))
        assertNull(d.onChain(combo = 5, completesBoard = false, nowMs = 500L))
        assertNull(d.onChain(combo = 8, completesBoard = false, nowMs = 1200L))
        val due = d.due(2500L)
        assertEquals("Excellent!", due?.text)
        assertEquals("excellent", due?.voiceKey)
        assertNull(d.due(5000L))
    }

    @Test
    fun clearReplacesWaitingChain() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertNotNull(d.onChain(combo = 3, completesBoard = false, nowMs = 0L))
        assertNull(d.onChain(combo = 5, completesBoard = false, nowMs = 500L))
        val scheduled = d.onClear(
            ClearContext(
                stars = 5,
                firstClearEver = false,
                gardenComplete = false,
                dailyStreakMilestone = null,
                afterRevive = false,
                isDaily = false,
            ),
            nowMs = 1000L,
        )
        assertEquals("Fabulous!", scheduled.line.text)
        assertNull(d.nextDueAtMs())
        assertNull(d.due(5000L))
    }

    @Test
    fun eachTierOncePerBoard_evenAfterReset() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertEquals("Nice!", d.onChain(3, completesBoard = false, nowMs = 0L)?.text)
        assertEquals("Great!", d.onChain(5, completesBoard = false, nowMs = 3000L)?.text)
        d.onBlocked()
        assertNull(d.onChain(3, completesBoard = false, nowMs = 6000L))
        assertNull(d.onChain(5, completesBoard = false, nowMs = 9000L))
        assertEquals("Excellent!", d.onChain(8, completesBoard = false, nowMs = 12000L)?.text)
    }

    @Test
    fun maxThreeChainLinesPerBoard() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertNotNull(d.onChain(3, completesBoard = false, nowMs = 0L))
        assertNotNull(d.onChain(5, completesBoard = false, nowMs = 3000L))
        assertNotNull(d.onChain(8, completesBoard = false, nowMs = 6000L))
        assertNull(d.onChain(12, completesBoard = false, nowMs = 9000L))
        assertNull(d.onChain(16, completesBoard = false, nowMs = 12000L))
        assertNull(d.nextDueAtMs())
    }

    @Test
    fun finalEscapeGivesNoChainLine() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertNull(d.onChain(3, completesBoard = true, nowMs = 0L))
        assertNull(d.nextDueAtMs())
    }

    @Test
    fun blockedDropsWaitingAndIsSilent() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertNotNull(d.onChain(3, completesBoard = false, nowMs = 0L))
        assertNull(d.onChain(5, completesBoard = false, nowMs = 600L))
        assertEquals(2500L, d.nextDueAtMs())
        d.onBlocked()
        assertNull(d.nextDueAtMs())
        assertNull(d.due(3000L))
    }

    @Test
    fun clearPriority() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertEquals(
            "You did it!",
            d.onClear(ClearContext(5, firstClearEver = true, gardenComplete = true, dailyStreakMilestone = 7, afterRevive = true, isDaily = true), 0L).line.text,
        )
        assertEquals(
            "Full bloom!",
            d.onClear(ClearContext(5, firstClearEver = false, gardenComplete = true, dailyStreakMilestone = 7, afterRevive = true, isDaily = true), 5000L).line.text,
        )
        assertEquals(
            "On a roll!",
            d.onClear(ClearContext(5, firstClearEver = false, gardenComplete = false, dailyStreakMilestone = 7, afterRevive = true, isDaily = true), 10000L).line.text,
        )
        assertEquals(
            "What a comeback!",
            d.onClear(ClearContext(5, firstClearEver = false, gardenComplete = false, dailyStreakMilestone = null, afterRevive = true, isDaily = true), 15000L).line.text,
        )
        assertEquals(
            "Brilliant!",
            d.onClear(ClearContext(5, firstClearEver = false, gardenComplete = false, dailyStreakMilestone = null, afterRevive = false, isDaily = true), 20000L).line.text,
        )
        assertEquals(
            "Fabulous!",
            d.onClear(ClearContext(5, firstClearEver = false, gardenComplete = false, dailyStreakMilestone = null, afterRevive = false, isDaily = false), 25000L).line.text,
        )
    }

    @Test
    fun starsMapping() {
        val d = PraiseDirector(Random(42))
        fun forStars(s: Int): String {
            d.onBoardStart()
            return d.onClear(ClearContext(s, false, false, null, false, false), 0L).line.text
        }
        assertEquals("Fabulous!", forStars(5))
        assertEquals("Excellent!", forStars(4))
        assertEquals("Great job!", forStars(3))
        assertEquals("Well done!", forStars(2))
        assertEquals("Well done!", forStars(1))
    }

    @Test
    fun streakMilestones() {
        val d = PraiseDirector(Random(42))
        fun forStreak(s: Int): String {
            d.onBoardStart()
            return d.onClear(ClearContext(4, false, false, s, false, true), 0L).line.text
        }
        assertEquals("On a roll!", forStreak(7))
        assertEquals("Amazing streak!", forStreak(30))
        assertEquals("Amazing streak!", forStreak(100))
        assertEquals("Brilliant!", forStreak(8))
    }

    @Test
    fun neverSameClipTwiceInARow() {
        val d = PraiseDirector(Random(1234))
        var prev: Pair<String, Int>? = null
        repeat(1000) { i ->
            if (i % 10 == 0) d.onBoardStart()
            val line = when (i % 4) {
                0 -> d.onClear(ClearContext(5, false, false, null, false, false), i * 3000L).line
                1 -> d.onFail(i * 3000L)
                else -> d.onClear(ClearContext(5, false, false, null, false, false), i * 3000L).line
            }
            val cur = line.voiceKey to line.take
            assertNotEquals("Repeated clip $cur at $i", prev, cur)
            assertTrue(line.take in 1..2)
            prev = cur
        }
    }

    @Test
    fun clearVoiceAt() {
        val d = PraiseDirector(Random(42))
        d.onBoardStart()
        assertNotNull(d.onChain(3, completesBoard = false, nowMs = 1000L))
        val s1 = d.onClear(ClearContext(5, false, false, null, false, false), nowMs = 1500L)
        assertEquals(3500L, s1.voiceAtMs)

        d.onBoardStart()
        assertNotNull(d.onChain(3, completesBoard = false, nowMs = 1000L))
        val s2 = d.onClear(ClearContext(5, false, false, null, false, false), nowMs = 4200L)
        assertEquals(4200L, s2.voiceAtMs)
    }

    @Test
    fun onBoardStartResetsCountersButNotLastClip() {
        val d = PraiseDirector(Random(7))
        d.onBoardStart()
        assertNotNull(d.onChain(3, completesBoard = false, nowMs = 0L))
        assertNotNull(d.onChain(5, completesBoard = false, nowMs = 3000L))
        assertNotNull(d.onChain(8, completesBoard = false, nowMs = 6000L))
        assertNull(d.onChain(12, completesBoard = false, nowMs = 9000L))

        d.onBoardStart()
        // All 3 slots & tier 3 reset; also if chain ends on same key `nice`, take must still differ if it had been previous clip
        val b = d.onChain(3, completesBoard = false, nowMs = 0L)
        assertEquals("Nice!", b?.text)

        // Specifically verify previous clip right across onBoardStart never repeats
        d.onBoardStart()
        val lastBeforeReset = d.onChain(3, completesBoard = false, nowMs = 0L)!!
        d.onBoardStart()
        val firstAfterReset = d.onChain(3, completesBoard = false, nowMs = 0L)!!
        assertEquals(lastBeforeReset.voiceKey, firstAfterReset.voiceKey)
        assertNotEquals(lastBeforeReset.take, firstAfterReset.take)
    }

    @Test
    fun heroLineOnlyFirstEver() {
        val d = PraiseDirector(Random(42))
        assertNull(d.onHeroEscape(firstEver = false, nowMs = 0L))
        val first = d.onHeroEscape(firstEver = true, nowMs = 0L)
        assertEquals("Nice!", first?.text)
        assertEquals("nice", first?.voiceKey)
        assertEquals(Kind.HERO, first?.kind)
    }
}
