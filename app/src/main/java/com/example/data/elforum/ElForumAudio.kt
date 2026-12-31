package com.example.data.elforum

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object ElForumAudio {

  private const val SAMPLE_RATE = 44100

  /**
   * Subtle mechanical relay click synthesized via PCM envelope.
   */
  fun playRelayClick(isMuted: Boolean) {
    if (isMuted) return
    thread(isDaemon = true) {
      val durationMs = 24
      val numSamples = (durationMs * SAMPLE_RATE) / 1000
      val buffer = ShortArray(numSamples)
      for (i in 0 until numSamples) {
        val t = i.toDouble() / SAMPLE_RATE
        val env = exp(-t * 210.0)
        // Blended short impulse tones evoking a dry brass relay detent
        val wave = 0.6 * sin(2.0 * PI * 1480.0 * t) + 0.4 * sin(2.0 * PI * 620.0 * t)
        buffer[i] = (wave * env * Short.MAX_VALUE * 0.22).toInt().toShort()
      }
      playPcm(buffer, durationMs)
    }
  }

  /**
   * Pure fifth harmonic chime (A4 440 Hz + E5 660 Hz just 3:2 ratio) used on /music navigation.
   */
  fun playPureFifthChime(isMuted: Boolean) {
    if (isMuted) return
    thread(isDaemon = true) {
      val durationMs = 680
      val numSamples = (durationMs * SAMPLE_RATE) / 1000
      val buffer = ShortArray(numSamples)
      for (i in 0 until numSamples) {
        val t = i.toDouble() / SAMPLE_RATE
        val attack = (t / 0.018).coerceAtMost(1.0)
        val decay = exp(-t * 3.8)
        val env = attack * decay
        val fundamental = 0.55 * sin(2.0 * PI * 440.0 * t)
        val pureFifth = 0.35 * sin(2.0 * PI * 660.0 * t)
        val octaveShimmer = 0.10 * sin(2.0 * PI * 880.0 * t) * exp(-t * 6.0)
        buffer[i] = ((fundamental + pureFifth + octaveShimmer) * env * Short.MAX_VALUE * 0.26)
          .toInt()
          .toShort()
      }
      playPcm(buffer, durationMs)
    }
  }

  private fun playPcm(buffer: ShortArray, durationMs: Int) {
    var track: AudioTrack? = null
    try {
      track = AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
        .setBufferSizeInBytes(buffer.size * 2)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(buffer, 0, buffer.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 40L)
    } catch (_: Exception) {
      // Fail silently on headless / audio-restricted environments
    } finally {
      try {
        track?.release()
      } catch (_: Exception) {
        // Ignore release errors
      }
    }
  }
}
