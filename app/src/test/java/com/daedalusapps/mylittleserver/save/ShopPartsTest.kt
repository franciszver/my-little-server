package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopPartsTest {

    private fun save(credits: Int = 100) = SaveData(
        seed = 1L,
        rack = RackState.new(name = "shop", mode = GameMode.COZY, startWallMs = 0L).copy(credits = credits),
        lastWallMs = 0L,
        bootNonce = "n",
    )

    @Test
    fun partPurchaseDebitsAppliesBoostAndRecordsOwnership() {
        val part = ShopCatalog.byId("dust-filter")!!
        val bought = Shop.purchasePart(save(credits = 100), part)
        assertNotNull(bought)
        assertEquals(70, bought!!.rack.credits)
        assertTrue(bought.ownedParts.contains("dust-filter"))
    }

    @Test
    fun partBoostLandsOnItsMeter() {
        val part = ShopCatalog.byId("surge-protector")!!
        val bought = Shop.purchasePart(save(), part)!!
        assertEquals(100.0, bought.rack.meters.getValue(MeterType.STABILITY), 0.001)
        val damaged = save().copy(
            rack = save().rack.copy(
                meters = save().rack.meters.toMutableMap().apply { put(MeterType.STABILITY, 40.0) },
            ),
        )
        val fixed = Shop.purchasePart(damaged, part)!!
        assertEquals(52.0, fixed.rack.meters.getValue(MeterType.STABILITY), 0.001)
    }

    @Test
    fun partCannotBeBoughtTwice() {
        val part = ShopCatalog.byId("dust-filter")!!
        val bought = Shop.purchasePart(save(credits = 200), part)!!
        assertNull(Shop.purchasePart(bought, part))
    }

    @Test
    fun insufficientCreditsRefusesPurchase() {
        assertNull(Shop.purchasePart(save(credits = 10), ShopCatalog.byId("extra-drive")!!))
    }

    @Test
    fun shopCatalogHasAtLeastFourParts() {
        assertTrue(ShopCatalog.PARTS.size >= 4)
        assertTrue(ShopCatalog.PARTS.all { it.costCredits > 0 })
    }

    @Test
    fun ownedPartsReduceDecayMultiplierAndMitigateEvents() {
        val thermalMult = ShopCatalog.decayMultiplierFor(listOf("dust-filter", "thermal-paste"), MeterType.THERMAL)
        assertTrue("Expected thermal multiplier < 0.8, got $thermalMult", thermalMult < 0.8)
        assertEquals(1.0, ShopCatalog.decayMultiplierFor(listOf("dust-filter"), MeterType.INTEGRITY), 0.001)

        val mitigation = ShopCatalog.eventMitigationFor(
            listOf("dust-filter"),
            com.daedalusapps.mylittleserver.sim.EventType.DUST_BUILDUP,
        )
        assertTrue("Expected event mitigation < 1.0, got $mitigation", mitigation < 1.0)
        assertEquals(
            1.0,
            ShopCatalog.eventMitigationFor(listOf("dust-filter"), com.daedalusapps.mylittleserver.sim.EventType.BROWNOUT),
            0.001,
        )
    }
}
