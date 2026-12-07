package com.aweagle.arrowbloom.ui.layout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowClassTest {

    @Test
    fun `width buckets match S8 breakpoints`() {
        assertEquals(WidthClass.COMPACT, WindowClass.of(360, 780).width)
        assertEquals(WidthClass.COMPACT, WindowClass.of(599, 900).width)
        assertEquals(WidthClass.MEDIUM, WindowClass.of(600, 900).width)
        assertEquals(WidthClass.MEDIUM, WindowClass.of(839, 900).width)
        assertEquals(WidthClass.EXPANDED, WindowClass.of(840, 900).width)
        assertEquals(WidthClass.EXPANDED, WindowClass.of(1280, 800).width)
    }

    @Test
    fun `landscape and game layout selection match S8 rules`() {
        val phone = WindowClass.of(360, 780)
        assertFalse(phone.landscape)
        assertEquals("compact", phone.analyticsName)
        assertEquals(GameLayoutMode.PHONE, GameLayoutSelector.select(phone, 780))

        val portraitTablet = WindowClass.of(840, 1200)
        assertFalse(portraitTablet.landscape)
        assertEquals("expanded", portraitTablet.analyticsName)
        assertEquals(GameLayoutMode.MEDIUM_OR_PORTRAIT_TABLET, GameLayoutSelector.select(portraitTablet, 1200))

        val wideTablet = WindowClass.of(1280, 800)
        assertTrue(wideTablet.landscape)
        assertEquals(GameLayoutMode.WIDE_LANDSCAPE, GameLayoutSelector.select(wideTablet, 800))

        // 50% split screen on phone or tight height (< 480 dp) falls back cleanly.
        assertEquals(GameLayoutMode.MEDIUM_OR_PORTRAIT_TABLET, GameLayoutSelector.select(wideTablet, 420))
    }
}
