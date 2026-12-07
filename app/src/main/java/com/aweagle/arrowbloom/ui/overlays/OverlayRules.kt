package com.aweagle.arrowbloom.ui.overlays

import androidx.annotation.StringRes
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.engine.Garden
import com.aweagle.arrowbloom.engine.Gardens
import com.aweagle.arrowbloom.engine.Scoring
import com.aweagle.arrowbloom.engagement.ReviewRules
import java.time.LocalDate

enum class CheckKind {
    FIRST_BLOOM,
    NO_HEARTS_LOST,
    NO_HINTS,
}

data class ChestRowModel(
    val target: Int,
    val stars: Int,
    val remaining: Int,
    val ready: Boolean,
)

data class AutoClaimedChest(
    val threshold: Int,
    val coins: Int,
    val hints: Int,
)

data class GardenCompleteUi(
    val gardenIndex: Int,
    @StringRes val gardenNameRes: Int,
    val totalLevels: Int,
    val stars: Int,
    val maxStars: Int,
    val flowerStars: List<Int>,
    val claimedChests: List<AutoClaimedChest>,
    val totalClaimedCoins: Int,
    val totalClaimedHints: Int,
    val highestChestOpened: Int?,
    val nextGardenIndex: Int?,
    @StringRes val nextGardenNameRes: Int?,
    val nextGardenFirstLevel: Int?,
    val nextGardenLastLevel: Int?,
    val nextLevelNumber: Int,
    val isEndlessNext: Boolean,
)

/**
 * Pure check-line computation (S7 §3.1 & §8 `CelebrationChecksTest`).
 */
fun checksFor(firstClearEver: Boolean, heartsLost: Int, hintsUsed: Int): List<CheckKind> {
    if (firstClearEver) {
        return buildList {
            add(CheckKind.FIRST_BLOOM)
            if (hintsUsed == 0) add(CheckKind.NO_HINTS)
        }
    }
    return buildList {
        if (heartsLost == 0) add(CheckKind.NO_HEARTS_LOST)
        if (hintsUsed == 0) add(CheckKind.NO_HINTS)
    }.take(2)
}

object X2ChipRules {
    fun shouldShow(
        adOffers: Boolean,
        adsEnabled: Boolean,
        rewardedReady: Boolean,
        coinsEarned: Int,
        coinsDoubled: Boolean,
    ): Boolean = adOffers && adsEnabled && rewardedReady && coinsEarned > 0 && !coinsDoubled
}

fun chestRowModel(stars: Int, claimedThresholds: Set<Int>): ChestRowModel? {
    val target = Economy.STAR_CHEST_THRESHOLDS.firstOrNull { it !in claimedThresholds } ?: return null
    val rem = (target - stars).coerceAtLeast(0)
    return ChestRowModel(
        target = target,
        stars = stars,
        remaining = rem,
        ready = stars >= target,
    )
}

object GardenCompleteRules {

    fun check(
        clearedLevel: Int,
        prevHighestCleared: Int,
        garden: Garden,
        bestStarsAfterClear: Map<Int, Int>,
        claimedThresholdsInGarden: Set<Int>,
    ): GardenCompleteUi? {
        if (garden.isEndless || clearedLevel != garden.lastLevel || prevHighestCleared >= garden.lastLevel) {
            return null
        }
        val flowerStars = (garden.firstLevel..garden.lastLevel).map { bestStarsAfterClear[it] ?: 0 }
        val totalStars = flowerStars.sum()
        val maxStars = garden.levelCount * Scoring.MAX_STARS

        val autoClaimed = Economy.STAR_CHEST_THRESHOLDS
            .filter { thr -> totalStars >= thr && thr !in claimedThresholdsInGarden }
            .map { thr ->
                AutoClaimedChest(
                    threshold = thr,
                    coins = Economy.starChestRewardCoins(thr),
                    hints = Economy.starChestRewardHints(thr),
                )
            }

        val nextGarden = Gardens.forLevel(garden.lastLevel + 1)
        val endlessNext = nextGarden.isEndless
        return GardenCompleteUi(
            gardenIndex = garden.index,
            gardenNameRes = garden.nameRes,
            totalLevels = garden.levelCount,
            stars = totalStars,
            maxStars = maxStars,
            flowerStars = flowerStars,
            claimedChests = autoClaimed,
            totalClaimedCoins = autoClaimed.sumOf { it.coins },
            totalClaimedHints = autoClaimed.sumOf { it.hints },
            highestChestOpened = autoClaimed.maxOfOrNull { it.threshold },
            nextGardenIndex = if (endlessNext) null else nextGarden.index,
            nextGardenNameRes = if (endlessNext) null else nextGarden.nameRes,
            nextGardenFirstLevel = if (endlessNext) null else nextGarden.firstLevel,
            nextGardenLastLevel = if (endlessNext) null else nextGarden.lastLevel,
            nextLevelNumber = garden.lastLevel + 1,
            isEndlessNext = endlessNext,
        )
    }
}

object MercyHintRules {

    fun keyFor(mode: RunMode, level: Int, dailyDate: LocalDate): String =
        if (mode == RunMode.DAILY) "D$dailyDate" else "L$level"

    fun recordFail(key: String, currentKey: String, currentCount: Int): Pair<String, Int> =
        if (key == currentKey) key to (currentCount + 1) else key to 1

    fun isArmed(key: String, savedFailKey: String, savedFailCount: Int): Boolean =
        key == savedFailKey && savedFailCount >= 2
}

object FailSheetRules {

    fun shouldShowReviveRow(revivesUsed: Int, maxRevives: Int): Boolean =
        revivesUsed < maxRevives

    fun shouldShowAdRevive(adOffers: Boolean, adsEnabled: Boolean, revivesUsed: Int, maxRevives: Int): Boolean =
        adOffers && adsEnabled && shouldShowReviveRow(revivesUsed, maxRevives)

    fun canAffordCoinRevive(coins: Int, cost: Int = Economy.REVIVE_COIN_COST): Boolean =
        coins >= cost
}

object ReviewTimingRules {

    enum class Phase { DURING_CHOREOGRAPHY, FAIL_SHEET, ON_CELEBRATION_CLOSE }

    fun evaluateOnClose(
        phase: Phase,
        enabled: Boolean,
        hasRated: Boolean,
        firstOpenDay: Long,
        lastPromptDay: Long,
        today: Long,
        gamesPlayed: Int,
        levelWon: Boolean,
        levelId: Int,
        perfectClear: Boolean,
        dailyWon: Boolean,
        minDays: Long = 5L,
    ): Pair<Boolean, ReviewRules.Moment?> {
        if (phase != Phase.ON_CELEBRATION_CLOSE) return false to null
        return ReviewRules.evaluate(
            enabled = enabled,
            hasRated = hasRated,
            firstOpenDay = firstOpenDay,
            lastPromptDay = lastPromptDay,
            today = today,
            gamesPlayed = gamesPlayed,
            levelWon = levelWon,
            levelId = levelId,
            perfectClear = perfectClear,
            dailyWon = dailyWon,
            minDays = minDays,
        )
    }
}
