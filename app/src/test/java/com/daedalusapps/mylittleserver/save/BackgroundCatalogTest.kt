package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackgroundCatalogTest {

    private fun save(credits: Int = 200): SaveData = SaveData(
        seed = 1L,
        rack = RackState.new("BentoBox", GameMode.COZY, 1_000_000L).copy(credits = credits),
        lastWallMs = 1_000_000L,
        bootNonce = "nonce",
    )

    @Test
    fun `purchase debits credits once and rejects insufficient credits or duplicate`() {
        val bg = BackgroundCatalog.byId("neon-datacenter")!!
        val bought = BackgroundEconomy.purchase(save(credits = 100), bg)!!
        assertEquals(100 - bg.costCredits, bought.rack.credits)
        assertEquals(listOf(BackgroundCatalog.DEFAULT_BACKGROUND, "neon-datacenter"), bought.ownedBackgrounds)

        assertNull(BackgroundEconomy.purchase(bought, bg))
        assertNull(BackgroundEconomy.purchase(save(credits = 10), bg))
    }

    @Test
    fun `equip sets owned background and rejects unowned`() {
        val bg = BackgroundCatalog.byId("rainy-window")!!
        assertNull(BackgroundEconomy.equip(save(), bg.id))

        val bought = BackgroundEconomy.purchase(save(150), bg)!!
        val equipped = BackgroundEconomy.equip(bought, bg.id)!!
        assertEquals(bg.id, equipped.equippedBackground)
    }

    @Test
    fun `custom background requires path to equip and setCustomBackground equips it`() {
        val base = save()
        assertNull(BackgroundEconomy.equip(base, BackgroundCatalog.CUSTOM_BACKGROUND))

        val withPhoto = BackgroundEconomy.setCustomBackground(base, "/data/user/0/app/files/custom_background.jpg")
        assertEquals("/data/user/0/app/files/custom_background.jpg", withPhoto.customBackgroundPath)
        assertEquals(BackgroundCatalog.CUSTOM_BACKGROUND, withPhoto.equippedBackground)

        val switchedAway = BackgroundEconomy.equip(withPhoto, BackgroundCatalog.DEFAULT_BACKGROUND)!!
        assertEquals(BackgroundCatalog.DEFAULT_BACKGROUND, switchedAway.equippedBackground)

        val reEquipped = BackgroundEconomy.equip(switchedAway, BackgroundCatalog.CUSTOM_BACKGROUND)!!
        assertEquals(BackgroundCatalog.CUSTOM_BACKGROUND, reEquipped.equippedBackground)
    }
}
