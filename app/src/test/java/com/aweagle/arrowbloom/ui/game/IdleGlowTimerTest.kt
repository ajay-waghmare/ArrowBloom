package com.aweagle.arrowbloom.ui.game

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IdleGlowTimerTest {

    @Test
    fun glowsAfterTwentySecondsWithoutTap() {
        val tracker = IdleGlowTracker()
        tracker.onBoardStarted(boardId = 1L, nowMs = 1_000L)
        assertFalse(
            tracker.tick(
                nowMs = 20_999L,
                inForeground = true,
                isGameScreen = true,
                isLoadingBoard = false,
                hasCoach = false,
                hasOverlay = false,
                isCompletedOrFailed = false,
            ),
        )
        assertFalse(tracker.isGlowing)

        assertTrue(
            tracker.tick(
                nowMs = 21_000L,
                inForeground = true,
                isGameScreen = true,
                isLoadingBoard = false,
                hasCoach = false,
                hasOverlay = false,
                isCompletedOrFailed = false,
            ),
        )
        assertTrue(tracker.isGlowing)
    }

    @Test
    fun tapResetsTheTimer() {
        val tracker = IdleGlowTracker()
        tracker.onBoardStarted(boardId = 1L, nowMs = 0L)
        tracker.tick(19_000L, true, true, false, false, false, false)
        assertFalse(tracker.isGlowing)

        tracker.onInteraction(nowMs = 19_000L)
        tracker.tick(38_000L, true, true, false, false, false, false)
        assertFalse(tracker.isGlowing)

        tracker.tick(39_000L, true, true, false, false, false, false)
        assertTrue(tracker.isGlowing)
    }

    @Test
    fun neverWhileCoachShows() {
        val tracker = IdleGlowTracker()
        tracker.onBoardStarted(boardId = 1L, nowMs = 0L)
        assertFalse(tracker.tick(25_000L, true, true, false, hasCoach = true, false, false))
        assertFalse(tracker.isGlowing)
    }

    @Test
    fun neverWithOverlayOpen() {
        val tracker = IdleGlowTracker()
        tracker.onBoardStarted(boardId = 1L, nowMs = 0L)
        assertFalse(tracker.tick(25_000L, true, true, false, false, hasOverlay = true, false))
        assertFalse(tracker.isGlowing)
    }

    @Test
    fun neverOnClearedOrFailedBoard() {
        val tracker = IdleGlowTracker()
        tracker.onBoardStarted(boardId = 1L, nowMs = 0L)
        assertFalse(tracker.tick(25_000L, true, true, false, false, false, isCompletedOrFailed = true))
        assertFalse(tracker.isGlowing)
    }

    @Test
    fun loggedOncePerBoard() {
        val tracker = IdleGlowTracker()
        tracker.onBoardStarted(boardId = 1L, nowMs = 0L)
        assertTrue(tracker.tick(20_000L, true, true, false, false, false, false))

        tracker.onInteraction(nowMs = 20_500L)
        assertFalse(tracker.isGlowing)

        // Second idle cycle glows again, but does NOT log a second analytics event on the same board.
        assertFalse(tracker.tick(40_500L, true, true, false, false, false, false))
        assertTrue(tracker.isGlowing)
    }
}
