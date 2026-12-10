package com.daedalusapps.mylittleserver.loops

import com.daedalusapps.mylittleserver.sim.CareLoop
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.Progression
import com.daedalusapps.mylittleserver.sim.RackState

class DustingSession(private val totalZones: Int) {

    private val scrubbed = mutableSetOf<Int>()
    private var burstFraction = 0.0
    private var fanReseated = false

    fun scrubZone(zone: Int) {
        if (zone in 0 until totalZones) scrubbed += zone
    }

    fun isScrubbed(zone: Int): Boolean = zone in scrubbed

    fun tapZone(zone: Int) = scrubZone(zone)

    fun airCanHoldMs(holdMs: Long) {
        val fraction = (holdMs.toDouble() / AIR_CAN_FULL_HOLD_MS).coerceIn(0.0, 1.0)
        burstFraction = (burstFraction + fraction).coerceAtMost(1.0)
    }

    fun reseatFan() {
        fanReseated = true
    }

    fun coverage(): Double {
        val scrubCoverage = scrubbed.size.toDouble() / totalZones
        return (scrubCoverage + (1.0 - scrubCoverage) * burstFraction).coerceAtMost(1.0)
    }

    fun finish(state: RackState): RackState {
        val gain = FULL_SCRUB_THERMAL_GAIN * coverage() + if (fanReseated) FAN_RESEAT_GAIN else 0.0
        val meters = state.meters.toMutableMap()
        meters[MeterType.THERMAL] = (meters.getValue(MeterType.THERMAL) + gain).coerceAtMost(100.0)
        var updated = state.copy(meters = meters)
        val careAmount = scrubbed.size + (if (burstFraction > 0.0) 1 else 0) + (if (fanReseated) 1 else 0)
        updated = Progression.recordCare(updated, CareLoop.COOLING, careAmount)
        return updated
    }

    companion object {
        const val FULL_SCRUB_THERMAL_GAIN = 25.0
        const val FAN_RESEAT_GAIN = 5.0
        const val AIR_CAN_FULL_HOLD_MS = 1_500L
    }
}
