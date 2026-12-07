package com.aweagle.arrowbloom.data

import com.aweagle.arrowbloom.testutil.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefsTest {

    @Test
    fun s1ComfortAndSettingsPrefs_defaultsAndRoundTrip() {
        val sp = FakeSharedPreferences()
        val p1 = Prefs(sp)
        assertFalse(p1.reduceMotion)
        assertFalse(p1.largerText)
        assertTrue(p1.voiceOn)
        assertEquals("", p1.voiceBucket)
        assertFalse(p1.hasExplicitVoiceSetting)
        assertFalse(p1.settingsNewSeen)

        p1.reduceMotion = true
        p1.largerText = true
        p1.voiceOn = false
        p1.voiceBucket = "off"
        p1.settingsNewSeen = true

        val p2 = Prefs(sp)
        assertTrue(p2.reduceMotion)
        assertTrue(p2.largerText)
        assertFalse(p2.voiceOn)
        assertEquals("off", p2.voiceBucket)
        assertTrue(p2.hasExplicitVoiceSetting)
        assertTrue(p2.settingsNewSeen)
    }

    @Test
    fun s4RevealAndHeroPrefs_defaultsAndRoundTrip() {
        val sp = FakeSharedPreferences()
        val p1 = Prefs(sp)
        assertFalse(p1.heroPraised)
        assertFalse(p1.blockedTaught)
        assertFalse(p1.tabsRevealedSeen)
        assertFalse(p1.cardsRevealedSeen)
        assertFalse(p1.uiV11Migrated)

        p1.heroPraised = true
        p1.blockedTaught = true
        p1.tabsRevealedSeen = true
        p1.cardsRevealedSeen = true
        p1.uiV11Migrated = true

        val p2 = Prefs(sp)
        assertTrue(p2.heroPraised)
        assertTrue(p2.blockedTaught)
        assertTrue(p2.tabsRevealedSeen)
        assertTrue(p2.cardsRevealedSeen)
        assertTrue(p2.uiV11Migrated)
    }
}
