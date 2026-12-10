package com.aweagle.arrowbloom.ui.board

import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.ArrowState
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GridPos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rim garden (Ajay picked option 3, 10 Dec 2026): flowers grow just outside the edge each arrow left by. */
class RimGardenTest {

    private fun gone(id: Int, row: Int, col: Int, dir: Direction) =
        Arrow(id = id, head = GridPos(row, col), direction = dir, state = ArrowState.ESCAPED)

    @Test fun rimPoint_sitsJustOutsideTheEdgeTheArrowLeftBy() {
        val e = 1e-4f
        val up = BoardGeometry.rimPoint(GridPos(3, 2), Direction.UP, cols = 6, rows = 7)
        assertEquals(2.5f, up.first, e)
        assertEquals(-BoardGeometry.RIM_OFFSET_CELLS, up.second, e)
        val down = BoardGeometry.rimPoint(GridPos(3, 2), Direction.DOWN, cols = 6, rows = 7)
        assertEquals(7f + BoardGeometry.RIM_OFFSET_CELLS, down.second, e)
        val left = BoardGeometry.rimPoint(GridPos(4, 1), Direction.LEFT, cols = 6, rows = 7)
        assertEquals(-BoardGeometry.RIM_OFFSET_CELLS, left.first, e)
        assertEquals(4.5f, left.second, e)
        val right = BoardGeometry.rimPoint(GridPos(4, 1), Direction.RIGHT, cols = 6, rows = 7)
        assertEquals(6f + BoardGeometry.RIM_OFFSET_CELLS, right.first, e)
    }

    @Test fun arrowsThroughOnePoint_shareOneBiggerFlower() {
        // Two arrows leave upward through column 1 (from different rows), one leaves right through row 0.
        val flowers = BoardGeometry.rimFlowers(
            listOf(gone(1, 2, 1, Direction.UP), gone(7, 5, 1, Direction.UP), gone(3, 0, 4, Direction.RIGHT)),
            cols = 6,
            rows = 7,
        )
        assertEquals(2, flowers.size)
        val shared = flowers.single { it.count == 2 }
        assertEquals(listOf(1, 7), shared.arrowIds)
        assertTrue(BoardGeometry.rimScale(2) > BoardGeometry.rimScale(1))
        assertEquals(BoardGeometry.RIM_MAX_SCALE, BoardGeometry.rimScale(5), 0f)
    }

    @Test fun theBiggestFlowerFitsInsideTheRim() {
        val extent = BoardGeometry.BLOOM_RADIUS_CELL * BoardGeometry.RIM_MAX_SCALE + BoardGeometry.RIM_OFFSET_CELLS
        assertTrue("flower reaches $extent cells past the edge", extent <= BoardGeometry.RIM_CELLS)
    }

    @Test fun boardOriginAndCell_keepsTheRimFreeOnEverySide() {
        val (cell, ox, oy) = BoardGeometry.boardOriginAndCell(
            width = 700f,
            height = 900f,
            cols = 13,
            rows = 17,
            maxCellPx = 200f,
            rimCells = BoardGeometry.RIM_CELLS,
        )
        val rimPx = BoardGeometry.RIM_CELLS * cell
        assertTrue("left $ox >= $rimPx", ox >= rimPx - 0.01f)
        assertTrue("top $oy >= $rimPx", oy >= rimPx - 0.01f)
        assertTrue("right", 700f - (ox + 13 * cell) >= rimPx - 0.01f)
        assertTrue("bottom", 900f - (oy + 17 * cell) >= rimPx - 0.01f)
        // Without a rim the old sizing is unchanged.
        val (oldCell, _, _) = BoardGeometry.boardOriginAndCell(700f, 900f, 13, 17, 200f)
        assertEquals(minOf(700f / 13f, 900f / 17f), oldCell, 1e-3f)
    }

    @Test fun petalColoursAlternateAlongAnEdge() {
        val flowers = BoardGeometry.rimFlowers(
            listOf(gone(1, 0, 0, Direction.UP), gone(2, 0, 1, Direction.UP)),
            cols = 6,
            rows = 7,
        )
        assertTrue(flowers[0].alt != flowers[1].alt)
    }
}
