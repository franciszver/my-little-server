package com.daedalusapps.mylittleserver.loops

import com.daedalusapps.mylittleserver.sim.CareLoop
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.Progression
import com.daedalusapps.mylittleserver.sim.RackState

class LogIncinerator(private val totalLogs: Int) {

    private val burned = mutableSetOf<Int>()

    fun isBurned(logId: Int): Boolean = logId in burned

    fun flick(state: RackState, logId: Int): RackState {
        if (logId !in 0 until totalLogs || logId in burned) return state
        burned += logId
        val meters = state.meters.toMutableMap()
        meters[MeterType.CAPACITY] = (meters.getValue(MeterType.CAPACITY) + CAPACITY_PER_LOG)
            .coerceAtMost(100.0)
        return Progression.recordCare(state.copy(meters = meters), CareLoop.STORAGE, amount = 1)
    }

    companion object {
        const val CAPACITY_PER_LOG = 2.0
    }
}

class DefragPuzzle(private val rows: Int, private val cols: Int) {

    private val filled = MutableList(rows) { 0 }

    val rowCount: Int get() = rows
    val colCount: Int get() = cols
    val solved: Boolean get() = filled.all { it == cols }

    fun filledInRow(row: Int): Int = filled.getOrElse(row) { 0 }

    fun place(row: Int, col: Int): Boolean {
        if (row !in 0 until rows) return false
        if (col != filled[row]) return false
        filled[row]++
        return true
    }

    fun finish(state: RackState): RackState {
        if (!solved) return state
        val meters = state.meters.toMutableMap()
        meters[MeterType.CAPACITY] = (meters.getValue(MeterType.CAPACITY) + DEFRAG_CAPACITY_GAIN)
            .coerceAtMost(100.0)
        return Progression.recordCare(state.copy(meters = meters), CareLoop.STORAGE, amount = rows * cols)
    }

    companion object {
        const val DEFRAG_CAPACITY_GAIN = 15.0
    }
}
