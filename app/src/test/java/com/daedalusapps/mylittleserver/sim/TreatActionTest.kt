package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.save.SaveData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TreatActionTest {

    @Test
    fun `ram snack respects 30m cooldown, grants xp and boosts lowest meter`() {
        val meters = mapOf(
            MeterType.THERMAL to 80.0,
            MeterType.INTEGRITY to 60.0,
            MeterType.CAPACITY to 90.0,
            MeterType.STABILITY to 85.0,
        )
        val save = SaveData(
            seed = 1L,
            rack = RackState.new("Rackie", GameMode.COZY, 1_000_000L).copy(meters = meters, xp = 10),
            lastWallMs = 1_000_000L,
            bootNonce = "nonce",
        )

        val now = 2_000_000L
        val fed = TreatAction.feedRamSnack(save, now)!!
        assertEquals(15, fed.rack.xp)
        assertEquals(63.0, fed.rack.meters.getValue(MeterType.INTEGRITY), 0.001)
        assertEquals(now, fed.lastTreatWallMs)

        // Cooldown blocks immediate second treat
        assertNull(TreatAction.feedRamSnack(fed, now + 60_000L))

        // After 30 minutes, treat works again
        val fedAgain = TreatAction.feedRamSnack(fed, now + TreatAction.COOLDOWN_MS)!!
        assertEquals(20, fedAgain.rack.xp)
    }
}
