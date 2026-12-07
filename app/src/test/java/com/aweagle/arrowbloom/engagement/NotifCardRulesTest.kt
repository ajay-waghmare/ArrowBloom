package com.aweagle.arrowbloom.engagement

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotifCardRulesTest {

    @Test
    fun nothingBeforeFirstDailyClear() {
        assertFalse(
            NotifCardRules.shouldShowHomeCard(
                dailyClearedOnce = false,
                hasPermission = false,
                notificationsOn = true,
                dismissed = false,
                firstOpenDay = 100L,
                today = 105L,
                shownCount = 0,
                lastCardDay = 0L,
            ),
        )
        assertTrue(
            NotifCardRules.shouldShowHomeCard(
                dailyClearedOnce = true,
                hasPermission = false,
                notificationsOn = true,
                dismissed = false,
                firstOpenDay = 100L,
                today = 105L,
                shownCount = 0,
                lastCardDay = 0L,
            ),
        )
    }
}
