package com.daedalusapps.mylittleserver.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

class AudioService(private val context: Context) {

    private var fanRunning: AtomicBoolean? = null

    @Volatile
    private var currentRpm: Int = 1200

    @Volatile
    private var currentFanVolume: Float = 0.5f

    fun playSfx(kind: Sfx, volume: Float) {
        if (volume <= 0.01f || isStreamMuted()) return
        val samples = render(kind, volume)
        thread(name = "mls-sfx") { writeTrack(samples) }
    }

    fun startFanHum(rpm: Int, volume: Float) {
        currentRpm = rpm
        currentFanVolume = volume
        if (volume <= 0.01f || isStreamMuted()) {
            stopFanHum()
            return
        }
        if (fanRunning?.get() == true) return
        val running = AtomicBoolean(true)
        fanRunning = running
        thread(name = "mls-fan") {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(4096)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(minBuf * 2)
                .build()
            try {
                track.play()
                while (running.get() && !isStreamMuted() && currentFanVolume > 0.01f) {
                    val hum = Wavegen.fanHum(rpm = currentRpm, durationMs = 250, sampleRate = SAMPLE_RATE)
                    val scaled = ShortArray(hum.size) { (hum[it] * currentFanVolume.coerceIn(0f, 1f)).toInt().toShort() }
                    track.write(scaled, 0, scaled.size)
                }
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
                running.set(false)
            }
        }
    }

    fun updateFanHum(rpm: Int, volume: Float) {
        currentRpm = rpm
        currentFanVolume = volume
        if (volume <= 0.01f || isStreamMuted()) {
            stopFanHum()
        } else if (fanRunning?.get() != true) {
            startFanHum(rpm, volume)
        }
    }

    fun stopFanHum() {
        fanRunning?.set(false)
        fanRunning = null
    }

    private fun render(kind: Sfx, volume: Float): ShortArray {
        val samples = when (kind) {
            Sfx.POST_BEEP -> Wavegen.square(880.0, 120, SAMPLE_RATE, 9000)
            Sfx.HAPPY_CHIRP -> Wavegen.chirp(400.0, 1400.0, 250, SAMPLE_RATE, 7000)
            Sfx.ERROR_BUZZER -> Wavegen.square(110.0, 350, SAMPLE_RATE, 9000)
            Sfx.AIR_BLAST -> Wavegen.airBlast(SAMPLE_RATE)
            Sfx.PACKET_ZAP -> Wavegen.packetZap(SAMPLE_RATE)
            Sfx.LOG_WHOOSH -> Wavegen.logWhoosh(SAMPLE_RATE)
            Sfx.CABLE_SNAP -> Wavegen.cableSnap(SAMPLE_RATE)
            Sfx.CRANK_TICK -> Wavegen.crankTick(SAMPLE_RATE)
            Sfx.EVOLUTION_FANFARE -> Wavegen.evolutionFanfare(SAMPLE_RATE)
        }
        return ShortArray(samples.size) { (samples[it] * volume).toInt().toShort() }
    }

    private fun writeTrack(samples: ShortArray) {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(samples.size * 2)
            .build()
        try {
            track.write(samples, 0, samples.size, AudioTrack.WRITE_BLOCKING)
            track.play()
            while (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.getPlaybackHeadPosition()
                Thread.sleep(50)
            }
        } finally {
            track.release()
        }
    }

    private fun isStreamMuted(): Boolean {
        val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return manager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
    }

    companion object {
        const val SAMPLE_RATE = 44_100
    }
}

enum class Sfx {
    POST_BEEP,
    HAPPY_CHIRP,
    ERROR_BUZZER,
    AIR_BLAST,
    PACKET_ZAP,
    LOG_WHOOSH,
    CABLE_SNAP,
    CRANK_TICK,
    EVOLUTION_FANFARE,
}
