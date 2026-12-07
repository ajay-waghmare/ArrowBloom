package com.aweagle.arrowbloom.audio

enum class HapticType { NONE, TICK, DOUBLE, HEAVY, ESCAPE_BUZZ }

/** Every event row from S2 §3.1. */
enum class SoundEvent {
    PRESS_ARROW,
    ESCAPE,
    CHAIN_GROW,
    CHAIN_TIER,
    BLOCKED_TAP,
    HINT,
    BOARD_CLEAR,
    STAR_LAND,
    COIN_TICK,
    FIRST_CLEAR,
    DAILY_CLEAR,
    STREAK_MILESTONE,
    REVIVE_CLEAR,
    GARDEN_COMPLETE,
    FAIL,
    CHEST_OPEN,
    UI_BUTTON_PRESS,
}

/** Pure haptic mapping covering every row of S2 §3.1 and escape buzz sizing (§3.2). */
object HapticRules {

    fun forEvent(event: SoundEvent): HapticType = when (event) {
        SoundEvent.PRESS_ARROW -> HapticType.TICK
        SoundEvent.ESCAPE -> HapticType.ESCAPE_BUZZ
        SoundEvent.CHAIN_GROW -> HapticType.NONE
        SoundEvent.CHAIN_TIER -> HapticType.TICK
        SoundEvent.BLOCKED_TAP -> HapticType.DOUBLE
        SoundEvent.HINT -> HapticType.TICK
        SoundEvent.BOARD_CLEAR -> HapticType.HEAVY
        SoundEvent.STAR_LAND -> HapticType.TICK
        SoundEvent.COIN_TICK -> HapticType.NONE
        SoundEvent.FIRST_CLEAR -> HapticType.HEAVY
        SoundEvent.DAILY_CLEAR -> HapticType.HEAVY
        SoundEvent.STREAK_MILESTONE -> HapticType.TICK
        SoundEvent.REVIVE_CLEAR -> HapticType.HEAVY
        SoundEvent.GARDEN_COMPLETE -> HapticType.HEAVY
        SoundEvent.FAIL -> HapticType.NONE
        SoundEvent.CHEST_OPEN -> HapticType.TICK
        SoundEvent.UI_BUTTON_PRESS -> HapticType.TICK
    }

    fun escapeDurationMs(combo: Int): Long = 16L + (combo - 1).coerceIn(0, 6) * 4L
}
