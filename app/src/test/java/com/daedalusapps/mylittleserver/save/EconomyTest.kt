package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyTest {

    private fun save(credits: Int = 100) = SaveData(
        seed = 1L,
        rack = RackState.new(name = "econ", mode = GameMode.COZY, startWallMs = 0L).copy(credits = credits),
        lastWallMs = 0L,
        bootNonce = "n",
    )

    @Test
    fun defaultSkinIsOwnedAndEquippedForFree() {
        val fresh = save()
        assertTrue(fresh.ownedSkins.contains(SkinCatalog.DEFAULT_SKIN))
        assertEquals(SkinCatalog.DEFAULT_SKIN, fresh.equippedSkin)
    }

    @Test
    fun purchaseDebitsCreditsOnceAndRefusesDoublePurchase() {
        val repo = SkinCatalog.byId("chrome-tower")!!
        val bought = Economy.purchase(save(credits = 60), repo)
        assertNotNull(bought)
        assertEquals(10, bought!!.rack.credits)
        assertTrue(bought.ownedSkins.contains("chrome-tower"))
        assertNull(Economy.purchase(bought, repo))
    }

    @Test
    fun purchaseRefusesInsufficientCredits() {
        assertNull(Economy.purchase(save(credits = 5), SkinCatalog.byId("chrome-tower")!!))
    }

    @Test
    fun equipOnlyWorksForOwnedSkins() {
        val equipped = Economy.equip(save(), "chrome-tower")
        assertNull(equipped)
        val bought = Economy.purchase(save(), SkinCatalog.byId("chrome-tower")!!)!!
        val nowEquipped = Economy.equip(bought, "chrome-tower")
        assertNotNull(nowEquipped)
        assertEquals("chrome-tower", nowEquipped!!.equippedSkin)
    }

    @Test
    fun rootAccessStaysLockedUntilCorrectCode() {
        val locked = save()
        assertFalse(Economy.multiRackAllowed(locked))
        assertFalse(Economy.pixelEditorAllowed(locked))

        val wrong = Economy.unlockRootAccess(locked, code = "not-the-code")
        assertEquals(locked, wrong)

        val unlocked = Economy.unlockRootAccess(locked, code = Economy.ROOT_ACCESS_CODE)
        assertTrue(unlocked.rootAccessUnlocked)
        assertTrue(Economy.multiRackAllowed(unlocked))
        assertTrue(Economy.pixelEditorAllowed(unlocked))
    }
}
