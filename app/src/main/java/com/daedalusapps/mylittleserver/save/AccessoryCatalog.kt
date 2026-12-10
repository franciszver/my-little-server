package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.Progression

enum class AccessorySlot {
    HEAD,
    FACE,
    DESK,
}

data class Accessory(
    val id: String,
    val name: String,
    val slot: AccessorySlot,
    val costCredits: Int,
)

object AccessoryCatalog {

    val ITEMS: List<Accessory> = listOf(
        Accessory("cozy-beanie", "Cozy Beanie", AccessorySlot.HEAD, 40),
        Accessory("cat-ears", "Cat Ears", AccessorySlot.HEAD, 65),
        Accessory("retro-headphones", "Retro Headphones", AccessorySlot.HEAD, 85),
        Accessory("tiny-crown", "Tiny Crown", AccessorySlot.HEAD, 150),
        Accessory("pixel-shades", "Pixel Shades", AccessorySlot.FACE, 55),
        Accessory("blush-stickers", "Blush Stickers", AccessorySlot.FACE, 35),
        Accessory("coffee-mug", "Coffee Mug", AccessorySlot.DESK, 45),
        Accessory("potted-succulent", "Potted Succulent", AccessorySlot.DESK, 60),
    )

    fun byId(id: String): Accessory? = ITEMS.firstOrNull { it.id == id }
}

object AccessoryEconomy {

    fun purchase(save: SaveData, accessory: Accessory): SaveData? {
        if (accessory.id in save.ownedAccessories) return null
        val rack = Progression.spendCredits(save.rack, accessory.costCredits) ?: return null
        return save.copy(
            rack = rack,
            ownedAccessories = save.ownedAccessories + accessory.id,
        )
    }

    fun equip(save: SaveData, accessoryId: String): SaveData? {
        if (accessoryId !in save.ownedAccessories) return null
        val item = AccessoryCatalog.byId(accessoryId) ?: return null
        return when (item.slot) {
            AccessorySlot.HEAD -> save.copy(equippedHeadAccessory = item.id)
            AccessorySlot.FACE -> save.copy(equippedFaceAccessory = item.id)
            AccessorySlot.DESK -> save.copy(equippedDeskAccessory = item.id)
        }
    }

    fun unequip(save: SaveData, slot: AccessorySlot): SaveData = when (slot) {
        AccessorySlot.HEAD -> save.copy(equippedHeadAccessory = null)
        AccessorySlot.FACE -> save.copy(equippedFaceAccessory = null)
        AccessorySlot.DESK -> save.copy(equippedDeskAccessory = null)
    }
}
