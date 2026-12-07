package com.aweagle.arrowbloom.ui.board

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aweagle.arrowbloom.R
import com.aweagle.arrowbloom.ui.LocalReduceMotion
import com.aweagle.arrowbloom.ui.design.LocalGardenTheme
import com.aweagle.arrowbloom.ui.pressable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs

@Stable
class BoardZoomState(
    initialScale: Float = 1f,
    initialOffsetX: Float = 0f,
    initialOffsetY: Float = 0f,
    initialAnalyticsSent: Boolean = false,
    initialMaxScale: Float = 1f,
) {
    var scale by mutableFloatStateOf(ZoomMath.clampScale(initialScale))
        private set
    var offset by mutableStateOf(Offset(initialOffsetX, initialOffsetY))
        private set
    var maxRecordedScale by mutableFloatStateOf(initialMaxScale.coerceAtLeast(1f))
        private set
    var zoomAnalyticsSent by mutableStateOf(initialAnalyticsSent)
        internal set

    val isZoomed: Boolean get() = scale > BoardGeometry.ZOOM_PILL_THRESHOLD

    fun updateTransform(
        zoomChange: Float,
        panChange: Offset,
        centroid: Offset,
        viewportWidth: Float,
        viewportHeight: Float,
        onAnalyticsThreshold: ((Float) -> Unit)? = null,
    ) {
        val (newScale, newOffset) = ZoomMath.applyTransform(
            currentScale = scale,
            currentOffset = offset,
            zoomChange = zoomChange,
            panChange = panChange,
            centroid = centroid,
            viewportWidth = viewportWidth,
            viewportHeight = viewportHeight,
        )
        scale = newScale
        offset = newOffset
        if (newScale > maxRecordedScale) maxRecordedScale = newScale
        if (!zoomAnalyticsSent && newScale > BoardGeometry.ZOOM_ANALYTICS_THRESHOLD) {
            zoomAnalyticsSent = true
            onAnalyticsThreshold?.invoke(maxRecordedScale)
        }
    }

    fun clampForSize(viewportWidth: Float, viewportHeight: Float) {
        offset = ZoomMath.clampOffset(offset, scale, viewportWidth, viewportHeight)
    }

    suspend fun reset(reduceMotion: Boolean) {
        if (reduceMotion || (abs(scale - 1f) < 0.01f && offset == Offset.Zero)) {
            scale = 1f
            offset = Offset.Zero
            return
        }
        val animScale = androidx.compose.animation.core.Animatable(scale)
        val startOffset = offset
        val initialDelta = (scale - 1f).coerceAtLeast(0.001f)
        animScale.animateTo(
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.tween(250),
        ) {
            val t = ((value - 1f) / initialDelta).coerceIn(0f, 1f)
            scale = value
            offset = Offset(startOffset.x * t, startOffset.y * t)
        }
        scale = 1f
        offset = Offset.Zero
    }

    companion object {
        val Saver: Saver<BoardZoomState, List<Any>> = Saver(
            save = { listOf(it.scale, it.offset.x, it.offset.y, it.zoomAnalyticsSent, it.maxRecordedScale) },
            restore = {
                BoardZoomState(
                    initialScale = (it[0] as? Float) ?: 1f,
                    initialOffsetX = (it[1] as? Float) ?: 0f,
                    initialOffsetY = (it[2] as? Float) ?: 0f,
                    initialAnalyticsSent = (it[3] as? Boolean) ?: false,
                    initialMaxScale = (it[4] as? Float) ?: 1f,
                )
            },
        )
    }
}

@Composable
fun rememberBoardZoomState(boardSeq: Long): BoardZoomState =
    rememberSaveable(boardSeq, saver = BoardZoomState.Saver) { BoardZoomState() }

/**
 * Single unified gesture loop per S3 §3.5: handles press preview, tap release, 2-finger pinch
 * zoom (`1x..2.4x`), and zoomed panning while mapping taps through the inverse transform.
 */
fun Modifier.boardTransform(
    zoomState: BoardZoomState,
    interactive: Boolean,
    hitTestArrow: (boardPos: Offset, width: Float, height: Float) -> Int?,
    onPressedArrowChanged: (Int?) -> Unit,
    onArrowTapped: (Int) -> Unit,
    onCascadeTapSkip: (() -> Unit)? = null,
    onZoomThresholdReached: ((Float) -> Unit)? = null,
    key: Any? = Unit,
): Modifier = composed {
    if (!interactive) return@composed this
    pointerInput(key, zoomState, onCascadeTapSkip) {
        val slop = viewConfiguration.touchSlop
        val rules = BoardGestureRules()

        awaitEachGesture {
            val firstDown = awaitFirstDown(requireUnconsumed = false)
            if (onCascadeTapSkip != null) {
                firstDown.consume()
                onCascadeTapSkip()
                return@awaitEachGesture
            }
            rules.reset()
            val w = size.width.toFloat()
            val h = size.height.toFloat()

            val boardDown = ZoomMath.screenToBoard(firstDown.position, zoomState.scale, zoomState.offset)
            val pressedId = hitTestArrow(boardDown, w, h)
            rules.onFirstPointerDown(firstDown.position.x, firstDown.position.y, pressedId)
            onPressedArrowChanged(pressedId)

            var lastCentroid = firstDown.position
            while (true) {
                val event = awaitPointerEvent()
                val changes = event.changes
                val pressedChanges = changes.filter { it.pressed }

                if (pressedChanges.isEmpty()) {
                    val upChange = changes.firstOrNull { !it.pressed } ?: firstDown
                    val boardUp = ZoomMath.screenToBoard(upChange.position, zoomState.scale, zoomState.offset)
                    val releaseId = hitTestArrow(boardUp, w, h)
                    onPressedArrowChanged(null)
                    val tappedId = rules.onLastPointerUp(upChange.position.x, upChange.position.y, slop, releaseId)
                    if (tappedId != null) {
                        upChange.consume()
                        onArrowTapped(tappedId)
                    }
                    break
                }

                if (pressedChanges.size > 1) {
                    if (rules.mode != BoardGestureRules.Mode.TRANSFORM_MULTI) {
                        rules.onMultiPointerDown()
                        onPressedArrowChanged(null)
                    }
                    val zoom = event.calculateZoom()
                    val pan = event.calculatePan()
                    val centroid = event.calculateCentroid(useCurrent = true)
                    if (zoom != 1f || pan != Offset.Zero) {
                        zoomState.updateTransform(
                            zoomChange = zoom,
                            panChange = pan,
                            centroid = centroid,
                            viewportWidth = w,
                            viewportHeight = h,
                            onAnalyticsThreshold = onZoomThresholdReached,
                        )
                        pressedChanges.forEach { it.consume() }
                    }
                    lastCentroid = centroid
                } else {
                    val active = pressedChanges[0]
                    val shouldPan = rules.onMove(active.position.x, active.position.y, slop, zoomState.scale)
                    if (rules.pressedArrowId == null) {
                        onPressedArrowChanged(null)
                    }
                    if (shouldPan) {
                        val delta = active.position - lastCentroid
                        if (delta != Offset.Zero) {
                            zoomState.updateTransform(
                                zoomChange = 1f,
                                panChange = delta,
                                centroid = active.position,
                                viewportWidth = w,
                                viewportHeight = h,
                            )
                            active.consume()
                        }
                    }
                    lastCentroid = active.position
                }
            }
        }
    }
}

/**
 * Floating "1x" reset pill (`40 dp` visible height, `12 dp` corners, `48 dp` touch target)
 * shown whenever zoom exceeds `1.05x` (S3 §3.5).
 */
@Composable
fun BoardZoomPill(
    state: BoardZoomState,
    modifier: Modifier = Modifier,
) {
    val theme = LocalGardenTheme.current
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val resetDesc = stringResource(R.string.a11y_zoom_reset)

    AnimatedVisibility(
        visible = state.isZoomed,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { contentDescription = resetDesc }
                .pressable {
                    scope.launch { state.reset(reduceMotion) }
                },
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .height(40.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp), clip = false),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.zoom_reset),
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = theme.accent,
                    )
                }
            }
        }
    }
}
