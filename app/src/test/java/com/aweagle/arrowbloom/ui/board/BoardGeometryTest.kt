package com.aweagle.arrowbloom.ui.board

import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GridPos
import org.junit.Assert.assertEquals
import org.junit.Test

class BoardGeometryTest {

    @Test
    fun strokeWidthAndHeadSize_matchSpecDirectionA() {
        val k = 30f
        assertEquals(30f * 0.13f, BoardGeometry.strokeWidthPx(k, maxStrokePx = 50f), 1e-4f)
        // Capped at 5 dp equivalent in px
        assertEquals(15f, BoardGeometry.strokeWidthPx(cellPx = 200f, maxStrokePx = 15f), 1e-4f)
        val sw = BoardGeometry.strokeWidthPx(k, 50f)
        assertEquals(sw * 2.3f, BoardGeometry.headLengthPx(sw), 1e-4f)
        assertEquals(sw * 1.4f, BoardGeometry.headHalfWidthPx(sw), 1e-4f)
    }

    @Test
    fun sightlineEnd_reachesBoardEdgeFromAnyCellIncludingBoundary() {
        val cols = 7
        val rows = 9

        assertEquals(7f to 2.5f, BoardGeometry.sightlineEnd(GridPos(2, 6), Direction.RIGHT, cols, rows))
        assertEquals(0f to 2.5f, BoardGeometry.sightlineEnd(GridPos(2, 0), Direction.LEFT, cols, rows))
        assertEquals(3.5f to 0f, BoardGeometry.sightlineEnd(GridPos(0, 3), Direction.UP, cols, rows))
        assertEquals(3.5f to 9f, BoardGeometry.sightlineEnd(GridPos(8, 3), Direction.DOWN, cols, rows))

        assertEquals(7f to 4.5f, BoardGeometry.sightlineEnd(GridPos(4, 1), Direction.RIGHT, cols, rows))
        assertEquals(0f to 4.5f, BoardGeometry.sightlineEnd(GridPos(4, 5), Direction.LEFT, cols, rows))
    }

    @Test
    fun contactPoint_isBlockerCentreMinusPointOneSixCell() {
        val k = 40f
        val right = BoardGeometry.contactPoint(GridPos(2, 3), Direction.RIGHT, k)
        // Centre = (3.5 * 40, 2.5 * 40) = (140, 100); minus 0.16*40 = 6.4 along RIGHT -> (133.6, 100)
        assertEquals(140f - 0.16f * k, right.x, 1e-4f)
        assertEquals(100f, right.y, 1e-4f)

        val up = BoardGeometry.contactPoint(GridPos(2, 3), Direction.UP, k)
        assertEquals(140f, up.x, 1e-4f)
        assertEquals(100f + 0.16f * k, up.y, 1e-4f)
    }

    @Test
    fun bloomRotation_matchesSpecFormula() {
        assertEquals(34, BoardGeometry.bloomRotation(col = 3, row = 5))
        assertEquals(0, BoardGeometry.bloomRotation(col = 0, row = 0))
    }
}
