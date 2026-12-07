package com.aweagle.arrowbloom.ui.layout

import org.junit.Assert.assertEquals
import org.junit.Test

class OrientationRuleTest {

    @Test
    fun `phones keep portrait and sw600 plus rotates freely`() {
        assertEquals(OrientationRule.PORTRAIT, OrientationRule.orientationFor(360))
        assertEquals(OrientationRule.PORTRAIT, OrientationRule.orientationFor(599))
        assertEquals(OrientationRule.UNSPECIFIED, OrientationRule.orientationFor(600))
        assertEquals(OrientationRule.UNSPECIFIED, OrientationRule.orientationFor(840))
    }
}
