package com.daedalusapps.mylittleserver.sim

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimEngineTest {

    private fun freshRack(mode: GameMode = GameMode.COZY) = RackState.new(
        name = "testrack",
        mode = mode,
        startWallMs = 0L,
    )

    @Test
    fun cozyDecayReachesWarningThresholdInAbout18Hours() {
        val engine = SimEngine()
        val state = freshRack(GameMode.COZY)
        val after18h = engine.tick(state, elapsedMs = 18L * 3600_000L)
        val thermal = after18h.meters[MeterType.THERMAL]!!
        assertEquals(ModeProfile.COZY.warningThreshold, thermal, 2.0)
    }

    @Test
    fun hardcoreDecaysFasterThanCozy() {
        val engine = SimEngine()
        val elapsed = 6L * 3600_000L
        val cozy = engine.tick(freshRack(GameMode.COZY), elapsed)
        val hardcore = engine.tick(freshRack(GameMode.HARDCORE), elapsed)
        assertTrue(hardcore.meters[MeterType.THERMAL]!! < cozy.meters[MeterType.THERMAL]!!)
        assertEquals(ModeProfile.HARDCORE.warningThreshold, hardcore.meters[MeterType.THERMAL]!!, 2.0)
    }

    @Test
    fun metersClampAtZeroAfterVeryLongNeglect() {
        val engine = SimEngine()
        val state = engine.tick(freshRack(GameMode.HARDCORE), elapsedMs = 1000L * 3600_000L)
        for (type in MeterType.entries) {
            assertEquals(0.0, state.meters[type]!!, 0.001)
        }
    }

    @Test
    fun zeroElapsedLeavesStateUnchanged() {
        val engine = SimEngine()
        val state = freshRack()
        val same = engine.tick(state, elapsedMs = 0L)
        assertEquals(state.meters, same.meters)
    }

    @Test
    fun negativeElapsedIsTreatedAsZero() {
        val engine = SimEngine()
        val state = freshRack()
        val same = engine.tick(state, elapsedMs = -5_000L)
        assertEquals(state.meters, same.meters)
    }

    @Test
    fun temperatureMapsFromThermalHealth() {
        val engine = SimEngine()
        val fresh = freshRack()
        assertEquals(35.0, engine.temperatureCelsius(fresh), 0.001)
        val dead = engine.tick(fresh, elapsedMs = 1000L * 3600_000L)
        assertEquals(95.0, engine.temperatureCelsius(dead), 0.001)
    }

    @Test
    fun uptimeGrowsWithElapsedWhileRackAlive() {
        val engine = SimEngine()
        val state = engine.tick(freshRack(), elapsedMs = 3_600_000L)
        assertEquals(3600.0, state.uptimeSeconds.toDouble(), 1.0)
    }

    @Test
    fun allFourMetersDecayIndependently() {
        val engine = SimEngine()
        val state = engine.tick(freshRack(GameMode.HARDCORE), elapsedMs = 2L * 3600_000L)
        for (type in MeterType.entries) {
            assertTrue("$type should have decayed", state.meters[type]!! < 100.0)
        }
    }
}
