package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val SOUND_TAG = "KokizSoundSynth"

/**
 * Lightweight procedural PCM audio synthesizer for Sinaptik brain-network game feel.
 * Generates clean sine/harmonic tones with exponential envelope decay and zero external assets.
 */
class KokizSoundSynth {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var muted: Boolean = false

    fun playStart() {
        if (muted) return
        playSequence(listOf(440.0 to 70, 554.37 to 70, 659.25 to 120), gain = 0.28)
    }

    fun playCorrect(streak: Int) {
        if (muted) return
        val semitoneShift = (streak.coerceAtMost(8) - 1).coerceAtLeast(0)
        val baseFreq = 523.25 * Math.pow(2.0, semitoneShift / 12.0)
        playSequence(
            listOf(baseFreq to 65, baseFreq * 1.25 to 110),
            gain = 0.30
        )
    }

    fun playLifeBonus() {
        if (muted) return
        playSequence(
            listOf(587.33 to 65, 783.99 to 70, 1046.50 to 150),
            gain = 0.32
        )
    }

    fun playHit() {
        if (muted) return
        playSequence(listOf(190.0 to 90, 130.0 to 160), gain = 0.34, sawBlend = true)
    }

    fun playLaneShift() {
        if (muted) return
        playSequence(listOf(340.0 to 32), gain = 0.14)
    }

    fun playVictory() {
        if (muted) return
        playSequence(
            listOf(523.25 to 80, 659.25 to 80, 783.99 to 90, 1046.50 to 190),
            gain = 0.32
        )
    }

    private fun playSequence(
        notes: List<Pair<Double, Int>>,
        gain: Double,
        sawBlend: Boolean = false
    ) {
        scope.launch {
            try {
                val totalSamples = notes.sumOf { (_, ms) -> (sampleRate * ms) / 1000 }
                if (totalSamples <= 0) return@launch
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, ms) in notes) {
                    val count = (sampleRate * ms) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-4.8 * (i.toDouble() / count.coerceAtLeast(1)))
                        val attack = (i / 40.0).coerceAtMost(1.0)
                        val wave = if (sawBlend) {
                            0.65 * sin(2.0 * PI * freq * t) + 0.35 * sin(2.0 * PI * freq * 1.5 * t)
                        } else {
                            0.80 * sin(2.0 * PI * freq * t) + 0.20 * sin(4.0 * PI * freq * t)
                        }
                        val sample = (wave * env * attack * gain * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        if (offset + i < pcm.size) {
                            pcm[offset + i] = sample.toShort()
                        }
                    }
                    offset += count
                }

                val byteCount = pcm.size * 2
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteCount)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = notes.sumOf { it.second }.toLong() + 60L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            } catch (e: Exception) {
                Log.w(SOUND_TAG, "Synth audio playback skipped: ${e.message}")
            }
        }
    }
}
