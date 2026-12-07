package com.aweagle.arrowbloom.engagement

import kotlin.random.Random

enum class Kind(val analyticsValue: String) {
    CHAIN("chain"),
    CLEAR("clear"),
    SPECIAL("special"),
    FAIL("fail"),
    HERO("hero"),
}

data class PraiseLine(
    val text: String,
    val voiceKey: String,
    val take: Int,
    val kind: Kind,
    val tier: Int = 0,
)

data class ClearContext(
    val stars: Int,
    val firstClearEver: Boolean,
    val gardenComplete: Boolean,
    val dailyStreakMilestone: Int?,
    val afterRevive: Boolean,
    val isDaily: Boolean,
)

data class ScheduledLine(
    val line: PraiseLine,
    val voiceAtMs: Long,
)

/**
 * Pure Kotlin praise ladder & timing governor (spec S2 §3.3).
 *
 * Enforces one line every [MIN_GAP_MS], at most one waiting chain line (newer replaces older,
 * clear/fail drops waiting), one speech per tier per board, max [MAX_CHAIN_LINES] chain lines per
 * board, silent mistakes/final escape, clear priority order, and no repeated (line, take) clip
 * back-to-back across the session.
 */
class PraiseDirector(private val random: Random = Random.Default) {

    private data class PendingChain(
        val tier: Int,
        val text: String,
        val voiceKey: String,
        val dueAtMs: Long,
    )

    private var hasShownLine = false
    private var lastShownAtMs = 0L
    private var chainLinesShown = 0
    private val spokenTiers = HashSet<Int>()
    private var pending: PendingChain? = null
    private var lastClipKey: String? = null
    private var lastClipTake: Int = 0

    fun onBoardStart() {
        hasShownLine = false
        lastShownAtMs = 0L
        chainLinesShown = 0
        spokenTiers.clear()
        pending = null
    }

    fun onChain(combo: Int, completesBoard: Boolean, nowMs: Long): PraiseLine? {
        if (completesBoard) {
            pending = null
            return null
        }
        val (text, voiceKey) = chainEntryFor(combo) ?: return null
        if (combo in spokenTiers || chainLinesShown >= MAX_CHAIN_LINES) return null
        val earliestNext = lastShownAtMs + MIN_GAP_MS
        if (!hasShownLine || nowMs >= earliestNext) {
            pending = null
            spokenTiers.add(combo)
            chainLinesShown++
            hasShownLine = true
            lastShownAtMs = nowMs
            return emitLine(text, voiceKey, Kind.CHAIN, combo)
        }
        pending = PendingChain(
            tier = combo,
            text = text,
            voiceKey = voiceKey,
            dueAtMs = earliestNext,
        )
        return null
    }

    fun onBlocked() {
        pending = null
    }

    fun onClear(ctx: ClearContext, nowMs: Long): ScheduledLine {
        pending = null
        val voiceAtMs = if (!hasShownLine) nowMs else maxOf(nowMs, lastShownAtMs + MIN_GAP_MS)
        val (text, voiceKey, kind) = when {
            ctx.firstClearEver -> Triple("You did it!", "you_did_it", Kind.SPECIAL)
            ctx.gardenComplete -> Triple("Full bloom!", "full_bloom", Kind.SPECIAL)
            ctx.dailyStreakMilestone == 7 -> Triple("On a roll!", "on_a_roll", Kind.SPECIAL)
            ctx.dailyStreakMilestone == 30 || ctx.dailyStreakMilestone == 100 ->
                Triple("Amazing streak!", "amazing_streak", Kind.SPECIAL)
            ctx.afterRevive -> Triple("What a comeback!", "what_a_comeback", Kind.SPECIAL)
            ctx.isDaily -> Triple("Brilliant!", "brilliant", Kind.SPECIAL)
            ctx.stars >= 5 -> Triple("Fabulous!", "fabulous", Kind.CLEAR)
            ctx.stars == 4 -> Triple("Excellent!", "excellent", Kind.CLEAR)
            ctx.stars == 3 -> Triple("Great job!", "great_job", Kind.CLEAR)
            else -> Triple("Well done!", "well_done", Kind.CLEAR)
        }
        hasShownLine = true
        lastShownAtMs = voiceAtMs
        return ScheduledLine(
            line = emitLine(text, voiceKey, kind, tier = 0),
            voiceAtMs = voiceAtMs,
        )
    }

    fun onFail(nowMs: Long): PraiseLine {
        pending = null
        hasShownLine = true
        lastShownAtMs = nowMs
        return emitLine("So close!", "so_close", Kind.FAIL, tier = 0)
    }

    fun onHeroEscape(firstEver: Boolean, nowMs: Long): PraiseLine? {
        if (!firstEver) return null
        pending = null
        hasShownLine = true
        lastShownAtMs = nowMs
        return emitLine("Nice!", "nice", Kind.HERO, tier = 0)
    }

    fun due(nowMs: Long): PraiseLine? {
        val p = pending ?: return null
        if (nowMs < p.dueAtMs) return null
        pending = null
        if (p.tier in spokenTiers || chainLinesShown >= MAX_CHAIN_LINES) return null
        spokenTiers.add(p.tier)
        chainLinesShown++
        hasShownLine = true
        lastShownAtMs = nowMs
        return emitLine(p.text, p.voiceKey, Kind.CHAIN, p.tier)
    }

    fun nextDueAtMs(): Long? = pending?.dueAtMs

    private fun emitLine(text: String, voiceKey: String, kind: Kind, tier: Int): PraiseLine {
        val take = if (voiceKey == lastClipKey) {
            if (lastClipTake == 1) 2 else 1
        } else {
            random.nextInt(1, 3)
        }
        lastClipKey = voiceKey
        lastClipTake = take
        return PraiseLine(text = text, voiceKey = voiceKey, take = take, kind = kind, tier = tier)
    }

    companion object {
        const val MIN_GAP_MS = 2500L
        const val MAX_CHAIN_LINES = 3
        val CHAIN_TIERS = intArrayOf(3, 5, 8, 12, 16)
        val STREAK_MILESTONES = setOf(7, 30, 100)

        fun chainEntryFor(combo: Int): Pair<String, String>? = when (combo) {
            3 -> "Nice!" to "nice"
            5 -> "Great!" to "great"
            8 -> "Excellent!" to "excellent"
            12 -> "Awesome!" to "awesome"
            16 -> "Unstoppable!" to "unstoppable"
            else -> null
        }
    }
}
