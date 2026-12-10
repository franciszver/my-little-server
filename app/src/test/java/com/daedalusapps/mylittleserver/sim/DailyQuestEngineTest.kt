package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.save.SaveData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyQuestEngineTest {

    private fun baseSave(seed: Long = 1234L, credits: Int = 100): SaveData = SaveData(
        seed = seed,
        rack = RackState.new("Rackie", GameMode.COZY, 1_000_000L).copy(credits = credits),
        lastWallMs = 1_000_000L,
        bootNonce = "test-nonce",
    )

    @Test
    fun `generates 3 distinct daily quests deterministically per seed and day`() {
        val day = 20_000L
        val a = DailyQuestEngine.ensureForDay(baseSave(), day)
        val b = DailyQuestEngine.ensureForDay(baseSave(), day)
        assertEquals(3, a.dailyQuests.quests.size)
        assertEquals(a.dailyQuests.quests, b.dailyQuests.quests)
        assertEquals(3, a.dailyQuests.quests.map { it.kind }.toSet().size)

        val nextDay = DailyQuestEngine.ensureForDay(a, day + 1)
        assertEquals(day + 1, nextDay.dailyQuests.dayEpoch)
        assertNotEquals(a.dailyQuests.quests.map { it.id }, nextDay.dailyQuests.quests.map { it.id })
    }

    @Test
    fun `tracks progress and awards credits once per quest plus bonus chest`() {
        val day = 20_000L
        var save = DailyQuestEngine.ensureForDay(baseSave(credits = 10), day)
        // Force 3 known quests for deterministic testing
        val quests = listOf(
            DailyQuest("q1", DailyQuestKind.BOOP, "Boop Rackie 2 times", target = 2, progress = 0, rewardCredits = 20, claimed = false),
            DailyQuest("q2", DailyQuestKind.COOLING, "Run Cooling", target = 1, progress = 0, rewardCredits = 25, claimed = false),
            DailyQuest("q3", DailyQuestKind.CARE_LOOP, "Complete 1 care loop", target = 1, progress = 0, rewardCredits = 30, claimed = false),
        )
        save = save.copy(dailyQuests = DailyQuestState(dayEpoch = day, quests = quests, bonusClaimed = false))

        save = DailyQuestEngine.recordAction(save, DailyQuestKind.BOOP, day)
        assertEquals(1, save.dailyQuests.quests[0].progress)
        save = DailyQuestEngine.recordAction(save, DailyQuestKind.BOOP, day)
        assertEquals(2, save.dailyQuests.quests[0].progress)

        save = DailyQuestEngine.recordAction(save, DailyQuestKind.COOLING, day)
        save = DailyQuestEngine.recordAction(save, DailyQuestKind.CARE_LOOP, day)

        // Claim q1 twice: only first claim awards credits
        save = DailyQuestEngine.claimQuest(save, "q1")
        assertEquals(30, save.rack.credits)
        save = DailyQuestEngine.claimQuest(save, "q1")
        assertEquals(30, save.rack.credits)

        save = DailyQuestEngine.claimQuest(save, "q2")
        save = DailyQuestEngine.claimQuest(save, "q3")
        assertEquals(85, save.rack.credits)

        // Bonus chest (+50 credits, +25 XP)
        assertFalse(save.dailyQuests.bonusClaimed)
        save = DailyQuestEngine.claimBonusChest(save)
        assertTrue(save.dailyQuests.bonusClaimed)
        assertEquals(135, save.rack.credits)
        assertEquals(25, save.rack.xp)

        // Second bonus claim is a no-op
        val afterSecondBonus = DailyQuestEngine.claimBonusChest(save)
        assertEquals(135, afterSecondBonus.rack.credits)
    }

    @Test
    fun `streak increments on consecutive days, uses freeze on 1-day gap, and resets on larger gap`() {
        var save = baseSave()
        save = DailyQuestEngine.recordCheckIn(save, dayEpoch = 100L)
        assertEquals(1, save.dailyStreakDays)

        // Same day check-in does not double increment
        save = DailyQuestEngine.recordCheckIn(save, dayEpoch = 100L)
        assertEquals(1, save.dailyStreakDays)

        // Consecutive day
        save = DailyQuestEngine.recordCheckIn(save, dayEpoch = 101L)
        assertEquals(2, save.dailyStreakDays)

        // 1-day gap (101 -> 103) with a freeze preserves & increments streak
        save = save.copy(streakFreezes = 1)
        save = DailyQuestEngine.recordCheckIn(save, dayEpoch = 103L)
        assertEquals(3, save.dailyStreakDays)
        assertEquals(0, save.streakFreezes)

        // 2-day gap without freeze resets streak to 1
        save = DailyQuestEngine.recordCheckIn(save, dayEpoch = 106L)
        assertEquals(1, save.dailyStreakDays)
    }

    @Test
    fun `howTo returns non-blank instructions for every quest kind`() {
        DailyQuestKind.entries.forEach { kind ->
            val hint = DailyQuestEngine.howTo(kind)
            assertTrue("Expected non-blank howTo for $kind", hint.isNotBlank())
        }
    }

    @Test
    fun `howTo and displayTitle use user server name instead of Rackie`() {
        val boopHint = DailyQuestEngine.howTo(DailyQuestKind.BOOP, "BentoBox")
        val healthyHint = DailyQuestEngine.howTo(DailyQuestKind.KEEP_HEALTHY, "BentoBox")
        val boopQuest = DailyQuest("q1", DailyQuestKind.BOOP, "Boop Rackie 3 times", 3, 0, 20, false)
        val title = DailyQuestEngine.displayTitle(boopQuest, "BentoBox")

        assertTrue(boopHint.contains("BentoBox") && !boopHint.contains("Rackie"))
        assertTrue(healthyHint.contains("BentoBox") && !healthyHint.contains("Rackie"))
        assertTrue(title.contains("BentoBox") && !title.contains("Rackie"))
    }
}
