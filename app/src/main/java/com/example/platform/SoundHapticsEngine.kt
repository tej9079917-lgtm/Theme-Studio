package com.example.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.model.HapticPattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class SoundscapeProfile(
    val id: String,
    val name: String,
    val moodTag: String,
    val description: String,
    val notesHz: List<Double>,
    val noteDurationSec: Double,
    val harmonicRichness: Double,
    val recommendedHaptic: HapticPattern
)

object SoundHapticsEngine {

    val profiles: List<SoundscapeProfile> = listOf(
        SoundscapeProfile(
            id = "sound_crystal_chime",
            name = "Crystal Chime",
            moodTag = "Liquid Glass",
            description = "Airy major-9th frosted glass shimmer tuned for light & dark aurora themes.",
            notesHz = listOf(523.25, 659.25, 783.99, 1174.66),
            noteDurationSec = 0.14,
            harmonicRichness = 0.25,
            recommendedHaptic = HapticPattern.LIQUID_PULSE
        ),
        SoundscapeProfile(
            id = "sound_vapor_synth",
            name = "Retro Synthwave",
            moodTag = "Vaporwave",
            description = "Warm analog 1984 arpeggio sweep with electric neon overtones.",
            notesHz = listOf(293.66, 369.99, 440.0, 587.33, 739.99),
            noteDurationSec = 0.10,
            harmonicRichness = 0.55,
            recommendedHaptic = HapticPattern.CYBER_BURST
        ),
        SoundscapeProfile(
            id = "sound_luxury_brass",
            name = "24K Velvet Resonance",
            moodTag = "Luxury Gold",
            description = "Deep resonant golden chord with restrained architectural decay.",
            notesHz = listOf(261.63, 329.63, 392.0, 493.88),
            noteDurationSec = 0.18,
            harmonicRichness = 0.40,
            recommendedHaptic = HapticPattern.CRISP_TICK
        ),
        SoundscapeProfile(
            id = "sound_kawaii_marimba",
            name = "Pastel Kawaii Pluck",
            moodTag = "Pastel Kawaii",
            description = "Playful bubbly pentatonic marimba pop designed for cheerful pastel palettes.",
            notesHz = listOf(587.33, 659.25, 783.99, 987.77, 1174.66),
            noteDurationSec = 0.09,
            harmonicRichness = 0.18,
            recommendedHaptic = HapticPattern.SOFT_BREATH
        ),
        SoundscapeProfile(
            id = "sound_cyber_pulse",
            name = "Cyber HUD Ping",
            moodTag = "Cyberpunk",
            description = "High-contrast futuristic radar chime paired with sharp tactile pulses.",
            notesHz = listOf(440.0, 880.0, 659.25, 1318.51),
            noteDurationSec = 0.08,
            harmonicRichness = 0.60,
            recommendedHaptic = HapticPattern.CYBER_BURST
        ),
        SoundscapeProfile(
            id = "sound_organic_breeze",
            name = "Alpine Acoustic Bell",
            moodTag = "Nature & Minimal",
            description = "Serene natural harmonic fifths for calm minimal and Material You setups.",
            notesHz = listOf(392.0, 587.33, 783.99),
            noteDurationSec = 0.19,
            harmonicRichness = 0.20,
            recommendedHaptic = HapticPattern.SOFT_BREATH
        ),
        SoundscapeProfile(
            id = "sound_mech_click",
            name = "Tactile Studio Click",
            moodTag = "Gaming & Mono",
            description = "Crisp mechanical switch snap with ultra-short zero-tail decay.",
            notesHz = listOf(920.0, 460.0),
            noteDurationSec = 0.05,
            harmonicRichness = 0.45,
            recommendedHaptic = HapticPattern.DOUBLE_TAP
        )
    )

    fun findByNameOrDefault(name: String): SoundscapeProfile {
        return profiles.find {
            it.name.equals(name, ignoreCase = true) ||
                name.contains(it.moodTag, ignoreCase = true) ||
                it.moodTag.contains(name, ignoreCase = true)
        } ?: profiles.first()
    }

    fun triggerHaptic(context: Context, pattern: HapticPattern) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (pattern) {
                    HapticPattern.CRISP_TICK -> VibrationEffect.createOneShot(22L, 190)
                    HapticPattern.LIQUID_PULSE -> VibrationEffect.createWaveform(
                        longArrayOf(0L, 26L, 55L, 38L),
                        intArrayOf(0, 120, 0, 180),
                        -1
                    )
                    HapticPattern.DOUBLE_TAP -> VibrationEffect.createWaveform(
                        longArrayOf(0L, 28L, 45L, 28L),
                        intArrayOf(0, 220, 0, 220),
                        -1
                    )
                    HapticPattern.SOFT_BREATH -> VibrationEffect.createWaveform(
                        longArrayOf(0L, 45L, 40L, 60L),
                        intArrayOf(0, 80, 0, 110),
                        -1
                    )
                    HapticPattern.CYBER_BURST -> VibrationEffect.createWaveform(
                        longArrayOf(0L, 20L, 32L, 20L, 32L, 34L),
                        intArrayOf(0, 170, 0, 210, 0, 240),
                        -1
                    )
                }
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(35L)
            }
        }
    }

    suspend fun playSoundscape(
        context: Context,
        profile: SoundscapeProfile,
        withHaptics: Boolean,
        overrideHaptic: HapticPattern? = null
    ) = withContext(Dispatchers.Default) {
        if (withHaptics) {
            triggerHaptic(context, overrideHaptic ?: profile.recommendedHaptic)
        }
        runCatching {
            val sampleRate = 22050
            val samplesPerNote = (sampleRate * profile.noteDurationSec).toInt().coerceAtLeast(500)
            val tailSamples = (sampleRate * 0.25).toInt()
            val totalSamples = samplesPerNote * profile.notesHz.size + tailSamples
            val pcm = ShortArray(totalSamples)

            profile.notesHz.forEachIndexed { idx, freq ->
                val startSample = idx * samplesPerNote
                val noteLength = (samplesPerNote + tailSamples).coerceAtMost(totalSamples - startSample)
                for (i in 0 until noteLength) {
                    val t = i.toDouble() / sampleRate
                    val attack = (i / 180.0).coerceAtMost(1.0)
                    val decay = exp(-t * 6.5)
                    val fundamental = sin(2.0 * PI * freq * t)
                    val secondHarmonic = sin(2.0 * PI * freq * 2.0 * t) * profile.harmonicRichness
                    val thirdHarmonic = sin(2.0 * PI * freq * 3.0 * t) * (profile.harmonicRichness * 0.35)
                    val mixed = (fundamental + secondHarmonic + thirdHarmonic) * attack * decay * 0.36
                    val outIndex = startSample + i
                    val existing = pcm[outIndex].toInt()
                    val added = (mixed * Short.MAX_VALUE).toInt()
                    pcm[outIndex] = (existing + added).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }

            val bufferBytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = ((totalSamples.toDouble() / sampleRate) * 1000.0).toLong() + 120L
            kotlinx.coroutines.delay(durationMs)
            track.stop()
            track.release()
        }
    }
}
