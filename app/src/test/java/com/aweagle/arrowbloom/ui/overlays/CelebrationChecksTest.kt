package com.aweagle.arrowbloom.ui.overlays

import org.junit.Assert.assertEquals
import org.junit.Test

class CelebrationChecksTest {

    @Test
    fun checksFor_matchesFirstWinPerfectAndImperfectCases() {
        assertEquals(
            listOf(CheckKind.FIRST_BLOOM, CheckKind.NO_HINTS),
            checksFor(firstClearEver = true, heartsLost = 0, hintsUsed = 0),
        )
        assertEquals(
            listOf(CheckKind.NO_HEARTS_LOST, CheckKind.NO_HINTS),
            checksFor(firstClearEver = false, heartsLost = 0, hintsUsed = 0),
        )
        assertEquals(
            emptyList<CheckKind>(),
            checksFor(firstClearEver = false, heartsLost = 1, hintsUsed = 1),
        )
    }
}
