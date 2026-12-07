package com.aweagle.arrowbloom.engagement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReturnGiftTest {

    @Test
    fun threeDaysAwayGrantsOnce_twoDaysGrantsNothing() {
        assertNull(ReturnGiftRules.daysAwayForGift(lastActiveDay = 100L, today = 102L, returnGiftDay = 0L))
        assertEquals(3, ReturnGiftRules.daysAwayForGift(lastActiveDay = 100L, today = 103L, returnGiftDay = 0L))
        assertNull(ReturnGiftRules.daysAwayForGift(lastActiveDay = 100L, today = 103L, returnGiftDay = 103L))
    }
}
