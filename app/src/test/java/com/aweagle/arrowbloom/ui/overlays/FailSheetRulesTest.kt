package com.aweagle.arrowbloom.ui.overlays

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FailSheetRulesTest {

    @Test
    fun reviveGuards_adLevelGate_maxRevives_andCoinAffordability() {
        assertFalse(FailSheetRules.shouldShowAdRevive(adOffers = false, adsEnabled = true, revivesUsed = 0, maxRevives = 3))
        assertTrue(FailSheetRules.shouldShowAdRevive(adOffers = true, adsEnabled = true, revivesUsed = 0, maxRevives = 3))
        assertFalse(FailSheetRules.shouldShowReviveRow(revivesUsed = 3, maxRevives = 3))
        assertFalse(FailSheetRules.canAffordCoinRevive(coins = 100))
        assertTrue(FailSheetRules.canAffordCoinRevive(coins = 150))
    }
}
