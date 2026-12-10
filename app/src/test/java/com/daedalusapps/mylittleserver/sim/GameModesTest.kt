package com.daedalusapps.mylittleserver.sim

import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameModesTest {

    private val utc: ZoneId = ZoneId.of("UTC")

    private fun rackAt(mode: GameMode, wallMs: Long) = RackState.new(
        name = "moderack",
        mode = mode,
        startWallMs = wallMs,
    )

    @Test
    fun cozyEntersThrottleWhenAMeterHitsCritical() {
        val engine = SimEngine()
        val start = 0L
        val state = engine.tick(rackAt(GameMode.COZY, start), elapsedMs = 48L * 3600_000L, nowWallMs = start + 48L * 3600_000L, zone = utc)
        assertEquals(RackStatus.THROTTLED, state.status)
    }

    @Test
    fun throttleCutsXpMultiplierToQuarter() {
        val engine = SimEngine()
        val throttled = engine.tick(
            rackAt(GameMode.COZY, 0L),
            elapsedMs = 48L * 3600_000L,
            nowWallMs = 48L * 3600_000L,
            zone = utc,
        )
        assertEquals(0.25, engine.xpMultiplier(throttled), 0.001)
        assertEquals(1.0, engine.xpMultiplier(rackAt(GameMode.COZY, 0L)), 0.001)
    }

    @Test
    fun cozyRecoversWhenAllMetersBackAboveWarning() {
        val engine = SimEngine()
        val throttled = engine.tick(
            rackAt(GameMode.COZY, 0L),
            elapsedMs = 48L * 3600_000L,
            nowWallMs = 48L * 3600_000L,
            zone = utc,
        )
        val cared = throttled.copy(meters = throttled.meters.mapValues { 80.0 })
        val recovered = engine.tick(cared, elapsedMs = 60_000L, nowWallMs = 49L * 3600_000L, zone = utc)
        assertEquals(RackStatus.HEALTHY, recovered.status)
        assertEquals(1.0, engine.xpMultiplier(recovered), 0.001)
    }

    @Test
    fun hardcoreEntersBsodOnCriticalMeter() {
        val engine = SimEngine()
        val state = engine.tick(
            rackAt(GameMode.HARDCORE, 0L),
            elapsedMs = 10L * 3600_000L,
            nowWallMs = 10L * 3600_000L,
            zone = utc,
        )
        assertEquals(RackStatus.BSOD, state.status)
        assertNotNull(state.bsodSinceWallMs)
    }

    @Test
    fun hardcoreBricksAfter24HoursInBsod() {
        val engine = SimEngine()
        val bsod = engine.tick(
            rackAt(GameMode.HARDCORE, 0L),
            elapsedMs = 10L * 3600_000L,
            nowWallMs = 10L * 3600_000L,
            zone = utc,
        )
        val bricked = engine.tick(bsod, elapsedMs = 24L * 3600_000L, nowWallMs = 34L * 3600_000L, zone = utc)
        assertEquals(RackStatus.BRICKED, bricked.status)
    }

    @Test
    fun brickedRackDoesNotDecayOrCountUptime() {
        val engine = SimEngine()
        val bsod = engine.tick(
            rackAt(GameMode.HARDCORE, 0L),
            elapsedMs = 10L * 3600_000L,
            nowWallMs = 10L * 3600_000L,
            zone = utc,
        )
        val bricked = engine.tick(bsod, elapsedMs = 24L * 3600_000L, nowWallMs = 34L * 3600_000L, zone = utc)
        val frozen = engine.tick(bricked, elapsedMs = 5L * 3600_000L, nowWallMs = 39L * 3600_000L, zone = utc)
        assertEquals(bricked.meters, frozen.meters)
        assertEquals(bricked.uptimeSeconds, frozen.uptimeSeconds)
        assertEquals(0.0, engine.xpMultiplier(frozen), 0.001)
    }

    @Test
    fun coldRebootRescuesBsodButNotBricked() {
        val engine = SimEngine()
        val bsod = engine.tick(
            rackAt(GameMode.HARDCORE, 0L),
            elapsedMs = 10L * 3600_000L,
            nowWallMs = 10L * 3600_000L,
            zone = utc,
        )
        val saved = engine.coldReboot(bsod, nowWallMs = 11L * 3600_000L)
        assertEquals(RackStatus.HEALTHY, saved.status)
        assertNull(saved.bsodSinceWallMs)
        assertTrue(saved.meters.values.all { it > 0.0 })

        val bricked = engine.tick(bsod, elapsedMs = 24L * 3600_000L, nowWallMs = 34L * 3600_000L, zone = utc)
        assertEquals(RackStatus.BRICKED, engine.coldReboot(bricked, nowWallMs = 35L * 3600_000L).status)
    }

    @Test
    fun vacationModePausesDecay() {
        val engine = SimEngine()
        val state = rackAt(GameMode.HARDCORE, 0L).copy(vacationModeActive = true)
        val rested = engine.tick(state, elapsedMs = 5L * 3600_000L, nowWallMs = 5L * 3600_000L, zone = utc)
        assertEquals(state.meters, rested.meters)
    }

    @Test
    fun cozyQuietHoursPauseDecayOvernight() {
        val engine = SimEngine()
        // Start Monday 23:30 UTC. Tick 4 hours: 23:30 -> 03:30, all inside quiet window.
        val startMs = java.time.Instant.parse("2026-01-05T23:30:00Z").toEpochMilli()
        val state = engine.tick(
            rackAt(GameMode.COZY, startMs),
            elapsedMs = 4L * 3600_000L,
            nowWallMs = startMs + 4L * 3600_000L,
            zone = utc,
        )
        assertEquals(100.0, state.meters[MeterType.THERMAL]!!, 0.001)
    }

    @Test
    fun hardcoreGetsNoQuietHoursOvernight() {
        val engine = SimEngine()
        val startMs = java.time.Instant.parse("2026-01-05T23:30:00Z").toEpochMilli()
        val state = engine.tick(
            rackAt(GameMode.HARDCORE, startMs),
            elapsedMs = 4L * 3600_000L,
            nowWallMs = startMs + 4L * 3600_000L,
            zone = utc,
        )
        assertTrue(state.meters[MeterType.THERMAL]!! < 100.0)
    }

    @Test
    fun quietHoursOnlyPauseThePartOfATickInsideTheWindow() {
        val engine = SimEngine()
        // 22:00 -> 02:00: 1h outside quiet window (22:00-23:00), 3h inside.
        val startMs = java.time.Instant.parse("2026-01-05T22:00:00Z").toEpochMilli()
        val state = engine.tick(
            rackAt(GameMode.COZY, startMs),
            elapsedMs = 4L * 3600_000L,
            nowWallMs = startMs + 4L * 3600_000L,
            zone = utc,
        )
        val expected = 100.0 - ModeProfile.COZY.decayPerHour * 1.0
        assertEquals(expected, state.meters[MeterType.THERMAL]!!, 0.001)
    }

    @Test
    fun cozyNeverBricks() {
        val engine = SimEngine()
        var state = rackAt(GameMode.COZY, 0L)
        for (i in 1..10) {
            state = engine.tick(state, elapsedMs = 24L * 3600_000L, nowWallMs = i * 24L * 3600_000L, zone = utc)
        }
        assertFalse(state.status == RackStatus.BRICKED)
        assertFalse(state.status == RackStatus.BSOD)
    }
    @Test
    fun hardcoreLongAbsenceBricksOnSingleReturnTick() {
        val engine = SimEngine()
        val state = engine.tick(
            rackAt(GameMode.HARDCORE, 0L),
            elapsedMs = 40L * 3600_000L,
            nowWallMs = 40L * 3600_000L,
            zone = utc,
        )
        assertEquals(RackStatus.BRICKED, state.status)
    }
}
