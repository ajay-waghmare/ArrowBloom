package com.aweagle.arrowbloom.ui.home

import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GridPos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenCardTest {

    @Test
    fun nextChestTarget_computesThresholdAndFraction() {
        val progress = nextChestTarget(stars = 24, claimedThresholds = setOf(15), isEndless = false)
        assertNotNull(progress)
        assertEquals(30, progress!!.target)
        assertEquals(0.8f, progress.fraction, 0.0001f)
        assertFalse(progress.ready)
    }

    @Test
    fun nextChestTarget_readyAndNullCases() {
        val ready = nextChestTarget(stars = 35, claimedThresholds = setOf(15), isEndless = false)
        assertNotNull(ready)
        assertEquals(30, ready!!.target)
        assertEquals(1f, ready.fraction, 0.0001f)
        assertTrue(ready.ready)

        assertNull(nextChestTarget(stars = 100, claimedThresholds = setOf(15, 30, 50, 80, 100), isEndless = false))
        assertNull(nextChestTarget(stars = 24, claimedThresholds = emptySet(), isEndless = true))
    }

    @Test
    fun cropBoardForPreview_boundsRowsAndCols() {
        val full = Board(
            rows = 6,
            cols = 9,
            arrows = mapOf(
                1 to Arrow(1, GridPos(1, 3), Direction.RIGHT, listOf(GridPos(1, 1), GridPos(1, 2), GridPos(1, 3))),
                2 to Arrow(2, GridPos(5, 8), Direction.DOWN, listOf(GridPos(4, 8), GridPos(5, 8))),
            ),
        )
        val preview = cropBoardForPreview(full)
        assertEquals(3, preview.rows)
        assertEquals(7, preview.cols)
        assertEquals(1, preview.arrows.size)
        assertNotNull(preview.getArrowById(1))
    }

    @Test
    fun cropBoardForPreview_shiftsWindowWhenTopLeftHasNoIntactArrows() {
        val full = Board(
            rows = 7,
            cols = 7,
            arrows = mapOf(
                // Spans rows 0..4, cannot fit intact in top 3 rows
                1 to Arrow(1, GridPos(0, 0), Direction.UP, listOf(GridPos(4, 0), GridPos(3, 0), GridPos(2, 0), GridPos(1, 0), GridPos(0, 0))),
                // Fits completely in bottom-right 3x7 window (rows 4..6)
                2 to Arrow(2, GridPos(5, 3), Direction.RIGHT, listOf(GridPos(5, 1), GridPos(5, 2), GridPos(5, 3))),
            ),
        )
        val preview = cropBoardForPreview(full)
        assertEquals(3, preview.rows)
        assertEquals(7, preview.cols)
        assertEquals(1, preview.arrows.size)
        assertNotNull(preview.getArrowById(2))
    }
}
