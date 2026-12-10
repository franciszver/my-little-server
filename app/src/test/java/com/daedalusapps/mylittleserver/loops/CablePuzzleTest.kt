package com.daedalusapps.mylittleserver.loops

import com.daedalusapps.mylittleserver.sim.CareLoop
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CablePuzzleTest {

    private fun rack(stability: Double) = RackState.new(name = "cbl", mode = GameMode.COZY, startWallMs = 0L)
        .copy(meters = RackState.new(name = "c", mode = GameMode.COZY, startWallMs = 0L).meters
            .toMutableMap().apply { put(MeterType.STABILITY, stability) })

    @Test
    fun correctColorSnapRaisesStabilityAndRecordsCare() {
        val puzzle = CablePuzzle()
        var state = rack(stability = 50.0)
        for (cable in CableType.entries) {
            assertTrue(puzzle.connect(cable, cable.color))
            state = puzzle.apply(state)
        }
        assertEquals(50.0 + 4 * CablePuzzle.SNAP_STABILITY_GAIN, state.meters.getValue(MeterType.STABILITY), 0.001)
        assertEquals(4, state.carePoints.getValue(CareLoop.POWER))
    }

    @Test
    fun wrongColorSnapIsRejected() {
        val puzzle = CablePuzzle()
        assertFalse(puzzle.connect(CableType.RED, "blue"))
        val state = puzzle.apply(rack(stability = 50.0))
        assertEquals(50.0, state.meters.getValue(MeterType.STABILITY), 0.001)
    }

    @Test
    fun cablesHaveDistinctShapesForColorBlindSafety() {
        val shapes = CableType.entries.map { it.shape }
        assertEquals(shapes.size, shapes.toSet().size)
        assertNotEquals(CableType.RED.shape, CableType.BLUE.shape)
    }

    @Test
    fun blackoutDrainsStabilityOverTime() {
        val blackout = Blackout()
        val after = blackout.drain(rack(stability = 60.0), elapsedMs = 5_000L)
        assertEquals(50.0, after.meters.getValue(MeterType.STABILITY), 0.001)
    }

    @Test
    fun crankTapsRechargeWithCap() {
        val crank = CrankSession()
        var state = rack(stability = 90.0)
        for (i in 0 until 4) state = crank.tap(state)
        assertEquals(100.0, state.meters.getValue(MeterType.STABILITY), 0.001)
    }

    @Test
    fun crankRefusesSpamBeyondRhythmWindow() {
        val crank = CrankSession()
        var state = rack(stability = 50.0)
        state = crank.tap(state, atMs = 0L)
        state = crank.tap(state, atMs = 100L)
        val spammed = crank.tap(state, atMs = 150L)
        assertEquals(state, spammed)
        state = crank.tap(state, atMs = 400L)
        assertTrue(state.meters.getValue(MeterType.STABILITY) > 54.0)
        assertEquals(2, state.carePoints[CareLoop.POWER])
    }

    @Test
    fun blackoutDrainReducesStabilityOverTime() {
        val drained = Blackout().drain(rack(stability = 60.0), elapsedMs = 2_000L)
        assertTrue(drained.meters.getValue(MeterType.STABILITY) < 60.0)
    }

    @Test
    fun connectedTracksSnappedCablesAndRejectsDuplicates() {
        val puzzle = CablePuzzle()
        assertTrue(puzzle.connect(CableType.RED, "red"))
        assertTrue(CableType.RED in puzzle.connected)
        assertFalse(puzzle.connect(CableType.RED, "red"))
        assertEquals(1, puzzle.connected.size)
    }
}
