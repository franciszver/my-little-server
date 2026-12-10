package com.daedalusapps.mylittleserver.loops

import com.daedalusapps.mylittleserver.sim.CareLoop
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StoragePuzzleTest {

    private fun rack(capacity: Double) = RackState.new(name = "sto", mode = GameMode.COZY, startWallMs = 0L)
        .copy(meters = RackState.new(name = "s", mode = GameMode.COZY, startWallMs = 0L).meters
            .toMutableMap().apply { put(MeterType.CAPACITY, capacity) })

    @Test
    fun flickingLogsRecoversCapacity() {
        val incinerator = LogIncinerator(totalLogs = 5)
        var state = rack(capacity = 50.0)
        for (log in 0 until 5) state = incinerator.flick(state, log)
        assertEquals(60.0, state.meters.getValue(MeterType.CAPACITY), 0.001)
        assertEquals(5, state.carePoints.getValue(CareLoop.STORAGE))
    }

    @Test
    fun duplicateFlickIsIgnored() {
        val incinerator = LogIncinerator(totalLogs = 3)
        var state = rack(capacity = 50.0)
        state = incinerator.flick(state, 0)
        state = incinerator.flick(state, 0)
        assertEquals(52.0, state.meters.getValue(MeterType.CAPACITY), 0.001)
    }

    @Test
    fun capacityGainIsCappedAt100() {
        val incinerator = LogIncinerator(totalLogs = 5)
        var state = rack(capacity = 98.0)
        for (log in 0 until 5) state = incinerator.flick(state, log)
        assertEquals(100.0, state.meters.getValue(MeterType.CAPACITY), 0.001)
    }

    @Test
    fun defragSolvesWhenRowsFillLeftToRight() {
        val puzzle = DefragPuzzle(rows = 2, cols = 3)
        for (row in 0 until 2) {
            for (col in 0 until 3) {
                assertTrue(puzzle.place(row = row, col = col))
            }
        }
        assertTrue(puzzle.solved)
    }

    @Test
    fun outOfOrderPlacementIsRejected() {
        val puzzle = DefragPuzzle(rows = 2, cols = 3)
        assertFalse(puzzle.place(row = 0, col = 1))
        assertTrue(puzzle.place(row = 0, col = 0))
        assertFalse(puzzle.solved)
    }

    @Test
    fun solvedDefragRaisesCapacityAndRecordsCare() {
        val puzzle = DefragPuzzle(rows = 2, cols = 2)
        for (row in 0 until 2) for (col in 0 until 2) puzzle.place(row, col)
        val after = puzzle.finish(rack(capacity = 60.0))
        assertEquals(75.0, after.meters.getValue(MeterType.CAPACITY), 0.001)
        assertEquals(4, after.carePoints.getValue(CareLoop.STORAGE))
    }

    @Test
    fun unsolvedDefragAppliesNothing() {
        val puzzle = DefragPuzzle(rows = 2, cols = 2)
        puzzle.place(0, 0)
        val state = rack(capacity = 60.0)
        assertEquals(state, puzzle.finish(state))
    }
}
