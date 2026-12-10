package com.aweagle.arrowbloom.ui.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GridPos
import kotlin.math.hypot
import kotlin.math.min

/**
 * Pure geometry, zoom/pan inverse mapping, gesture state machine, and zero-allocation path
 * builders for the living board (spec S3 §3.1–§3.8).
 */
object BoardGeometry {
    const val STROKE_PER_CELL = 0.13f
    const val MAX_STROKE_DP = 5f
    const val DOT_PER_CELL = 0.075f
    const val MAX_DOT_DP = 3f
    const val MAX_CELL_DP = 64f
    const val HEAD_LENGTH = 2.3f
    const val HEAD_HALF_WIDTH = 1.4f
    const val HEAD_BASE_INSET = 0.25f
    const val TAIL = 0.16f
    const val BLOOM_RADIUS_CELL = 0.30f

    const val MIN_ZOOM = 1f
    const val MAX_ZOOM = 2.4f
    const val ZOOM_PILL_THRESHOLD = 1.05f
    const val ZOOM_ANALYTICS_THRESHOLD = 1.2f

    fun strokeWidthPx(cellPx: Float, maxStrokePx: Float): Float =
        min(cellPx * STROKE_PER_CELL, maxStrokePx)

    fun dotRadiusPx(cellPx: Float, maxDotPx: Float): Float =
        min(cellPx * DOT_PER_CELL, maxDotPx)

    fun headLengthPx(strokeWidth: Float): Float = HEAD_LENGTH * strokeWidth

    fun headHalfWidthPx(strokeWidth: Float): Float = HEAD_HALF_WIDTH * strokeWidth

    /** Deterministic per-cell petal rotation angle in [0, 71] (`kit.js` formula). */
    fun bloomRotation(col: Int, row: Int): Int =
        ((col * 29 + row * 47) % 72 + 72) % 72

    // ----- Rim garden (Ajay picked option 3 of the flower options sheet, 10 Dec 2026) -----
    // The board stays clean: an escaped arrow leaves no flower in its cell. A blossom grows on the board's
    // rim, just outside the edge where the arrow flew out; several exits through one point make one bigger
    // flower; a cleared board is ringed with flowers.

    /** Room kept round the board, in cells, for the rim flowers (centre offset + largest flower radius). */
    const val RIM_CELLS = 0.5f

    /** How far outside the grid edge a rim flower's centre sits, in cells. */
    const val RIM_OFFSET_CELLS = 0.12f

    /** Largest size step for a flower that several arrows share: 0.30 × 1.25 + 0.12 stays inside [RIM_CELLS]. */
    const val RIM_MAX_SCALE = 1.25f

    /** Grid coordinates (in cells, outside `0..cols` / `0..rows`) of the rim flower for an exit from [head]. */
    fun rimPoint(head: GridPos, dir: Direction, cols: Int, rows: Int): Pair<Float, Float> {
        val (ex, ey) = sightlineEnd(head, dir, cols, rows)
        return (ex + dir.dCol * RIM_OFFSET_CELLS) to (ey + dir.dRow * RIM_OFFSET_CELLS)
    }

    /** Size multiplier for a rim flower that [count] arrows flew out through: 1, 1.15, then 1.25. */
    fun rimScale(count: Int): Float = when {
        count <= 1 -> 1f
        count == 2 -> 1.15f
        else -> RIM_MAX_SCALE
    }

    /**
     * One rim flower: grid centre ([gx], [gy]), how many arrows left through it, their ids, and the
     * head cell of the first one (for the petal rotation). [alt] alternates the petal colour along an edge.
     */
    data class RimFlower(
        val gx: Float,
        val gy: Float,
        val count: Int,
        val arrowIds: List<Int>,
        val col: Int,
        val row: Int,
        val alt: Int,
    )

    /** Groups [escaped] arrows by their exit point: one [RimFlower] per point, in a stable order. */
    fun rimFlowers(escaped: Collection<Arrow>, cols: Int, rows: Int): List<RimFlower> {
        if (escaped.isEmpty()) return emptyList()
        val groups = LinkedHashMap<Long, MutableList<Arrow>>()
        for (a in escaped.sortedBy { it.id }) {
            val lane = if (a.direction == Direction.LEFT || a.direction == Direction.RIGHT) a.head.row else a.head.col
            val key = a.direction.ordinal.toLong() * 1_000_000L + lane
            groups.getOrPut(key) { ArrayList(2) }.add(a)
        }
        return groups.values.map { members ->
            val first = members.first()
            val (gx, gy) = rimPoint(first.head, first.direction, cols, rows)
            val lane = if (first.direction == Direction.LEFT || first.direction == Direction.RIGHT) first.head.row else first.head.col
            RimFlower(
                gx = gx,
                gy = gy,
                count = members.size,
                arrowIds = members.map { it.id },
                col = first.head.col,
                row = first.head.row,
                alt = (lane + first.direction.ordinal) % 2,
            )
        }
    }

    /** Grid endpoint along [dir] straight to the board boundary edge (`0..cols`, `0..rows`). */
    fun sightlineEnd(head: GridPos, dir: Direction, cols: Int, rows: Int): Pair<Float, Float> {
        val x = when (dir) {
            Direction.RIGHT -> cols.toFloat()
            Direction.LEFT -> 0f
            Direction.UP, Direction.DOWN -> head.col + 0.5f
        }
        val y = when (dir) {
            Direction.DOWN -> rows.toFloat()
            Direction.UP -> 0f
            Direction.LEFT, Direction.RIGHT -> head.row + 0.5f
        }
        return x to y
    }

    /** Empty/crossed grid cells straight ahead of [head] to suppress dots under an active ray. */
    fun sightlineCells(head: GridPos, dir: Direction, cols: Int, rows: Int): Set<GridPos> {
        val out = HashSet<GridPos>()
        var step = 1
        while (true) {
            val c = head.moved(dir, step)
            if (!c.isInside(rows, cols)) break
            out.add(c)
            step++
        }
        return out
    }

    /**
     * Exact blocked-arrow contact point in board pixels: blocker cell centre shifted `-0.16k`
     * backward against [dir].
     */
    fun contactPoint(
        blockerCell: GridPos,
        dir: Direction,
        cellPx: Float,
        ox: Float = 0f,
        oy: Float = 0f,
    ): Offset {
        val cx = ox + (blockerCell.col + 0.5f) * cellPx
        val cy = oy + (blockerCell.row + 0.5f) * cellPx
        return Offset(
            x = cx - dir.dCol * cellPx * 0.16f,
            y = cy - dir.dRow * cellPx * 0.16f,
        )
    }

    /**
     * Pre-compute cell size + origin centering the [cols]×[rows] board in [width]×[height], keeping
     * [rimCells] cells free on every side (the rim garden; 0 for none). Drawing and hit-testing must pass
     * the same [rimCells] so a tap lands on the arrow that is drawn.
     */
    fun boardOriginAndCell(
        width: Float,
        height: Float,
        cols: Int,
        rows: Int,
        maxCellPx: Float,
        rimCells: Float = 0f,
    ): Triple<Float, Float, Float> {
        val safeCols = cols.coerceAtLeast(1)
        val safeRows = rows.coerceAtLeast(1)
        val rim = rimCells.coerceAtLeast(0f) * 2f
        val cell = min(min(width / (safeCols + rim), height / (safeRows + rim)), maxCellPx)
        val ox = (width - safeCols * cell) / 2f
        val oy = (height - safeRows * cell) / 2f
        return Triple(cell, ox, oy)
    }

    /** Nearest active arrow within 0.62 cells of grid coordinate `(gx, gy)`. */
    fun nearestArrow(board: Board, gx: Float, gy: Float): Int? {
        var best: Int? = null
        var bestDist = 0.62f
        for (a in board.activeArrows) {
            val body = a.body
            if (body.isEmpty()) continue
            var d = dist(gx, gy, body[0].col + 0.5f, body[0].row + 0.5f)
            for (i in 1 until body.size) {
                val ax = body[i - 1].col + 0.5f
                val ay = body[i - 1].row + 0.5f
                val bx = body[i].col + 0.5f
                val by = body[i].row + 0.5f
                d = min(d, distToSegment(gx, gy, ax, ay, bx, by))
            }
            val hx = body[0].col + 0.5f + a.direction.dCol * 0.3f
            val hy = body[0].row + 0.5f + a.direction.dRow * 0.3f
            d = min(d, dist(gx, gy, hx, hy))
            if (d < bestDist) {
                bestDist = d
                best = a.id
            }
        }
        return best
    }

    private fun dist(ax: Float, ay: Float, bx: Float, by: Float): Float = hypot(bx - ax, by - ay)

    private fun distToSegment(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
        val abx = bx - ax
        val aby = by - ay
        val len2 = abx * abx + aby * aby
        if (len2 == 0f) return dist(px, py, ax, ay)
        val t = (((px - ax) * abx + (py - ay) * aby) / len2).coerceIn(0f, 1f)
        return dist(px, py, ax + abx * t, ay + aby * t)
    }

    /**
     * Fills caller-owned [lineOut] and [headOut] paths (after rewinding them) for [arrow] at
     * rest so the draw pass performs zero heap allocations per frame.
     */
    fun buildRestArrowPaths(
        arrow: Arrow,
        cellPx: Float,
        ox: Float,
        oy: Float,
        bodyStrokePx: Float,
        lineOut: Path,
        headOut: Path,
    ) {
        lineOut.rewind()
        headOut.rewind()
        val body = arrow.body
        if (body.size < 2) return

        // Tail is body.last(), head is body[0]. Track starts from tail to head.
        val tail = body.last()
        val prev = body[body.lastIndex - 1]
        val tdx = (prev.col - tail.col).toFloat()
        val tdy = (prev.row - tail.row).toFloat()
        val tLen = hypot(tdx, tdy).coerceAtLeast(1f)
        val tailPxX = ox + (tail.col + 0.5f - (tdx / tLen) * TAIL) * cellPx
        val tailPxY = oy + (tail.row + 0.5f - (tdy / tLen) * TAIL) * cellPx
        lineOut.moveTo(tailPxX, tailPxY)
        for (i in body.lastIndex - 1 downTo 0) {
            val p = body[i]
            lineOut.lineTo(ox + (p.col + 0.5f) * cellPx, oy + (p.row + 0.5f) * cellPx)
        }

        val headX = ox + (arrow.head.col + 0.5f) * cellPx
        val headY = oy + (arrow.head.row + 0.5f) * cellPx
        buildHeadTriangle(headX, headY, arrow.direction, bodyStrokePx, headOut)
    }

    /** Fills [lineOut] & [headOut] for a sliding arrow segment from track arc [fromS] to [toS]. */
    fun buildTrackArrowPaths(
        trackGridX: FloatArray,
        trackGridY: FloatArray,
        trackLen: Int,
        fromS: Float,
        toS: Float,
        dir: Direction,
        cellPx: Float,
        ox: Float,
        oy: Float,
        bodyStrokePx: Float,
        lineOut: Path,
        headOut: Path,
    ) {
        lineOut.rewind()
        headOut.rewind()
        if (trackLen < 2) return

        fun sampleX(s: Float): Float {
            val maxIdx = trackLen - 2
            val i = kotlin.math.floor(s).toInt().coerceIn(0, maxIdx)
            val f = s - i
            return ox + (trackGridX[i] + (trackGridX[i + 1] - trackGridX[i]) * f) * cellPx
        }
        fun sampleY(s: Float): Float {
            val maxIdx = trackLen - 2
            val i = kotlin.math.floor(s).toInt().coerceIn(0, maxIdx)
            val f = s - i
            return oy + (trackGridY[i] + (trackGridY[i + 1] - trackGridY[i]) * f) * cellPx
        }

        lineOut.moveTo(sampleX(fromS), sampleY(fromS))
        var idx = kotlin.math.floor(fromS).toInt() + 1
        while (idx < toS && idx < trackLen) {
            if (idx > fromS) {
                lineOut.lineTo(ox + trackGridX[idx] * cellPx, oy + trackGridY[idx] * cellPx)
            }
            idx++
        }
        val hx = sampleX(toS)
        val hy = sampleY(toS)
        lineOut.lineTo(hx, hy)
        buildHeadTriangle(hx, hy, dir, bodyStrokePx, headOut)
    }

    fun buildHeadTriangle(
        headX: Float,
        headY: Float,
        dir: Direction,
        strokeWidth: Float,
        out: Path,
    ) {
        out.rewind()
        val dx = dir.dCol.toFloat()
        val dy = dir.dRow.toFloat()
        val perpX = -dy
        val perpY = dx
        val tipX = headX + dx * (HEAD_LENGTH * strokeWidth)
        val tipY = headY + dy * (HEAD_LENGTH * strokeWidth)
        val baseX = headX - dx * (HEAD_BASE_INSET * strokeWidth)
        val baseY = headY - dy * (HEAD_BASE_INSET * strokeWidth)
        val half = HEAD_HALF_WIDTH * strokeWidth
        out.moveTo(tipX, tipY)
        out.lineTo(baseX + perpX * half, baseY + perpY * half)
        out.lineTo(baseX - perpX * half, baseY - perpY * half)
        out.close()
    }
}

/** Pure zoom/pan math (`screenPoint = boardPoint * scale + panOffset`). */
object ZoomMath {

    fun clampScale(scale: Float): Float =
        scale.coerceIn(BoardGeometry.MIN_ZOOM, BoardGeometry.MAX_ZOOM)

    fun clampOffset(
        offset: Offset,
        scale: Float,
        viewportWidth: Float,
        viewportHeight: Float,
    ): Offset {
        val minX = (viewportWidth * (1f - scale)).coerceAtMost(0f)
        val minY = (viewportHeight * (1f - scale)).coerceAtMost(0f)
        return Offset(
            x = offset.x.coerceIn(minX, 0f),
            y = offset.y.coerceIn(minY, 0f),
        )
    }

    fun applyTransform(
        currentScale: Float,
        currentOffset: Offset,
        zoomChange: Float,
        panChange: Offset,
        centroid: Offset,
        viewportWidth: Float,
        viewportHeight: Float,
    ): Pair<Float, Offset> {
        val nextScale = clampScale(currentScale * zoomChange)
        val safeOld = currentScale.coerceAtLeast(1f)
        // Keep the board point under [centroid] pinned, then add pan delta and clamp cleanly.
        val boardAnchorX = (centroid.x - currentOffset.x) / safeOld
        val boardAnchorY = (centroid.y - currentOffset.y) / safeOld
        val rawOffset = Offset(
            x = centroid.x - boardAnchorX * nextScale + panChange.x,
            y = centroid.y - boardAnchorY * nextScale + panChange.y,
        )
        return nextScale to clampOffset(rawOffset, nextScale, viewportWidth, viewportHeight)
    }

    /** Inverse transform: maps a screen-space tap inside the viewport back to unscaled board pixels. */
    fun screenToBoard(screenPoint: Offset, scale: Float, offset: Offset): Offset {
        val safeScale = scale.coerceAtLeast(BoardGeometry.MIN_ZOOM)
        return Offset(
            x = (screenPoint.x - offset.x) / safeScale,
            y = (screenPoint.y - offset.y) / safeScale,
        )
    }
}

/**
 * Pure single-loop gesture decision tracker enforcing S3 §3.5:
 * - Finger down + up within touch slop over same arrow -> tap.
 * - Second pointer -> cancel press, no tap.
 * - Drag beyond slop at 1x -> cancel press, no tap, no pan.
 * - Drag beyond slop above 1x -> cancel press, pan, no tap.
 */
class BoardGestureRules {
    enum class Mode { IDLE, PRESSED, PANNING, TRANSFORM_MULTI, CANCELLED }

    var mode: Mode = Mode.IDLE
        private set
    var downX: Float = 0f
        private set
    var downY: Float = 0f
        private set
    var pressedArrowId: Int? = null
        private set

    fun onFirstPointerDown(x: Float, y: Float, arrowId: Int?) {
        mode = Mode.PRESSED
        downX = x
        downY = y
        pressedArrowId = arrowId
    }

    fun onMultiPointerDown() {
        pressedArrowId = null
        mode = Mode.TRANSFORM_MULTI
    }

    /** Returns `true` when panning should move the board. */
    fun onMove(x: Float, y: Float, touchSlop: Float, currentScale: Float): Boolean {
        if (mode == Mode.TRANSFORM_MULTI) return currentScale > 1.01f
        if (mode == Mode.PANNING) return currentScale > 1.01f
        if (mode == Mode.CANCELLED || mode == Mode.IDLE) return false
        if (hypot(x - downX, y - downY) > touchSlop) {
            pressedArrowId = null
            mode = if (currentScale > 1.01f) Mode.PANNING else Mode.CANCELLED
            return mode == Mode.PANNING
        }
        return false
    }

    /** Returns the tapped arrow ID when released cleanly inside slop on the same arrow, or null. */
    fun onLastPointerUp(x: Float, y: Float, touchSlop: Float, releaseArrowId: Int?): Int? {
        val tapped = if (
            mode == Mode.PRESSED &&
            hypot(x - downX, y - downY) <= touchSlop &&
            pressedArrowId != null &&
            releaseArrowId == pressedArrowId
        ) {
            pressedArrowId
        } else {
            null
        }
        reset()
        return tapped
    }

    fun reset() {
        mode = Mode.IDLE
        pressedArrowId = null
    }
}
