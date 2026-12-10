package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SaveBackupTest {

    @Test
    fun `exportJson and importJson round-trip cleanly and reject invalid json`() {
        val save = SaveData(
            seed = 77L,
            rack = RackState.new("FireServe", GameMode.COZY, 1_000_000L).copy(credits = 250, stage = 3),
            lastWallMs = 1_000_000L,
            bootNonce = "nonce-backup",
            dailyStreakDays = 7,
        )
        val exported = SaveBackup.exportJson(save)
        val imported = SaveBackup.importJson(exported)
        assertNotNull(imported)
        imported!!
        assertEquals("FireServe", imported.rack.name)
        assertEquals(250, imported.rack.credits)
        assertEquals(7, imported.dailyStreakDays)

        assertNull(SaveBackup.importJson("{not valid json"))
        assertNull(SaveBackup.importJson("""{"version": 999}"""))
    }
}
