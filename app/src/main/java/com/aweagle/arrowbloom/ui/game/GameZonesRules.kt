package com.aweagle.arrowbloom.ui.game

import com.aweagle.arrowbloom.ui.PraiseUi

/**
 * Pure zone visibility & height preservation rules for the game screen (S5 §3.3 & §3.5).
 */
object GameZonesRules {

    /**
     * Once a board shows a coach line (Level 1 or first blocked lesson), [hasCoachZone] stays true
     * for the rest of that board so the board never jumps when the card fades out. Normal boards
     * never reserve the 72 dp slot.
     */
    fun nextCoachZoneState(currentBoardHasZone: Boolean, coachNowPresent: Boolean): Boolean =
        currentBoardHasZone || coachNowPresent

    /** New praise lines replace any visible line immediately. */
    fun resolvePraise(incoming: PraiseUi?): PraiseUi? = incoming

    fun isPraiseVisible(praise: PraiseUi?): Boolean = praise != null
}
