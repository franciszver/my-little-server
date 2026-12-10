package com.daedalusapps.mylittleserver.loops

import com.daedalusapps.mylittleserver.sim.CareLoop
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DustingSessionTest {

    private fun rack(thermal: Double) = RackState.new(name = "dust", mode = GameMode.COZY, startWallMs = 0L)
        .copy(meters = RackState.new(name = "d", mode = GameMode.COZY, startWallMs = 0L).meters
            .toMutableMap().apply { put(MeterType.THERMAL, thermal) })

    @Test
    fun scrubCoverageCountsDistinctZones() {
        val session = DustingSession(totalZones = 12)
        for (zone in 0 until 6) session.scrubZone(zone)
        session.scrubZone(1)
        assertEquals(0.5, session.coverage(), 0.001)
    }

    @Test
    fun fullCoverageRaisesThermalByFullScrubGain() {
        val session = DustingSession(totalZones = 4)
        for (zone in 0 until 4) session.scrubZone(zone)
        val after = session.finish(rack(thermal = 40.0))
        assertEquals(65.0, after.meters.getValue(MeterType.THERMAL), 0.001)
    }

    @Test
    fun partialCoverageScalesScrubGain() {
        val session = DustingSession(totalZones = 4)
        session.scrubZone(0)
        val after = session.finish(rack(thermal = 40.0))
        assertEquals(46.25, after.meters.getValue(MeterType.THERMAL), 0.001)
    }

    @Test
    fun airCanFullHoldClearsRemainingCoverage() {
        val session = DustingSession(totalZones = 10)
        session.scrubZone(0)
        session.airCanHoldMs(1_500L)
        assertEquals(1.0, session.coverage(), 0.001)
    }

    @Test
    fun airCanPartialHoldAddsPartialBurst() {
        val session = DustingSession(totalZones = 10)
        session.airCanHoldMs(750L)
        assertEquals(0.5, session.coverage(), 0.001)
    }

    @Test
    fun tapAlternativeCountsLikeScrubbing() {
        val tapped = DustingSession(totalZones = 4).apply { tapZone(2) }
        val scrubbed = DustingSession(totalZones = 4).apply { scrubZone(2) }
        assertEquals(scrubbed.coverage(), tapped.coverage(), 0.001)
    }

    @Test
    fun fanReseatAddsFlatBonusAndCappedAt100() {
        val session = DustingSession(totalZones = 2)
        session.scrubZone(0)
        session.reseatFan()
        val after = session.finish(rack(thermal = 98.0))
        assertEquals(100.0, after.meters.getValue(MeterType.THERMAL), 0.001)
    }

    @Test
    fun finishRecordsCoolingCarePoints() {
        val session = DustingSession(totalZones = 4)
        for (zone in 0 until 4) session.scrubZone(zone)
        val after = session.finish(rack(thermal = 40.0))
        assertEquals(4, after.carePoints.getValue(CareLoop.COOLING))
    }
}
