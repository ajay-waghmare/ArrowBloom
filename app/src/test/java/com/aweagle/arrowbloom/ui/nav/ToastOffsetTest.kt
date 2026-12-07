package com.aweagle.arrowbloom.ui.nav

import com.aweagle.arrowbloom.ui.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToastOffsetTest {

    @Test
    fun toastOffsets_matchEveryScreenAndBarState() {
        val hubWithBar = toastOffsetFor(Screen.HOME, tabsShown = true)
        assertEquals(108, hubWithBar.bottomDp)
        assertTrue(hubWithBar.includeNavInset)

        val day0Home = toastOffsetFor(Screen.HOME, tabsShown = false)
        assertEquals(24, day0Home.bottomDp)
        assertTrue(day0Home.includeNavInset)

        val game = toastOffsetFor(Screen.GAME, tabsShown = true)
        assertEquals(98, game.bottomDp)
        assertTrue(game.includeNavInset)

        val settings = toastOffsetFor(Screen.SETTINGS, tabsShown = true)
        assertEquals(24, settings.bottomDp)
        assertTrue(settings.includeNavInset)
    }
}
