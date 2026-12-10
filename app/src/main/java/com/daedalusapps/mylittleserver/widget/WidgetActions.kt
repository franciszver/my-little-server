package com.daedalusapps.mylittleserver.widget

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.DailyQuestEngine
import com.daedalusapps.mylittleserver.sim.DailyQuestKind
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.SimEngine

object WidgetActions {

    const val QUICK_DUST_COOLDOWN_MS = 4L * 60 * 60 * 1000
    const val PING_COOLDOWN_MS = 15L * 60 * 1000
    const val QUICK_DUST_BOOST = 10.0
    const val PING_BOOST = 5.0

    private fun tickSave(save: SaveData, nowWallMs: Long): SaveData {
        val elapsedMs = (nowWallMs - save.lastWallMs).coerceAtLeast(0L)
        val tickedRack = if (elapsedMs > 0L) {
            SimEngine().tick(
                state = save.rack,
                elapsedMs = elapsedMs,
                nowWallMs = nowWallMs,
                zone = java.time.ZoneId.systemDefault(),
                ownedParts = save.ownedParts,
            )
        } else {
            save.rack
        }
        return save.copy(rack = tickedRack, lastWallMs = maxOf(save.lastWallMs, nowWallMs))
    }

    fun quickDust(save: SaveData, nowWallMs: Long): SaveData? {
        val last = save.lastQuickDustWallMs
        if (last != null && nowWallMs - last < QUICK_DUST_COOLDOWN_MS) return null
        val ticked = tickSave(save, nowWallMs)
        val meters = ticked.rack.meters.toMutableMap()
        meters[MeterType.THERMAL] = (meters.getValue(MeterType.THERMAL) + QUICK_DUST_BOOST).coerceAtMost(100.0)
        val day = DailyQuestEngine.dayEpochFor(nowWallMs)
        val updated = ticked.copy(rack = ticked.rack.copy(meters = meters), lastQuickDustWallMs = nowWallMs)
        return DailyQuestEngine.recordAction(updated, DailyQuestKind.COOLING, day)
    }

    fun ping(save: SaveData, nowWallMs: Long = System.currentTimeMillis()): SaveData? {
        val last = save.lastPingWallMs
        if (last != null && nowWallMs - last < PING_COOLDOWN_MS) return null
        val ticked = tickSave(save, nowWallMs)
        val meters = ticked.rack.meters.toMutableMap()
        meters[MeterType.STABILITY] = (meters.getValue(MeterType.STABILITY) + PING_BOOST).coerceAtMost(100.0)
        val day = DailyQuestEngine.dayEpochFor(nowWallMs)
        val updated = ticked.copy(rack = ticked.rack.copy(meters = meters), lastPingWallMs = nowWallMs)
        return DailyQuestEngine.recordAction(updated, DailyQuestKind.BOOP, day)
    }

    fun boop(save: SaveData, nowWallMs: Long = System.currentTimeMillis()): SaveData? {
        val ticked = tickSave(save, nowWallMs)
        val day = DailyQuestEngine.dayEpochFor(nowWallMs)
        return DailyQuestEngine.recordAction(ticked, DailyQuestKind.BOOP, day)
    }
}
