package com.aweagle.arrowbloom.ui.overlays

import com.aweagle.arrowbloom.data.Prefs
import com.aweagle.arrowbloom.data.RunMode
import com.aweagle.arrowbloom.engine.Arrow
import com.aweagle.arrowbloom.engine.Board
import com.aweagle.arrowbloom.engine.Direction
import com.aweagle.arrowbloom.engine.GameEngine
import com.aweagle.arrowbloom.engine.GridPos
import com.aweagle.arrowbloom.engine.Scoring
import com.aweagle.arrowbloom.testutil.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MercyHintTest {

    @Test
    fun secondFailArmsMercy_differentLevelResets_freeHintKeepsBankAndCountsForStars() {
        val d = LocalDate.of(2026, 12, 7)
        val k12 = MercyHintRules.keyFor(RunMode.LEVEL, 12, d)
        val (fk1, fc1) = MercyHintRules.recordFail(k12, "", 0)
        assertFalse(MercyHintRules.isArmed(k12, fk1, fc1))

        val (fk2, fc2) = MercyHintRules.recordFail(k12, fk1, fc1)
        assertTrue(MercyHintRules.isArmed(k12, fk2, fc2))

        val k13 = MercyHintRules.keyFor(RunMode.LEVEL, 13, d)
        val (fk3, fc3) = MercyHintRules.recordFail(k13, fk2, fc2)
        assertEquals(k13, fk3)
        assertEquals(1, fc3)
        assertFalse(MercyHintRules.isArmed(k13, fk3, fc3))

        // Engine hint usage marks hintsUsed (impacts stars) while prefs bank / board hint left stay untouched.
        val prefs = Prefs(FakeSharedPreferences()).apply { hintBank = 2 }
        val board = Board(
            rows = 3,
            cols = 3,
            arrows = mapOf(1 to Arrow(1, GridPos(0, 1), Direction.UP, listOf(GridPos(1, 1), GridPos(0, 1)))),
        )
        val e = GameEngine(board, 12)
        e.useHint()
        assertEquals(2, prefs.hintBank)
        assertEquals(1, e.hintsUsed)
        assertTrue(e.starsSoFar < Scoring.MAX_STARS)
    }
}
