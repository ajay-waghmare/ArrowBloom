package com.aweagle.arrowbloom.ui.home

import com.aweagle.arrowbloom.data.Prefs

/**
 * Progressive feature reveal rules for Home & overlays (S4 §3.3, Decision D2 & D7).
 * Uses `maxOf(levelsCleared, highestCleared)` so upgrading or restore players never see Day-0 again.
 */
data class HomeReveal(
    val dayZero: Boolean,
    val tabs: Boolean,
    val dailyAndChest: Boolean,
    val adOffers: Boolean,
) {
    companion object {
        fun of(levelsCleared: Int, highestCleared: Int): HomeReveal {
            val progress = maxOf(levelsCleared, highestCleared)
            return HomeReveal(
                dayZero = progress == 0,
                tabs = progress >= 1,
                dailyAndChest = progress >= 3,
                adOffers = progress >= 3,
            )
        }
    }
}

/**
 * Pure one-time migration helper for players upgrading into 1.1.0 (S4 §11).
 */
object V11PrefsMigration {

    data class Snapshot(
        val heroPraised: Boolean,
        val blockedTaught: Boolean,
        val tabsRevealedSeen: Boolean,
        val cardsRevealedSeen: Boolean,
        val uiV11Migrated: Boolean,
    )

    fun migrate(levelsCleared: Int, highestCleared: Int, current: Snapshot): Snapshot {
        if (current.uiV11Migrated) return current
        val progress = maxOf(levelsCleared, highestCleared)
        return Snapshot(
            heroPraised = current.heroPraised || progress > 0,
            blockedTaught = current.blockedTaught || progress >= 3,
            tabsRevealedSeen = current.tabsRevealedSeen || progress >= 1,
            cardsRevealedSeen = current.cardsRevealedSeen || progress >= 3,
            uiV11Migrated = true,
        )
    }

    fun applyTo(prefs: Prefs) {
        if (!prefs.dailyClearedOnce && prefs.dailyHistory().isNotEmpty()) {
            prefs.dailyClearedOnce = true
        }
        if (prefs.uiV11Migrated) return
        val next = migrate(
            levelsCleared = prefs.levelsCleared,
            highestCleared = prefs.highestCleared,
            current = Snapshot(
                heroPraised = prefs.heroPraised,
                blockedTaught = prefs.blockedTaught,
                tabsRevealedSeen = prefs.tabsRevealedSeen,
                cardsRevealedSeen = prefs.cardsRevealedSeen,
                uiV11Migrated = false,
            ),
        )
        prefs.heroPraised = next.heroPraised
        prefs.blockedTaught = next.blockedTaught
        prefs.tabsRevealedSeen = next.tabsRevealedSeen
        prefs.cardsRevealedSeen = next.cardsRevealedSeen
        prefs.uiV11Migrated = next.uiV11Migrated
    }
}
