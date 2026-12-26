package com.example.nutrilens.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight, zero-asset tactile sound engine (subtle iOS-style glass tick & tap).
 * Works even when Android's system "Touch sounds" setting is disabled, while still
 * respecting Vibrate / Silent ringer modes and NutriLens's in-app Sound toggle.
 */
object SoundFeedback {
    private const val SAMPLE_RATE = 44100

    private val tickPcm: ShortArray by lazy { synthesizeClick(durationMs = 10, freqHz = 1850.0, decay = 520.0, gain = 0.28f) }
    private val tapPcm: ShortArray by lazy { synthesizeClick(durationMs = 15, freqHz = 1220.0, decay = 380.0, gain = 0.38f) }

    private var tickTrack: AudioTrack? = null
    private var tapTrack: AudioTrack? = null

    fun playTick(context: Context) {
        if (!isNormalRinger(context)) return
        try {
            val track = tickTrack ?: buildStaticTrack(tickPcm).also { tickTrack = it }
            trigger(track)
        } catch (_: Throwable) {
            // Audio output unavailable on this device/state
        }
    }

    fun playTap(context: Context) {
        if (!isNormalRinger(context)) return
        try {
            val track = tapTrack ?: buildStaticTrack(tapPcm).also { tapTrack = it }
            trigger(track)
        } catch (_: Throwable) {
            // Audio output unavailable on this device/state
        }
    }

    private fun isNormalRinger(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return true
        return am.ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    private fun trigger(track: AudioTrack) {
        if (track.state != AudioTrack.STATE_INITIALIZED) return
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
            track.stop()
        }
        track.reloadStaticData()
        track.play()
    }

    private fun buildStaticTrack(pcm: ShortArray): AudioTrack {
        val bytes = pcm.size * 2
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
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(bytes)
            .build()
        track.write(pcm, 0, pcm.size)
        return track
    }

    private fun synthesizeClick(
        durationMs: Int,
        freqHz: Double,
        decay: Double,
        gain: Float
    ): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        val fadeInSamples = (SAMPLE_RATE * 0.0006).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val fadeIn = if (i < fadeInSamples) i.toDouble() / fadeInSamples else 1.0
            val env = fadeIn * exp(-t * decay)
            val tone = 0.72 * sin(2.0 * PI * freqHz * t) + 0.28 * sin(2.0 * PI * (freqHz * 2.05) * t)
            val sample = (tone * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }
}
