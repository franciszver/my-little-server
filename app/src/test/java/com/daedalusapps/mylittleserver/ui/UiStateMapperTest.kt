package com.daedalusapps.mylittleserver.ui

import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import com.daedalusapps.mylittleserver.sim.RackStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class UiStateMapperTest {

    private fun rack(
        meters: Map<MeterType, Double>,
        status: RackStatus = RackStatus.HEALTHY,
        uptimeSeconds: Long = 0L,
    ) = RackState.new(name = "ui", mode = GameMode.COZY, startWallMs = 0L)
        .copy(meters = meters, status = status, uptimeSeconds = uptimeSeconds)

    private fun all(value: Double) = MeterType.entries.associateWith { value }

    @Test
    fun moodFollowsHealthAndStatus() {
        assertEquals(Mood.HAPPY, UiStateMapper.mood(rack(all(95.0))))
        assertEquals(Mood.CHILL, UiStateMapper.mood(rack(all(60.0))))
        assertEquals(Mood.WORRIED, UiStateMapper.mood(rack(all(30.0))))
        assertEquals(Mood.SWEATING, UiStateMapper.mood(rack(all(60.0), status = RackStatus.THROTTLED)))
        assertEquals(Mood.DEAD, UiStateMapper.mood(rack(all(0.0), status = RackStatus.BRICKED)))
    }

    @Test
    fun temperatureDerivesFromThermalMeter() {
        assertEquals(35, UiStateMapper.temperatureCelsius(rack(all(100.0))))
        assertEquals(65, UiStateMapper.temperatureCelsius(rack(all(50.0))))
        assertEquals(95, UiStateMapper.temperatureCelsius(rack(all(0.0))))
    }

    @Test
    fun uptimeFormatsByMagnitude() {
        assertEquals("0m", UiStateMapper.formatUptime(0L))
        assertEquals("59m", UiStateMapper.formatUptime(59L * 60L))
        assertEquals("1h 1m", UiStateMapper.formatUptime(3_660L))
        assertEquals("23h 59m", UiStateMapper.formatUptime(23L * 3_600L + 59L * 60L))
        assertEquals("1d 0h", UiStateMapper.formatUptime(86_400L))
        assertEquals("12d 13h", UiStateMapper.formatUptime(12L * 86_400L + 13L * 3_600L))
    }

    @Test
    fun uiStateCarriesEverythingTheScreenNeeds() {
        val state = rack(all(77.0), uptimeSeconds = 7_200L).copy(xp = 150, credits = 40, stage = 2)
        val ui = UiStateMapper.toUiState(state)
        assertEquals("ui", ui.name)
        assertEquals(4, ui.meters.size)
        assertEquals(77.0, ui.meters.getValue(MeterType.THERMAL), 0.001)
        assertEquals(Mood.CHILL, ui.mood)
        assertEquals(49, ui.temperatureCelsius)
        assertEquals("2h 0m", ui.uptime)
        assertEquals(150, ui.xp)
        assertEquals(40, ui.credits)
        assertEquals(2, ui.stage)
    }

    @Test
    fun stageProgressAndTemperatureBandAreComputed() {
        val s1 = rack(all(100.0)).copy(xp = 50, stage = 1)
        assertEquals(0.5f, UiStateMapper.stageProgress(s1), 0.01f)
        assertEquals(TemperatureBand.COOL, UiStateMapper.temperatureBand(35))
        assertEquals(TemperatureBand.WARM, UiStateMapper.temperatureBand(58))
        assertEquals(TemperatureBand.HOT, UiStateMapper.temperatureBand(75))
        assertEquals(TemperatureBand.CRITICAL, UiStateMapper.temperatureBand(90))
    }
}
