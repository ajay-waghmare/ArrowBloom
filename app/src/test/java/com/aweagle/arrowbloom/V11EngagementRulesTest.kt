package com.aweagle.arrowbloom

import com.aweagle.arrowbloom.achievement.Achievements
import com.aweagle.arrowbloom.data.Economy
import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.engagement.NotifCardRules
import com.aweagle.arrowbloom.engagement.Quests
import com.aweagle.arrowbloom.engagement.ReviewRules
import com.aweagle.arrowbloom.engine.Difficulty
import com.aweagle.arrowbloom.monetize.BannerRules
import com.aweagle.arrowbloom.monetize.InterstitialRules
import com.aweagle.arrowbloom.monetize.LuckyChestTimer
import com.aweagle.arrowbloom.monetize.RewardedRules
import com.aweagle.arrowbloom.testutil.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V11EngagementRulesTest {

    @Test fun economy_scalesByDifficulty_andChestsGrantMore() {
        val easy = Economy.coinsForClear(5, 3, Difficulty.EASY, isDaily = false)
        val grand = Economy.coinsForClear(1500, 5, Difficulty.GRANDMASTER, isDaily = false)
        assertTrue(grand > easy * 2)
        assertTrue(Economy.starChestRewardCoins(100) > Economy.starChestRewardCoins(15))
    }

    @Test fun quests_areDeterministicPerDay_andKeepThreeSlots() {
        val a = Quests.forDay(20400L)
        val b = Quests.forDay(20400L)
        val c = Quests.forDay(20401L)
        assertEquals(Quests.COUNT, a.size)
        assertEquals(a, b)
        assertTrue(a != c || a.map { it.target } == c.map { it.target })
    }

    @Test fun achievements_unlockUpTo2000() {
        val states = Achievements.evaluate(
            claimedIds = emptySet(),
            levelsCleared = 2000,
            highestLevel = 2000,
            perfectClears = 60,
            arrowsEscaped = 6000,
            bestCombo = 30,
            bestStreak = 30,
        )
        // Since the 40,000-level journey (9 Dec 2026) three milestones lie past Level 2,000.
        val beyond2000 = setOf("lvl_10000", "lvl_20000", "lvl_40000")
        assertTrue(states.filter { it.def.id !in beyond2000 }.all { it.unlocked && it.claimable })
        assertTrue(states.filter { it.def.id in beyond2000 }.none { it.unlocked })
        assertEquals(beyond2000, states.filter { it.def.id in beyond2000 }.map { it.def.id }.toSet())
    }

    @Test fun achievements_allUnlockAtLevel40000() {
        val states = Achievements.evaluate(
            claimedIds = emptySet(),
            levelsCleared = 40_000,
            highestLevel = 40_000,
            perfectClears = 60,
            arrowsEscaped = 6000,
            bestCombo = 30,
            bestStreak = 30,
        )
        assertTrue(states.all { it.unlocked && it.claimable })
    }

    @Test fun luckyChest_respectsCooldown() {
        assertTrue(LuckyChestTimer.isReady(nowMs = 1_000_000L, lastClaimMs = 0L, cooldownHours = 1L))
        assertFalse(LuckyChestTimer.isReady(nowMs = 2_000_000L, lastClaimMs = 1_000_000L, cooldownHours = 1L))
        assertTrue(LuckyChestTimer.isReady(nowMs = 4_600_000L, lastClaimMs = 1_000_000L, cooldownHours = 1L))
    }

    @Test fun adAndReviewRules_protectRetentionAndShowRate() {
        assertTrue(RewardedRules.fresh(30 * 60_000L))
        assertFalse(RewardedRules.fresh(56 * 60_000L))
        assertTrue(RewardedRules.backoffOver(120_000L, 50_000L))
        assertFalse(InterstitialRules.retryAllowed(70_000L, 50_000L, 1))
        val fail3 = BannerRules.onFailed(100_000L, 2)
        assertTrue(BannerRules.isSuppressed(110_000L, fail3.cooldownUntilMs))

        val (askDay0, _) = ReviewRules.evaluate(true, false, 100L, 0L, 100L, 5, true, 5, true, false)
        assertFalse(askDay0)
        val (askDay2, moment) = ReviewRules.evaluate(true, false, 100L, 0L, 101L, 5, true, 5, true, false)
        assertTrue(askDay2)
        assertEquals(ReviewRules.Moment.PERFECT_CLEAR, moment)

        assertTrue(NotifCardRules.shouldShowHomeCard(true, false, true, false, 100L, 101L, 0, 0L))
        assertFalse(NotifCardRules.shouldShowHomeCard(true, true, true, false, 100L, 101L, 0, 0L))
        assertFalse(NotifCardRules.shouldShowHomeCard(false, false, true, false, 100L, 101L, 0, 0L))
    }

    @Test fun prefs_trackHistoryStylesChestsAndEconomy() {
        val p = Prefs(FakeSharedPreferences())
        p.recordDailyHistory(20400L, 5)
        p.recordDailyHistory(20400L, 3)
        assertEquals(5, p.dailyHistory()[20400L])
        p.unlockStyle("SAKURA")
        assertTrue("SAKURA" in p.unlockedStyles())
        p.markChestClaimed(2, 30)
        assertTrue(p.isChestClaimed(2, 30))
    }
}
