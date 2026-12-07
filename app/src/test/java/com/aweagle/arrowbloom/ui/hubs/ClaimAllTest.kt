package com.aweagle.arrowbloom.ui.hubs

import com.aweagle.arrowbloom.engagement.Quest
import com.aweagle.arrowbloom.engagement.QuestProgress
import com.aweagle.arrowbloom.engagement.QuestType
import org.junit.Assert.assertEquals
import org.junit.Test

class ClaimAllTest {

    @Test
    fun claimsOnlyClaimableQuests_no2x_oneTotal() {
        val quests = listOf(
            QuestProgress(Quest(QuestType.CLEAR_LEVELS, 2, rewardCoins = 110), progress = 2, claimed = false),
            QuestProgress(Quest(QuestType.ESCAPE_ARROWS, 50, rewardCoins = 95), progress = 30, claimed = false),
            QuestProgress(Quest(QuestType.PERFECT_CLEARS, 1, rewardCoins = 140, rewardHints = 1), progress = 1, claimed = false),
        )
        val summary = QuestClaimRules.claimAllSummary(quests, currentMask = 0)
        assertEquals(listOf(0, 2), summary.claimedIndices)
        assertEquals(250, summary.totalCoins)
        assertEquals(1, summary.totalHints)
        assertEquals((1 shl 0) or (1 shl 2), summary.nextClaimedMask)
    }
}
