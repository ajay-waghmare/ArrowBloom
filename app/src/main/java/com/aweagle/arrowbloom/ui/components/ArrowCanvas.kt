package com.aweagle.arrowbloom.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aweagle.arrowbloom.cosmetics.ArrowStyle
import com.aweagle.arrowbloom.cosmetics.ArrowStyles
import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.ArrowState
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.CollisionDetector
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GridPos
import com.aweagle.arrowbloom.ui.BlockedEvent
import com.aweagle.arrowbloom.ui.EscapeEvent
import com.aweagle.arrowbloom.ui.LocalReduceMotion
import com.aweagle.arrowbloom.ui.board.BoardGeometry
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawArrowPressed
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawArrowRest
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawBlockedTrace
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawDots
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawHint
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawRimBlooms
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawRipple
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawSightline
import com.aweagle.arrowbloom.ui.board.BoardPainter.drawTapMarker
import com.aweagle.arrowbloom.ui.board.BoardRenderResources
import com.aweagle.arrowbloom.ui.board.BoardZoomPill
import com.aweagle.arrowbloom.ui.board.BoardZoomState
import com.aweagle.arrowbloom.ui.board.ZoomMath
import com.aweagle.arrowbloom.ui.board.boardTransform
import com.aweagle.arrowbloom.ui.board.rememberBoardZoomState
import com.aweagle.arrowbloom.ui.theme.AccentError
import com.aweagle.arrowbloom.ui.theme.GridLine
import com.aweagle.arrowbloom.ui.theme.GardenPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/** How long the slide-and-bump after a wrong tap takes; the view model waits for it. */
fun bumpDurationMs(freeSteps: Int): Long = (280L + 70L * freeSteps).coerceAtMost(900L)

private class Flight(
    val arrow: Arrow,
    val trackX: FloatArray,
    val trackY: FloatArray,
    val trackLen: Int,
    val escape: Boolean,
    val reach: Float,
    val progress: Animatable<Float, AnimationVector1D>,
    val fadeAlpha: Animatable<Float, AnimationVector1D> = Animatable(1f),
)

private class PetalBurst(
    val atCol: Float,
    val atRow: Float,
    val petals: Int,
    var life: Float,
    val maxLife: Float,
)

private class RippleVisual(
    val at: GridPos,
    val progress: Animatable<Float, AnimationVector1D>,
)

private class BlockedVisual(
    val arrow: Arrow,
    val blockerCell: GridPos,
    val quietCells: Set<GridPos>,
    val fadeAlpha: Animatable<Float, AnimationVector1D>,
)

private class CachedArrowPaths(
    val arrow: Arrow,
    val linePath: Path,
    val headPath: Path,
)

private fun buildTrackArrays(arrow: Arrow, ahead: Int): Pair<FloatArray, FloatArray> {
    val body = arrow.body
    val total = body.size + ahead
    val xs = FloatArray(total)
    val ys = FloatArray(total)
    var idx = 0
    for (i in body.indices.reversed()) {
        xs[idx] = body[i].col + 0.5f
        ys[idx] = body[i].row + 0.5f
        idx++
    }
    val hx = arrow.head.col + 0.5f
    val hy = arrow.head.row + 0.5f
    val dx = arrow.direction.dCol.toFloat()
    val dy = arrow.direction.dRow.toFloat()
    for (k in 1..ahead) {
        xs[idx] = hx + dx * k
        ys[idx] = hy + dy * k
        idx++
    }
    return xs to ys
}

/**
 * The living board (S3 Direction A): cached rest geometry (`STROKE_PER_CELL = 0.13`, butt caps,
 * miter joins), persistent signature blooms on escaped heads, finger-down press lift + neutral
 * sightline, blocked trace/starburst, hint halo rings, 1x-2.4x pinch zoom + pan, escape ripple,
 * petal puff, clear bloom cascade, and optional hero tap marker.
 */
@Composable
fun ArrowCanvas(
    board: Board,
    palette: GardenPalette,
    arrowStyle: ArrowStyle = ArrowStyles.INK,
    escapeEvent: EscapeEvent?,
    blockedEvent: BlockedEvent?,
    hintArrowId: Int?,
    guidedArrowId: Int? = null,
    guideHandArrowId: Int? = null,
    showGrid: Boolean,
    contentDescription: String,
    onArrowTapped: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onArrowPressed: (Int?) -> Unit = {},
    zoomState: BoardZoomState? = null,
    tapMarker: GridPos? = null,
    interactive: Boolean = true,
    showZoomPill: Boolean = true,
    onZoomOverThreshold: ((Float) -> Unit)? = null,
    onCascadeTapSkip: () -> Unit = {},
    boardSeq: Long = 0L,
    maxCellDp: Dp = BoardGeometry.MAX_CELL_DP.dp,
) {
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxCellPx = with(density) { maxCellDp.toPx() }
    val effectiveZoom = zoomState ?: rememberBoardZoomState(boardSeq)

    val flights = remember { mutableStateMapOf<Int, Flight>() }
    val petalBursts = remember { mutableStateListOf<PetalBurst>() }
    var burstFrame by remember { mutableLongStateOf(0L) }
    val ripples = remember { mutableStateMapOf<Int, RippleVisual>() }
    val bloomScales = remember { mutableStateMapOf<Int, Animatable<Float, AnimationVector1D>>() }
    val bloomAlphas = remember { mutableStateMapOf<Int, Animatable<Float, AnimationVector1D>>() }
    val blockedVisuals = remember { mutableStateMapOf<Int, BlockedVisual>() }
    var flashId by remember { mutableStateOf<Int?>(null) }
    val flash = remember { Animatable(0f) }
    var pressedArrowId by remember { mutableStateOf<Int?>(null) }
    var hoveredArrowId by remember { mutableStateOf<Int?>(null) }
    val dotsAlpha = remember { Animatable(1f) }
    var cascadeRunning by remember { mutableStateOf(false) }

    LaunchedEffect(boardSeq, interactive) {
        if (!interactive) {
            pressedArrowId = null
            hoveredArrowId = null
            onArrowPressed(null)
        }
        dotsAlpha.snapTo(1f)
        cascadeRunning = false
    }

    LaunchedEffect(escapeEvent?.seq) {
        val ev = escapeEvent ?: return@LaunchedEffect
        val a = ev.arrow
        val ray = CollisionDetector.rayLength(a.head, a.direction, board.rows, board.cols)

        if (reduceMotion) {
            val (tx, ty) = buildTrackArrays(a, 1)
            val f = Flight(a, tx, ty, tx.size, escape = true, reach = 0f, progress = Animatable(0f))
            flights[a.id] = f
            val scaleAnim = Animatable(1f)
            val alphaAnim = Animatable(0f)
            bloomScales[a.id] = scaleAnim
            bloomAlphas[a.id] = alphaAnim
            scope.launch {
                try {
                    f.fadeAlpha.animateTo(0f, tween(150))
                } finally {
                    if (flights[a.id] === f) flights.remove(a.id)
                }
            }
            scope.launch {
                alphaAnim.animateTo(1f, tween(150))
                bloomAlphas.remove(a.id)
                bloomScales.remove(a.id)
            }
        } else {
            val reach = ray + a.body.size + 1.5f
            val duration = (220 + 24 * reach).toInt().coerceAtMost(700)
            val ahead = ceil(reach).toInt() + 2
            val (tx, ty) = buildTrackArrays(a, ahead)
            val flight = Flight(a, tx, ty, tx.size, escape = true, reach = reach, progress = Animatable(0f))
            flights[a.id] = flight

            val scaleAnim = Animatable(0f)
            val alphaAnim = Animatable(1f)
            bloomScales[a.id] = scaleAnim
            bloomAlphas[a.id] = alphaAnim

            // Ripple at head cell on start (S3 §3.3).
            val rip = RippleVisual(a.head, Animatable(0f))
            ripples[a.id] = rip
            scope.launch {
                try {
                    rip.progress.animateTo(1f, tween(350))
                } finally {
                    if (ripples[a.id] === rip) ripples.remove(a.id)
                }
            }

            // Slide arrow along its track.
            scope.launch {
                try {
                    flight.progress.animateTo(1f, tween(duration, easing = FastOutLinearInEasing))
                } finally {
                    if (flights[a.id] === flight) flights.remove(a.id)
                }
            }

            // Rim garden: the flower springs open on the rim as the head crosses the edge (with the petal puff).
            scope.launch {
                delay((duration * sqrt(((ray + 0.5f) / reach).coerceIn(0f, 1f))).toLong())
                scaleAnim.animateTo(1.08f, spring(dampingRatio = 0.55f, stiffness = 460f))
                scaleAnim.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 420f))
                if (!cascadeRunning) {
                    bloomScales.remove(a.id)
                    bloomAlphas.remove(a.id)
                }
            }

            // Petal puff when the head crosses the edge.
            val hx = a.head.col + 0.5f + a.direction.dCol * (ray + 0.5f)
            val hy = a.head.row + 0.5f + a.direction.dRow * (ray + 0.5f)
            val burst = PetalBurst(hx, hy, (5 + ev.combo / 2).coerceIn(5, 9), life = 0f, maxLife = 0.7f)
            scope.launch {
                delay((duration * sqrt(((ray + 0.5f) / reach).coerceIn(0f, 1f))).toLong())
                petalBursts.add(burst)
            }
        }

        // Clear cascade when the final arrow escapes (S3 §3.6).
        if (board.isCompleted && !cascadeRunning) {
            cascadeRunning = true
            val escaped = board.arrows.values.filter { it.state == ArrowState.ESCAPED }
                .sortedBy {
                    hypot(
                        (it.head.col - a.head.col).toFloat(),
                        (it.head.row - a.head.row).toFloat(),
                    )
                }
            if (reduceMotion) {
                scope.launch {
                    dotsAlpha.animateTo(0f, tween(150))
                }
            } else {
                val lastReach = ray + a.body.size + 1.5f
                val waitFlight = ((220 + 24 * lastReach).toInt().coerceAtMost(700) * 0.65f).toLong().coerceAtMost(420L)
                scope.launch {
                    delay(waitFlight)
                    launch { dotsAlpha.animateTo(0f, tween(300)) }
                    escaped.forEachIndexed { idx, escArrow ->
                        val sc = bloomScales.getOrPut(escArrow.id) { Animatable(1f) }
                        launch {
                            delay(idx * 25L)
                            sc.animateTo(1.18f, tween(130, easing = FastOutSlowInEasing))
                            sc.animateTo(1f, tween(130, easing = FastOutSlowInEasing))
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(blockedEvent?.seq) {
        val ev = blockedEvent ?: return@LaunchedEffect
        val a = board.getArrowById(ev.arrowId) ?: return@LaunchedEffect
        val blockerCell = a.head.moved(a.direction, ev.freeSteps + 1)
        val quiet = BoardGeometry.sightlineCells(a.head, a.direction, board.cols, board.rows)
        val bumpMs = bumpDurationMs(ev.freeSteps)

        if (!reduceMotion) {
            val (tx, ty) = buildTrackArrays(a, ev.freeSteps + 2)
            val flight = Flight(a, tx, ty, tx.size, escape = false, reach = ev.freeSteps + 0.3f, progress = Animatable(0f))
            flights[a.id] = flight
            scope.launch {
                try {
                    flight.progress.animateTo(1f, tween(bumpMs.toInt(), easing = LinearEasing))
                } finally {
                    if (flights[a.id] === flight) flights.remove(a.id)
                }
                val bv = BlockedVisual(a, blockerCell, quiet, Animatable(1f))
                blockedVisuals[a.id] = bv
                delay(600L)
                bv.fadeAlpha.animateTo(0f, tween(200))
                if (blockedVisuals[a.id] === bv) blockedVisuals.remove(a.id)
            }
            scope.launch {
                delay(bumpMs / 2)
                flashId = ev.blockerId
                flash.snapTo(1f)
                flash.animateTo(0f, tween(560))
                if (flashId == ev.blockerId) flashId = null
            }
        } else {
            val bv = BlockedVisual(a, blockerCell, quiet, Animatable(1f))
            blockedVisuals[a.id] = bv
            scope.launch {
                delay(600L)
                bv.fadeAlpha.animateTo(0f, tween(150))
                if (blockedVisuals[a.id] === bv) blockedVisuals.remove(a.id)
            }
            scope.launch {
                flashId = ev.blockerId
                flash.snapTo(1f)
                delay(600L)
                flash.animateTo(0f, tween(150))
                if (flashId == ev.blockerId) flashId = null
            }
        }
    }

    val burstsActive = petalBursts.isNotEmpty()
    LaunchedEffect(burstsActive) {
        if (!burstsActive) return@LaunchedEffect
        var last = 0L
        while (petalBursts.isNotEmpty()) {
            withFrameNanos { t ->
                if (last == 0L) last = t
                val dt = ((t - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = t
                for (i in petalBursts.indices.reversed()) {
                    val b = petalBursts[i]
                    b.life += dt
                    if (b.life >= b.maxLife) petalBursts.removeAt(i)
                }
                burstFrame = t
            }
        }
    }

    val activeBeaconId = hintArrowId ?: guidedArrowId
    val hintTransition = rememberInfiniteTransition(label = "hintAndTap")
    val hintRaw by hintTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hintPulse",
    )
    val tapRaw by hintTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tapMarkerPulse",
    )

    val hintPulseScale = if (activeBeaconId != null && !reduceMotion) 1f + 0.08f * hintRaw else 1f
    val hintPulseAlpha = if (activeBeaconId != null && !reduceMotion) 0.70f + 0.30f * hintRaw else 1f
    val tapMarkerScale = if (tapMarker != null && !reduceMotion) tapRaw else 1f

    // FTU guide (10 Dec 2026): a hand that taps the next arrow during Level 1's first moves. It animates
    // only while it shows; with Reduce motion it rests on the arrow without moving.
    val handPainter = rememberVectorPainter(Icons.Filled.TouchApp)
    val handT = remember { Animatable(0f) }
    LaunchedEffect(guideHandArrowId, reduceMotion) {
        handT.snapTo(0f)
        if (guideHandArrowId == null || reduceMotion) return@LaunchedEffect
        while (true) {
            handT.animateTo(1f, tween(1200, easing = LinearEasing))
            handT.snapTo(0f)
        }
    }

    Box(modifier = modifier.clipToBounds()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics { this.contentDescription = contentDescription }
                .onSizeChanged { s ->
                    if (s.width > 0 && s.height > 0) {
                        effectiveZoom.clampForSize(s.width.toFloat(), s.height.toFloat())
                    }
                }
                .boardTransform(
                    zoomState = effectiveZoom,
                    interactive = interactive,
                    hitTestArrow = { boardPos, w, h ->
                        val (cell, ox, oy) = BoardGeometry.boardOriginAndCell(
                            width = w,
                            height = h,
                            cols = board.cols,
                            rows = board.rows,
                            maxCellPx = maxCellPx,
                            rimCells = BoardGeometry.RIM_CELLS,
                        )
                        val gx = (boardPos.x - ox) / cell
                        val gy = (boardPos.y - oy) / cell
                        BoardGeometry.nearestArrow(board, gx, gy)
                    },
                    onPressedArrowChanged = { id ->
                        if (pressedArrowId != id) {
                            pressedArrowId = id
                            onArrowPressed(id)
                        }
                    },
                    onArrowTapped = { id -> onArrowTapped(id) },
                    onCascadeTapSkip = if (board.isCompleted) onCascadeTapSkip else null,
                    onZoomThresholdReached = onZoomOverThreshold,
                    key = board,
                )
                .pointerInput(board, interactive, effectiveZoom, maxCellPx) {
                    if (!interactive) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val first = event.changes.firstOrNull() ?: continue
                            if (first.type != PointerType.Mouse) continue
                            when (event.type) {
                                PointerEventType.Enter, PointerEventType.Move -> {
                                    val boardPos = ZoomMath.screenToBoard(
                                        first.position,
                                        effectiveZoom.scale,
                                        effectiveZoom.offset,
                                    )
                                    val (c, oxH, oyH) = BoardGeometry.boardOriginAndCell(
                                        width = size.width.toFloat(),
                                        height = size.height.toFloat(),
                                        cols = board.cols,
                                        rows = board.rows,
                                        maxCellPx = maxCellPx,
                                        rimCells = BoardGeometry.RIM_CELLS,
                                    )
                                    hoveredArrowId = BoardGeometry.nearestArrow(
                                        board,
                                        (boardPos.x - oxH) / c,
                                        (boardPos.y - oyH) / c,
                                    )
                                }
                                PointerEventType.Exit -> hoveredArrowId = null
                            }
                        }
                    }
                }
                .drawWithCache {
                    val (cell, ox, oy) = BoardGeometry.boardOriginAndCell(
                        width = size.width,
                        height = size.height,
                        cols = board.cols,
                        rows = board.rows,
                        maxCellPx = maxCellPx,
                        rimCells = BoardGeometry.RIM_CELLS,
                    )
                    val stroke = BoardGeometry.strokeWidthPx(cell, BoardGeometry.MAX_STROKE_DP.dp.toPx())
                    val bodyStroke = stroke * arrowStyle.strokeScale
                    val dotRadius = BoardGeometry.dotRadiusPx(cell, BoardGeometry.MAX_DOT_DP.dp.toPx())
                    val bloomRadPx = cell * BoardGeometry.BLOOM_RADIUS_CELL
                    val resources = BoardRenderResources(bloomRadPx, palette.petals.firstOrNull() ?: BoardRenderResources.DefaultPetal)
                    val sightlineDash = PathEffect.dashPathEffect(floatArrayOf(0.1f, 0.21f * cell), 0f)
                    val blockedDash = PathEffect.dashPathEffect(floatArrayOf(0.09f * cell, 0.11f * cell), 0f)

                    val gridPath = if (showGrid) {
                        Path().apply {
                            for (r in 0 until board.rows) {
                                for (c in 0 until board.cols) {
                                    val p = GridPos(r, c)
                                    if (!board.isPlayable(p)) continue
                                    val x = ox + c * cell
                                    val y = oy + r * cell
                                    moveTo(x, y)
                                    lineTo(x + cell, y)
                                    lineTo(x + cell, y + cell)
                                    lineTo(x, y + cell)
                                    close()
                                }
                            }
                        }
                    } else null
                    val gridStrokePx = 1.dp.toPx()

                    val cachedArrows = ArrayList<CachedArrowPaths>(board.arrows.size)
                    val cachedById = HashMap<Int, CachedArrowPaths>(board.arrows.size)
                    val escapedArrows = ArrayList<Arrow>()

                    for (a in board.arrows.values) {
                        if (a.state == ArrowState.ESCAPED) {
                            // Rim garden: the cell gets its dot back; the flower grows on the rim.
                            escapedArrows.add(a)
                        } else {
                            val lp = Path()
                            val hp = Path()
                            BoardGeometry.buildRestArrowPaths(a, cell, ox, oy, bodyStroke, lp, hp)
                            val cap = CachedArrowPaths(a, lp, hp)
                            cachedArrows.add(cap)
                            cachedById[a.id] = cap
                        }
                    }

                    val scratchFlightLine = Path()
                    val scratchFlightHead = Path()
                    val scratchRay = Path()
                    val scratchChevron = Path()
                    val scratchTrace = Path()

                    val arrowInk = if (arrowStyle == ArrowStyles.INK) palette.ink else arrowStyle.strokeColor
                    val headInk = if (arrowStyle == ArrowStyles.INK) palette.ink else arrowStyle.tipTint

                    onDrawBehind {
                        @Suppress("UNUSED_EXPRESSION") burstFrame

                        // Suppress dots along active sightline or active blocked traces (S3 §3.1).
                        val pressedCap = pressedArrowId?.let { cachedById[it] }
                        val hoverCap = if (pressedCap == null) hoveredArrowId?.let { cachedById[it] } else null
                        val highlightCap = pressedCap ?: hoverCap
                        val quietCells: Set<GridPos> = when {
                            pressedCap != null && !flights.containsKey(pressedCap.arrow.id) -> {
                                val base = BoardGeometry.sightlineCells(
                                    pressedCap.arrow.head,
                                    pressedCap.arrow.direction,
                                    board.cols,
                                    board.rows,
                                )
                                if (blockedVisuals.isEmpty()) base
                                else HashSet<GridPos>(base).apply {
                                    blockedVisuals.values.forEach { addAll(it.quietCells) }
                                }
                            }
                            blockedVisuals.isNotEmpty() -> {
                                HashSet<GridPos>().apply {
                                    blockedVisuals.values.forEach { addAll(it.quietCells) }
                                }
                            }
                            else -> emptySet()
                        }

                        withTransform({
                            translate(effectiveZoom.offset.x, effectiveZoom.offset.y)
                            scale(effectiveZoom.scale, effectiveZoom.scale, pivot = Offset.Zero)
                        }) {
                            // 1. Grid (single batched path) + empty-cell dots.
                            if (gridPath != null) {
                                drawPath(gridPath, GridLine, style = Stroke(gridStrokePx))
                            }
                            drawDots(
                                board = board,
                                cellPx = cell,
                                ox = ox,
                                oy = oy,
                                dotRadiusPx = dotRadius,
                                escapedHeads = emptySet(),
                                quietCells = quietCells,
                                alpha = dotsAlpha.value,
                            )

                            // 2. Neutral sightline UNDER arrows & blooms, ABOVE dots (S3 §3.4).
                            if (pressedCap != null && !flights.containsKey(pressedCap.arrow.id)) {
                                drawSightline(
                                    arrow = pressedCap.arrow,
                                    cellPx = cell,
                                    ox = ox,
                                    oy = oy,
                                    cols = board.cols,
                                    rows = board.rows,
                                    bodyStrokePx = bodyStroke,
                                    accent = palette.accent,
                                    rayPath = scratchRay,
                                    chevronPath = scratchChevron,
                                    dotEffect = sightlineDash,
                                )
                            }

                            // 3. Rim garden (10 Dec 2026): a blossom just outside the edge where each arrow left.
                            drawRimBlooms(
                                escaped = escapedArrows,
                                cols = board.cols,
                                rows = board.rows,
                                cellPx = cell,
                                ox = ox,
                                oy = oy,
                                resources = resources,
                                petals = palette.petals,
                                scaleOf = { id -> bloomScales[id]?.value },
                                alphaOf = { id -> bloomAlphas[id]?.value },
                            )

                            // 4. Resting arrows (0 allocation via cached paths).
                            for (cap in cachedArrows) {
                                val a = cap.arrow
                                if (flights.containsKey(a.id) || blockedVisuals.containsKey(a.id)) continue
                                if (highlightCap === cap) continue
                                if (a.id == hintArrowId || a.id == guidedArrowId) {
                                    drawHint(
                                        linePath = cap.linePath,
                                        headPath = cap.headPath,
                                        arrow = a,
                                        cellPx = cell,
                                        ox = ox,
                                        oy = oy,
                                        bodyStrokePx = bodyStroke,
                                        accent = palette.accent,
                                        pulseScale = hintPulseScale,
                                        pulseAlpha = hintPulseAlpha,
                                    )
                                } else {
                                    val lineCol = when {
                                        a.state == ArrowState.BLOCKED -> AccentError
                                        a.id == flashId -> lerp(arrowInk, AccentError, flash.value)
                                        else -> arrowInk
                                    }
                                    val headCol = when {
                                        a.state == ArrowState.BLOCKED -> AccentError
                                        a.id == flashId -> lerp(headInk, AccentError, flash.value)
                                        else -> headInk
                                    }
                                    drawArrowRest(cap.linePath, cap.headPath, bodyStroke, lineCol, headCol)
                                }
                            }

                            // 5. Pressed or hovered arrow (above resting arrows with lift shadow & halo).
                            if (highlightCap != null && !flights.containsKey(highlightCap.arrow.id)) {
                                val ha = highlightCap.arrow.head
                                drawArrowPressed(
                                    linePath = highlightCap.linePath,
                                    headPath = highlightCap.headPath,
                                    headCenter = Offset(ox + (ha.col + 0.5f) * cell, oy + (ha.row + 0.5f) * cell),
                                    cellPx = cell,
                                    bodyStrokePx = bodyStroke,
                                    accent = palette.accent,
                                    reduceMotion = reduceMotion,
                                )
                            }

                            // 6. Blocked trace + half starburst after bump.
                            for (bv in blockedVisuals.values) {
                                val cap = cachedById[bv.arrow.id] ?: continue
                                val ha = bv.arrow.head
                                drawBlockedTrace(
                                    linePath = cap.linePath,
                                    headPath = cap.headPath,
                                    headCenter = Offset(ox + (ha.col + 0.5f) * cell, oy + (ha.row + 0.5f) * cell),
                                    blockerCell = bv.blockerCell,
                                    dir = bv.arrow.direction,
                                    cellPx = cell,
                                    ox = ox,
                                    oy = oy,
                                    bodyStrokePx = bodyStroke,
                                    fadeAlpha = bv.fadeAlpha.value,
                                    reduceMotion = reduceMotion,
                                    tracePath = scratchTrace,
                                    dashEffect = blockedDash,
                                )
                            }

                            // 7. Moving / escaping arrows (reuse single scratch paths).
                            for (f in flights.values) {
                                val p = f.progress.value
                                val s = if (f.escape) f.reach * p else f.reach * sin(PI.toFloat() * p)
                                val length = (f.arrow.body.size - 1).toFloat()
                                BoardGeometry.buildTrackArrowPaths(
                                    trackGridX = f.trackX,
                                    trackGridY = f.trackY,
                                    trackLen = f.trackLen,
                                    fromS = s - BoardGeometry.TAIL,
                                    toS = s + length,
                                    dir = f.arrow.direction,
                                    cellPx = cell,
                                    ox = ox,
                                    oy = oy,
                                    bodyStrokePx = bodyStroke,
                                    lineOut = scratchFlightLine,
                                    headOut = scratchFlightHead,
                                )
                                val alpha = if (f.escape) {
                                    if (reduceMotion) f.fadeAlpha.value
                                    else if (p > 0.6f) (1f - (p - 0.6f) / 0.4f).coerceIn(0f, 1f) else 1f
                                } else 1f
                                val col = if (f.escape) arrowStyle.tipTint else AccentError
                                drawArrowRest(scratchFlightLine, scratchFlightHead, bodyStroke, col, col, alpha)
                            }

                            // 8. Escape ripples.
                            for (r in ripples.values) {
                                drawRipple(
                                    center = Offset(ox + (r.at.col + 0.5f) * cell, oy + (r.at.row + 0.5f) * cell),
                                    cellPx = cell,
                                    progress = r.progress.value,
                                    accent = palette.accent,
                                )
                            }

                            // 9. Petal puffs (garden petals).
                            for (b in petalBursts) {
                                val t = (b.life / b.maxLife).coerceIn(0f, 1f)
                                val grow = 1f - (1f - t) * (1f - t)
                                val alpha = (1f - t) * 0.85f
                                val c = Offset(ox + b.atCol * cell, oy + b.atRow * cell)
                                val reach = cell * 0.75f * grow
                                val w = cell * 0.24f
                                val h = cell * 0.42f
                                for (k in 0 until b.petals) {
                                    val deg = k * (360f / b.petals) + grow * 40f
                                    rotate(deg, pivot = c) {
                                        drawOval(
                                            color = palette.petals[k % palette.petals.size].copy(alpha = alpha),
                                            topLeft = Offset(c.x - w / 2f, c.y - reach - h / 2f),
                                            size = androidx.compose.ui.geometry.Size(w, h),
                                        )
                                    }
                                }
                                drawCircle(Color.White.copy(alpha = alpha), cell * 0.12f, c)
                            }

                            // 10. Optional Day-0 Hero tap marker (S4).
                            if (tapMarker != null) {
                                drawTapMarker(tapMarker, cell, ox, oy, palette.accent, tapMarkerScale)
                            }

                            // 11. FTU guide: a hand tapping the next arrow's head (Level 1, first moves).
                            val handArrow = guideHandArrowId?.let { board.getArrowById(it) }
                            if (handArrow != null && handArrow.state != ArrowState.ESCAPED && !flights.containsKey(handArrow.id)) {
                                val t = handT.value
                                // One tap a cycle: press (0-0.25), hold, lift (0.45-0.7), rest; still when reduced.
                                val press = when {
                                    reduceMotion -> 1f
                                    t < 0.25f -> t / 0.25f
                                    t < 0.45f -> 1f
                                    t < 0.7f -> 1f - (t - 0.45f) / 0.25f
                                    else -> 0f
                                }
                                val tip = Offset(ox + (handArrow.head.col + 0.5f) * cell, oy + (handArrow.head.row + 0.5f) * cell)
                                val s = maxOf(cell * 1.25f, 34.dp.toPx())
                                val lift = (1f - press) * s * 0.18f
                                if (press > 0f) {
                                    drawCircle(
                                        color = palette.accent.copy(alpha = 0.40f * press),
                                        radius = cell * (0.20f + 0.20f * press),
                                        center = tip,
                                        style = Stroke(cell * 0.06f),
                                    )
                                }
                                // TouchApp's fingertip sits about 42% across and 6% down its box; a white copy
                                // behind the ink one keeps the hand readable over arrows.
                                val left = tip.x - s * 0.42f + lift * 0.4f
                                val top = tip.y - s * 0.06f + lift
                                translate(left = left - s * 0.05f, top = top - s * 0.05f) {
                                    with(handPainter) { draw(Size(s * 1.10f, s * 1.10f), colorFilter = ColorFilter.tint(Color.White)) }
                                }
                                translate(left = left, top = top) {
                                    with(handPainter) { draw(Size(s, s), colorFilter = ColorFilter.tint(palette.ink)) }
                                }
                            }
                        }
                    }
                },
        ) {}

        if (showZoomPill) {
            BoardZoomPill(
                state = effectiveZoom,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            )
        }
    }
}

/**
 * Legacy helper retained for Home's miniature decorative board until S4 swaps it for
 * [com.aweagle.arrowbloom.ui.board.BoardPreview] / interactive hero board.
 */
fun DrawScope.drawLineArrow(
    points: List<Offset>,
    dir: Direction,
    strokeWidth: Float,
    color: Color,
    alpha: Float,
    glow: Color?,
) {
    if (points.size < 2 || alpha <= 0f) return
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }
    if (glow != null) drawPath(path, glow, style = Stroke(strokeWidth * 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, color, alpha = alpha, style = Stroke(strokeWidth, cap = StrokeCap.Butt, join = StrokeJoin.Miter))
    val d = Offset(dir.dCol.toFloat(), dir.dRow.toFloat())
    val perp = Offset(-d.y, d.x)
    val head = points.last()
    val tip = head + d * (BoardGeometry.HEAD_LENGTH * strokeWidth)
    val base = head - d * (BoardGeometry.HEAD_BASE_INSET * strokeWidth)
    val half = BoardGeometry.HEAD_HALF_WIDTH * strokeWidth
    val tri = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(base.x + perp.x * half, base.y + perp.y * half)
        lineTo(base.x - perp.x * half, base.y - perp.y * half)
        close()
    }
    if (glow != null) drawCircle(glow, half * 1.6f, head)
    drawPath(tri, color, alpha = alpha)
}
