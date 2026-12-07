package com.aweagle.arrowbloom.ui.board

import androidx.compose.ui.geometry.Offset
import com.aweagle.arrowbloom.engine.Board
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.floor

class ZoomMathTest {

    @Test
    fun scale_isClampedBetweenOneAndTwoPointFour() {
        assertEquals(1f, ZoomMath.clampScale(0.5f), 1e-4f)
        assertEquals(1.75f, ZoomMath.clampScale(1.75f), 1e-4f)
        assertEquals(2.4f, ZoomMath.clampScale(4.0f), 1e-4f)
    }

    @Test
    fun pan_isClampedSoBoardNeverLeavesViewport() {
        val w = 700f
        val h = 900f
        assertEquals(Offset.Zero, ZoomMath.clampOffset(Offset(50f, -50f), scale = 1f, w, h))

        val clamped = ZoomMath.clampOffset(Offset(100f, -2000f), scale = 2f, w, h)
        assertEquals(0f, clamped.x, 1e-3f)
        assertEquals(-900f, clamped.y, 1e-3f)
    }

    @Test
    fun inverseTransform_mapsTapBackToExactCellAtOneTwoAndMaxZoom() {
        val w = 700f
        val h = 900f
        val cols = 7
        val rows = 9
        val (cell, ox, oy) = BoardGeometry.boardOriginAndCell(w, h, cols, rows, maxCellPx = 200f)
        val targetCol = 4
        val targetRow = 6
        val boardPt = Offset(ox + (targetCol + 0.5f) * cell, oy + (targetRow + 0.5f) * cell)

        val cases = listOf(
            1f to Offset.Zero,
            2f to Offset(-240f, -380f),
            2.4f to ZoomMath.clampOffset(Offset(-710f, -1100f), 2.4f, w, h),
        )
        for ((scale, offset) in cases) {
            val screenTap = Offset(boardPt.x * scale + offset.x, boardPt.y * scale + offset.y)
            val mappedBoard = ZoomMath.screenToBoard(screenTap, scale, offset)
            val mappedCol = floor((mappedBoard.x - ox) / cell).toInt()
            val mappedRow = floor((mappedBoard.y - oy) / cell).toInt()
            assertEquals("Wrong col at scale=$scale", targetCol, mappedCol)
            assertEquals("Wrong row at scale=$scale", targetRow, mappedRow)
        }
    }
}
