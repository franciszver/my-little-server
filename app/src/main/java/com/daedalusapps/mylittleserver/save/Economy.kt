package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.Progression

object Economy {

    const val ROOT_ACCESS_CODE = "ROOT-ACCESS"

    fun purchase(save: SaveData, skin: Skin): SaveData? {
        if (save.ownedSkins.contains(skin.id)) return null
        val rack = Progression.spendCredits(save.rack, skin.costCredits) ?: return null
        return save.copy(rack = rack, ownedSkins = save.ownedSkins + skin.id)
    }

    fun equip(save: SaveData, skinId: String): SaveData? {
        if (!save.ownedSkins.contains(skinId)) return null
        if (SkinCatalog.byId(skinId) == null) return null
        return save.copy(equippedSkin = skinId)
    }

    fun unlockRootAccess(save: SaveData, code: String): SaveData {
        if (code != ROOT_ACCESS_CODE) return save
        return save.copy(rootAccessUnlocked = true)
    }

    fun multiRackAllowed(save: SaveData): Boolean = save.rootAccessUnlocked

    fun pixelEditorAllowed(save: SaveData): Boolean = save.rootAccessUnlocked
}
