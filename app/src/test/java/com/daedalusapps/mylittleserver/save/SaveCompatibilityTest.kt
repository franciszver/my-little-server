package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.GameMode
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SaveCompatibilityTest {

    @Test
    fun `deserializes v1_0_0 rack json with missing new fields`() {
        val v100Json = """
            {
              "version": 1,
              "seed": 42,
              "rack": {
                "rackId": "legacy-id-1",
                "name": "LegacyRack",
                "mode": "COZY",
                "meters": {"THERMAL": 82.0, "INTEGRITY": 90.0, "CAPACITY": 75.0, "STABILITY": 88.0},
                "xp": 120,
                "credits": 55,
                "uptimeSeconds": 86400,
                "stage": 2,
                "status": "HEALTHY",
                "lastTickWallMs": 1700000000000
              },
              "lastWallMs": 1700000000000,
              "bootNonce": "nonce-100"
            }
        """.trimIndent()

        val temp = File.createTempFile("save-v100", ".json")
        try {
            temp.writeText(v100Json)
            val loaded = SaveRepository(temp).load()
            assertNotNull(loaded)
            loaded!!
            assertEquals("LegacyRack", loaded.rack.name)
            assertEquals(GameMode.COZY, loaded.rack.mode)
            assertEquals(55, loaded.rack.credits)
            assertEquals(0, loaded.dailyStreakDays)
            assertEquals(0, loaded.streakFreezes)
            assertEquals(0, loaded.dailyQuests.quests.size)
        } finally {
            temp.delete()
        }
    }

    @Test
    fun `deserializes v1_1_0 rack json with unknown future-proof fields`() {
        val v110Json = """
            {
              "version": 1,
              "seed": 99,
              "rack": {
                "rackId": "server-id-2",
                "name": "ServerOne",
                "mode": "HARDCORE",
                "meters": {"THERMAL": 70.0, "INTEGRITY": 80.0, "CAPACITY": 85.0, "STABILITY": 95.0},
                "xp": 300,
                "credits": 140,
                "uptimeSeconds": 172800,
                "stage": 3,
                "status": "HEALTHY",
                "lastTickWallMs": 1700000000000,
                "totalCareSessions": 6
              },
              "lastWallMs": 1700000000000,
              "bootNonce": "nonce-110",
              "ownedSkins": ["beige-box", "chrome-tower"],
              "equippedSkin": "chrome-tower",
              "ownedParts": ["dust-filter"],
              "legacyRemovedField": "ignored-safely"
            }
        """.trimIndent()

        val temp = File.createTempFile("save-v110", ".json")
        try {
            temp.writeText(v110Json)
            val loaded = SaveRepository(temp).load()
            assertNotNull(loaded)
            loaded!!
            assertEquals("ServerOne", loaded.rack.name)
            assertEquals("chrome-tower", loaded.equippedSkin)
            assertEquals(listOf("dust-filter"), loaded.ownedParts)
            assertEquals(6, loaded.rack.totalCareSessions)
            assertEquals(0, loaded.dailyStreakDays)
        } finally {
            temp.delete()
        }
    }

    @Test
    fun `deserializes v1_2_0 rack json with daily quests and streak`() {
        val v120Json = """
            {
              "version": 1,
              "seed": 120,
              "rack": {
                "rackId": "server-id-120",
                "name": "QuestRack",
                "mode": "COZY",
                "meters": {"THERMAL": 85.0, "INTEGRITY": 85.0, "CAPACITY": 85.0, "STABILITY": 85.0},
                "xp": 50,
                "credits": 90,
                "uptimeSeconds": 3600,
                "stage": 1,
                "status": "HEALTHY",
                "lastTickWallMs": 1700000000000
              },
              "lastWallMs": 1700000000000,
              "bootNonce": "nonce-120",
              "dailyStreakDays": 4,
              "streakFreezes": 1
            }
        """.trimIndent()

        val temp = File.createTempFile("save-v120", ".json")
        try {
            temp.writeText(v120Json)
            val loaded = SaveRepository(temp).load()
            assertNotNull(loaded)
            loaded!!
            assertEquals(4, loaded.dailyStreakDays)
            assertEquals(1, loaded.streakFreezes)
            assertEquals(false, loaded.tutorialCompleted)
        } finally {
            temp.delete()
        }
    }
}
