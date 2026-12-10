package com.daedalusapps.mylittleserver.sim

import org.junit.Assert.assertEquals
import org.junit.Test

class ClockGuardTest {

    @Test
    fun normalTickUsesMonotonicDelta() {
        val guard = ClockGuard(lastWallMs = 1_000_000L, lastMonotonicMs = 500_000L)
        val elapsed = guard.elapsedMs(
            nowWallMs = 1_060_000L,
            nowMonotonicMs = 560_000L,
        )
        assertEquals(60_000L, elapsed)
    }

    @Test
    fun wallClockRewindYieldsZeroElapsed() {
        val guard = ClockGuard(lastWallMs = 1_000_000L, lastMonotonicMs = 500_000L)
        val elapsed = guard.elapsedMs(
            nowWallMs = 900_000L,
            nowMonotonicMs = 510_000L,
        )
        assertEquals(0L, elapsed)
    }

    @Test
    fun timezoneJumpTrustsMonotonicDelta() {
        val guard = ClockGuard(lastWallMs = 1_000_000L, lastMonotonicMs = 500_000L)
        val elapsed = guard.elapsedMs(
            nowWallMs = 1_000_000L + 3 * 3600_000L,
            nowMonotonicMs = 560_000L,
        )
        assertEquals(60_000L, elapsed)
    }

    @Test
    fun monotonicRewindAlsoYieldsZeroElapsed() {
        val guard = ClockGuard(lastWallMs = 1_000_000L, lastMonotonicMs = 500_000L)
        val elapsed = guard.elapsedMs(
            nowWallMs = 1_010_000L,
            nowMonotonicMs = 400_000L,
        )
        assertEquals(0L, elapsed)
    }

    @Test
    fun missingMonotonicFallsBackToWallDelta() {
        val guard = ClockGuard(lastWallMs = 1_000_000L, lastMonotonicMs = 500_000L)
        val elapsed = guard.elapsedMs(
            nowWallMs = 1_030_000L,
            nowMonotonicMs = null,
        )
        assertEquals(30_000L, elapsed)
    }
}
