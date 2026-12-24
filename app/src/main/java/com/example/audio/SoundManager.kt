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
 * Crash-safe procedural horror SFX & ambience synthesizer using bounded PCM AudioTrack playback.
 * Guards against AudioFlinger track exhaustion, sub-minimum static buffers, and emulator audio errors.
 */
class SoundManager(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 16000
    private val maxConcurrentSfx = Semaphore(3)
    private var ambienceJob: Job? = null

    @Volatile var soundEnabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile private var released: Boolean = false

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
    private val typeTickSamples by lazy { ensureMinBuffer(generateTypeTick()) }
    private val switchSamples by lazy { ensureMinBuffer(generateSwitchClick()) }
    private val heartbeatSamples by lazy { ensureMinBuffer(generateHeartbeat()) }
    private val thunderSamples by lazy { ensureMinBuffer(generateThunder()) }
    private val twistStingSamples by lazy { ensureMinBuffer(generateTwistSting()) }
    private val jumpscareSamples by lazy { ensureMinBuffer(generateJumpscare()) }
    private val endingGoodSamples by lazy { ensureMinBuffer(generateMelancholicChord()) }
    private val phoneRingSamples by lazy { ensureMinBuffer(generatePhoneRing()) }

    private fun ensureMinBuffer(raw: ShortArray): ShortArray {
        val minSamples = max(raw.size, (minBufferBytes + 1) / 2)
        return if (raw.size >= minSamples) raw else raw.copyOf(minSamples)
    }

    private fun nowMs(): Long = try {
        SystemClock.elapsedRealtime()
    } catch (_: Throwable) {
        System.currentTimeMillis()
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

    fun playTypeTick() {
        val now = nowMs()
        if (now - lastTypeTickMs < 75L) return
        lastTypeTickMs = now
        if (soundEnabled) playPcm(typeTickSamples)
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
            val buf = ensureMinBuffer(generateRainDrone())
            var track: AudioTrack? = null
            try {
                while (isActive && !released) {
                    if (soundEnabled) {
                        if (track == null) {
                            val candidate = buildStaticTrack(buf, AudioAttributes.CONTENT_TYPE_MUSIC)
                            if (candidate != null) {
                                try {
                                    candidate.setLoopPoints(0, buf.size, -1)
                                    candidate.play()
                                    track = candidate
                                } catch (_: Throwable) {
                                    releaseTrackQuietly(candidate)
                                    delay(1500L)
                                }
                            } else {
                                delay(1500L)
                            }
                        }
                    } else if (track != null) {
                        releaseTrackQuietly(track)
                        track = null
                    }
                    delay(450L)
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
                    val waitMs = ((samples.size * 1000L) / sampleRate).coerceIn(40L, 2200L) + 30L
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
        val count = (sampleRate * 0.45f).toInt()
        val out = ShortArray(count)
        val notes = floatArrayOf(440f, 523.25f, 659.25f)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            var sum = 0.0
            notes.forEachIndexed { idx, f ->
                val start = idx * 0.07f
                if (t >= start) {
                    val lt = t - start
                    sum += sin(2.0 * PI * f * lt) * exp(-lt * 9f) * (1f - exp(-lt * 200f))
                }
            }
            out[i] = ((sum * 0.20).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateTypeTick(): ShortArray {
        val count = (sampleRate * 0.024f).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 140f)
            val s = sin(2.0 * PI * 760.0 * t) * env * 0.08
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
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

    private fun generateRainDrone(): ShortArray {
        val dur = 2.4f
        val count = (sampleRate * dur).toInt()
        val rng = Random(31)
        val out = ShortArray(count)
        var last = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val white = rng.nextFloat() * 2f - 1f
            last = last * 0.86f + white * 0.14f
            val drone = sin(2.0 * PI * 58.0 * t) * 0.08 + sin(2.0 * PI * 61.5 * t) * 0.05
            val s = (last * 0.09 + drone * 0.22).coerceIn(-1.0, 1.0)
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
