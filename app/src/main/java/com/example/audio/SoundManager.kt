package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * Crash-safe procedural horror audio engine:
 * - Haunting music-box melody layered with soft rain/wind ambience (louder rain outdoors)
 * - Distinct per-character typewriter voice blips (RPG Maker style)
 * - Chapter chime, page rustle, well splash, phone ring, heartbeat, thunder & twist stings
 * - Bounded Semaphore(3) AudioTrack pool + silence padding to prevent AudioFlinger crashes.
 */
class SoundManager(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 16000
    private val maxConcurrentSfx = Semaphore(3)
    private var ambienceJob: Job? = null

    @Volatile var soundEnabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile private var released: Boolean = false
    @Volatile private var outdoorRainMode: Boolean = false
    @Volatile private var tensionLevel: Float = 0f

    @Volatile private var lastTypeTickMs: Long = 0L
    @Volatile private var lastFootstepMs: Long = 0L
    @Volatile private var lastHeartbeatMs: Long = 0L

    private val minBufferBytes: Int by lazy {
        try {
            val min = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            if (min > 0) min else 4096
        } catch (_: Throwable) {
            4096
        }
    }

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Throwable) {
        null
    }

    private val footstepSamples by lazy { ensureMinBuffer(generateFootstep()) }
    private val doorCreakSamples by lazy { ensureMinBuffer(generateDoorCreak()) }
    private val lockRattleSamples by lazy { ensureMinBuffer(generateLockRattle()) }
    private val pickupSamples by lazy { ensureMinBuffer(generatePickupChime()) }
    private val chimeSamples by lazy { ensureMinBuffer(generateMusicBoxChime()) }
    private val pageRustleSamples by lazy { ensureMinBuffer(generatePageRustle()) }
    private val waterSplashSamples by lazy { ensureMinBuffer(generateWaterSplash()) }
    private val switchSamples by lazy { ensureMinBuffer(generateSwitchClick()) }
    private val heartbeatSamples by lazy { ensureMinBuffer(generateHeartbeat()) }
    private val thunderSamples by lazy { ensureMinBuffer(generateThunder()) }
    private val twistStingSamples by lazy { ensureMinBuffer(generateTwistSting()) }
    private val jumpscareSamples by lazy { ensureMinBuffer(generateJumpscare()) }
    private val endingGoodSamples by lazy { ensureMinBuffer(generateMelancholicChord()) }
    private val phoneRingSamples by lazy { ensureMinBuffer(generatePhoneRing()) }

    private val voiceTickMap: Map<String, ShortArray> by lazy {
        mapOf(
            "RAKA" to ensureMinBuffer(generateVoiceBlip(430f, 0.032f, 0.11f)),
            "SARI" to ensureMinBuffer(generateVoiceBlip(640f, 0.034f, 0.10f)),
            "DARMO" to ensureMinBuffer(generateVoiceBlip(260f, 0.036f, 0.13f)),
            "NAYA" to ensureMinBuffer(generateVoiceBlip(540f, 0.028f, 0.10f)),
            "RATNA" to ensureMinBuffer(generateVoiceBlip(490f, 0.038f, 0.10f)),
            "WHISPER" to ensureMinBuffer(generateVoiceBlip(195f, 0.042f, 0.11f, eerie = true)),
            "NOTE" to ensureMinBuffer(generateVoiceBlip(820f, 0.020f, 0.06f)),
            "NARRATOR" to ensureMinBuffer(generateVoiceBlip(350f, 0.022f, 0.065f)),
        )
    }

    private fun ensureMinBuffer(raw: ShortArray): ShortArray {
        val minSamples = max(raw.size, (minBufferBytes + 1) / 2)
        return if (raw.size >= minSamples) raw else raw.copyOf(minSamples)
    }

    private fun nowMs(): Long = try {
        SystemClock.elapsedRealtime()
    } catch (_: Throwable) {
        System.currentTimeMillis()
    }

    fun setOutdoorRain(outdoor: Boolean) {
        outdoorRainMode = outdoor
    }

    fun updateTension(level: Float) {
        tensionLevel = level.coerceIn(0f, 1f)
    }

    fun playFootstep() {
        val now = nowMs()
        if (now - lastFootstepMs < 240L) return
        lastFootstepMs = now
        if (soundEnabled) playPcm(footstepSamples)
    }

    fun playDoorCreak() {
        if (soundEnabled) playPcm(doorCreakSamples)
        vibrate(20L, 85)
    }

    fun playLocked() {
        if (soundEnabled) playPcm(lockRattleSamples)
        vibrate(32L, 120)
    }

    fun playPickup() {
        if (soundEnabled) playPcm(pickupSamples)
        vibrate(35L, 130)
    }

    fun playChime() {
        if (soundEnabled) playPcm(chimeSamples)
    }

    fun playPageRustle() {
        if (soundEnabled) playPcm(pageRustleSamples)
    }

    fun playWaterSplash() {
        if (soundEnabled) playPcm(waterSplashSamples)
        vibrate(28L, 95)
    }

    fun playTypeTick(speakerKey: String = "NARRATOR") {
        val now = nowMs()
        if (now - lastTypeTickMs < 72L) return
        lastTypeTickMs = now
        if (soundEnabled) {
            val samples = voiceTickMap[speakerKey] ?: voiceTickMap.getValue("NARRATOR")
            playPcm(samples)
        }
    }

    fun playSwitch() {
        if (soundEnabled) playPcm(switchSamples)
        vibrate(14L, 90)
    }

    fun playHeartbeat(intensity: Float = 1f) {
        val now = nowMs()
        if (now - lastHeartbeatMs < 320L) return
        lastHeartbeatMs = now
        if (soundEnabled) {
            val safe = intensity.coerceIn(0.25f, 1f)
            val scaled = if (safe >= 0.99f) heartbeatSamples else {
                ShortArray(heartbeatSamples.size) { i ->
                    (heartbeatSamples[i] * safe).toInt().toShort()
                }
            }
            playPcm(scaled)
        }
        vibrate((28 + (intensity * 26)).toLong(), (90 + intensity * 120).toInt().coerceIn(40, 230))
    }

    fun playThunder() {
        if (soundEnabled) playPcm(thunderSamples)
        vibrate(110L, 160)
    }

    fun playTwistSting() {
        if (soundEnabled) playPcm(twistStingSamples)
        vibrate(90L, 210)
    }

    fun playJumpscare() {
        if (soundEnabled) playPcm(jumpscareSamples)
        vibrate(220L, 240)
    }

    fun playEndingGood() {
        if (soundEnabled) playPcm(endingGoodSamples)
    }

    fun playPhoneRing() {
        if (soundEnabled) playPcm(phoneRingSamples)
        vibrate(55L, 110)
    }

    fun startAmbience() {
        if (released || ambienceJob?.isActive == true) return
        ambienceJob = scope.launch {
            val indoorBuf = ensureMinBuffer(generateIndoorMusicBoxLoop())
            val outdoorBuf = ensureMinBuffer(generateOutdoorRainLoop())
            var track: AudioTrack? = null
            var activeOutdoor: Boolean? = null
            try {
                while (isActive && !released) {
                    if (soundEnabled) {
                        val wantOutdoor = outdoorRainMode
                        if (track == null || activeOutdoor != wantOutdoor) {
                            releaseTrackQuietly(track)
                            track = null
                            val buf = if (wantOutdoor) outdoorBuf else indoorBuf
                            val candidate = buildStaticTrack(buf, AudioAttributes.CONTENT_TYPE_MUSIC)
                            if (candidate != null) {
                                try {
                                    candidate.setLoopPoints(0, buf.size, -1)
                                    val vol = if (wantOutdoor) 0.92f else 0.78f
                                    candidate.setVolume(vol)
                                    candidate.play()
                                    track = candidate
                                    activeOutdoor = wantOutdoor
                                } catch (_: Throwable) {
                                    releaseTrackQuietly(candidate)
                                    delay(1500L)
                                }
                            } else {
                                delay(1500L)
                            }
                        } else {
                            // Subtle dynamic swell when entity tension rises
                            try {
                                val baseVol = if (activeOutdoor == true) 0.92f else (0.76f + tensionLevel * 0.22f)
                                track.setVolume(baseVol.coerceIn(0.3f, 1.0f))
                            } catch (_: Throwable) {
                            }
                        }
                    } else if (track != null) {
                        releaseTrackQuietly(track)
                        track = null
                        activeOutdoor = null
                    }
                    delay(420L)
                }
            } finally {
                releaseTrackQuietly(track)
            }
        }
    }

    fun stopAmbience() {
        ambienceJob?.cancel()
        ambienceJob = null
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (released || !hapticsEnabled) return
        val v = vibrator ?: return
        try {
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = if (v.hasAmplitudeControl()) amplitude.coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE
                v.vibrate(VibrationEffect.createOneShot(durationMs.coerceIn(5L, 500L), amp))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs.coerceIn(5L, 500L))
            }
        } catch (_: Throwable) {
        }
    }

    private fun playPcm(samples: ShortArray) {
        if (released || samples.isEmpty()) return
        if (!maxConcurrentSfx.tryAcquire()) return
        scope.launch {
            var track: AudioTrack? = null
            try {
                track = buildStaticTrack(samples, AudioAttributes.CONTENT_TYPE_SONIFICATION)
                if (track != null) {
                    track.play()
                    val waitMs = ((samples.size * 1000L) / sampleRate).coerceIn(35L, 2200L) + 30L
                    delay(waitMs)
                }
            } catch (_: Throwable) {
            } finally {
                releaseTrackQuietly(track)
                maxConcurrentSfx.release()
            }
        }
    }

    private fun buildStaticTrack(samples: ShortArray, contentType: Int): AudioTrack? {
        if (released) return null
        var track: AudioTrack? = null
        return try {
            val byteSize = max(samples.size * 2, minBufferBytes)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(contentType)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                releaseTrackQuietly(track)
                null
            } else {
                val written = track.write(samples, 0, samples.size)
                if (written < 0) {
                    releaseTrackQuietly(track)
                    null
                } else {
                    track
                }
            }
        } catch (_: Throwable) {
            releaseTrackQuietly(track)
            null
        }
    }

    private fun releaseTrackQuietly(track: AudioTrack?) {
        if (track == null) return
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
        } catch (_: Throwable) {
        }
        try {
            track.release()
        } catch (_: Throwable) {
        }
    }

    private fun generateVoiceBlip(
        baseFreq: Float,
        duration: Float,
        gain: Float,
        eerie: Boolean = false,
    ): ShortArray {
        val count = (sampleRate * duration).toInt().coerceAtLeast(160)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = (1f - exp(-t * 360f)) * exp(-t * (2.6f / duration))
            val wobble = if (eerie) sin(2.0 * PI * 28.0 * t) * 18.0 else 0.0
            val tone = sin(2.0 * PI * (baseFreq + wobble) * t) +
                0.28 * sin(2.0 * PI * (baseFreq * 2.02) * t)
            out[i] = ((tone * env * gain).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateFootstep(): ShortArray {
        val count = (sampleRate * 0.08f).toInt()
        val rng = Random(12)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 48f) * (1f - exp(-t * 360f))
            val thump = sin(2.0 * PI * 92.0 * t) * 0.7
            val wood = (rng.nextFloat() * 2f - 1f) * 0.3 * exp(-t * 95f)
            out[i] = (((thump + wood) * env * 0.24).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateDoorCreak(): ShortArray {
        val count = (sampleRate * 0.42f).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val freq = 145f + 85f * sin(t * 28f) - 55f * (t / 0.42f)
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * (t / 0.42f))
            val tone = (sin(phase) * 0.55 + sin(phase * 2.03) * 0.35) * env * 0.22
            out[i] = (tone.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateLockRattle(): ShortArray {
        val count = (sampleRate * 0.16f).toInt()
        val out = ShortArray(count)
        val rng = Random(5)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val burst = if (t < 0.05f || (t > 0.08f && t < 0.14f)) 1f else 0.1f
            val env = burst * exp(-(t % 0.08f) * 55f)
            val metallic = sin(2.0 * PI * 480.0 * t) * 0.4 + (rng.nextFloat() * 2f - 1f) * 0.45
            out[i] = ((metallic * env * 0.32).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generatePickupChime(): ShortArray {
        val count = (sampleRate * 0.48f).toInt()
        val out = ShortArray(count)
        val notes = floatArrayOf(440f, 523.25f, 659.25f)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            var sum = 0.0
            notes.forEachIndexed { idx, f ->
                val start = idx * 0.07f
                if (t >= start) {
                    val lt = t - start
                    sum += sin(2.0 * PI * f * lt) * exp(-lt * 8.5f) * (1f - exp(-lt * 200f))
                }
            }
            out[i] = ((sum * 0.22).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateMusicBoxChime(): ShortArray {
        val count = (sampleRate * 0.95f).toInt()
        val out = ShortArray(count)
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 987.77f)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            var sum = 0.0
            notes.forEachIndexed { idx, f ->
                val start = idx * 0.095f
                if (t >= start) {
                    val lt = t - start
                    val bell = sin(2.0 * PI * f * lt) + 0.35 * sin(2.0 * PI * f * 2.0 * lt) * exp(-lt * 7f)
                    sum += bell * exp(-lt * 4.2f) * (1f - exp(-lt * 260f))
                }
            }
            out[i] = ((sum * 0.16).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generatePageRustle(): ShortArray {
        val count = (sampleRate * 0.14f).toInt()
        val rng = Random(44)
        val out = ShortArray(count)
        var last = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val w = rng.nextFloat() * 2f - 1f
            val hp = w - last
            last = w * 0.7f
            val env = sin(PI * (t / 0.14f)).toFloat()
            out[i] = ((hp * env * 0.16).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateWaterSplash(): ShortArray {
        val count = (sampleRate * 0.48f).toInt()
        val rng = Random(88)
        val out = ShortArray(count)
        var last = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val w = rng.nextFloat() * 2f - 1f
            last = last * 0.80f + w * 0.20f
            val plop = sin(2.0 * PI * (280.0 + 360.0 * t) * t) * exp(-t * 22f)
            val env = exp(-t * 5.2f)
            val s = (plop * 0.35 + last * env * 0.45).coerceIn(-1.0, 1.0)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateSwitchClick(): ShortArray {
        val count = (sampleRate * 0.06f).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 95f)
            val s = (sin(2.0 * PI * 920.0 * t) * 0.6 + sin(2.0 * PI * 220.0 * t) * 0.4) * env * 0.26
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateHeartbeat(): ShortArray {
        val count = (sampleRate * 0.48f).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val beat1 = if (t < 0.16f) exp(-t * 28f) * (1f - exp(-t * 220f)) else 0f
            val t2 = t - 0.19f
            val beat2 = if (t2 >= 0f) exp(-t2 * 30f) * (1f - exp(-t2 * 200f)) * 0.72f else 0f
            val s = sin(2.0 * PI * 54.0 * t) * (beat1 + beat2) * 0.75
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateThunder(): ShortArray {
        val dur = 1.6f
        val count = (sampleRate * dur).toInt()
        val rng = Random(99)
        val out = ShortArray(count)
        var last = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val white = rng.nextFloat() * 2f - 1f
            last = last * 0.94f + white * 0.06f
            val env = (1f - exp(-t * 14f)) * exp(-t * 1.9f)
            val s = last * env * 2.8f
            out[i] = (s.coerceIn(-1.0f, 1.0f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateTwistSting(): ShortArray {
        val dur = 1.35f
        val count = (sampleRate * dur).toInt()
        val out = ShortArray(count)
        val freqs = floatArrayOf(110f, 116.54f, 155.56f, 233.08f, 311.13f)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = (1f - exp(-t * 12f)) * exp(-t * 2.2f)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t + sin(t * 5.0) * 0.4)
            }
            val s = (sum / freqs.size) * env * 0.52
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateJumpscare(): ShortArray {
        val dur = 0.72f
        val count = (sampleRate * dur).toInt()
        val rng = Random(77)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 3.8f)
            val screech = sin(2.0 * PI * 640.0 * t) + sin(2.0 * PI * 678.0 * t) + sin(2.0 * PI * 932.0 * t)
            val noise = (rng.nextFloat() * 2f - 1f) * 0.8
            val s = ((screech * 0.24 + noise * 0.35) * env).coerceIn(-1.0, 1.0)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateMelancholicChord(): ShortArray {
        val dur = 1.9f
        val count = (sampleRate * dur).toInt()
        val out = ShortArray(count)
        val notes = floatArrayOf(220.0f, 261.63f, 329.63f, 493.88f)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            var sum = 0.0
            notes.forEachIndexed { idx, f ->
                val start = idx * 0.16f
                if (t >= start) {
                    val lt = t - start
                    sum += sin(2.0 * PI * f * lt) * exp(-lt * 2.1f) * (1f - exp(-lt * 120f))
                }
            }
            val s = (sum / notes.size) * 0.55
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generatePhoneRing(): ShortArray {
        val dur = 0.55f
        val count = (sampleRate * dur).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = sin(PI * (t / dur))
            val warble = 0.5 + 0.5 * sin(2.0 * PI * 18.0 * t)
            val ring = (sin(2.0 * PI * 440.0 * t) + sin(2.0 * PI * 480.0 * t)) * 0.5
            val s = ring * warble * env * 0.18
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    /**
     * 8-second haunting A-minor music-box lullaby over faint distant rain and deep room tone.
     */
    private fun generateIndoorMusicBoxLoop(): ShortArray {
        val dur = 8.0f
        val count = (sampleRate * dur).toInt()
        val rng = Random(31)
        val out = ShortArray(count)
        // Delicate minor-key notes: (startSec, freqHz)
        val melody = listOf(
            0.2f to 440.0f, 1.0f to 523.25f, 1.8f to 493.88f, 2.6f to 392.0f,
            3.6f to 349.23f, 4.4f to 440.0f, 5.2f to 329.63f, 6.4f to 392.0f,
        )
        var last = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val white = rng.nextFloat() * 2f - 1f
            last = last * 0.87f + white * 0.13f
            val drone = sin(2.0 * PI * 55.0 * t) * 0.055 + sin(2.0 * PI * 82.41 * t) * 0.032

            var box = 0.0
            for ((st, f) in melody) {
                val lt = t - st
                if (lt in 0f..1.8f) {
                    val env = (1f - exp(-lt * 240f)) * exp(-lt * 2.55f)
                    val tone = sin(2.0 * PI * f * lt) + 0.25 * sin(2.0 * PI * f * 2.0 * lt) * exp(-lt * 6f)
                    box += tone * env
                }
            }
            // Crossfade seam slightly so loop is seamless
            val fadeIn = (t / 0.12f).coerceIn(0f, 1f)
            val fadeOut = ((dur - t) / 0.12f).coerceIn(0f, 1f)
            val edge = fadeIn * fadeOut
            val s = (last * 0.065 + drone + box * 0.085 * edge).coerceIn(-1.0, 1.0)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    /**
     * Richer outdoor rain ambience for Taman Melati (GARDEN) with gentle wind sway.
     */
    private fun generateOutdoorRainLoop(): ShortArray {
        val dur = 3.2f
        val count = (sampleRate * dur).toInt()
        val rng = Random(71)
        val out = ShortArray(count)
        var last = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val white = rng.nextFloat() * 2f - 1f
            last = last * 0.78f + white * 0.22f
            val wind = 0.75 + 0.25 * sin(2.0 * PI * (t / dur))
            val lowHum = sin(2.0 * PI * 65.4 * t) * 0.035
            val s = (last * 0.22 * wind + lowHum).coerceIn(-1.0, 1.0)
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    fun release() {
        released = true
        stopAmbience()
        scope.cancel()
    }
}
