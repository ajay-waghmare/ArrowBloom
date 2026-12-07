package com.aweagle.arrowbloom.audio

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MusicEngineTest {

    private fun measurePeak(musicOn: Boolean = false, trigger: SynthCore.() -> Unit): Int {
        val core = SynthCore(44100).apply {
            this.musicOn = musicOn
            this.soundOn = true
            primeMasterForTest()
            trigger()
        }
        val chunk = ShortArray(1024)
        var peak = 0
        // Render 3.5 seconds (enough for fanfare)
        repeat(155) {
            core.render(chunk)
            for (s in chunk) {
                val a = abs(s.toInt())
                if (a > peak) peak = a
            }
        }
        return peak
    }

    @Test
    fun allNewSounds_stayAtOrBelowEscapeComboOnePeak() {
        val baseline = measurePeak { escapeNote(combo = 1, column = 2, cols = 5) }
        assertTrue("Expected baseline escape peak > 500, got $baseline", baseline > 500)

        val sounds: Map<String, SynthCore.() -> Unit> = linkedMapOf(
            "pressTick" to { pressTick() },
            "petalPuff" to { petalPuff() },
            "chainSparkle" to { chainSparkle() },
            "heartCrack" to { heartCrack() },
            "bloomSwell" to { bloomSwell() },
            "starChime(0)" to { starChime(0) },
            "starChime(4)" to { starChime(4) },
            "coinTick" to { coinTick() },
            "coinClink" to { coinClink() },
            "bloomMotif" to { bloomMotif() },
            "flameWhoosh" to { flameWhoosh() },
            "fanfare" to { fanfare() },
            "failNotes" to { failNotes() },
            "chestPop" to { chestPop() },
        )
        for ((name, fn) in sounds) {
            val peak = measurePeak(trigger = fn)
            assertTrue("$name peak=$peak exceeded escape(1) peak=$baseline", peak in 1..baseline)
        }
    }

    @Test
    fun ducking_attenuatesMusicLayerWithoutMutingSoundEffects() {
        // Music alone peak vs ducked music peak
        val fullMusicPeak = measurePeak(musicOn = true) {}
        val duckedMusicPeak = measurePeak(musicOn = true) { duck(db = 8f, downMs = 10, upMs = 500) }
        assertTrue("Expected ducked peak ($duckedMusicPeak) < full ($fullMusicPeak)", duckedMusicPeak < fullMusicPeak)

        // Escape effect with ducking active retains full peak
        val sfxNormal = measurePeak(musicOn = false) { escapeNote(1, 2, 5) }
        val sfxDucked = measurePeak(musicOn = false) {
            duck(db = 8f, downMs = 10, upMs = 500)
            escapeNote(1, 2, 5)
        }
        assertTrue("Effects must not duck ($sfxDucked vs $sfxNormal)", abs(sfxDucked - sfxNormal) <= 5)
    }
}
