package com.aweagle.arrowbloom.ui.board

import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.engine.ArrowState
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.GridPos
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawBloom
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawDots

private val ClearedPanelGround = Color(0xFFF1F4FB)

/**
 * Non-interactive cleared board covered in pink signature flowers at each escaped arrow's head,
 * sitting on a flat `#F1F4FB` panel with 16 dp corners and 12 dp padding (Direction A, S3 §3.7).
 */
@Composable
fun ClearedGardenBoard(
    board: Board,
    modifier: Modifier = Modifier,
    bloomRadius: Float = 0.36f,
    ground: Boolean = true,
) {
    // The garden's own petal colour (read here: a CompositionLocal cannot be read inside the draw block).
    val petal = LocalGardenTheme.current.petals.firstOrNull() ?: BoardRenderResources.DefaultPetal
    val boxMod = modifier
        .clearAndSetSemantics {}
        .then(
            if (ground) {
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(ClearedPanelGround)
                    .padding(12.dp)
            } else {
                Modifier
            },
        )

    Box(modifier = boxMod) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val (cell, ox, oy) = BoardGeometry.boardOriginAndCell(
                        width = size.width,
                        height = size.height,
                        cols = board.cols,
                        rows = board.rows,
                        maxCellPx = BoardGeometry.MAX_CELL_DP.dp.toPx(),
                    )
                    val dotRadius = BoardGeometry.dotRadiusPx(cell, BoardGeometry.MAX_DOT_DP.dp.toPx())
                    val bloomRadPx = cell * bloomRadius
                    val resources = BoardRenderResources(bloomRadPx, petal)
                    val escapedArrows = board.arrows.values.filter { it.state == ArrowState.ESCAPED }
                    val heads = if (escapedArrows.isNotEmpty()) escapedArrows.map { it.head } else board.arrows.values.map { it.head }
                    val headSet = HashSet<GridPos>(heads.size).apply { addAll(heads) }

                    onDrawBehind {
                        drawDots(
                            board = board,
                            cellPx = cell,
                            ox = ox,
                            oy = oy,
                            dotRadiusPx = dotRadius,
                            escapedHeads = headSet,
                            quietCells = emptySet(),
                        )
                        for (h in headSet) {
                            drawBloom(
                                cx = ox + (h.col + 0.5f) * cell,
                                cy = oy + (h.row + 0.5f) * cell,
                                cellPx = cell,
                                baseRadiusPx = bloomRadPx,
                                col = h.col,
                                row = h.row,
                                resources = resources,
                            )
                        }
                    }
                },
        ) {}
    }
}
