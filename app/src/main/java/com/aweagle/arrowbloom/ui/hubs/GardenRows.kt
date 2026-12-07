package com.aweagle.arrowbloom.ui.hubs

import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.engine.Garden
import com.aweagle.arrowbloom.engine.Gardens
import com.aweagle.arrowbloom.engine.Scoring

data class GardenRowEntry(
    val garden: Garden,
    val stars: Int,
    val maxStars: Int,
    val claimedChests: Set<Int>,
)

data class GardenRowsModel(
    val foldedCleared: List<GardenRowEntry>,
    val current: GardenRowEntry,
    val nextLocked: Garden?,
    val moreLocked: List<Garden>,
) {
    val moreCount: Int get() = moreLocked.size
}

/**
 * Pure section partition for GardensScreen (S6 §3.1): cleared gardens folded above, one active
 * garden card, next locked garden card, and all later gardens collapsed under [moreLocked].
 */
object GardenRows {

    fun of(
        currentLevel: Int,
        bestStars: Map<Int, Int>,
        claimedChests: Set<String>,
    ): GardenRowsModel {
        val structured = Gardens.ALL.dropLast(1)
        val active = Gardens.forLevel(currentLevel)

        fun buildEntry(g: Garden): GardenRowEntry {
            val stars = if (g.isEndless) 0 else (g.firstLevel..g.lastLevel).sumOf { bestStars[it] ?: 0 }
            val maxStars = if (g.isEndless) 0 else g.levelCount * Scoring.MAX_STARS
            val claimed = Economy.STAR_CHEST_THRESHOLDS.filter { "${g.index}:$it" in claimedChests }.toSet()
            return GardenRowEntry(g, stars, maxStars, claimed)
        }

        if (active.isEndless) {
            return GardenRowsModel(
                foldedCleared = structured.map(::buildEntry),
                current = buildEntry(active),
                nextLocked = null,
                moreLocked = emptyList(),
            )
        }

        val idx = active.index.coerceIn(0, structured.lastIndex)
        val folded = structured.subList(0, idx).map(::buildEntry)
        val current = buildEntry(structured[idx])
        val next = structured.getOrNull(idx + 1)
        val more = if (idx + 2 < structured.size) structured.subList(idx + 2, structured.size) else emptyList()

        return GardenRowsModel(
            foldedCleared = folded,
            current = current,
            nextLocked = next,
            moreLocked = more,
        )
    }
}
