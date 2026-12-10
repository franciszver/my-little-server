package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.save.SaveData

object TreatAction {

    const val COOLDOWN_MS = 30L * 60 * 1000
    const val XP_BONUS = 5
    const val METER_BOOST = 3.0

    fun canFeed(save: SaveData, nowWallMs: Long): Boolean {
        val last = save.lastTreatWallMs ?: return true
        return nowWallMs - last >= COOLDOWN_MS
    }

    fun feedRamSnack(save: SaveData, nowWallMs: Long): SaveData? {
        if (!canFeed(save, nowWallMs)) return null
        val lowest = save.rack.meters.minByOrNull { it.value }?.key ?: MeterType.THERMAL
        val meters = save.rack.meters.toMutableMap()
        meters[lowest] = (meters.getValue(lowest) + METER_BOOST).coerceAtMost(100.0)
        val updatedRack = Progression.checkEvolution(
            save.rack.copy(
                meters = meters,
                xp = save.rack.xp + XP_BONUS,
            ),
        )
        val day = DailyQuestEngine.dayEpochFor(nowWallMs)
        val withTreat = save.copy(rack = updatedRack, lastTreatWallMs = nowWallMs)
        return DailyQuestEngine.recordAction(withTreat, DailyQuestKind.BOOP, day)
    }
}
