package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConsumableCatalogTest {

    private fun save(credits: Int = 100): SaveData = SaveData(
        seed = 1L,
        rack = RackState.new("BentoBox", GameMode.COZY, 1_000_000L).copy(
            credits = credits,
            meters = MeterType.entries.associateWith { 60.0 },
        ),
        lastWallMs = 1_000_000L,
        bootNonce = "nonce",
    )

    @Test
    fun `purchase increments inventory and feed decrements inventory and boosts meter`() {
        val item = ConsumableCatalog.byId("backup-snapshot")!!
        val bought = ConsumableEconomy.purchase(save(credits = 100), item)!!
        assertEquals(100 - item.costCredits, bought.rack.credits)
        assertEquals(1, bought.consumableInventory[item.id])

        val fed = ConsumableEconomy.feed(bought, item.id, nowWallMs = 2_000_000L)!!
        assertEquals(0, fed.consumableInventory[item.id])
        assertEquals(72.0, fed.rack.meters.getValue(MeterType.INTEGRITY), 0.001)
        assertEquals(10, fed.rack.xp)

        // Feeding with 0 inventory returns null
        assertNull(ConsumableEconomy.feed(fed, item.id, nowWallMs = 2_000_000L))
    }
}
