package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.sin

object GameAudioSynth {
  fun playTone(freq: Float, durationMs: Int = 100) {
    thread(isDaemon = true) {
      try {
        val sampleRate = 44100
        val numSamples = (durationMs * sampleRate) / 1000
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
          val angle = 2.0 * Math.PI * i / (sampleRate / freq)
          val sample = (sin(angle) * Short.MAX_VALUE * 0.35).toInt().toShort()
          buffer[i] = sample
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
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(buffer.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

        track.write(buffer, 0, buffer.size)
        track.play()
        Thread.sleep(durationMs.toLong() + 20)
        track.release()
      } catch (e: Exception) {
        // Fallback gracefully on audio errors
      }
    }
  }

  fun playTaxChime() {
    playTone(587.33f, 80) // D5
  }

  fun playDividendChime() {
    playTone(880.0f, 120) // A5
  }

  fun playCrisisWarning() {
    playTone(220.0f, 200) // A3
  }
}
