package com.aweagle.arrowbloom.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class HapticRulesTest {

    @Test
    fun mappingCoversEveryEventRowOfSection31() {
        val expected = mapOf(
            SoundEvent.PRESS_ARROW to HapticType.TICK,
            SoundEvent.ESCAPE to HapticType.ESCAPE_BUZZ,
            SoundEvent.CHAIN_GROW to HapticType.NONE,
            SoundEvent.CHAIN_TIER to HapticType.TICK,
            SoundEvent.BLOCKED_TAP to HapticType.DOUBLE,
            SoundEvent.HINT to HapticType.TICK,
            SoundEvent.BOARD_CLEAR to HapticType.HEAVY,
            SoundEvent.STAR_LAND to HapticType.TICK,
            SoundEvent.COIN_TICK to HapticType.NONE,
            SoundEvent.FIRST_CLEAR to HapticType.HEAVY,
            SoundEvent.DAILY_CLEAR to HapticType.HEAVY,
            SoundEvent.STREAK_MILESTONE to HapticType.TICK,
            SoundEvent.REVIVE_CLEAR to HapticType.HEAVY,
            SoundEvent.GARDEN_COMPLETE to HapticType.HEAVY,
            SoundEvent.FAIL to HapticType.NONE,
            SoundEvent.CHEST_OPEN to HapticType.TICK,
            SoundEvent.UI_BUTTON_PRESS to HapticType.TICK,
        )
        assertEquals(SoundEvent.entries.toSet(), expected.keys)
        for ((event, type) in expected) {
            assertEquals("Mismatch for $event", type, HapticRules.forEvent(event))
        }
    }

    @Test
    fun escapeBuzzGrowsWithinExpectedBounds() {
        assertEquals(16L, HapticRules.escapeDurationMs(1))
        assertEquals(20L, HapticRules.escapeDurationMs(2))
        assertEquals(40L, HapticRules.escapeDurationMs(7))
        assertEquals(40L, HapticRules.escapeDurationMs(20))
    }
}
