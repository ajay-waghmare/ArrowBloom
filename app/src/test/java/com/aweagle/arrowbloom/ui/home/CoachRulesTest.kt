package com.aweagle.arrowbloom.ui.home

import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.testutil.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachRulesTest {

    @Test
    fun levelOneCoachUntilFirstEscape() {
        val c0 = CoachRules.initialCoach(RunMode.LEVEL, level = 1, coached = false, seq = 1)
        assertNotNull(c0)
        assertEquals(R.string.coach_l1_title, c0!!.title)
        assertEquals(R.string.coach_l1_body, c0.body)

        val afterEscape = CoachRules.onEscape()
        assertNull(afterEscape)

        assertNull(CoachRules.initialCoach(RunMode.LEVEL, level = 2, coached = false, seq = 2))
        assertNull(CoachRules.initialCoach(RunMode.LEVEL, level = 1, coached = true, seq = 3))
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
