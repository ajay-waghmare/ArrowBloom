package com.aweagle.arrowbloom.ui.design

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComfortTest {

    @Test
    fun effectiveReduceMotion_combinesUserSwitchAndZeroSystemScale() {
        assertFalse(effectiveReduceMotion(user = false, systemScale = 1f))
        assertTrue(effectiveReduceMotion(user = false, systemScale = 0f))
        assertTrue(effectiveReduceMotion(user = true, systemScale = 1f))
        assertFalse(effectiveReduceMotion(user = false, systemScale = 0.5f))
    }
}
