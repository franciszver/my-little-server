package com.daedalusapps.mylittleserver.widget

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.DailyQuestKind
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetActionTest {

    private val fourHours = 4L * 60 * 60 * 1000

    private fun save(thermal: Double = 60.0, stability: Double = 60.0) = SaveData(
        seed = 1L,
        rack = RackState.new(name = "w", mode = GameMode.COZY, startWallMs = 0L)
            .copy(meters = MeterType.entries.associateWith {
                when (it) {
                    MeterType.THERMAL -> thermal
                    MeterType.STABILITY -> stability
                    else -> 80.0
                }
            }),
        lastWallMs = 0L,
        bootNonce = "n",
    )

    @Test
    fun quickDustBoostsThermalAndStampsCooldown() {
        val dusted = WidgetActions.quickDust(save(), nowWallMs = 1_000L)!!
        assertEquals(70.0, dusted.rack.meters.getValue(MeterType.THERMAL), 0.001)
        assertEquals(1_000L, dusted.lastQuickDustWallMs)
    }

    @Test
    fun quickDustBlockedWithinFourHourCooldown() {
        val first = WidgetActions.quickDust(save(), nowWallMs = 0L)!!
        assertNull(WidgetActions.quickDust(first, nowWallMs = fourHours - 1))
    }

    @Test
    fun quickDustAllowedAfterFourHourCooldown() {
        val first = WidgetActions.quickDust(save(), nowWallMs = 0L)!!
        assertNotNull(WidgetActions.quickDust(first, nowWallMs = fourHours))
    }

    @Test
    fun pingBoostsStability() {
        val pinged = WidgetActions.ping(save(stability = 50.0), nowWallMs = 1_000L)!!
        assertEquals(55.0, pinged.rack.meters.getValue(MeterType.STABILITY), 0.001)
    }

    @Test
    fun boostsAreCappedAtHundred() {
        val dusted = WidgetActions.quickDust(save(thermal = 95.0), nowWallMs = 0L)!!
        assertEquals(100.0, dusted.rack.meters.getValue(MeterType.THERMAL), 0.001)
    }

    @Test
    fun pingEnforcesCooldown() {
        val first = WidgetActions.ping(save(stability = 60.0), nowWallMs = 1_000L)
        assertNotNull(first)
        assertEquals(65.0, first!!.rack.meters.getValue(MeterType.STABILITY), 0.001)
        assertNull(WidgetActions.ping(first, nowWallMs = 1_000L + WidgetActions.PING_COOLDOWN_MS - 1))
    }

    @Test
    fun boopAdvancesDailyQuestAndTicksSim() {
        val booped = WidgetActions.boop(save(), nowWallMs = 60_000L)
        assertNotNull(booped)
        assertEquals(60_000L, booped!!.lastWallMs)
        val boopQuest = booped.dailyQuests.quests.firstOrNull { it.kind == DailyQuestKind.BOOP }
        if (boopQuest != null) {
            assertEquals(1, boopQuest.progress)
        }
    }
}
