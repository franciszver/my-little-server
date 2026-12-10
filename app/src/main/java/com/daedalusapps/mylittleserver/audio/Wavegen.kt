package com.daedalusapps.mylittleserver.audio

import kotlin.math.PI
import kotlin.math.sin

object Wavegen {

    fun square(freqHz: Double, durationMs: Long, sampleRate: Int, amplitude: Int): ShortArray {
        val count = samples(count = durationMs, sampleRate = sampleRate)
        val period = sampleRate / freqHz
        return ShortArray(count) { i ->
            val phase = (i % period) / period
            if (phase < 0.5) amplitude.toShort() else (-amplitude).toShort()
        }
    }

    fun triangle(freqHz: Double, durationMs: Long, sampleRate: Int, amplitude: Int): ShortArray {
        val count = samples(count = durationMs, sampleRate = sampleRate)
        val period = sampleRate / freqHz
        return ShortArray(count) { i ->
            val phase = (i % period) / period
            val value = if (phase < 0.5) -1.0 + 4.0 * phase else 3.0 - 4.0 * phase
            (value * amplitude).toInt().toShort()
        }
    }

    fun chirp(startHz: Double, endHz: Double, durationMs: Long, sampleRate: Int, amplitude: Int): ShortArray {
        val count = samples(count = durationMs, sampleRate = sampleRate)
        val totalSeconds = durationMs / 1000.0
        return ShortArray(count) { i ->
            val t = i / sampleRate.toDouble()
            val freq = startHz + (endHz - startHz) * (t / totalSeconds)
            val phase = 2.0 * PI * (startHz * t + (endHz - startHz) * t * t / (2 * totalSeconds))
            (sin(phase) * amplitude).toInt().toShort()
        }
    }

    fun pinkNoise(durationMs: Long, sampleRate: Int, amplitude: Int): ShortArray {
        val count = samples(count = durationMs, sampleRate = sampleRate)
        val buffers = DoubleArray(7)
        val running = DoubleArray(7)
        var index = 0
        return ShortArray(count) {
            var sum = 0.0
            for (stage in 0 until 7) {
                if (index and (1 shl stage) != 0 || stage == 0) {
                    buffers[stage] = randomSample()
                }
                running[stage] = (running[stage] + buffers[stage]) / 2.0
                sum += running[stage]
            }
            index++
            sum /= 7.0
            (sum * amplitude).toInt().coerceIn(-amplitude, amplitude).toShort()
        }
    }

    fun fanHum(rpm: Int, durationMs: Long, sampleRate: Int): ShortArray {
        val amplitude = (rpm.coerceIn(0, 8_000) / 8_000.0 * 2_400.0).toInt().coerceAtLeast(120)
        val noise = pinkNoise(durationMs = durationMs, sampleRate = sampleRate, amplitude = amplitude)
        var prev = 0.0
        val alpha = 0.12
        return ShortArray(noise.size) { i ->
            prev += alpha * (noise[i] - prev)
            prev.toInt().coerceIn(-8_000, 8_000).toShort()
        }
    }

    private fun samples(count: Long, sampleRate: Int): Int = (count * sampleRate / 1000.0).toInt()

    private fun randomSample(): Double = kotlin.random.Random.nextDouble(-1.0, 1.0)

    fun airBlast(sampleRate: Int = 44_100): ShortArray =
        pinkNoise(durationMs = 260, sampleRate = sampleRate, amplitude = 10_000)

    fun packetZap(sampleRate: Int = 44_100): ShortArray =
        chirp(startHz = 1400.0, endHz = 420.0, durationMs = 95, sampleRate = sampleRate, amplitude = 8_000)

    fun logWhoosh(sampleRate: Int = 44_100): ShortArray =
        chirp(startHz = 620.0, endHz = 210.0, durationMs = 110, sampleRate = sampleRate, amplitude = 7_500)

    fun cableSnap(sampleRate: Int = 44_100): ShortArray =
        square(freqHz = 1280.0, durationMs = 45, sampleRate = sampleRate, amplitude = 8_500)

    fun crankTick(sampleRate: Int = 44_100): ShortArray =
        square(freqHz = 760.0, durationMs = 25, sampleRate = sampleRate, amplitude = 7_000)

    fun evolutionFanfare(sampleRate: Int = 44_100): ShortArray {
        val notes = listOf(523.25, 659.25, 783.99, 1046.50)
        val parts = notes.map { square(freqHz = it, durationMs = 90, sampleRate = sampleRate, amplitude = 8_000) }
        val out = ShortArray(parts.sumOf { it.size })
        var offset = 0
        for (p in parts) {
            p.copyInto(out, offset)
            offset += p.size
        }
        return out
    }
}
