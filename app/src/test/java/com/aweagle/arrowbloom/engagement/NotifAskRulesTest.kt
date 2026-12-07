package com.aweagle.arrowbloom.engagement

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotifAskRulesTest {

    @Test
    fun asksOnlyAfterFirstDaily_sevenDaysApart_maxThreeTimes() {
        assertFalse(NotifAskRules.shouldShow(false, false, -1, 0, 0L, 100L))
        assertTrue(NotifAskRules.shouldShow(true, false, -1, 0, 0L, 100L))
        assertFalse(NotifAskRules.shouldShow(true, false, -1, 1, 100L, 106L))
        assertTrue(NotifAskRules.shouldShow(true, false, -1, 1, 100L, 107L))
        assertFalse(NotifAskRules.shouldShow(true, false, -1, 3, 100L, 120L))
        assertFalse(NotifAskRules.shouldShow(true, true, -1, 0, 0L, 100L))
        assertFalse(NotifAskRules.shouldShow(true, false, WinBackScheduler.REMINDER_OFF_MINUTE, 0, 0L, 100L))
    }
}
