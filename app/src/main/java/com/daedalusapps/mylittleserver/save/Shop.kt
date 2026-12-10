package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.EventType
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.Progression

data class Part(
    val id: String,
    val name: String,
    val costCredits: Int,
    val meter: MeterType,
    val boost: Double,
    val description: String = "",
)

object ShopCatalog {

    val PARTS: List<Part> = listOf(
        Part("dust-filter", "Dust Filter", 30, MeterType.THERMAL, 10.0, "+10 Thermal & -15% thermal decay, -25% dust"),
        Part("thermal-paste", "Thermal Paste", 40, MeterType.THERMAL, 15.0, "+15 Thermal & -15% thermal decay"),
        Part("surge-protector", "Surge Protector", 35, MeterType.STABILITY, 12.0, "+12 Stability & -20% stability decay, -25% brownouts"),
        Part("extra-drive", "Extra Drive", 45, MeterType.CAPACITY, 15.0, "+15 Capacity & -20% capacity decay, -25% log spikes"),
        Part("chassis-panel", "Chassis Panel", 50, MeterType.INTEGRITY, 15.0, "+15 Integrity & -20% integrity decay, -25% DDoS"),
    )

    fun byId(id: String): Part? = PARTS.firstOrNull { it.id == id }

    fun decayMultiplierFor(ownedParts: List<String>, meter: MeterType): Double {
        var mult = 1.0
        when (meter) {
            MeterType.THERMAL -> {
                if ("dust-filter" in ownedParts) mult *= 0.85
                if ("thermal-paste" in ownedParts) mult *= 0.85
            }
            MeterType.STABILITY -> if ("surge-protector" in ownedParts) mult *= 0.80
            MeterType.CAPACITY -> if ("extra-drive" in ownedParts) mult *= 0.80
            MeterType.INTEGRITY -> if ("chassis-panel" in ownedParts) mult *= 0.80
        }
        return mult
    }

    fun eventMitigationFor(ownedParts: List<String>, eventType: EventType): Double {
        val mitigated = when (eventType) {
            EventType.DUST_BUILDUP -> "dust-filter" in ownedParts
            EventType.BROWNOUT -> "surge-protector" in ownedParts
            EventType.TRAFFIC_SPIKE -> "extra-drive" in ownedParts
            EventType.DDOS_WAVE -> "chassis-panel" in ownedParts
        }
        return if (mitigated) 0.75 else 1.0
    }
}

object Shop {

    const val STREAK_FREEZE_COST = 60
    const val MAX_STREAK_FREEZES = 2

    fun purchasePart(save: SaveData, part: Part): SaveData? {
        if (save.ownedParts.contains(part.id)) return null
        val rack = Progression.spendCredits(save.rack, part.costCredits) ?: return null
        val meters = rack.meters.toMutableMap()
        meters[part.meter] = (meters.getValue(part.meter) + part.boost).coerceAtMost(100.0)
        return save.copy(rack = rack.copy(meters = meters), ownedParts = save.ownedParts + part.id)
    }

    fun purchaseStreakFreeze(save: SaveData): SaveData? {
        if (save.streakFreezes >= MAX_STREAK_FREEZES) return null
        val rack = Progression.spendCredits(save.rack, STREAK_FREEZE_COST) ?: return null
        return save.copy(rack = rack, streakFreezes = save.streakFreezes + 1)
    }
}
