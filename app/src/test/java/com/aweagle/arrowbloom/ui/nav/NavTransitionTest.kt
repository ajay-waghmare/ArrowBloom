package com.aweagle.arrowbloom.ui.nav

import com.aweagle.arrowbloom.ui.Screen
import org.junit.Assert.assertEquals
import org.junit.Test

class NavTransitionTest {

    @Test
    fun transitionTable_matchesSpecMatrix() {
        assertEquals(TransitionKind.HUB_CROSSFADE, transitionFor(Screen.HOME, Screen.GARDENS, reduceMotion = false))
        assertEquals(TransitionKind.HUB_CROSSFADE, transitionFor(Screen.QUESTS, Screen.SHOP, reduceMotion = false))

        assertEquals(TransitionKind.SLIDE_FORWARD, transitionFor(Screen.HOME, Screen.GAME, reduceMotion = false))
        assertEquals(TransitionKind.SLIDE_FORWARD, transitionFor(Screen.CALENDAR, Screen.GAME, reduceMotion = false))

        assertEquals(TransitionKind.SLIDE_BACK, transitionFor(Screen.GAME, Screen.HOME, reduceMotion = false))
        assertEquals(TransitionKind.SLIDE_BACK, transitionFor(Screen.GAME, Screen.GARDENS, reduceMotion = false))

        assertEquals(TransitionKind.SETTINGS_UP, transitionFor(Screen.HOME, Screen.SETTINGS, reduceMotion = false))
        assertEquals(TransitionKind.SETTINGS_UP, transitionFor(Screen.GAME, Screen.SETTINGS, reduceMotion = false))

        assertEquals(TransitionKind.SETTINGS_DOWN, transitionFor(Screen.SETTINGS, Screen.HOME, reduceMotion = false))
        assertEquals(TransitionKind.SETTINGS_DOWN, transitionFor(Screen.SETTINGS, Screen.GAME, reduceMotion = false))
    }

    @Test
    fun reduceMotion_forcesFade150ForEveryPair() {
        for (from in Screen.entries) {
            for (to in Screen.entries) {
                assertEquals(
                    "Expected FADE_150 for $from -> $to",
                    TransitionKind.FADE_150,
                    transitionFor(from, to, reduceMotion = true),
                )
            }
        }
    }
}
