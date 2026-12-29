package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural retro sci-fi SFX synthesizer using AudioTrack.
 * No external audio assets required; runs off the main thread.
 */
class RetroSfx {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  @Volatile var enabled: Boolean = true

  fun playSlash() = play { sr ->
    val n = (sr * 0.11f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val noise = (Random.nextFloat() * 2f - 1f) * 0.45f
      val sweep = sin(2.0 * PI * (520.0 - 340.0 * t) * i / sr).toFloat() * 0.4f
      val env = (1f - t) * (1f - t)
      ((noise + sweep) * env * 14000f).toInt().toShort()
    }
  }

  fun playPlasma() = play { sr ->
    val n = (sr * 0.14f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val freq = 1080.0 * exp(-3.5 * t) + 180.0
      val s = sin(2.0 * PI * freq * i / sr).toFloat()
      val env = exp(-4.2 * t).toFloat()
      (s * env * 13000f).toInt().toShort()
    }
  }

  fun playHit() = play { sr ->
    val n = (sr * 0.10f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val thump = sin(2.0 * PI * (140.0 - 80.0 * t) * i / sr).toFloat()
      val grit = (Random.nextFloat() * 2f - 1f) * 0.5f
      val env = exp(-6.0 * t).toFloat()
      ((thump * 0.7f + grit * 0.3f) * env * 18000f).toInt().toShort()
    }
  }

  fun playParry() = play { sr ->
    val n = (sr * 0.34f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val bell1 = sin(2.0 * PI * 920.0 * i / sr).toFloat()
      val bell2 = sin(2.0 * PI * 1380.0 * i / sr).toFloat()
      val low = sin(2.0 * PI * 185.0 * i / sr).toFloat()
      val env = exp(-3.2 * t).toFloat()
      ((bell1 * 0.45f + bell2 * 0.35f + low * 0.4f) * env * 17000f).toInt().toShort()
    }
  }

  fun playVisceral() = play { sr ->
    val n = (sr * 0.28f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val bass = sin(2.0 * PI * (110.0 - 55.0 * t) * i / sr).toFloat()
      val crack = (Random.nextFloat() * 2f - 1f) * exp(-10.0 * t).toFloat()
      val ring = sin(2.0 * PI * 540.0 * i / sr).toFloat() * exp(-4.5 * t).toFloat()
      val env = exp(-2.8 * t).toFloat()
      ((bass * 0.65f + crack * 0.4f + ring * 0.3f) * env * 20000f).toInt().toShort()
    }
  }

  fun playStasis() = play { sr ->
    val n = (sr * 0.22f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val f = 760.0 - 520.0 * t
      val s = sin(2.0 * PI * f * i / sr).toFloat()
      val sub = sin(2.0 * PI * (f * 0.5) * i / sr).toFloat()
      val env = (1f - t) * exp(-2.0 * t).toFloat()
      ((s * 0.5f + sub * 0.5f) * env * 12000f).toInt().toShort()
    }
  }

  fun playRoll() = play { sr ->
    val n = (sr * 0.12f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val noise = (Random.nextFloat() * 2f - 1f)
      val env = sin(PI * t).toFloat() * 0.4f
      (noise * env * 11000f).toInt().toShort()
    }
  }

  fun playTrick() = play { sr ->
    val n = (sr * 0.15f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val f = if (t < 0.45f) 420.0 else 660.0
      val s = sin(2.0 * PI * f * i / sr).toFloat()
      val env = exp(-3.8 * t).toFloat()
      (s * env * 12000f).toInt().toShort()
    }
  }

  fun playHeal() = play { sr ->
    val n = (sr * 0.30f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val f = 330.0 + 330.0 * t
      val s = sin(2.0 * PI * f * i / sr).toFloat()
      val env = sin(PI * t).toFloat() * 0.7f
      (s * env * 11000f).toInt().toShort()
    }
  }

  fun playDeath() = play { sr ->
    val n = (sr * 0.65f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val s1 = sin(2.0 * PI * (95.0 - 45.0 * t) * i / sr).toFloat()
      val s2 = sin(2.0 * PI * (142.0 - 65.0 * t) * i / sr).toFloat()
      val env = exp(-2.0 * t).toFloat()
      ((s1 * 0.6f + s2 * 0.4f) * env * 19000f).toInt().toShort()
    }
  }

  fun playPickup() = play { sr ->
    val n = (sr * 0.22f).toInt()
    ShortArray(n) { i ->
      val t = i.toFloat() / n
      val f = if (t < 0.4f) 520.0 else 780.0
      val s = sin(2.0 * PI * f * i / sr).toFloat()
      val env = exp(-3.0 * t).toFloat()
      (s * env * 11000f).toInt().toShort()
    }
  }

  private fun play(generator: (Int) -> ShortArray) {
    if (!enabled) return
    scope.launch {
      runCatching {
        val sampleRate = 22050
        val pcm = generator(sampleRate)
        val bufferSize = pcm.size * 2
        val track = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build(),
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build(),
          )
          .setBufferSizeInBytes(bufferSize)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        val durationMs = (pcm.size * 1000L / sampleRate) + 40L
        kotlinx.coroutines.delay(durationMs)
        track.stop()
        track.release()
      }
    }
  }
}
