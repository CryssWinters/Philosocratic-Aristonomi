package com.example.data.crucible

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight offline metallic chime synthesizer for the Crucible anvil.
 * Zero assets, zero network calls, toggleable mute.
 */
object CrucibleAnvilAudio {
  private const val SAMPLE_RATE = 22050

  @Volatile
  var isMuted: Boolean = false

  fun playShardTap(cardCount: Int) {
    if (isMuted) return
    val baseFreq = 520.0 + (cardCount.coerceIn(1, 12) * 34.0)
    playTone(
      durationMs = 95,
      frequencies = doubleArrayOf(baseFreq, baseFreq * 1.498),
      decay = 28.0,
      volume = 0.22
    )
  }

  fun playAnvilStrike(cardCount: Int, verdict: ForgeVerdict) {
    if (isMuted) return
    val baseFreq = when (verdict) {
      ForgeVerdict.CRYSTALLIZED -> 440.0
      ForgeVerdict.TEMPERED -> 330.0
      ForgeVerdict.SINGED -> 262.0
      ForgeVerdict.FRACTURED -> 174.0
    } - (cardCount.coerceIn(2, 12) * 6.0)

    // Inharmonic metallic partials give the strike an iron-bell ring.
    val freqs = doubleArrayOf(baseFreq, baseFreq * 1.5, baseFreq * 2.756, baseFreq * 4.1)
    playTone(
      durationMs = if (cardCount >= 5) 520 else 360,
      frequencies = freqs,
      decay = if (verdict == ForgeVerdict.FRACTURED) 9.5 else 5.2,
      volume = 0.34
    )
  }

  private fun playTone(durationMs: Int, frequencies: DoubleArray, decay: Double, volume: Double) {
    Thread {
      try {
        val sampleCount = (SAMPLE_RATE * durationMs) / 1000
        val pcm = ShortArray(sampleCount)
        val perFreq = volume / frequencies.size
        for (i in 0 until sampleCount) {
          val t = i.toDouble() / SAMPLE_RATE
          val env = exp(-decay * t)
          var sum = 0.0
          for (fIdx in frequencies.indices) {
            val weight = if (fIdx == 0) 1.0 else 0.55 / fIdx
            sum += sin(2.0 * PI * frequencies[fIdx] * t) * weight
          }
          val sample = (sum * env * perFreq * Short.MAX_VALUE).toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
          pcm[i] = sample.toShort()
        }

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
              .setSampleRate(SAMPLE_RATE)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(pcm.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        Thread.sleep((durationMs + 40).toLong())
        track.stop()
        track.release()
      } catch (_: Exception) {
        // Audio is non-critical polish; ignore device audio edge cases gracefully.
      }
    }.start()
  }
}
