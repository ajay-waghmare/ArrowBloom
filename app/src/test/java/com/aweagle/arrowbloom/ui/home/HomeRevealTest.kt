package com.aweagle.arrowbloom.ui.home

import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.testutil.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRevealTest {

    @Test
    fun dayZeroWhenNothingCleared() {
        val r = HomeReveal.of(levelsCleared = 0, highestCleared = 0)
        assertTrue(r.dayZero)
        assertFalse(r.tabs)
        assertFalse(r.dailyAndChest)
        assertFalse(r.adOffers)
    }

    @Test
    fun tabsAfterLevelOne() {
        val r = HomeReveal.of(levelsCleared = 1, highestCleared = 1)
        assertFalse(r.dayZero)
        assertTrue(r.tabs)
        assertFalse(r.dailyAndChest)
        assertFalse(r.adOffers)
    }

    @Test
    fun cardsAtLevelThree() {
        val before = HomeReveal.of(levelsCleared = 2, highestCleared = 2)
        assertFalse(before.dailyAndChest)
        assertFalse(before.adOffers)

        val atThree = HomeReveal.of(levelsCleared = 3, highestCleared = 3)
        assertTrue(atThree.dailyAndChest)
        assertTrue(atThree.adOffers)
    }

    @Test
    fun upgradeUsesHighestCleared() {
        val r = HomeReveal.of(levelsCleared = 0, highestCleared = 46)
        assertFalse(r.dayZero)
        assertTrue(r.tabs)
        assertTrue(r.dailyAndChest)
        assertTrue(r.adOffers)

        val prefs = Prefs(FakeSharedPreferences()).apply {
            highestCleared = 46
        }
        V11PrefsMigration.applyTo(prefs)
        assertTrue(prefs.heroPraised)
        assertTrue(prefs.blockedTaught)
        assertTrue(prefs.tabsRevealedSeen)
        assertTrue(prefs.cardsRevealedSeen)
        assertTrue(prefs.uiV11Migrated)
        assertEquals(HomeReveal.of(0, 46), r)
    }
}
