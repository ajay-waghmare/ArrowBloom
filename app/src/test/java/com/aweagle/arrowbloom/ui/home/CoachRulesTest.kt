package com.aweagle.arrowbloom.ui.home

import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.testutil.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachRulesTest {

    /** FTU guide (10 Dec 2026): Level 1 says "tap an arrow", then "clear every arrow"; the hand shows 3 moves. */
    @Test
    fun levelOneGuide_tapThenClearEveryArrow_withAHandForTheFirstMoves() {
        val c0 = CoachRules.initialCoach(RunMode.LEVEL, level = 1, coached = false, seq = 1)
        assertNotNull(c0)
        assertEquals(R.string.coach_l1_title, c0!!.title)
        assertEquals(R.string.coach_l1_body, c0.body)
        assertEquals(CoachTarget.ARROW, c0.target)
        assertTrue(CoachRules.showsHand(c0, escapedSoFar = 0))

        val c1 = CoachRules.onEscape(c0, escapedSoFar = 1, seq = 2)
        assertEquals(R.string.coach_l1b_title, c1!!.title)
        assertTrue(CoachRules.showsHand(c1, escapedSoFar = 1))
        val c2 = CoachRules.onEscape(c1, escapedSoFar = 2, seq = 3)
        assertEquals(R.string.coach_l1b_title, c2!!.title)
        assertTrue(CoachRules.showsHand(c2, escapedSoFar = 2))
        // The guide ends after the third escape: no tip, no hand.
        assertNull(CoachRules.onEscape(c2, escapedSoFar = CoachRules.GUIDE_HAND_ESCAPES, seq = 4))
        assertFalse(CoachRules.showsHand(c2, escapedSoFar = CoachRules.GUIDE_HAND_ESCAPES))

        assertNull(CoachRules.initialCoach(RunMode.LEVEL, level = 1, coached = true, seq = 5))
        assertNull(CoachRules.initialCoach(RunMode.DAILY, level = 1, coached = false, seq = 6))
    }

    @Test
    fun heartsTipOnLevelTwo_hintTipOnLevelThree_onceEach() {
        val hearts = CoachRules.initialCoach(RunMode.LEVEL, level = 2, coached = true, seq = 1, heartsTaught = false)
        assertEquals(R.string.coach_hearts_title, hearts!!.title)
        assertEquals(CoachTarget.HEARTS, hearts.target)
        assertFalse(CoachRules.showsHand(hearts, escapedSoFar = 0))
        assertNull(CoachRules.onEscape(hearts, escapedSoFar = 1, seq = 2))
        assertNull(CoachRules.initialCoach(RunMode.LEVEL, level = 2, coached = true, seq = 3, heartsTaught = true))

        val hint = CoachRules.initialCoach(RunMode.LEVEL, level = 3, coached = true, seq = 4, hintTaught = false)
        assertEquals(R.string.coach_hint_title, hint!!.title)
        assertEquals(CoachTarget.HINT, hint.target)
        assertNull(CoachRules.onHintUsed(hint))
        assertEquals(hearts, CoachRules.onHintUsed(hearts))
        assertNull(CoachRules.initialCoach(RunMode.LEVEL, level = 3, coached = true, seq = 5, hintTaught = true))

        // Defaults (an upgrading player who never sees them) and later levels show nothing.
        assertNull(CoachRules.initialCoach(RunMode.LEVEL, level = 2, coached = false, seq = 6))
        assertNull(CoachRules.initialCoach(RunMode.LEVEL, level = 4, coached = true, seq = 7, heartsTaught = false, hintTaught = false))
    }

    @Test
    fun blockedLessonEndsTheGuideOnTheNextEscape() {
        val lesson = CoachRules.onBlocked(RunMode.LEVEL, blockedTaught = false, seq = 1)
        assertFalse(CoachRules.showsHand(lesson, escapedSoFar = 1))
        assertNull(CoachRules.onEscape(lesson, escapedSoFar = 1, seq = 2))
    }

    @Test
    fun blockedLessonOnceOnLevelBoards() {
        val first = CoachRules.onBlocked(RunMode.LEVEL, blockedTaught = false, seq = 1)
        assertNotNull(first)
        assertEquals(R.string.coach_blocked_title, first!!.title)
        assertEquals(R.string.coach_blocked_body, first.body)

        val second = CoachRules.onBlocked(RunMode.LEVEL, blockedTaught = true, seq = 2)
        assertNull(second)

        val daily = CoachRules.onBlocked(RunMode.DAILY, blockedTaught = false, seq = 3)
        assertNull(daily)
    }

    @Test
    fun upgradeSkipsLessonsAlreadyLearned() {
        val prefs = Prefs(FakeSharedPreferences()).apply {
            highestCleared = 10
        }
        V11PrefsMigration.applyTo(prefs)
        assertTrue(prefs.blockedTaught)
        assertTrue(prefs.tabsRevealedSeen)
        assertTrue(prefs.cardsRevealedSeen)
        assertTrue(prefs.heroPraised)
        assertTrue(prefs.uiV11Migrated)
    }
}
