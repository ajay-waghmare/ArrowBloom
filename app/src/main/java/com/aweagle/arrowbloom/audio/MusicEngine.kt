package com.aweagle.arrowbloom.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Pure PCM synthesis core for [MusicEngine] (no Android runtime calls so it can be unit-tested
 * on the JVM for headroom and zero-allocation behaviour).
 */
internal class SynthCore(val sampleRate: Int = 44100) {

    @Volatile var musicOn = true
    @Volatile var soundOn = true
    @Volatile var targetIntensity = 0f

    private var intensity = 0f
    private var master = 0f
    private var musicGain = 1f

    // Music-only ducking envelope (§3.5: -8 dB down in 80 ms, up in 250 ms; effects never ducked)
    @Volatile private var targetDuckGain = 1f
    @Volatile private var duckDownStep = 1f / (0.080f * sampleRate)
    @Volatile private var duckUpStep = 1f / (0.250f * sampleRate)
    private var duckGain = 1f

    private var n = 0L
    private val bpm = 72.0
    private val beatDur = 60.0 / bpm
    private val stepDur = beatDur / 2.0
    private var lastStep = -1L
    private var rngState = 0x5A17C3E9

    private val chords = arrayOf(
        intArrayOf(57, 60, 64),
        intArrayOf(53, 57, 60),
        intArrayOf(48, 55, 60),
        intArrayOf(55, 59, 62),
    )
    private val scale = intArrayOf(57, 60, 62, 64, 67, 69, 72, 74)
    private val starMidis = intArrayOf(69, 72, 74, 76, 79)
    private val bright = 1.0

    private var arpFreq = 0.0
    private var arpStart = -1.0
    private var arpDur = 0.0
    private var arpAmp = 0.0

    private class Voice {
        @JvmField var active = false
        @JvmField var mode = MODE_TONAL
        @JvmField var freq = 0.0
        @JvmField var freqEnd = 0.0
        @JvmField var start = 0L
        @JvmField var dur = 0L
        @JvmField var amp = 0.0
        @JvmField var soft = false
        @JvmField var attackSec = 0.008
        @JvmField var decayRate = 3.2
        @JvmField var s1 = 0.0
        @JvmField var s2 = 0.0
        @JvmField var qInv = 0.45
    }

    private class NoteReq(
        val mode: Int,
        val freq: Double,
        val freqEnd: Double,
        val delaySamples: Long,
        val durSamples: Long,
        val amp: Double,
        val soft: Boolean,
        val attackSec: Double,
        val decayRate: Double,
        val qInv: Double,
    )

    private val voices = Array(VOICES) { Voice() }
    private val pending = ConcurrentLinkedQueue<NoteReq>()

    private fun midiToFreq(m: Int): Double = 440.0 * 2.0.pow((m - 69) / 12.0)

    private fun midiFor(scaleIndex: Int): Double {
        val octave = scaleIndex / scale.size
        return midiToFreq(scale[scaleIndex % scale.size] + 12 * octave)
    }

    private fun nextNoise(): Double {
        var x = rngState
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        rngState = x
        return (x.toDouble() / Int.MAX_VALUE.toDouble())
    }

    private fun nextUnitRandom(): Double = (nextNoise() * 0.5 + 0.5).coerceIn(0.0, 0.999999)

    // ----- Mix & ducking ------------------------------------------------------

    fun duck(db: Float = 8f, downMs: Int = 80, upMs: Int = 250) {
        val target = 10.0.pow((-db.coerceAtLeast(0f)) / 20.0).toFloat().coerceIn(0.05f, 1f)
        val delta = (1f - target).coerceAtLeast(0.01f)
        val dSamples = (downMs.coerceAtLeast(1) * sampleRate) / 1000f
        val uSamples = (upMs.coerceAtLeast(1) * sampleRate) / 1000f
        duckDownStep = delta / dSamples
        duckUpStep = delta / uSamples
        targetDuckGain = target
    }

    fun unduck() {
        targetDuckGain = 1f
    }

    fun primeMasterForTest() {
        master = 1f
        musicGain = if (musicOn) 1f else 0f
    }

    // ----- Sound events (§3.1) -----------------------------------------------

    fun pressTick() {
        enqueue(
            mode = MODE_CLICK,
            freq = 920.0,
            delaySamples = 0L,
            durSec = 0.004,
            amp = 0.04,
            soft = true,
            attackSec = 0.0005,
            decayRate = 5.5,
        )
    }

    fun escapeNote(combo: Int, column: Int, cols: Int) {
        val base = ((column.coerceIn(0, cols - 1).toFloat() / cols.coerceAtLeast(1)) * 3).toInt()
        val shift = ((combo - 1).coerceAtLeast(0) * 2).coerceAtMost(12)
        enqueue(
            mode = MODE_TONAL,
            freq = midiFor(base + shift),
            delaySamples = 0L,
            durSec = 0.42,
            amp = 0.15,
            soft = false,
            attackSec = 0.008,
            decayRate = 3.2,
        )
    }

    fun petalPuff() {
        enqueueNoise(
            fcStart = 3000.0,
            fcEnd = 2800.0,
            delaySamples = 0L,
            durSec = 0.088,
            amp = 0.04,
            attackSec = 0.008,
            decayRate = 3.6,
            qInv = 0.42,
        )
    }

    fun chainSparkle() {
        val run = intArrayOf(81, 84, 88)
        for (i in run.indices) {
            enqueue(
                mode = MODE_BELL,
                freq = midiToFreq(run[i]),
                delaySamples = (i * sampleRate * 0.055).toLong(),
                durSec = 0.24,
                amp = 0.085,
                soft = false,
                attackSec = 0.005,
                decayRate = 3.4,
            )
        }
    }

    fun blockedThud() {
        enqueue(mode = MODE_TONAL, freq = midiToFreq(scale[0] - 12), delaySamples = 0L, durSec = 0.16, amp = 0.11, soft = true)
        enqueue(mode = MODE_TONAL, freq = midiToFreq(scale[0] - 14), delaySamples = (sampleRate * 0.07).toLong(), durSec = 0.2, amp = 0.09, soft = true)
    }

    fun heartCrack() {
        enqueueNoise(
            fcStart = 2400.0,
            fcEnd = 1600.0,
            delaySamples = 0L,
            durSec = 0.030,
            amp = 0.06,
            attackSec = 0.002,
            decayRate = 4.2,
            qInv = 0.65,
        )
    }

    fun bloomRun() {
        for (k in 0 until 5) enqueue(mode = MODE_TONAL, freq = midiFor(k * 2), delaySamples = (k * sampleRate * 0.07).toLong(), durSec = 0.5, amp = 0.16)
        enqueue(mode = MODE_TONAL, freq = midiFor(10), delaySamples = (5 * sampleRate * 0.07).toLong(), durSec = 0.9, amp = 0.14)
    }

    fun bloomSwell() {
        val notes = intArrayOf(69, 72, 74, 76, 79, 81)
        for (k in notes.indices) {
            val isLast = k == notes.lastIndex
            enqueue(
                mode = MODE_BELL,
                freq = midiToFreq(notes[k]),
                delaySamples = (k * sampleRate * 0.14).toLong(),
                durSec = if (isLast) 0.50 else 0.42,
                amp = if (isLast) 0.095 else 0.075,
                soft = true,
                attackSec = 0.045,
                decayRate = 2.8,
            )
        }
    }

    fun starChime(index: Int) {
        val midi = starMidis[index.coerceIn(0, starMidis.lastIndex)]
        enqueue(
            mode = MODE_BELL,
            freq = midiToFreq(midi),
            delaySamples = 0L,
            durSec = 0.18,
            amp = 0.105,
            soft = false,
            attackSec = 0.006,
            decayRate = 3.0,
        )
    }

    fun coinTick() {
        enqueue(
            mode = MODE_BELL,
            freq = midiToFreq(81),
            delaySamples = 0L,
            durSec = 0.045,
            amp = 0.055,
            soft = false,
            attackSec = 0.002,
            decayRate = 4.5,
        )
    }

    fun coinClink() {
        enqueue(mode = MODE_BELL, freq = midiToFreq(88), delaySamples = 0L, durSec = 0.16, amp = 0.07, attackSec = 0.003, decayRate = 3.6)
        enqueue(mode = MODE_BELL, freq = midiToFreq(93), delaySamples = (sampleRate * 0.03).toLong(), durSec = 0.24, amp = 0.08, attackSec = 0.003, decayRate = 3.2)
    }

    fun bloomMotif() {
        val motif = intArrayOf(69, 76, 81)
        for (i in motif.indices) {
            enqueue(
                mode = MODE_BELL,
                freq = midiToFreq(motif[i]),
                delaySamples = (i * sampleRate * 0.14).toLong(),
                durSec = if (i == motif.lastIndex) 0.55 else 0.36,
                amp = 0.085,
                soft = true,
                attackSec = 0.015,
                decayRate = 3.0,
            )
        }
    }

    fun flameWhoosh() {
        enqueueNoise(
            fcStart = 550.0,
            fcEnd = 2200.0,
            delaySamples = 0L,
            durSec = 0.40,
            amp = 0.07,
            attackSec = 0.045,
            decayRate = 3.0,
            qInv = 0.48,
        )
    }

    fun fanfare() {
        val arp = intArrayOf(69, 72, 74, 76, 79, 81)
        for (i in arp.indices) {
            enqueue(
                mode = MODE_BELL,
                freq = midiToFreq(arp[i]),
                delaySamples = (i * sampleRate * 0.13).toLong(),
                durSec = 0.42,
                amp = 0.062,
                soft = true,
                attackSec = 0.012,
                decayRate = 3.2,
            )
        }
        val chordAt = (sampleRate * 0.85).toLong()
        val chord = intArrayOf(69, 76, 81)
        val chordAmps = doubleArrayOf(0.038, 0.032, 0.032)
        for (i in chord.indices) {
            enqueue(
                mode = MODE_TONAL,
                freq = midiToFreq(chord[i]),
                delaySamples = chordAt,
                durSec = 2.15,
                amp = chordAmps[i],
                soft = true,
                attackSec = 0.08,
                decayRate = 2.4,
            )
        }
    }

    fun failNotes() {
        enqueue(mode = MODE_TONAL, freq = midiToFreq(64), delaySamples = 0L, durSec = 0.34, amp = 0.095, soft = true, attackSec = 0.02, decayRate = 3.0)
        enqueue(mode = MODE_TONAL, freq = midiToFreq(60), delaySamples = (sampleRate * 0.21).toLong(), durSec = 0.48, amp = 0.088, soft = true, attackSec = 0.02, decayRate = 2.8)
    }

    fun chestPop() {
        enqueueNoise(
            fcStart = 900.0,
            fcEnd = 1900.0,
            delaySamples = 0L,
            durSec = 0.028,
            amp = 0.07,
            attackSec = 0.002,
            decayRate = 4.2,
            qInv = 0.55,
        )
        val trill = intArrayOf(79, 81, 84, 88)
        for (i in trill.indices) {
            enqueue(
                mode = MODE_BELL,
                freq = midiToFreq(trill[i]),
                delaySamples = (sampleRate * (0.045 + i * 0.075)).toLong(),
                durSec = 0.15,
                amp = 0.07,
                soft = false,
                attackSec = 0.004,
                decayRate = 3.4,
            )
        }
    }

    fun hintPing() {
        enqueue(mode = MODE_TONAL, freq = midiToFreq(scale[scale.size - 1] + 12), delaySamples = 0L, durSec = 0.35, amp = 0.08)
    }

    fun undoNote() {
        enqueue(mode = MODE_TONAL, freq = midiFor(4), delaySamples = 0L, durSec = 0.18, amp = 0.09, soft = true)
        enqueue(mode = MODE_TONAL, freq = midiFor(2), delaySamples = (sampleRate * 0.08).toLong(), durSec = 0.25, amp = 0.09, soft = true)
    }

    fun clearPendingAndVoices() {
        pending.clear()
        for (v in voices) v.active = false
        n = 0L
    }

    private fun enqueue(
        mode: Int,
        freq: Double,
        delaySamples: Long,
        durSec: Double,
        amp: Double,
        soft: Boolean = false,
        attackSec: Double = if (soft) 0.02 else 0.008,
        decayRate: Double = 3.2,
    ) {
        pending.offer(
            NoteReq(
                mode = mode,
                freq = freq,
                freqEnd = freq,
                delaySamples = delaySamples,
                durSamples = (durSec * sampleRate).toLong().coerceAtLeast(1L),
                amp = amp,
                soft = soft,
                attackSec = attackSec,
                decayRate = decayRate,
                qInv = 0.45,
            )
        )
    }

    private fun enqueueNoise(
        fcStart: Double,
        fcEnd: Double,
        delaySamples: Long,
        durSec: Double,
        amp: Double,
        attackSec: Double,
        decayRate: Double,
        qInv: Double,
    ) {
        pending.offer(
            NoteReq(
                mode = MODE_NOISE,
                freq = 2.0 * sin(PI * fcStart.coerceIn(80.0, sampleRate * 0.22) / sampleRate),
                freqEnd = 2.0 * sin(PI * fcEnd.coerceIn(80.0, sampleRate * 0.22) / sampleRate),
                delaySamples = delaySamples,
                durSamples = (durSec * sampleRate).toLong().coerceAtLeast(1L),
                amp = amp,
                soft = true,
                attackSec = attackSec,
                decayRate = decayRate,
                qInv = qInv,
            )
        )
    }

    fun render(buf: ShortArray) {
        drainNotes()
        val wantMusic = if (musicOn) 1f else 0f
        for (i in buf.indices) {
            intensity += (targetIntensity - intensity) * 0.00006f
            master += (1f - master) * 0.00004f
            musicGain += (wantMusic - musicGain) * 0.0002f
            val td = targetDuckGain
            duckGain = when {
                duckGain > td -> (duckGain - duckDownStep).coerceAtLeast(td)
                duckGain < td -> (duckGain + duckUpStep).coerceAtMost(td)
                else -> td
            }
            val v = (sample() * master * 0.32f).coerceIn(-1f, 1f)
            buf[i] = (v * 32767f).toInt().toShort()
            n++
        }
    }

    private fun drainNotes() {
        var req = pending.poll()
        while (req != null) {
            val slot = voices.firstOrNull { !it.active } ?: voices.minByOrNull { it.start }!!
            slot.mode = req.mode
            slot.freq = req.freq
            slot.freqEnd = req.freqEnd
            slot.start = n + req.delaySamples
            slot.dur = req.durSamples
            slot.amp = req.amp
            slot.soft = req.soft
            slot.attackSec = req.attackSec
            slot.decayRate = req.decayRate
            slot.s1 = 0.0
            slot.s2 = 0.0
            slot.qInv = req.qInv
            slot.active = true
            req = pending.poll()
        }
    }

    private fun padFor(chord: IntArray, t: Double, trem: Double): Double {
        var s = 0.0
        for (m in chord) {
            val f = midiToFreq(m)
            s += 0.11 * trem * sin(2 * PI * f * t)
            s += 0.018 * bright * trem * sin(2 * PI * f * 2 * t)
        }
        return s
    }

    private fun sample(): Float {
        val t = n / sampleRate.toDouble()
        var s = 0.0

        val effectiveMusicGain = musicGain * duckGain
        if (effectiveMusicGain > 0.001f) {
            val pos = t / 4.0
            val idx = pos.toInt()
            val frac = pos - idx
            val cur = chords[idx % chords.size]
            val nxt = chords[(idx + 1) % chords.size]
            val xLen = 0.18
            val w = if (frac > 1.0 - xLen) (frac - (1.0 - xLen)) / xLen else 0.0
            val trem = 0.9 + 0.1 * sin(2 * PI * 0.1 * t)

            val step = (t / stepDur).toLong()
            if (step != lastStep) {
                lastStep = step
                if (nextUnitRandom() < 0.14 + 0.40 * intensity) {
                    arpFreq = midiToFreq(scale[(nextUnitRandom() * scale.size).toInt().coerceIn(0, scale.size - 1)])
                    arpStart = t
                    arpDur = stepDur * (1.6 + nextUnitRandom())
                    arpAmp = 0.09 + 0.06 * intensity
                }
            }

            var m = (1.0 - w) * padFor(cur, t, trem)
            if (w > 0.0) m += w * padFor(nxt, t, trem)

            val beat = (t / beatDur).toLong()
            if (beat % 2 == 0L) {
                val phase = (t % beatDur) / beatDur
                val atk = (phase / 0.06).coerceAtMost(1.0)
                m += 0.13 * atk * exp(-2.2 * phase) * sin(2 * PI * midiToFreq(cur[0] - 12) * t)
            }

            if (arpStart >= 0) {
                val lt = t - arpStart
                if (lt in 0.0..arpDur) {
                    val atk = (lt / 0.025).coerceAtMost(1.0)
                    val dec = exp(-2.6 * lt / arpDur)
                    m += arpAmp * atk * dec * (sin(2 * PI * arpFreq * t) + 0.07 * bright * sin(2 * PI * arpFreq * 2 * t))
                }
            }
            s += m * effectiveMusicGain
        }

        if (soundOn) {
            for (v in voices) {
                if (!v.active) continue
                val lt = n - v.start
                if (lt < 0) continue
                if (lt >= v.dur) {
                    v.active = false
                    continue
                }
                val ltSec = lt / sampleRate.toDouble()
                val durSec = v.dur / sampleRate.toDouble()
                val progress = (ltSec / durSec).coerceIn(0.0, 1.0)
                val atk = (ltSec / v.attackSec).coerceAtMost(1.0)
                val env = atk * exp(-v.decayRate * progress)
                when (v.mode) {
                    MODE_TONAL -> {
                        val osc = sin(2 * PI * v.freq * t) + 0.08 * bright * sin(2 * PI * v.freq * 2 * t)
                        s += v.amp * env * osc
                    }
                    MODE_BELL -> {
                        val osc = sin(2 * PI * v.freq * t) + 0.12 * bright * sin(2 * PI * v.freq * 2 * t)
                        s += v.amp * env * osc
                    }
                    MODE_NOISE -> {
                        val f = v.freq + (v.freqEnd - v.freq) * progress
                        val white = nextNoise()
                        v.s1 = (v.s1 + f * v.s2).coerceIn(-1.5, 1.5)
                        val high = white - v.s1 - v.qInv * v.s2
                        v.s2 = (v.s2 + f * high).coerceIn(-1.5, 1.5)
                        s += v.amp * env * v.s2.coerceIn(-1.0, 1.0)
                    }
                    MODE_CLICK -> {
                        val osc = sin(2 * PI * v.freq * ltSec)
                        s += v.amp * env * osc
                    }
                }
            }
        }

        return tanh(s * 1.05).toFloat()
    }

    companion object {
        private const val VOICES = 24
        private const val MODE_TONAL = 0
        private const val MODE_BELL = 1
        private const val MODE_NOISE = 2
        private const val MODE_CLICK = 3
    }
}

/**
 * Procedural audio engine: ambient A-minor pentatonic background layer plus zero-allocation
 * real-time sound effects streamed through one [AudioTrack]. Swallows device audio failures so
 * audio can never interrupt gameplay.
 */
class MusicEngine {

    private val core = SynthCore(44100)

    @Volatile private var playing = false
    @Volatile private var released = false

    private var track: AudioTrack? = null
    private var thread: Thread? = null

    fun setPlaying(on: Boolean) {
        if (released) return
        if (on && (core.musicOn || core.soundOn)) {
            ensureStarted()
            playing = true
            try { track?.play() } catch (_: Throwable) {}
        } else {
            playing = false
            try { track?.pause() } catch (_: Throwable) {}
        }
    }

    fun setMusicOn(on: Boolean) {
        core.musicOn = on
        if (!on && !core.soundOn) setPlaying(false)
    }

    fun setSoundOn(on: Boolean) {
        core.soundOn = on
        if (!on && !core.musicOn) setPlaying(false)
    }

    fun setIntensity(v: Float) {
        core.targetIntensity = v.coerceIn(0f, 1f)
    }

    fun duck(db: Float = 8f, downMs: Int = 80, upMs: Int = 250) {
        core.duck(db, downMs, upMs)
    }

    fun unduck() {
        core.unduck()
    }

    fun release() {
        released = true
        playing = false
        try { thread?.join(200) } catch (_: Throwable) {}
        try { track?.stop() } catch (_: Throwable) {}
        try { track?.release() } catch (_: Throwable) {}
        track = null
    }

    fun pressTick() { if (canPlaySound()) core.pressTick() }
    fun escapeNote(combo: Int, column: Int, cols: Int) { if (canPlaySound()) core.escapeNote(combo, column, cols) }
    fun petalPuff() { if (canPlaySound()) core.petalPuff() }
    fun chainSparkle() { if (canPlaySound()) core.chainSparkle() }
    fun blockedThud() { if (canPlaySound()) core.blockedThud() }
    fun heartCrack() { if (canPlaySound()) core.heartCrack() }
    fun bloomRun() { if (canPlaySound()) core.bloomRun() }
    fun bloomSwell() { if (canPlaySound()) core.bloomSwell() }
    fun starChime(index: Int) { if (canPlaySound()) core.starChime(index) }
    fun coinTick() { if (canPlaySound()) core.coinTick() }
    fun coinClink() { if (canPlaySound()) core.coinClink() }
    fun bloomMotif() { if (canPlaySound()) core.bloomMotif() }
    fun flameWhoosh() { if (canPlaySound()) core.flameWhoosh() }
    fun fanfare() { if (canPlaySound()) core.fanfare() }
    fun failNotes() { if (canPlaySound()) core.failNotes() }
    fun chestPop() { if (canPlaySound()) core.chestPop() }
    fun hintPing() { if (canPlaySound()) core.hintPing() }
    fun undoNote() { if (canPlaySound()) core.undoNote() }

    private fun canPlaySound(): Boolean = !released && core.soundOn && playing && track != null

    private fun ensureStarted() {
        if (track != null || released) return
        try {
            val sr = core.sampleRate
            val minBuf = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sr)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(maxOf(minBuf, sr / 2))
                .build()
            thread = Thread { run() }.apply { isDaemon = true; name = "MusicEngine"; start() }
        } catch (t: Throwable) {
            Log.w(TAG, "init failed", t)
        }
    }

    private fun run() {
        val buf = ShortArray(1024)
        while (!released) {
            val t = track
            if (t == null || !playing) {
                try { Thread.sleep(40) } catch (_: InterruptedException) {}
                continue
            }
            core.render(buf)
            try { t.write(buf, 0, buf.size) } catch (th: Throwable) { Log.w(TAG, "write failed", th) }
        }
    }

    companion object {
        private const val TAG = "MusicEngine"
    }
}
