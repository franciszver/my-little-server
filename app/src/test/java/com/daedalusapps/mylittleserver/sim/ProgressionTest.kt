package com.daedalusapps.mylittleserver.sim

import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionTest {

    private val utc: ZoneId = ZoneId.of("UTC")

    private fun rack(mode: GameMode = GameMode.COZY) = RackState.new(name = "prog", mode = mode, startWallMs = 0L)

    @Test
    fun healthyRackAccruesXpAndCreditsOverTime() {
        val engine = SimEngine()
        val state = engine.tick(rack(), elapsedMs = 10L * 3600_000L, nowWallMs = 10L * 3600_000L, zone = utc)
        assertTrue("xp=${state.xp}", state.xp > 0)
        assertTrue("credits=${state.credits}", state.credits > 0)
    }

    @Test
    fun throttledRackAccruesAtQuarterRate() {
        val engine = SimEngine()
        val healthy10h = engine.tick(rack(), elapsedMs = 10L * 3600_000L, nowWallMs = 10L * 3600_000L, zone = utc)

        val throttled = rack().copy(
            status = RackStatus.THROTTLED,
            meters = rack().meters.mapValues { 30.0 },
        )
        val gained = engine.tick(throttled, elapsedMs = 10L * 3600_000L, nowWallMs = 10L * 3600_000L, zone = utc)
        val healthySameWindow = engine.tick(
            rack().copy(meters = rack().meters.mapValues { 30.0 }),
            elapsedMs = 10L * 3600_000L,
            nowWallMs = 10L * 3600_000L,
            zone = utc,
        )
        assertEquals((healthySameWindow.xp * 0.25), (gained.xp - throttled.xp).toDouble(), 1.0)
        assertTrue(healthy10h.xp > 0)
    }

    @Test
    fun brickedRackAccruesNothing() {
        val state = rack(GameMode.HARDCORE).copy(status = RackStatus.BRICKED)
        val engine = SimEngine()
        val after = engine.tick(state, elapsedMs = 24L * 3600_000L, nowWallMs = 24L * 3600_000L, zone = utc)
        assertEquals(0, after.xp)
        assertEquals(0, after.credits)
    }

    @Test
    fun stageThresholdsAdvanceWithXp() {
        assertEquals(1, Progression.stageFor(xp = 0))
        assertEquals(1, Progression.stageFor(xp = 99))
        assertEquals(2, Progression.stageFor(xp = 100))
        assertEquals(3, Progression.stageFor(xp = 400))
        assertEquals(4, Progression.stageFor(xp = 1200))
    }

    @Test
    fun stageFourBranchesByDominantCareAxis() {
        val cooling = rack().copy(carePoints = mapOf(CareLoop.COOLING to 50, CareLoop.SECURITY to 5))
        val security = rack().copy(carePoints = mapOf(CareLoop.COOLING to 5, CareLoop.SECURITY to 50))
        val balanced = rack().copy(carePoints = mapOf(CareLoop.COOLING to 20, CareLoop.SECURITY to 20))

        assertEquals(RackBranch.AI_GPU_CLUSTER, Progression.branchFor(cooling))
        assertEquals(RackBranch.FORTRESS_MAINFRAME, Progression.branchFor(security))
        assertEquals(RackBranch.RETRO_BLADE, Progression.branchFor(balanced))
    }

    @Test
    fun recordCareAccumulatesCarePoints() {
        val state = Progression.recordCare(rack(), CareLoop.COOLING, amount = 3)
            .let { Progression.recordCare(it, CareLoop.COOLING, amount = 2) }
            .let { Progression.recordCare(it, CareLoop.SECURITY, amount = 4) }
        assertEquals(5, state.carePoints[CareLoop.COOLING])
        assertEquals(4, state.carePoints[CareLoop.SECURITY])
    }

    @Test
    fun evolvingToStageFourPicksAndStoresBranch() {
        val engine = SimEngine()
        var state = rack().copy(xp = 1190, carePoints = mapOf(CareLoop.SECURITY to 40, CareLoop.COOLING to 2))
        for (i in 1..2) {
            state = engine.tick(state, elapsedMs = 10L * 3600_000L, nowWallMs = i * 10L * 3600_000L, zone = utc)
        }
        assertEquals(4, state.stage)
        assertEquals(RackBranch.FORTRESS_MAINFRAME, state.branch)
    }

    @Test
    fun spendCreditsDebitsOnceAndRefusesInsufficient() {
        val state = rack().copy(credits = 30)
        val spent = Progression.spendCredits(state, 20)
        assertNotNull(spent)
        assertEquals(10, spent!!.credits)
        assertNull(Progression.spendCredits(spent, 20))
    }
    @Test
    fun negativeAmountsAreRefused() {
        assertNull(Progression.spendCredits(rack().copy(credits = 10), -5))
        val state = Progression.recordCare(rack(), CareLoop.COOLING, amount = -3)
        assertEquals(0, state.carePoints[CareLoop.COOLING] ?: 0)
    }

    @Test
    fun fractionalXpAndCreditsAccumulateAcrossShortTicks() {
        val engine = SimEngine()
        var state = rack()
        // 10 ticks of 6 minutes each = 1 hour total
        val sixMinMs = 6L * 60_000L
        for (i in 1..10) {
            state = engine.tick(state, elapsedMs = sixMinMs, nowWallMs = i * sixMinMs, zone = utc)
        }
        assertTrue("Expected XP >= 8 after 10x6m ticks, got ${state.xp}", state.xp >= 8)
        assertTrue("Expected credits >= 1 after 10x6m ticks, got ${state.credits}", state.credits >= 1)
    }

    @Test
    fun stageFourBranchesHaveDistinctPerks() {
        assertTrue(Progression.branchDecayMultiplier(RackBranch.AI_GPU_CLUSTER, MeterType.THERMAL) < 1.0)
        assertTrue(Progression.branchDecayMultiplier(RackBranch.FORTRESS_MAINFRAME, MeterType.INTEGRITY) < 1.0)
        assertTrue(Progression.branchDecayMultiplier(RackBranch.RETRO_BLADE, MeterType.STABILITY) < 1.0)
        assertTrue(Progression.branchXpBonus(RackBranch.AI_GPU_CLUSTER) > 1.0)
        assertTrue(Progression.branchXpBonus(RackBranch.RETRO_BLADE) > 1.0)
    }

    @Test
    fun badgesEvaluateFromRackStateAndOwnedParts() {
        val evolved = rack().copy(
            stage = 4,
            branch = RackBranch.AI_GPU_CLUSTER,
            uptimeSeconds = 25L * 3600L,
            totalCareSessions = 1,
        )
        val badges = Progression.evaluateBadges(evolved, listOf("dust-filter", "thermal-paste", "surge-protector", "extra-drive", "chassis-panel"))
        assertTrue(badges.contains(Badge.FIRST_BOOT.id))
        assertTrue(badges.contains(Badge.UPTIME_24H.id))
        assertTrue(badges.contains(Badge.STAGE_4_EVOLVED.id))
        assertTrue(badges.contains(Badge.FULL_RIG.id))
    }
}
