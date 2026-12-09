package com.aweagle.arrowbloom.ui.home

import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GridPos

data class ChestProgress(
    val target: Int,
    val fraction: Float,
    val ready: Boolean,
)

/**
 * Pure helper returning the next unclaimed star chest threshold and progress fraction in a garden,
 * or null when endless or when all chests in the garden are claimed (S4 §3.5 & §8).
 */
fun nextChestTarget(
    stars: Int,
    claimedThresholds: Set<Int>,
    isEndless: Boolean,
): ChestProgress? {
    if (isEndless) return null
    val target = Economy.STAR_CHEST_THRESHOLDS.firstOrNull { it !in claimedThresholds } ?: return null
    val fraction = (stars.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    return ChestProgress(target = target, fraction = fraction, ready = stars >= target)
}

/**
 * Crops [board] to a contiguous [maxRows] x [maxCols] region for the Garden Card mini preview.
 * Prefers top-left intact arrows cleanly; only falls back to scanning a richer window or
 * trimming paths if top-left has zero complete arrows, preventing severed stub tails.
 */
fun cropBoardForPreview(
    board: Board,
    maxRows: Int = 3,
    maxCols: Int = 7,
): Board {
    val rows = minOf(board.rows, maxRows).coerceAtLeast(1)
    val cols = minOf(board.cols, maxCols).coerceAtLeast(1)

    fun intactArrowsIn(r0: Int, c0: Int): Map<Int, Arrow> {
        val out = linkedMapOf<Int, Arrow>()
        for ((id, arrow) in board.arrows) {
            if (arrow.body.all { it.row in r0 until (r0 + rows) && it.col in c0 until (c0 + cols) }) {
                out[id] = if (r0 == 0 && c0 == 0) arrow else arrow.copy(
                    head = GridPos(arrow.head.row - r0, arrow.head.col - c0),
                    body = arrow.body.map { GridPos(it.row - r0, it.col - c0) },
                )
            }
        }
        return out
    }

    val topLeftIntact = intactArrowsIn(0, 0)
    if (topLeftIntact.isNotEmpty()) {
        return Board(rows = rows, cols = cols, arrows = topLeftIntact, shape = board.shape)
    }

    var bestWindow: Map<Int, Arrow> = emptyMap()
    for (r0 in 0..(board.rows - rows)) {
        for (c0 in 0..(board.cols - cols)) {
            val candidate = intactArrowsIn(r0, c0)
            if (candidate.size > bestWindow.size) {
                bestWindow = candidate
            }
        }
    }
    if (bestWindow.isNotEmpty()) {
        return Board(rows = rows, cols = cols, arrows = bestWindow, shape = board.shape)
    }

    val cropped = linkedMapOf<Int, Arrow>()
    for ((id, arrow) in board.arrows) {
        val runs = mutableListOf<List<GridPos>>()
        var cur = mutableListOf<GridPos>()
        for (cell in arrow.body) {
            if (cell.row in 0 until rows && cell.col in 0 until cols) {
                cur.add(cell)
            } else if (cur.isNotEmpty()) {
                runs.add(cur)
                cur = mutableListOf()
            }
        }
        if (cur.isNotEmpty()) runs.add(cur)
        val best = runs.firstOrNull { arrow.head in it } ?: runs.maxByOrNull { it.size }
        if (best != null && best.size >= 2) {
            val newHead = if (arrow.head in best) arrow.head else best.last()
            val newDir = if (newHead == arrow.head) {
                arrow.direction
            } else {
                val prev = best[best.lastIndex - 1]
                val dr = (newHead.row - prev.row).coerceIn(-1, 1)
                val dc = (newHead.col - prev.col).coerceIn(-1, 1)
                Direction.entries.firstOrNull { it.dRow == dr && it.dCol == dc } ?: arrow.direction
            }
            cropped[id] = arrow.copy(head = newHead, direction = newDir, body = best)
        }
    }
    return Board(rows = rows, cols = cols, arrows = cropped, shape = board.shape)
}
