package com.example.utils

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight PCM synthesizer using Android's AudioTrack so the built-in
 * Piano and Drum Set produce real audio with zero external asset files.
 */
object SoundEngine {
    private const val SAMPLE_RATE = 22050

    fun playPianoNote(frequencyHz: Double, durationMs: Int = 480) {
        thread(isDaemon = true) {
            val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
            val samples = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val envelope = exp(-4.2 * t) * (if (t < 0.008) t / 0.008 else 1.0)
                val wave = 0.65 * sin(2.0 * PI * frequencyHz * t) +
                    0.22 * sin(2.0 * PI * frequencyHz * 2.0 * t) +
                    0.10 * sin(2.0 * PI * frequencyHz * 3.0 * t)
                samples[i] = (wave * envelope * 26000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playPcm(samples)
        }
    }

    fun playDrum(type: String, volume: Float = 1f) {
        thread(isDaemon = true) {
            val clampedVol = volume.coerceIn(0f, 1f).toDouble()
            val samples = when (type) {
                "kick" -> synthKick(clampedVol)
                "snare" -> synthSnare(clampedVol)
                "hihat_closed" -> synthNoiseBurst(75, 0.025, clampedVol * 0.75)
                "hihat_open" -> synthNoiseBurst(260, 0.09, clampedVol * 0.7)
                "tom_low" -> synthTom(115.0, 62.0, 260, clampedVol)
                "tom_mid" -> synthTom(175.0, 95.0, 220, clampedVol)
                "crash" -> synthNoiseBurst(520, 0.16, clampedVol * 0.85)
                "ride" -> synthRide(clampedVol)
                "clap" -> synthClap(clampedVol)
                else -> synthKick(clampedVol)
            }
            playPcm(samples)
        }
    }

    private fun synthKick(volume: Double): ShortArray {
        val durationMs = 240
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val samples = ShortArray(numSamples)
        var phase = 0.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 48.0 + 130.0 * exp(-28.0 * t)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-14.0 * t)
            samples[i] = (sin(phase) * env * 30000.0 * volume)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun synthSnare(volume: Double): ShortArray {
        val durationMs = 170
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val body = sin(2.0 * PI * 185.0 * t) * exp(-26.0 * t)
            val noise = (Random.nextDouble() * 2.0 - 1.0) * exp(-18.0 * t)
            val mixed = 0.45 * body + 0.65 * noise
            samples[i] = (mixed * 25000.0 * volume)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun synthTom(startFreq: Double, endFreq: Double, durationMs: Int, volume: Double): ShortArray {
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val samples = ShortArray(numSamples)
        var phase = 0.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = endFreq + (startFreq - endFreq) * exp(-18.0 * t)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-12.0 * t)
            samples[i] = (sin(phase) * env * 27000.0 * volume)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun synthNoiseBurst(durationMs: Int, decayTime: Double, volume: Double): ShortArray {
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val samples = ShortArray(numSamples)
        var prev = 0.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val raw = Random.nextDouble() * 2.0 - 1.0
            val highPassed = raw - prev * 0.82
            prev = raw
            val env = exp(-t / decayTime)
            samples[i] = (highPassed * env * 19000.0 * volume)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun synthRide(volume: Double): ShortArray {
        val durationMs = 380
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val metallic = 0.35 * sin(2.0 * PI * 3200.0 * t) +
                0.25 * sin(2.0 * PI * 4760.0 * t) +
                0.4 * (Random.nextDouble() * 2.0 - 1.0)
            val env = exp(-8.0 * t)
            samples[i] = (metallic * env * 14000.0 * volume)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun synthClap(volume: Double): ShortArray {
        val durationMs = 150
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val burst = if (t < 0.012 || (t in 0.016..0.028) || (t in 0.032..0.044)) 1.0 else exp(-(t - 0.044) * 32.0)
            val noise = Random.nextDouble() * 2.0 - 1.0
            samples[i] = (noise * burst * 22000.0 * volume)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }

    private fun playPcm(samples: ShortArray) {
        var track: AudioTrack? = null
        try {
            val byteBufferSize = samples.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteBufferSize.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(((samples.size.toDouble() / SAMPLE_RATE) * 1000.0).toLong() + 40L)
        } catch (_: Exception) {
            // AudioTrack may be unavailable in headless environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }
}
