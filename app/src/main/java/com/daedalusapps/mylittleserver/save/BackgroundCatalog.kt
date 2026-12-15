package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.Progression

data class RackBackground(
    val id: String,
    val name: String,
    val costCredits: Int,
)

object BackgroundCatalog {

    const val DEFAULT_BACKGROUND = "cozy-desk"
    const val CUSTOM_BACKGROUND = "custom-photo"

    val ITEMS: List<RackBackground> = listOf(
        RackBackground(DEFAULT_BACKGROUND, "Cozy Desk", 0),
        RackBackground("neon-datacenter", "Neon Datacenter", 60),
        RackBackground("rainy-window", "Rainy Window", 80),
        RackBackground("retro-crt-lab", "Retro CRT Lab", 100),
        RackBackground("starry-rooftop", "Starry Rooftop", 140),
    )

    fun byId(id: String): RackBackground? = ITEMS.firstOrNull { it.id == id }
}

object BackgroundEconomy {

    fun purchase(save: SaveData, background: RackBackground): SaveData? {
        if (background.id in save.ownedBackgrounds) return null
        val rack = Progression.spendCredits(save.rack, background.costCredits) ?: return null
        return save.copy(
            rack = rack,
            ownedBackgrounds = save.ownedBackgrounds + background.id,
        )
    }

    fun equip(save: SaveData, backgroundId: String): SaveData? {
        if (backgroundId == BackgroundCatalog.CUSTOM_BACKGROUND) {
            if (save.customBackgroundPath.isNullOrBlank()) return null
            return save.copy(equippedBackground = backgroundId)
        }
        if (backgroundId !in save.ownedBackgrounds) return null
        if (BackgroundCatalog.byId(backgroundId) == null) return null
        return save.copy(equippedBackground = backgroundId)
    }

    fun setCustomBackground(save: SaveData, path: String): SaveData =
        save.copy(
            customBackgroundPath = path,
            equippedBackground = BackgroundCatalog.CUSTOM_BACKGROUND,
        )
}
