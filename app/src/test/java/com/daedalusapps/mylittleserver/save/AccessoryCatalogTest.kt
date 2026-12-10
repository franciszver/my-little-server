package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccessoryCatalogTest {

    private fun save(credits: Int = 200): SaveData = SaveData(
        seed = 1L,
        rack = RackState.new("Rackie", GameMode.COZY, 1_000_000L).copy(credits = credits),
        lastWallMs = 1_000_000L,
        bootNonce = "nonce",
    )

    @Test
    fun `purchase debits credits once and rejects insufficient credits or duplicate`() {
        val beanie = AccessoryCatalog.byId("cozy-beanie")!!
        val bought = AccessoryEconomy.purchase(save(credits = 100), beanie)!!
        assertEquals(100 - beanie.costCredits, bought.rack.credits)
        assertEquals(listOf("cozy-beanie"), bought.ownedAccessories)

        // Duplicate purchase rejected
        assertNull(AccessoryEconomy.purchase(bought, beanie))

        // Insufficient credits rejected
        assertNull(AccessoryEconomy.purchase(save(credits = 5), beanie))
    }

    @Test
    fun `equip replaces matching slot only and rejects unowned`() {
        val beanie = AccessoryCatalog.byId("cozy-beanie")!!
        val shades = AccessoryCatalog.byId("pixel-shades")!!

        // Unowned rejected
        assertNull(AccessoryEconomy.equip(save(), beanie.id))

        var s = AccessoryEconomy.purchase(save(300), beanie)!!
        s = AccessoryEconomy.purchase(s, shades)!!
        s = AccessoryEconomy.equip(s, beanie.id)!!
        s = AccessoryEconomy.equip(s, shades.id)!!

        assertEquals(beanie.id, s.equippedHeadAccessory)
        assertEquals(shades.id, s.equippedFaceAccessory)
        assertNull(s.equippedDeskAccessory)

        // Unequip head leaves face intact
        s = AccessoryEconomy.unequip(s, AccessorySlot.HEAD)
        assertNull(s.equippedHeadAccessory)
        assertEquals(shades.id, s.equippedFaceAccessory)
    }
}
