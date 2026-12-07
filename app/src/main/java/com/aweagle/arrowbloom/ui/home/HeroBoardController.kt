package com.aweagle.arrowbloom.ui.home

import com.aweagle.arrowbloom.engagement.PraiseDirector
import com.aweagle.arrowbloom.engagement.PraiseLine
import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.ArrowState
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GameEngine
import com.aweagle.arrowbloom.engine.GridPos
import com.aweagle.arrowbloom.engine.TapResult
import com.aweagle.arrowbloom.ui.BlockedEvent
import com.aweagle.arrowbloom.ui.EscapeEvent
import com.aweagle.arrowbloom.ui.PraiseUi

data class HeroUi(
    val board: Board = HeroBoardController.HERO_BOARD,
    val boardSeq: Long = 0L,
    val tapMarker: GridPos? = HeroBoardController.INITIAL_TAP_MARKER,
    val hintArrowId: Int? = HeroBoardController.INITIAL_HINT_ARROW_ID,
    val escapeEvent: EscapeEvent? = null,
    val blockedEvent: BlockedEvent? = null,
    val blockedCaption: Boolean = false,
    val praise: PraiseUi? = null,
)

sealed class HeroTapOutcome {
    data class Escaped(
        val ui: HeroUi,
        val arrowHeadCol: Int,
        val boardCols: Int,
        val combo: Int,
        val praiseLine: PraiseLine?,
        val praiseTriggerText: Boolean,
        val isCompleted: Boolean,
    ) : HeroTapOutcome()

    data class Blocked(
        val ui: HeroUi,
        val blockedArrowId: Int,
    ) : HeroTapOutcome()

    data object Ignored : HeroTapOutcome()
}

/**
 * Owns the live Day-0 Home hero board and its isolated [GameEngine] (S4 §3.2).
 * Never mutates campaign progress, quests, `arrowsEscaped`, or saved runs.
 */
class HeroBoardController(
    private val praiseDirector: PraiseDirector = PraiseDirector(),
) {
    private var engine = GameEngine(HERO_BOARD, levelNumber = 0)
    private var tapMarkerCleared = false
    private var boardSeq = 0L
    private var eventSeq = 0L
    private var praiseSeq = 0L
    private var praiseTextCache: String? = null

    var ui: HeroUi = HeroUi()
        private set

    fun tap(arrowId: Int, heroPraised: Boolean, nowMs: Long): HeroTapOutcome {
        val prevMarker = ui.tapMarker
        val tapResult = engine.onArrowTapped(arrowId)
        return when (tapResult) {
            is TapResult.Escaped -> {
                tapMarkerCleared = true
                eventSeq++
                val praiseLine = praiseDirector.onHeroEscape(firstEver = !heroPraised, nowMs = nowMs)
                val newPraise = if (praiseLine != null) {
                    praiseSeq++
                    PraiseUi(text = praiseLine.text, seq = praiseSeq)
                } else {
                    ui.praise
                }
                val newHint = if (tapResult.arrow.id == INITIAL_HINT_ARROW_ID) null else ui.hintArrowId
                ui = ui.copy(
                    board = engine.board,
                    tapMarker = null,
                    hintArrowId = newHint,
                    escapeEvent = EscapeEvent(eventSeq, tapResult.arrow, tapResult.combo),
                    blockedCaption = false,
                    praise = newPraise,
                )
                HeroTapOutcome.Escaped(
                    ui = ui,
                    arrowHeadCol = tapResult.arrow.head.col,
                    boardCols = engine.board.cols,
                    combo = tapResult.combo,
                    praiseLine = praiseLine,
                    praiseTriggerText = praiseLine != null,
                    isCompleted = tapResult.isLevelCompleted,
                )
            }

            is TapResult.Blocked -> {
                tapMarkerCleared = true
                eventSeq++
                val currentBoard = engine.board
                // Keep hero board unfailable: rebuild the engine at 2 blocked taps.
                if (engine.blockedTaps >= MAX_BLOCKED_BEFORE_REBUILD) {
                    engine = GameEngine(currentBoard, levelNumber = 0)
                }
                ui = ui.copy(
                    board = currentBoard,
                    tapMarker = null,
                    blockedEvent = BlockedEvent(
                        seq = eventSeq,
                        arrowId = tapResult.arrow.id,
                        blockerId = tapResult.blockerId,
                        freeSteps = tapResult.freeSteps,
                    ),
                    blockedCaption = true,
                )
                HeroTapOutcome.Blocked(
                    ui = ui,
                    blockedArrowId = tapResult.arrow.id,
                )
            }

            else -> {
                if (prevMarker != null && !tapMarkerCleared) {
                    ui = ui
                }
                HeroTapOutcome.Ignored
            }
        }
    }

    /** Clears the 2.5 s blocked hint caption. */
    fun clearBlockedCaption(): HeroUi {
        ui = ui.copy(blockedCaption = false)
        return ui
    }

    /** Clears the 1.4 s hero praise overlay when sequence matches. */
    fun clearPraise(seq: Long): HeroUi {
        if (ui.praise?.seq == seq) {
            ui = ui.copy(praise = null)
        }
        return ui
    }

    /** Resets back to [HERO_BOARD] after clear cascade + delay; tap marker stays hidden. */
    fun resetAfterClear(): HeroUi {
        engine = GameEngine(HERO_BOARD, levelNumber = 0)
        boardSeq++
        ui = HeroUi(
            board = engine.board,
            boardSeq = boardSeq,
            tapMarker = null,
            hintArrowId = INITIAL_HINT_ARROW_ID,
            escapeEvent = null,
            blockedEvent = null,
            blockedCaption = false,
            praise = null,
        )
        return ui
    }

    fun isInteractiveArrow(arrowId: Int): Boolean = engine.board.getArrowById(arrowId)?.state == ArrowState.IDLE

    companion object {
        const val MAX_BLOCKED_BEFORE_REBUILD = 2
        const val BLOCKED_CAPTION_MS = 2500L
        const val HERO_PRAISE_MS = 1400L
        const val RESET_AFTER_CASCADE_MS = 1200L
        const val INITIAL_HINT_ARROW_ID = 2
        val INITIAL_TAP_MARKER = GridPos(1, 5)

        val HERO_BOARD: Board = Board(
            rows = 3,
            cols = 6,
            arrows = mapOf(
                0 to Arrow(
                    id = 0,
                    head = GridPos(0, 0),
                    direction = Direction.UP,
                    body = listOf(GridPos(2, 0), GridPos(1, 0), GridPos(0, 0)),
                    colorIndex = 0,
                    state = ArrowState.ESCAPED,
                ),
                1 to Arrow(
                    id = 1,
                    head = GridPos(1, 3),
                    direction = Direction.RIGHT,
                    body = listOf(GridPos(1, 1), GridPos(1, 2), GridPos(1, 3)),
                    colorIndex = 1,
                    state = ArrowState.IDLE,
                ),
                2 to Arrow(
                    id = 2,
                    head = GridPos(2, 5),
                    direction = Direction.DOWN,
                    body = listOf(GridPos(0, 5), GridPos(1, 5), GridPos(2, 5)),
                    colorIndex = 2,
                    state = ArrowState.IDLE,
                ),
                3 to Arrow(
                    id = 3,
                    head = GridPos(0, 2),
                    direction = Direction.LEFT,
                    body = listOf(GridPos(0, 4), GridPos(0, 3), GridPos(0, 2)),
                    colorIndex = 3,
                    state = ArrowState.IDLE,
                ),
            ),
        )
    }
}
