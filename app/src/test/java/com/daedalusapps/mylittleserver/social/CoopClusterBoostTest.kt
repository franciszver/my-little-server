package com.daedalusapps.mylittleserver.social

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CoopClusterBoostTest {

    @Test
    fun `applyFriendPing boosts thermal and stability, adds sticky note, and enforces 1h cooldown`() {
        val meters = MeterType.entries.associateWith { 70.0 }
        val save = SaveData(
            seed = 1L,
            rack = RackState.new("FireServe", GameMode.COZY, 1_000_000L).copy(meters = meters),
            lastWallMs = 1_000_000L,
            bootNonce = "nonce",
        )
        val now = 10_000_000L
        val boosted = CoopClusterBoost.applyFriendPing(save, "PixelPal", "Stay cool!", now)
        assertNotNull(boosted)
        boosted!!
        assertEquals(80.0, boosted.rack.meters.getValue(MeterType.THERMAL), 0.001)
        assertEquals(80.0, boosted.rack.meters.getValue(MeterType.STABILITY), 0.001)
        assertEquals(1, boosted.stickyNotes.size)
        assertEquals("PixelPal", boosted.stickyNotes[0].fromName)

        // Cooldown blocks immediate repeat from same friend
        assertNull(CoopClusterBoost.applyFriendPing(boosted, "PixelPal", "Again!", now + 60_000L))
    }
}
