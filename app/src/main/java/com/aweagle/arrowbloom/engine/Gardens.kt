package com.aweagle.arrowbloom.engine

import androidx.annotation.StringRes
import com.aweagle.arrowbloom.R
import kotlin.math.roundToInt

/**
 * A chapter of the Journey: twenty levels that share a palette and a difficulty curve.
 * Inside a garden the board grows from [colsStart] to [colsEnd] columns, bodies get longer
 * and the board fills up. Every fifth level takes a shape (heart, flower, diamond, circle).
 */
data class Garden(
    val index: Int,
    @StringRes val nameRes: Int,
    val tier: Int = 1,
    val firstLevel: Int,
    val lastLevel: Int,
    val colsStart: Int,
    val colsEnd: Int,
    val minLength: Int,
    val maxLengthStart: Int,
    val maxLengthEnd: Int,
    val fillStart: Float,
    val fillEnd: Float,
    val straightness: Float,
    val attempts: Int,
    val inwardBias: Float = 0.6f,
) {
    val isEndless: Boolean get() = lastLevel == Int.MAX_VALUE
    val levelCount: Int get() = if (isEndless) Int.MAX_VALUE else lastLevel - firstLevel + 1

    /** 1-based position of [level] inside this garden. */
    fun positionOf(level: Int): Int = (level - firstLevel + 1).coerceAtLeast(1)
}

object Gardens {

    const val LEVELS_PER_GARDEN = 20
    const val CAMPAIGN_LEVELS = 2000
    const val TOTAL_STRUCTURED_GARDENS = CAMPAIGN_LEVELS / LEVELS_PER_GARDEN
    private const val ROWS_PER_COL = 1.34f
    private val EARLY_SHAPES = listOf(BoardShape.HEART, BoardShape.FLOWER, BoardShape.DIAMOND, BoardShape.CIRCLE)
    private val ADVANCED_SHAPES = listOf(
        BoardShape.HEART,
        BoardShape.FLOWER,
        BoardShape.DIAMOND,
        BoardShape.CIRCLE,
        BoardShape.LOTUS,
        BoardShape.CROWN,
        BoardShape.BUTTERFLY,
    )

    private val ROTATING_GARDEN_NAMES = listOf(
        R.string.garden_meadow,
        R.string.garden_orchard,
        R.string.garden_lagoon,
        R.string.garden_dusk,
        R.string.garden_aurora,
        R.string.garden_sakura,
        R.string.garden_bamboo,
        R.string.garden_terracotta,
        R.string.garden_lavender,
        R.string.garden_amber,
        R.string.garden_moonlight,
        R.string.garden_infinite,
    )

    private val CORE_EARLY: List<Garden> = listOf(
        Garden(0, R.string.garden_meadow, 1, 1, 20, colsStart = 5, colsEnd = 8, minLength = 2, maxLengthStart = 3, maxLengthEnd = 5, fillStart = 0.55f, fillEnd = 0.75f, straightness = 0.6f, attempts = 1, inwardBias = 0.60f),
        Garden(1, R.string.garden_orchard, 1, 21, 40, colsStart = 7, colsEnd = 9, minLength = 2, maxLengthStart = 5, maxLengthEnd = 6, fillStart = 0.74f, fillEnd = 0.82f, straightness = 0.55f, attempts = 2, inwardBias = 0.60f),
        Garden(2, R.string.garden_lagoon, 1, 41, 60, colsStart = 8, colsEnd = 10, minLength = 3, maxLengthStart = 6, maxLengthEnd = 8, fillStart = 0.8f, fillEnd = 0.86f, straightness = 0.5f, attempts = 3, inwardBias = 0.60f),
        Garden(3, R.string.garden_dusk, 1, 61, 80, colsStart = 9, colsEnd = 11, minLength = 3, maxLengthStart = 7, maxLengthEnd = 9, fillStart = 0.82f, fillEnd = 0.88f, straightness = 0.5f, attempts = 3, inwardBias = 0.60f),
        Garden(4, R.string.garden_aurora, 1, 81, 100, colsStart = 10, colsEnd = 12, minLength = 3, maxLengthStart = 8, maxLengthEnd = 10, fillStart = 0.84f, fillEnd = 0.9f, straightness = 0.45f, attempts = 4, inwardBias = 0.62f),
    )

    private fun buildExtendedGarden(index: Int): Garden {
        val first = index * LEVELS_PER_GARDEN + 1
        val last = (index + 1) * LEVELS_PER_GARDEN
        // Smooth progressive curve from Chapter 5 (L101) up to Chapter 99 (L2000).
        val p = ((index - 5).toFloat() / (TOTAL_STRUCTURED_GARDENS - 6).toFloat()).coerceIn(0f, 1f)
        val colsStart = (11 + (p * 2.5f)).roundToInt().coerceIn(11, 13)
        val colsEnd = (12 + (p * 2.1f)).roundToInt().coerceIn(12, 14)
        val maxLenStart = (9 + (p * 5.0f)).roundToInt().coerceIn(9, 14)
        val maxLenEnd = (11 + (p * 7.0f)).roundToInt().coerceIn(11, 18)
        val fillStart = 0.88f + p * 0.05f
        val fillEnd = 0.90f + p * 0.05f
        val straightness = (0.45f - p * 0.19f).coerceAtLeast(0.25f)
        val attempts = when {
            p < 0.35f -> 4
            p < 0.75f -> 5
            else -> 6
        }
        val inwardBias = (0.65f + p * 0.27f).coerceAtMost(0.92f)
        val nameRes = ROTATING_GARDEN_NAMES[index % ROTATING_GARDEN_NAMES.size]
        val tier = (index / 10) + 1
        return Garden(
            index = index,
            nameRes = nameRes,
            tier = tier,
            firstLevel = first,
            lastLevel = last,
            colsStart = colsStart,
            colsEnd = colsEnd,
            minLength = if (p > 0.5f) 4 else 3,
            maxLengthStart = maxLenStart,
            maxLengthEnd = maxLenEnd,
            fillStart = fillStart,
            fillEnd = fillEnd,
            straightness = straightness,
            attempts = attempts,
            inwardBias = inwardBias,
        )
    }

    val ALL: List<Garden> = buildList {
        addAll(CORE_EARLY)
        for (i in 5 until TOTAL_STRUCTURED_GARDENS) add(buildExtendedGarden(i))
        add(
            Garden(
                index = TOTAL_STRUCTURED_GARDENS,
                nameRes = R.string.garden_infinite,
                tier = (TOTAL_STRUCTURED_GARDENS / 10) + 1,
                firstLevel = CAMPAIGN_LEVELS + 1,
                lastLevel = Int.MAX_VALUE,
                colsStart = 13,
                colsEnd = 14,
                minLength = 4,
                maxLengthStart = 14,
                maxLengthEnd = 18,
                fillStart = 0.92f,
                fillEnd = 0.95f,
                straightness = 0.25f,
                attempts = 6,
                inwardBias = 0.92f,
            )
        )
    }

    fun forLevel(level: Int): Garden = ALL.firstOrNull { level in it.firstLevel..it.lastLevel } ?: ALL.last()

    fun shapeFor(level: Int): BoardShape {
        if (level <= 2 || level % 5 != 0) return BoardShape.RECT
        return if (level <= 100) {
            EARLY_SHAPES[(level / 5) % EARLY_SHAPES.size]
        } else {
            ADVANCED_SHAPES[(level / 5) % ADVANCED_SHAPES.size]
        }
    }

    fun configFor(level: Int): LevelConfig {
        val lvl = level.coerceAtLeast(1)
        if (lvl == 1) {
            // The first board teaches the tap: five short arrows, none in another's way.
            return LevelConfig(levelNumber = 1, rows = 6, cols = 5, minLength = 2, maxLength = 3, fill = 0.5f, maxArrows = 5, freeOnly = true)
        }
        val g = forLevel(lvl)
        val t = if (g.isEndless) ((lvl - 1) % 20) / 19f else (lvl - g.firstLevel) / (g.levelCount - 1).toFloat()
        val shape = shapeFor(lvl)
        val rawCols = lerp(g.colsStart, g.colsEnd, t)
        // A shaped board cuts away ~1/3 of cells, so expand slightly while capping at 15 cols for comfortable thumb taps.
        val extra = if (shape == BoardShape.RECT) 0 else if (rawCols >= 14) 1 else 2
        val cols = (rawCols + extra).coerceAtMost(15)
        return LevelConfig(
            levelNumber = lvl,
            rows = (cols * ROWS_PER_COL).roundToInt(),
            cols = cols,
            shape = shape,
            minLength = g.minLength,
            maxLength = lerp(g.maxLengthStart, g.maxLengthEnd, t),
            fill = g.fillStart + (g.fillEnd - g.fillStart) * t,
            straightness = g.straightness,
            attempts = g.attempts,
            inwardBias = g.inwardBias,
        )
    }

    private fun lerp(a: Int, b: Int, t: Float): Int = (a + (b - a) * t.coerceIn(0f, 1f)).roundToInt()
}
