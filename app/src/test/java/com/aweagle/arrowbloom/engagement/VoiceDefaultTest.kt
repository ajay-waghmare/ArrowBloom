package com.aweagle.arrowbloom.engagement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceDefaultTest {

    @Test
    fun decideVoiceDefault_coversAllCases() {
        val upgradeFalseRc = decideVoiceDefault(isUpgrade = true, rcActivated = true, rcValue = false)
        assertTrue(upgradeFalseRc.voiceOn)
        assertEquals("legacy", upgradeFalseRc.bucket)

        val newRcTrue = decideVoiceDefault(isUpgrade = false, rcActivated = true, rcValue = true)
        assertTrue(newRcTrue.voiceOn)
        assertEquals("on", newRcTrue.bucket)

        val newRcFalse = decideVoiceDefault(isUpgrade = false, rcActivated = true, rcValue = false)
        assertFalse(newRcFalse.voiceOn)
        assertEquals("off", newRcFalse.bucket)

        val newUnassigned = decideVoiceDefault(isUpgrade = false, rcActivated = false, rcValue = false)
        assertTrue(newUnassigned.voiceOn)
        assertEquals("unassigned", newUnassigned.bucket)
    }
}
