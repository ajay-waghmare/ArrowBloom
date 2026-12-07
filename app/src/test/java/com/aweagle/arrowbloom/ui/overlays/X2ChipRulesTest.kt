package com.aweagle.arrowbloom.ui.overlays

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class X2ChipRulesTest {

    @Test
    fun chipVisibility_guardsLevelAdsCoinsAndDoubled() {
        assertTrue(X2ChipRules.shouldShow(adOffers = true, adsEnabled = true, rewardedReady = true, coinsEarned = 50, coinsDoubled = false))
        assertFalse(X2ChipRules.shouldShow(adOffers = false, adsEnabled = true, rewardedReady = true, coinsEarned = 50, coinsDoubled = false))
        assertFalse(X2ChipRules.shouldShow(adOffers = true, adsEnabled = true, rewardedReady = true, coinsEarned = 50, coinsDoubled = true))
        assertFalse(X2ChipRules.shouldShow(adOffers = true, adsEnabled = true, rewardedReady = true, coinsEarned = 0, coinsDoubled = false))
        assertFalse(X2ChipRules.shouldShow(adOffers = true, adsEnabled = false, rewardedReady = true, coinsEarned = 50, coinsDoubled = false))
    }
}
