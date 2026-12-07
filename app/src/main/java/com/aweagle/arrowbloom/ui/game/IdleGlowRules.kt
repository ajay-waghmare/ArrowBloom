package com.aweagle.arrowbloom.ui.game

/**
 * Pure 20 s idle hint glow state machine & eligibility rules (S5 §3.6, D6).
 */
object IdleGlowRules {
    const val IDLE_DELAY_MS = 20_000L

    fun canRunTimer(
        inForeground: Boolean,
        isGameScreen: Boolean,
        isLoadingBoard: Boolean,
        hasCoach: Boolean,
        hasOverlay: Boolean,
        isCompletedOrFailed: Boolean,
    ): Boolean =
        inForeground &&
            isGameScreen &&
            !isLoadingBoard &&
            !hasCoach &&
            !hasOverlay &&
            !isCompletedOrFailed
}

class IdleGlowTracker(
    private val delayMs: Long = IdleGlowRules.IDLE_DELAY_MS,
) {
    private var boardId: Long = -1L
    private var lastActivityMs: Long = 0L
    private var loggedForBoard: Boolean = false
    var isGlowing: Boolean = false
        private set

    fun onBoardStarted(boardId: Long, nowMs: Long) {
        this.boardId = boardId
        lastActivityMs = nowMs
        loggedForBoard = false
        isGlowing = false
    }

    /** Stops active glow and restarts the idle countdown from [nowMs]. */
    fun onInteraction(nowMs: Long) {
        lastActivityMs = nowMs
        isGlowing = false
    }

    /**
     * Evaluates elapsed idle time at [nowMs]. Returns `true` if `idle_glow_shown` should be logged
     * now (at most once per board).
     */
    fun tick(
        nowMs: Long,
        inForeground: Boolean,
        isGameScreen: Boolean,
        isLoadingBoard: Boolean,
        hasCoach: Boolean,
        hasOverlay: Boolean,
        isCompletedOrFailed: Boolean,
    ): Boolean {
        val allowed = IdleGlowRules.canRunTimer(
            inForeground = inForeground,
            isGameScreen = isGameScreen,
            isLoadingBoard = isLoadingBoard,
            hasCoach = hasCoach,
            hasOverlay = hasOverlay,
            isCompletedOrFailed = isCompletedOrFailed,
        )
        if (!allowed) {
            isGlowing = false
            return false
        }
        if (nowMs - lastActivityMs < delayMs) {
            return false
        }
        isGlowing = true
        if (!loggedForBoard) {
            loggedForBoard = true
            return true
        }
        return false
    }
}
