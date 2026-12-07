package com.aweagle.arrowbloom.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.util.Log
import android.view.accessibility.AccessibilityManager
import com.aweagle.arrowbloom.BuildConfig
import com.aweagle.arrowbloom.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Plays recorded praise clips through one [SoundPool] (`maxStreams = 1`, speech attributes).
 *
 * All 30 raw resources load on [Dispatchers.IO] off the main thread. Any muted phone, zero media
 * stream, active TalkBack touch exploration, or closed `soundOn && voiceOn` gate skips playback
 * silently while the visual WordArt remains on screen (S2 §3.3, §3.5, §5.4, §9).
 */
class VoicePlayer(
    context: Context,
    private val music: MusicEngine,
    private val soundOn: () -> Boolean,
    private val voiceOn: () -> Boolean,
    private val scope: CoroutineScope,
) {
    private val appCtx = context.applicationContext
    private val audioManager = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val a11yManager = appCtx.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager

    private val soundIds = ConcurrentHashMap<String, Int>()
    private val loadedIds = ConcurrentHashMap<Int, Boolean>()

    @Volatile private var released = false
    @Volatile private var activeStreamId: Int? = null
    private var unduckJob: Job? = null

    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(1)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) loadedIds[sampleId] = true
            }
        }

    init {
        preloadAsync()
    }

    private fun preloadAsync() {
        scope.launch(Dispatchers.IO) {
            if (BuildConfig.DEBUG) {
                runCatching { Log.i(TAG, "preloadAsync thread=${Thread.currentThread().name}") }
            }
            for ((clipId, resId) in CLIPS) {
                if (released) break
                val id = runCatching { pool.load(appCtx, resId, 1) }.getOrNull() ?: continue
                soundIds[clipId] = id
            }
        }
    }

    /**
     * Attempts to play [key] take [take]. Returns `true` when playback started (used to log
     * `praise_shown.voice = 1`), `false` when gated, muted, TalkBack-active, or not loaded yet.
     */
    fun play(key: String, take: Int): Boolean {
        if (released || !soundOn() || !voiceOn()) return false
        if (a11yManager?.isTouchExplorationEnabled == true) return false
        val vol = runCatching { audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 1 }.getOrDefault(1)
        if (vol <= 0) return false

        val normalizedTake = if (take == 2) 2 else 1
        val clipId = "${key}_$normalizedTake"
        val soundId = soundIds[clipId] ?: return false
        if (loadedIds[soundId] != true) return false

        activeStreamId?.let { prev -> runCatching { pool.stop(prev) } }
        unduckJob?.cancel()

        val streamId = runCatching {
            pool.play(soundId, VOICE_GAIN, VOICE_GAIN, 1, 0, 1f)
        }.getOrDefault(0)
        if (streamId == 0) return false

        activeStreamId = streamId
        music.duck(db = DUCK_DB, downMs = DUCK_DOWN_MS, upMs = DUCK_UP_MS)
        val durMs = VoiceDurations.msFor(key, normalizedTake)
        unduckJob = scope.launch {
            delay(durMs + 40L)
            music.unduck()
        }
        return true
    }

    fun stop() {
        unduckJob?.cancel()
        unduckJob = null
        activeStreamId?.let { prev -> runCatching { pool.stop(prev) } }
        activeStreamId = null
        music.unduck()
    }

    fun release() {
        if (released) return
        stop()
        released = true
        runCatching { pool.release() }
        loadedIds.clear()
        soundIds.clear()
    }

    companion object {
        private const val TAG = "VoicePlayer"

        /**
         * Fixed relative voice gain so spoken praise sits ~2 dB above SFX without clipping
         * peak -1 dBFS clips on Phone speaker / AVD (S2 §3.5).
         */
        const val VOICE_GAIN = 0.85f
        private const val DUCK_DB = 8f
        private const val DUCK_DOWN_MS = 80
        private const val DUCK_UP_MS = 250

        /** Explicit R.raw references keep all 30 clips reachable under R8 resource shrinking. */
        val CLIPS: Map<String, Int> = mapOf(
            "nice_1" to R.raw.voice_nice_1,
            "nice_2" to R.raw.voice_nice_2,
            "great_1" to R.raw.voice_great_1,
            "great_2" to R.raw.voice_great_2,
            "excellent_1" to R.raw.voice_excellent_1,
            "excellent_2" to R.raw.voice_excellent_2,
            "awesome_1" to R.raw.voice_awesome_1,
            "awesome_2" to R.raw.voice_awesome_2,
            "unstoppable_1" to R.raw.voice_unstoppable_1,
            "unstoppable_2" to R.raw.voice_unstoppable_2,
            "fabulous_1" to R.raw.voice_fabulous_1,
            "fabulous_2" to R.raw.voice_fabulous_2,
            "great_job_1" to R.raw.voice_great_job_1,
            "great_job_2" to R.raw.voice_great_job_2,
            "well_done_1" to R.raw.voice_well_done_1,
            "well_done_2" to R.raw.voice_well_done_2,
            "you_did_it_1" to R.raw.voice_you_did_it_1,
            "you_did_it_2" to R.raw.voice_you_did_it_2,
            "brilliant_1" to R.raw.voice_brilliant_1,
            "brilliant_2" to R.raw.voice_brilliant_2,
            "on_a_roll_1" to R.raw.voice_on_a_roll_1,
            "on_a_roll_2" to R.raw.voice_on_a_roll_2,
            "amazing_streak_1" to R.raw.voice_amazing_streak_1,
            "amazing_streak_2" to R.raw.voice_amazing_streak_2,
            "what_a_comeback_1" to R.raw.voice_what_a_comeback_1,
            "what_a_comeback_2" to R.raw.voice_what_a_comeback_2,
            "full_bloom_1" to R.raw.voice_full_bloom_1,
            "full_bloom_2" to R.raw.voice_full_bloom_2,
            "so_close_1" to R.raw.voice_so_close_1,
            "so_close_2" to R.raw.voice_so_close_2,
        )
    }
}
