package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.DailyQuestEngine
import com.daedalusapps.mylittleserver.sim.DailyQuestKind
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.Progression

data class ServerConsumable(
    val id: String,
    val name: String,
    val shortName: String,
    val costCredits: Int,
    val meter: MeterType,
    val boost: Double,
    val xpBonus: Int,
)

object ConsumableCatalog {

    val ITEMS: List<ServerConsumable> = listOf(
        ServerConsumable("backup-snapshot", "Backup Snapshot", "Backup", 20, MeterType.INTEGRITY, 12.0, 10),
        ServerConsumable("log-archive", "Log Archive", "Logs", 20, MeterType.CAPACITY, 12.0, 10),
        ServerConsumable("coolant-flush", "Coolant Flush", "Coolant", 25, MeterType.THERMAL, 15.0, 10),
    )

    fun byId(id: String): ServerConsumable? = ITEMS.firstOrNull { it.id == id }
}

object ConsumableEconomy {

    fun purchase(save: SaveData, item: ServerConsumable): SaveData? {
        val rack = Progression.spendCredits(save.rack, item.costCredits) ?: return null
        val inv = save.consumableInventory.toMutableMap()
        inv[item.id] = (inv[item.id] ?: 0) + 1
        return save.copy(rack = rack, consumableInventory = inv)
    }

    fun feed(save: SaveData, itemId: String, nowWallMs: Long): SaveData? {
        val count = save.consumableInventory[itemId] ?: 0
        if (count <= 0) return null
        val item = ConsumableCatalog.byId(itemId) ?: return null
        val inv = save.consumableInventory.toMutableMap()
        inv[itemId] = count - 1
        val meters = save.rack.meters.toMutableMap()
        meters[item.meter] = (meters.getValue(item.meter) + item.boost).coerceAtMost(100.0)
        val updatedRack = Progression.checkEvolution(
            save.rack.copy(meters = meters, xp = save.rack.xp + item.xpBonus),
        )
        val day = DailyQuestEngine.dayEpochFor(nowWallMs)
        return DailyQuestEngine.recordAction(
            save.copy(rack = updatedRack, consumableInventory = inv),
            DailyQuestKind.BOOP,
            day,
        )
    }
}
