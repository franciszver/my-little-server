package com.daedalusapps.mylittleserver.social

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Test

class GitHubActivityTest {

    @Test
    fun `sanitizeUsername strips invalid chars and caps at 39`() {
        assertEquals("daedalus-dev", GitHubActivityEngine.sanitizeUsername("  daedalus-dev!@# "))
        assertEquals(39, GitHubActivityEngine.sanitizeUsername("a".repeat(60)).length)
    }

    @Test
    fun `parseEventDays extracts unique UTC day epochs from public events json`() {
        val sampleJson = """
            [
              {"type":"PushEvent","created_at":"2026-12-10T10:15:00Z"},
              {"type":"WatchEvent","created_at":"2026-12-10T11:00:00Z"},
              {"type":"PullRequestEvent","created_at":"2026-12-09T23:59:59Z"}
            ]
        """.trimIndent()
        val days = GitHubActivityEngine.parseEventDays(sampleJson)
        assertEquals(2, days.size)
    }

    @Test
    fun `applySync awards bonus once per active day and updates github and daily streaks`() {
        val save = SaveData(
            seed = 1L,
            rack = RackState.new("BentoBox", GameMode.COZY, 1_000_000L).copy(credits = 50, xp = 0),
            lastWallMs = 1_000_000L,
            bootNonce = "nonce",
            githubUsername = "daedalus",
        )
        val today = 20_800L
        val synced = GitHubActivityEngine.applySync(save, setOf(today, today - 1L), today)
        assertEquals(80, synced.rack.credits)
        assertEquals(15, synced.rack.xp)
        assertEquals(2, synced.githubStreakDays)
        assertEquals(1, synced.dailyStreakDays)

        // Repeat sync same day is idempotent for bonus
        val repeat = GitHubActivityEngine.applySync(synced, setOf(today, today - 1L), today)
        assertEquals(80, repeat.rack.credits)
    }
}
