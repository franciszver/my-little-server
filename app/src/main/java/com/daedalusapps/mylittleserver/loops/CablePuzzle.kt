package com.daedalusapps.mylittleserver.loops

import com.daedalusapps.mylittleserver.sim.CareLoop
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.Progression
import com.daedalusapps.mylittleserver.sim.RackState

enum class CableShape { CIRCLE, SQUARE, TRIANGLE, DIAMOND }

enum class CableType(val color: String, val shape: CableShape) {
    RED("red", CableShape.CIRCLE),
    BLUE("blue", CableShape.SQUARE),
    GREEN("green", CableShape.TRIANGLE),
    YELLOW("yellow", CableShape.DIAMOND),
}

class CablePuzzle {

    val connected: MutableSet<CableType> = mutableSetOf()
    private var snaps = 0

    fun connect(cable: CableType, portColor: String): Boolean {
        if (cable in connected || cable.color != portColor) return false
        connected += cable
        snaps++
        return true
    }

    fun apply(state: RackState): RackState {
        if (snaps == 0) return state
        val meters = state.meters.toMutableMap()
        meters[MeterType.STABILITY] = (meters.getValue(MeterType.STABILITY) + snaps * SNAP_STABILITY_GAIN)
            .coerceAtMost(100.0)
        val care = snaps
        snaps = 0
        return Progression.recordCare(state.copy(meters = meters), CareLoop.POWER, amount = care)
    }

    companion object {
        const val SNAP_STABILITY_GAIN = 6.0
    }
}

class Blackout {

    fun drain(state: RackState, elapsedMs: Long): RackState {
        val meters = state.meters.toMutableMap()
        meters[MeterType.STABILITY] = (meters.getValue(MeterType.STABILITY) - elapsedMs / 1000.0 * DRAIN_PER_SECOND)
            .coerceAtLeast(0.0)
        return state.copy(meters = meters)
    }

    companion object {
        const val DRAIN_PER_SECOND = 2.0
    }
}

class CrankSession {

    private var lastTapMs: Long? = null

    fun tap(state: RackState, atMs: Long? = null): RackState {
        if (atMs != null) {
            val last = lastTapMs
            if (last != null && atMs - last < MIN_TAP_INTERVAL_MS) return state
            lastTapMs = atMs
        }
        val meters = state.meters.toMutableMap()
        meters[MeterType.STABILITY] = (meters.getValue(MeterType.STABILITY) + CHARGE_PER_TAP).coerceAtMost(100.0)
        return Progression.recordCare(state.copy(meters = meters), CareLoop.POWER, amount = 1)
    }

    companion object {
        const val CHARGE_PER_TAP = 6.0
        const val MIN_TAP_INTERVAL_MS = 250L
    }
}
