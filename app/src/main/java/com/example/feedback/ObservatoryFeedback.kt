package com.example.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Provides:
 * 1. Music-friendly procedural harmonic audio (never requests audio focus, independent volume 0..1)
 * 2. Crisp Pixel-grade Android haptics via VibrationEffect.Composition primitives with fallbacks
 */
class ObservatoryFeedback(context: Context) {

    private val appContext = context.applicationContext
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val vibrator: Vibrator? = run {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private val supportsPrimitives: Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator != null) {
        vibrator.areAllPrimitivesSupported(
            VibrationEffect.Composition.PRIMITIVE_TICK,
            VibrationEffect.Composition.PRIMITIVE_CLICK,
        )
    } else false

    private val sampleRate = 22050
    // Pentatonic C-major/A-minor warm brass marimba frequencies
    private val scaleHz = doubleArrayOf(
        261.63, 293.66, 329.63, 392.00, 440.00,
        523.25, 587.33, 659.25, 783.99, 880.00,
        1046.50,
    )

    @Volatile var soundEnabled: Boolean = true
    @Volatile var soundVolume: Float = 0.72f
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile var hapticIntensity: String = "CRISP"

    fun updateSettings(
        soundEnabled: Boolean,
        soundVolume: Float,
        hapticsEnabled: Boolean,
        hapticIntensity: String,
    ) {
        this.soundEnabled = soundEnabled
        this.soundVolume = soundVolume.coerceIn(0f, 1f)
        this.hapticsEnabled = hapticsEnabled
        this.hapticIntensity = hapticIntensity
    }

    private fun intensityScale(): Float = when (hapticIntensity) {
        "SOFT" -> 0.45f
        "STRONG" -> 1.0f
        else -> 0.75f
    }

    fun onKeyTap() {
        hapticTap()
        playToneAsync(freqHz = 220.0, durationMs = 28, harmonic = 0.15, gain = 0.20f)
    }

    fun onCorrectDigit(combo: Int) {
        hapticCorrect()
        val idx = (combo % scaleHz.size).coerceIn(0, scaleHz.lastIndex)
        val freq = scaleHz[idx]
        playToneAsync(freqHz = freq, durationMs = 110, harmonic = 0.28, gain = 0.45f)
    }

    fun onDecadeMilestone() {
        hapticMilestone()
        if (!soundEnabled || soundVolume <= 0.01f) return
        audioScope.launch {
            playChordPcm(doubleArrayOf(523.25, 659.25, 783.99), durationMs = 280, gain = 0.48f)
        }
    }

    fun onPrecisionUpgrade() {
        hapticMilestoneStrong()
        if (!soundEnabled || soundVolume <= 0.01f) return
        audioScope.launch {
            playChordPcm(doubleArrayOf(392.00, 523.25, 659.25, 987.77), durationMs = 420, gain = 0.55f)
        }
    }

    fun onMistake() {
        hapticMistake()
        playToneAsync(freqHz = 132.0, durationMs = 190, harmonic = 0.45, gain = 0.52f, pitchDrop = 0.72)
    }

    fun onNewRecord() {
        hapticMilestoneStrong()
        if (!soundEnabled || soundVolume <= 0.01f) return
        audioScope.launch {
            playArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50))
        }
    }

    fun previewSound() {
        playToneAsync(freqHz = 523.25, durationMs = 140, harmonic = 0.3, gain = 0.5f)
    }

    fun previewHaptic() {
        hapticCorrect()
    }

    private fun hapticTap() {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val scale = intensityScale()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsPrimitives) {
            val effect = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, (0.45f * scale).coerceIn(0.15f, 1f))
                .compose()
            v.vibrate(effect)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(12L, (90 * scale).toInt().coerceIn(30, 255)))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(12L)
        }
    }

    private fun hapticCorrect() {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val scale = intensityScale()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsPrimitives) {
            val effect = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, (0.72f * scale).coerceIn(0.25f, 1f))
                .compose()
            v.vibrate(effect)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(18L, (140 * scale).toInt().coerceIn(40, 255)))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(18L)
        }
    }

    private fun hapticMistake() {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val scale = intensityScale()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            v.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_THUD)
        ) {
            val effect = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, (0.95f * scale).coerceIn(0.4f, 1f))
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, (0.7f * scale).coerceIn(0.3f, 1f), 55)
                .compose()
            v.vibrate(effect)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val amp = (210 * scale).toInt().coerceIn(80, 255)
            v.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 45, 40, 70),
                    intArrayOf(0, amp, 0, (amp * 0.7f).toInt()),
                    -1,
                )
            )
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(longArrayOf(0, 45, 40, 70), -1)
        }
    }

    private fun hapticMilestone() {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val scale = intensityScale()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsPrimitives) {
            val effect = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, (0.6f * scale).coerceIn(0.2f, 1f))
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, (0.95f * scale).coerceIn(0.35f, 1f), 50)
                .compose()
            v.vibrate(effect)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val amp = (180 * scale).toInt().coerceIn(60, 255)
            v.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 18, 35, 32),
                    intArrayOf(0, (amp * 0.65f).toInt(), 0, amp),
                    -1,
                )
            )
        }
    }

    private fun hapticMilestoneStrong() {
        if (!hapticsEnabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val scale = intensityScale()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsPrimitives) {
            val effect = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, (0.5f * scale).coerceIn(0.2f, 1f))
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, (0.75f * scale).coerceIn(0.3f, 1f), 55)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, (1.0f * scale).coerceIn(0.4f, 1f), 75)
                .compose()
            v.vibrate(effect)
        } else {
            hapticMilestone()
        }
    }

    private fun playToneAsync(
        freqHz: Double,
        durationMs: Int,
        harmonic: Double,
        gain: Float,
        pitchDrop: Double = 1.0,
    ) {
        if (!soundEnabled || soundVolume <= 0.01f) return
        audioScope.launch {
            val samples = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(samples)
            val vol = (soundVolume * gain).coerceIn(0f, 0.9f)
            var phase = 0.0
            for (i in 0 until samples) {
                val t = i.toDouble() / samples
                val f = freqHz * (1.0 + (pitchDrop - 1.0) * t)
                phase += (2.0 * PI * f) / sampleRate
                val env = (i / (sampleRate * 0.004)).coerceAtMost(1.0) * exp(-t * 5.2)
                val wave = sin(phase) + harmonic * sin(2.0 * phase)
                pcm[i] = (wave / (1.0 + harmonic) * env * vol * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playChordPcm(freqs: DoubleArray, durationMs: Int, gain: Float) {
        val samples = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(samples)
        val vol = (soundVolume * gain).coerceIn(0f, 0.9f)
        for (i in 0 until samples) {
            val t = i.toDouble() / samples
            val env = (i / (sampleRate * 0.008)).coerceAtMost(1.0) * exp(-t * 3.8)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * i / sampleRate)
            }
            pcm[i] = ((sum / freqs.size) * env * vol * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        writePcm(pcm)
    }

    private fun playArpeggio(freqs: DoubleArray) {
        val noteSamples = (sampleRate * 95) / 1000
        val totalSamples = noteSamples * freqs.size + (sampleRate * 180) / 1000
        val pcm = ShortArray(totalSamples)
        val vol = (soundVolume * 0.55f).coerceIn(0f, 0.9f)
        freqs.forEachIndexed { noteIdx, f ->
            val start = noteIdx * noteSamples
            val dur = noteSamples + (sampleRate * 160) / 1000
            for (j in 0 until dur) {
                val outIdx = start + j
                if (outIdx >= totalSamples) break
                val t = j.toDouble() / dur
                val env = (j / (sampleRate * 0.006)).coerceAtMost(1.0) * exp(-t * 4.0)
                val v = sin(2.0 * PI * f * j / sampleRate) * env * vol * Short.MAX_VALUE * 0.45
                val mixed = pcm[outIdx] + v.toInt()
                pcm[outIdx] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        writePcm(pcm)
    }

    private fun writePcm(pcm: ShortArray) {
        runCatching {
            val bytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bytes.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.setNotificationMarkerPosition(pcm.size)
            track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(t: AudioTrack?) {
                    t?.stop()
                    t?.release()
                }
                override fun onPeriodicNotification(t: AudioTrack?) = Unit
            })
            track.play()
        }
    }
}
