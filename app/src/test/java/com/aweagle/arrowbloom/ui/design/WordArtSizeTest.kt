package com.aweagle.arrowbloom.ui.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordArtSizeTest {

    @Test
    fun praiseStrings_matchWidthRuleTable() {
        assertEquals(58, wordArtSize("Nice!", 58, 330))
        assertEquals(50, wordArtSize("Excellent!", 58, 330))
        assertEquals(43, wordArtSize("Unstoppable!", 58, 330))
        assertEquals(55, wordArtSize("Fabulous!", 58, 330))
        assertEquals(33, wordArtSize("What a comeback!", 58, 330))
        assertEquals(46, wordArtSize("Full bloom!", 58, 330))
    }

    @Test
    fun resultNeverExceedsMaxSize_andEmptyReturnsMaxSize() {
        assertEquals(58, wordArtSize("", 58, 330))
        assertEquals(42, wordArtSize("", 42, 330))
        assertTrue(wordArtSize("Go!", 58, 330) <= 58)
        assertTrue(wordArtSize("A very long celebration banner text!", 58, 330) <= 58)
    }
}
