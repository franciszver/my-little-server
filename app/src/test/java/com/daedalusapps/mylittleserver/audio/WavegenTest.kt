package com.daedalusapps.mylittleserver.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WavegenTest {

    private val sampleRate = 44_100

    @Test
    fun squareWaveAlternatesAtExpectedPeriod() {
        val samples = Wavegen.square(freqHz = 441.0, durationMs = 100, sampleRate = sampleRate, amplitude = 8000)
        val period = sampleRate / 441 // 100 samples per cycle
        assertEquals(8000, samples[0].toInt())
        assertEquals(-8000, samples[period / 2].toInt())
        assertEquals(8000, samples[period].toInt())
        assertTrue(samples.all { it.toInt() == 8000 || it.toInt() == -8000 })
    }

    @Test
    fun triangleWaveIsBoundedAndContinuous() {
        val samples = Wavegen.triangle(freqHz = 220.0, durationMs = 100, sampleRate = sampleRate, amplitude = 6000)
        assertTrue(samples.all { it in -6000..6000 })
        val maxStep = (2 * 6000.0 * 220.0 / sampleRate * 2).toInt() + 1
        for (i in 1 until samples.size) {
            assertTrue("jump at $i", kotlin.math.abs(samples[i] - samples[i - 1]) <= maxStep)
        }
    }

    @Test
    fun pinkNoiseIsBoundedAndNonTrivial() {
        val samples = Wavegen.pinkNoise(durationMs = 500, sampleRate = sampleRate, amplitude = 5000)
        assertTrue(samples.all { it in -5000..5000 })
        assertTrue(samples.any { it.toInt() != 0 })
        val rms = kotlin.math.sqrt(samples.map { it.toDouble() * it }.average())
        assertTrue("rms=$rms", rms in 500.0..4000.0)
    }

    @Test
    fun chirpFrequencyRisesOverTime() {
        val samples = Wavegen.chirp(startHz = 200.0, endHz = 1200.0, durationMs = 200, sampleRate = sampleRate, amplitude = 4000)
        val crossings = samples.toList().windowed(2).map { (a, b) -> if (a <= 0 && b > 0) 1 else 0 }.sum()
        val firstHalf = samples.take(samples.size / 2).windowed(2).map { (a, b) -> if (a <= 0 && b > 0) 1 else 0 }.sum()
        val secondHalf = samples.takeLast(samples.size / 2).windowed(2).map { (a, b) -> if (a <= 0 && b > 0) 1 else 0 }.sum()
        assertTrue("crossings=$crossings first=$firstHalf second=$secondHalf", crossings > 0 && secondHalf > firstHalf)
    }

    @Test
    fun fanHumAmplitudeScalesWithRpm() {
        val low = Wavegen.fanHum(rpm = 1_000, durationMs = 200, sampleRate = sampleRate)
        val high = Wavegen.fanHum(rpm = 6_000, durationMs = 200, sampleRate = sampleRate)
        fun rms(s: ShortArray) = kotlin.math.sqrt(s.map { it.toDouble() * it }.average())
        assertTrue("low=${rms(low)} high=${rms(high)}", rms(high) > rms(low) * 2)
    }

    @Test
    fun newSfxGeneratorsProduceBoundedNonEmptySamples() {
        val clips = listOf(
            Wavegen.airBlast(sampleRate),
            Wavegen.packetZap(sampleRate),
            Wavegen.logWhoosh(sampleRate),
            Wavegen.cableSnap(sampleRate),
            Wavegen.crankTick(sampleRate),
            Wavegen.evolutionFanfare(sampleRate),
        )
        for (clip in clips) {
            assertTrue(clip.isNotEmpty())
            assertTrue(clip.any { it.toInt() != 0 })
        }
    }
}
