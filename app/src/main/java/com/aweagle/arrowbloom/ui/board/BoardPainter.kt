package com.aweagle.arrowbloom.ui.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GridPos
import com.aweagle.arrowbloom.ui.theme.AccentError
import com.aweagle.arrowbloom.ui.theme.DotColor
import com.aweagle.arrowbloom.ui.theme.GridLine
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The flower's centre: a gold ring round a white heart, the same in every garden. */
private val BloomCoreGold = Color(0xFFFFC94D)

/**
 * What the board needs to paint a flower, made once per canvas. Since 9 Dec 2026 (Ajay did not like the
 * pink gradient bloom; Claude, option 1 of the flower options sheet) the flower is flat: five round petals
 * in the garden's own petal colour ([petal], from `GardenPalette.petals`), no gradient, no shine, no
 * shadow, so it matches the flat arrow lines and every garden looks its own.
 */
class BoardRenderResources(val radiusPx: Float, val petal: Color = DefaultPetal) {
    companion object {
        /** Today's pink, for a canvas that has no garden (and as the old default). */
        val DefaultPetal = Color(0xFFFF8FB1)
    }
}

object BoardPainter {

    fun DrawScope.drawGrid(
        board: Board,
        cellPx: Float,
        ox: Float,
        oy: Float,
        strokePx: Float,
    ) {
        val sz = Size(cellPx, cellPx)
        val style = Stroke(strokePx)
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val p = GridPos(r, c)
                if (!board.isPlayable(p)) continue
                drawRect(GridLine, Offset(ox + c * cellPx, oy + r * cellPx), sz, style = style)
            }
        }
    }

    fun DrawScope.drawDots(
        board: Board,
        cellPx: Float,
        ox: Float,
        oy: Float,
        dotRadiusPx: Float,
        escapedHeads: Set<GridPos>,
        quietCells: Set<GridPos>,
        alpha: Float = 1f,
    ) {
        if (alpha <= 0.005f) return
        val col = if (alpha >= 0.999f) DotColor else DotColor.copy(alpha = DotColor.alpha * alpha)
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val p = GridPos(r, c)
                if (!board.isPlayable(p)) continue
                if (board.getArrowAt(p) != null) continue
                if (p in escapedHeads || p in quietCells) continue
                drawCircle(
                    color = col,
                    radius = dotRadiusPx,
                    center = Offset(ox + (c + 0.5f) * cellPx, oy + (r + 0.5f) * cellPx),
                )
            }
        }
    }

    fun DrawScope.drawArrowRest(
        linePath: Path,
        headPath: Path,
        bodyStrokePx: Float,
        lineColor: Color,
        headColor: Color,
        alpha: Float = 1f,
    ) {
        if (alpha <= 0f) return
        drawPath(
            path = linePath,
            color = lineColor,
            alpha = alpha,
            style = Stroke(bodyStrokePx, cap = StrokeCap.Butt, join = StrokeJoin.Miter),
        )
        drawPath(path = headPath, color = headColor, alpha = alpha)
    }

    fun DrawScope.drawArrowPressed(
        linePath: Path,
        headPath: Path,
        headCenter: Offset,
        cellPx: Float,
        bodyStrokePx: Float,
        accent: Color,
        reduceMotion: Boolean,
    ) {
        if (!reduceMotion) {
            translate(left = 0f, top = cellPx * 0.08f) {
                drawPath(
                    path = linePath,
                    color = accent,
                    alpha = 0.20f,
                    style = Stroke(cellPx * 0.21f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = headPath,
                    color = accent,
                    alpha = 0.20f,
                )
            }
        }
        drawPath(
            path = linePath,
            color = accent,
            alpha = 0.13f,
            style = Stroke(cellPx * 0.50f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(color = accent, radius = cellPx * 0.28f, center = headCenter, alpha = 0.13f)
        drawPath(
            path = linePath,
            color = accent,
            style = Stroke(bodyStrokePx, cap = StrokeCap.Butt, join = StrokeJoin.Miter),
        )
        drawPath(path = headPath, color = accent)
    }

    fun DrawScope.drawHint(
        linePath: Path,
        headPath: Path,
        arrow: Arrow,
        cellPx: Float,
        ox: Float,
        oy: Float,
        bodyStrokePx: Float,
        accent: Color,
        pulseScale: Float,
        pulseAlpha: Float,
    ) {
        val hx = ox + (arrow.head.col + 0.5f) * cellPx
        val hy = oy + (arrow.head.row + 0.5f) * cellPx
        drawPath(
            path = linePath,
            color = accent,
            alpha = 0.17f * pulseAlpha,
            style = Stroke(cellPx * 0.60f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(
            color = accent,
            radius = cellPx * 0.34f,
            center = Offset(hx, hy),
            alpha = 0.17f * pulseAlpha,
        )
        drawPath(
            path = linePath,
            color = accent,
            style = Stroke(bodyStrokePx, cap = StrokeCap.Butt, join = StrokeJoin.Miter),
        )
        drawPath(path = headPath, color = accent)

        val ringCenter = Offset(
            x = hx + arrow.direction.dCol * cellPx * 0.10f,
            y = hy + arrow.direction.dRow * cellPx * 0.10f,
        )
        drawCircle(
            color = accent,
            radius = cellPx * 0.52f * pulseScale,
            center = ringCenter,
            alpha = 0.45f * pulseAlpha,
            style = Stroke(cellPx * 0.05f),
        )
        drawCircle(
            color = accent,
            radius = cellPx * 0.66f * pulseScale,
            center = ringCenter,
            alpha = 0.22f * pulseAlpha,
            style = Stroke(cellPx * 0.035f),
        )
    }

    fun DrawScope.drawBlockedTrace(
        linePath: Path,
        headPath: Path,
        headCenter: Offset,
        blockerCell: GridPos,
        dir: Direction,
        cellPx: Float,
        ox: Float,
        oy: Float,
        bodyStrokePx: Float,
        fadeAlpha: Float,
        reduceMotion: Boolean,
        tracePath: Path,
        dashEffect: PathEffect,
    ) {
        if (fadeAlpha <= 0f) return
        val backShiftX = -dir.dCol * cellPx * 0.10f
        val backShiftY = -dir.dRow * cellPx * 0.10f

        translate(left = backShiftX, top = backShiftY) {
            if (reduceMotion) {
                drawPath(
                    path = linePath,
                    color = AccentError,
                    alpha = 0.20f * fadeAlpha,
                    style = Stroke(cellPx * 0.50f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
            drawPath(
                path = linePath,
                color = AccentError,
                alpha = fadeAlpha,
                style = Stroke(bodyStrokePx, cap = StrokeCap.Butt, join = StrokeJoin.Miter),
            )
            drawPath(path = headPath, color = AccentError, alpha = fadeAlpha)
        }

        val tipShift = BoardGeometry.headLengthPx(bodyStrokePx) - cellPx * 0.02f
        val tipX = headCenter.x + backShiftX + dir.dCol * tipShift
        val tipY = headCenter.y + backShiftY + dir.dRow * tipShift
        val contact = BoardGeometry.contactPoint(blockerCell, dir, cellPx, ox, oy)
        val endX = contact.x - dir.dCol * cellPx * 0.34f
        val endY = contact.y - dir.dRow * cellPx * 0.34f

        val dotAhead = (endX - tipX) * dir.dCol + (endY - tipY) * dir.dRow
        if (dotAhead > 2f) {
            tracePath.rewind()
            tracePath.moveTo(tipX, tipY)
            tracePath.lineTo(endX, endY)
            drawPath(
                path = tracePath,
                color = AccentError,
                alpha = 0.45f * fadeAlpha,
                style = Stroke(
                    width = cellPx * 0.06f,
                    cap = StrokeCap.Round,
                    pathEffect = dashEffect,
                ),
            )
        }

        // Half starburst: 4 rays at +-52 deg and +-105 deg from the backward direction + dot.
        val anglesDeg = floatArrayOf(-105f, -52f, 52f, 105f)
        val rayInner = cellPx * 0.10f
        val rayOuter = cellPx * 0.27f
        val rayWidth = cellPx * 0.065f
        val dx = dir.dCol.toFloat()
        val dy = dir.dRow.toFloat()
        for (deg in anglesDeg) {
            val rad = deg * (PI.toFloat() / 180f)
            val cosR = cos(rad)
            val sinR = sin(rad)
            val ux = -dx * cosR + dy * sinR
            val uy = -dx * sinR - dy * cosR
            drawLine(
                color = AccentError,
                start = Offset(contact.x + ux * rayInner, contact.y + uy * rayInner),
                end = Offset(contact.x + ux * rayOuter, contact.y + uy * rayOuter),
                strokeWidth = rayWidth,
                cap = StrokeCap.Round,
                alpha = fadeAlpha,
            )
        }
        drawCircle(
            color = AccentError,
            radius = cellPx * 0.06f,
            center = contact,
            alpha = fadeAlpha,
        )
    }

    fun DrawScope.drawBloom(
        cx: Float,
        cy: Float,
        cellPx: Float,
        baseRadiusPx: Float,
        col: Int,
        row: Int,
        resources: BoardRenderResources,
        scale: Float = 1f,
        alpha: Float = 1f,
        petal: Color = resources.petal,
    ) {
        if (alpha <= 0.005f || scale <= 0.005f) return
        // Flat garden blossom (9 Dec 2026): five round petals in the garden's petal colour round a gold ring
        // and a white heart. Petals overlap a little so the flower reads as one shape even at 4 dp.
        val r = baseRadiusPx * scale
        val rotBase = BoardGeometry.bloomRotation(col, row).toFloat()
        val petalCenter = Offset(0f, -r * 0.5f)
        val petalRadius = r * 0.46f
        // A hairline in a deeper tone of the petal keeps a pale petal visible on a board of the same tint.
        val edge = Stroke(width = (cellPx * 0.012f).coerceAtLeast(1f))
        val edgeColor = lerp(petal, Color(0xFF1D2A4D), 0.22f)
        translate(left = cx, top = cy) {
            rotate(rotBase, pivot = Offset.Zero) {
                for (i in 0 until 5) {
                    rotate(i * 72f, pivot = Offset.Zero) {
                        drawCircle(color = petal, radius = petalRadius, center = petalCenter, alpha = alpha)
                    }
                }
                for (i in 0 until 5) {
                    rotate(i * 72f, pivot = Offset.Zero) {
                        drawCircle(
                            color = edgeColor,
                            radius = petalRadius,
                            center = petalCenter,
                            alpha = 0.35f * alpha,
                            style = edge,
                        )
                    }
                }
                // Re-fill the petals so only their outer edge keeps the hairline, not the overlaps.
                for (i in 0 until 5) {
                    rotate(i * 72f, pivot = Offset.Zero) {
                        drawCircle(
                            color = petal,
                            radius = petalRadius - edge.width,
                            center = petalCenter,
                            alpha = alpha,
                        )
                    }
                }
            }
            drawCircle(color = BloomCoreGold, radius = r * 0.30f, center = Offset.Zero, alpha = alpha)
            drawCircle(color = Color.White, radius = r * 0.14f, center = Offset.Zero, alpha = 0.9f * alpha)
        }
    }

    fun DrawScope.drawSightline(
        arrow: Arrow,
        cellPx: Float,
        ox: Float,
        oy: Float,
        cols: Int,
        rows: Int,
        bodyStrokePx: Float,
        accent: Color,
        rayPath: Path,
        chevronPath: Path,
        dotEffect: PathEffect,
    ) {
        val dx = arrow.direction.dCol.toFloat()
        val dy = arrow.direction.dRow.toFloat()
        val hx = ox + (arrow.head.col + 0.5f) * cellPx
        val hy = oy + (arrow.head.row + 0.5f) * cellPx
        val tipDist = BoardGeometry.headLengthPx(bodyStrokePx)
        val startX = hx + dx * (tipDist + cellPx * 0.18f)
        val startY = hy + dy * (tipDist + cellPx * 0.18f)

        val (endGx, endGy) = BoardGeometry.sightlineEnd(arrow.head, arrow.direction, cols, rows)
        val edgeX = ox + endGx * cellPx
        val edgeY = oy + endGy * cellPx

        val forwardDot = (edgeX - startX) * dx + (edgeY - startY) * dy
        if (forwardDot > 0f) {
            rayPath.rewind()
            rayPath.moveTo(startX, startY)
            rayPath.lineTo(edgeX, edgeY)
            drawPath(
                path = rayPath,
                color = accent,
                alpha = 0.80f,
                style = Stroke(
                    width = cellPx * 0.075f,
                    cap = StrokeCap.Round,
                    pathEffect = dotEffect,
                ),
            )
        }

        val cx2 = edgeX + dx * cellPx * 0.36f
        val cy2 = edgeY + dy * cellPx * 0.36f
        val bx = cx2 - dx * cellPx * 0.17f
        val by = cy2 - dy * cellPx * 0.17f
        val arm = cellPx * 0.20f
        chevronPath.rewind()
        chevronPath.moveTo(bx - dy * arm, by + dx * arm)
        chevronPath.lineTo(cx2, cy2)
        chevronPath.lineTo(bx + dy * arm, by - dx * arm)
        drawPath(
            path = chevronPath,
            color = accent,
            alpha = 0.80f,
            style = Stroke(
                width = cellPx * 0.085f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }

    fun DrawScope.drawRipple(
        center: Offset,
        cellPx: Float,
        progress: Float,
        accent: Color,
    ) {
        val p = progress.coerceIn(0f, 1f)
        drawCircle(
            color = accent,
            radius = cellPx * (0.30f + 0.60f * p),
            center = center,
            alpha = 0.35f * (1f - p),
            style = Stroke(cellPx * 0.05f),
        )
    }

    fun DrawScope.drawTapMarker(
        pos: GridPos,
        cellPx: Float,
        ox: Float,
        oy: Float,
        accent: Color,
        pulseScale: Float,
    ) {
        val center = Offset(ox + (pos.col + 0.5f) * cellPx, oy + (pos.row + 0.5f) * cellPx)
        drawCircle(
            color = accent,
            radius = cellPx * 0.60f * pulseScale,
            center = center,
            alpha = 0.35f,
            style = Stroke(cellPx * 0.04f),
        )
        drawCircle(
            color = accent,
            radius = cellPx * 0.38f * pulseScale,
            center = center,
            alpha = 0.16f,
        )
        drawCircle(
            color = Color.White,
            radius = cellPx * 0.12f,
            center = center,
        )
        drawCircle(
            color = accent,
            radius = cellPx * 0.12f,
            center = center,
            style = Stroke(cellPx * 0.05f),
        )
    }

    /**
     * Rim garden (10 Dec 2026): one blossom per exit point just outside the board edge, in the garden's
     * petal colours (alternating along an edge). A point several arrows left through gets one bigger flower.
     * [scaleOf] / [alphaOf] return a running animation value for an arrow id, or null when it has settled;
     * the newest member's animation drives the group (a grown flower eases from its old size).
     */
    fun DrawScope.drawRimBlooms(
        escaped: Collection<Arrow>,
        cols: Int,
        rows: Int,
        cellPx: Float,
        ox: Float,
        oy: Float,
        resources: BoardRenderResources,
        petals: List<Color>,
        scaleOf: (Int) -> Float? = { null },
        alphaOf: (Int) -> Float? = { null },
    ) {
        val flowers = BoardGeometry.rimFlowers(escaped, cols, rows)
        for (f in flowers) {
            val full = BoardGeometry.rimScale(f.count)
            val runningId = f.arrowIds.lastOrNull { scaleOf(it) != null || alphaOf(it) != null }
            val anim = runningId?.let { scaleOf(it) }
            val scale = when {
                anim == null -> full
                f.count == 1 -> anim
                else -> {
                    val before = BoardGeometry.rimScale(f.count - 1)
                    before + (full - before) * anim.coerceAtLeast(0f)
                }
            }
            val alpha = if (f.count == 1) runningId?.let { alphaOf(it) } ?: 1f else 1f
            val petal = when {
                petals.isEmpty() -> resources.petal
                petals.size == 1 -> petals[0]
                else -> petals[f.alt % 2]
            }
            drawBloom(
                cx = ox + f.gx * cellPx,
                cy = oy + f.gy * cellPx,
                cellPx = cellPx,
                baseRadiusPx = resources.radiusPx,
                col = f.col,
                row = f.row,
                resources = resources,
                scale = scale,
                alpha = alpha,
                petal = petal,
            )
        }
    }
}
