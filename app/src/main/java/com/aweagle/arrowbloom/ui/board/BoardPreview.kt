package com.aweagle.arrowbloom.ui.board

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.cosmetics.ArrowStyle
import com.aweagle.arrowbloom.cosmetics.ArrowStyles
import com.aweagle.arrowbloom.engine.ArrowState
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawArrowRest
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawBloom
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawDots
import com.aweagle.arrowbloom.ui.theme.GardenPalette
import kotlin.math.roundToInt

/**
 * Static rest board snapshot rendered once into a cached [ImageBitmap] (S3 §3.7), used by
 * Home preview tiles with zero per-frame allocations and zero touch semantics.
 */
@Composable
fun BoardPreview(
    board: Board,
    palette: GardenPalette,
    modifier: Modifier = Modifier,
    arrowStyle: ArrowStyle = ArrowStyles.INK,
) {
    Canvas(
        modifier = modifier
            .clearAndSetSemantics {}
            .drawWithCache {
                val w = size.width.roundToInt().coerceAtLeast(1)
                val h = size.height.roundToInt().coerceAtLeast(1)
                val bitmap = ImageBitmap(w, h)
                val canvas = Canvas(bitmap)
                val offscreenScope = CanvasDrawScope()
                val density = this

                offscreenScope.draw(density, layoutDirection, canvas, size) {
                    val insetPx = 6.dp.toPx()
                    val availW = (size.width - insetPx * 2f).coerceAtLeast(1f)
                    val availH = (size.height - insetPx * 2f).coerceAtLeast(1f)
                    val (cell, innerOx, innerOy) = BoardGeometry.boardOriginAndCell(
                        width = availW,
                        height = availH,
                        cols = board.cols,
                        rows = board.rows,
                        maxCellPx = BoardGeometry.MAX_CELL_DP.dp.toPx(),
                    )
                    val ox = insetPx + innerOx
                    val oy = insetPx + innerOy
                    val dotRadius = BoardGeometry.dotRadiusPx(cell, BoardGeometry.MAX_DOT_DP.dp.toPx())
                    val stroke = BoardGeometry.strokeWidthPx(cell, BoardGeometry.MAX_STROKE_DP.dp.toPx())
                    val bodyStroke = stroke * arrowStyle.strokeScale
                    val lineCol = if (arrowStyle == ArrowStyles.INK) palette.ink else arrowStyle.strokeColor
                    val headCol = if (arrowStyle == ArrowStyles.INK) palette.ink else arrowStyle.tipTint
                    val bloomRadPx = cell * BoardGeometry.BLOOM_RADIUS_CELL
                    val resources = BoardRenderResources(bloomRadPx, palette.petals.firstOrNull() ?: BoardRenderResources.DefaultPetal)

                    val escapedHeads = HashSet<com.aweagle.arrowbloom.engine.GridPos>()
                    for (a in board.arrows.values) {
                        if (a.state == ArrowState.ESCAPED) escapedHeads.add(a.head)
                    }
                    drawDots(board, cell, ox, oy, dotRadius, escapedHeads, emptySet())

                    for (pos in escapedHeads) {
                        drawBloom(
                            cx = ox + (pos.col + 0.5f) * cell,
                            cy = oy + (pos.row + 0.5f) * cell,
                            cellPx = cell,
                            baseRadiusPx = bloomRadPx,
                            col = pos.col,
                            row = pos.row,
                            resources = resources,
                        )
                    }

                    val linePath = Path()
                    val headPath = Path()
                    for (arrow in board.arrows.values) {
                        if (arrow.state == ArrowState.ESCAPED) continue
                        BoardGeometry.buildRestArrowPaths(arrow, cell, ox, oy, bodyStroke, linePath, headPath)
                        drawArrowRest(linePath, headPath, bodyStroke, lineCol, headCol)
                    }
                }

                onDrawBehind {
                    drawImage(bitmap, dstSize = IntSize(w, h))
                }
            },
    ) {}
}
