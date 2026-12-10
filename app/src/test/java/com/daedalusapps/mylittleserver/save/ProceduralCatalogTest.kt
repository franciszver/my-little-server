package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProceduralCatalogTest {

    @Test
    fun `template space has at least 2000 combinations and dailyFeatured rotates`() {
        assertTrue(ProceduralShopEngine.totalCombinations() >= 2000)

        val day1 = ProceduralShopEngine.dailyFeatured(seed = 42L, dayEpoch = 100L)
        val day1Again = ProceduralShopEngine.dailyFeatured(seed = 42L, dayEpoch = 100L)
        val day2 = ProceduralShopEngine.dailyFeatured(seed = 42L, dayEpoch = 101L)

        assertEquals(6, day1.size)
        assertEquals(day1, day1Again)
        assertNotEquals(day1.map { it.id }, day2.map { it.id })
    }

    @Test
    fun `purchase debits credits once and adds to ownedProceduralItems`() {
        val item = ProceduralShopEngine.dailyFeatured(seed = 42L, dayEpoch = 100L).first()
        val save = SaveData(
            seed = 42L,
            rack = RackState.new("BentoBox", GameMode.COZY, 1_000_000L).copy(credits = 500),
            lastWallMs = 1_000_000L,
            bootNonce = "nonce",
        )
        val bought = ProceduralShopEngine.purchase(save, item)!!
        assertEquals(500 - item.costCredits, bought.rack.credits)
        assertEquals(1, bought.ownedProceduralItems.size)
        assertNull(ProceduralShopEngine.purchase(bought, item))
    }
}
