package com.aweagle.arrowbloom.ui.overlays

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChestRowTest {

    @Test
    fun chestRow_computesRemainingAndReadyState() {
        val m = chestRowModel(stars = 24, claimedThresholds = setOf(15))
        assertNotNull(m)
        assertEquals(30, m!!.target)
        assertEquals(6, m.remaining)
        assertFalse(m.ready)

        val ready = chestRowModel(stars = 30, claimedThresholds = setOf(15))!!
        assertEquals(30, ready.target)
        assertEquals(0, ready.remaining)
        assertTrue(ready.ready)
    }
}
