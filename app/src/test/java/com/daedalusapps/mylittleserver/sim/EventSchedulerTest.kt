package com.daedalusapps.mylittleserver.sim

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventSchedulerTest {

    private val dayStart = 1_767_225_600_000L // 2026-01-01T00:00:00Z

    @Test
    fun sameSeedAndWindowProducesIdenticalEvents() {
        val a = EventScheduler.plan(seed = 42L, startWallMs = dayStart, endWallMs = dayStart + 7L * 24 * 3600_000L, mode = GameMode.COZY)
        val b = EventScheduler.plan(seed = 42L, startWallMs = dayStart, endWallMs = dayStart + 7L * 24 * 3600_000L, mode = GameMode.COZY)
        assertEquals(a, b)
        assertTrue("seed 42 cozy week should schedule something", a.isNotEmpty())
    }

    @Test
    fun differentSeedProducesDifferentEvents() {
        val a = EventScheduler.plan(seed = 42L, startWallMs = dayStart, endWallMs = dayStart + 7L * 24 * 3600_000L, mode = GameMode.HARDCORE)
        val b = EventScheduler.plan(seed = 1337L, startWallMs = dayStart, endWallMs = dayStart + 7L * 24 * 3600_000L, mode = GameMode.HARDCORE)
        assertNotEquals(a, b)
    }

    @Test
    fun hardcoreSchedulesMoreEventsThanCozyForSameSeed() {
        val cozy = EventScheduler.plan(seed = 7L, startWallMs = dayStart, endWallMs = dayStart + 24L * 3600_000L, mode = GameMode.COZY)
        val hardcore = EventScheduler.plan(seed = 7L, startWallMs = dayStart, endWallMs = dayStart + 24L * 3600_000L, mode = GameMode.HARDCORE)
        assertTrue("hardcore=${hardcore.size} cozy=${cozy.size}", hardcore.size > cozy.size)
    }

    @Test
    fun eachEventLandsOnItsDeclaredMeter() {
        val cases = listOf(
            EventType.DUST_BUILDUP to MeterType.THERMAL,
            EventType.TRAFFIC_SPIKE to MeterType.CAPACITY,
            EventType.DDOS_WAVE to MeterType.INTEGRITY,
            EventType.BROWNOUT to MeterType.STABILITY,
        )
        for ((type, meter) in cases) {
            val event = GameEvent(type = type, wallMs = dayStart, magnitude = 10.0)
            val state = RackState.new(name = "evt", mode = GameMode.COZY, startWallMs = dayStart)
            val after = EventScheduler.applyEvent(state, event)
            assertTrue("$type must lower $meter", after.meters[meter]!! < state.meters[meter]!!)
            val others = MeterType.entries.filter { it != meter }
            for (other in others) {
                assertEquals("$type must not touch $other", state.meters[other]!!, after.meters[other]!!, 0.001)
            }
        }
    }

    @Test
    fun appliedEventIsQueuedAsPendingAction() {
        val event = GameEvent(type = EventType.DDOS_WAVE, wallMs = dayStart, magnitude = 12.0)
        val state = RackState.new(name = "evt", mode = GameMode.COZY, startWallMs = dayStart)
        val after = EventScheduler.applyEvent(state, event)
        assertEquals(listOf(event), after.pendingEvents)
    }

    @Test
    fun resolvingPendingEventRemovesItAndGrantsBonusCredit() {
        val event = GameEvent(type = EventType.BROWNOUT, wallMs = dayStart, magnitude = 12.0)
        val state = RackState.new(name = "evt", mode = GameMode.COZY, startWallMs = dayStart)
        val applied = EventScheduler.applyEvent(state, event)
        val resolved = EventScheduler.resolveEvent(applied, event)
        assertEquals(emptyList<GameEvent>(), resolved.pendingEvents)
        assertTrue(resolved.credits > applied.credits)
    }

    @Test
    fun meterEffectsClampAtZero() {
        val state = RackState.new(name = "evt", mode = GameMode.COZY, startWallMs = dayStart)
            .copy(meters = mapOf(
                MeterType.THERMAL to 3.0,
                MeterType.INTEGRITY to 100.0,
                MeterType.CAPACITY to 100.0,
                MeterType.STABILITY to 100.0,
            ))
        val event = GameEvent(type = EventType.DUST_BUILDUP, wallMs = dayStart, magnitude = 50.0)
        val after = EventScheduler.applyEvent(state, event)
        assertEquals(0.0, after.meters[MeterType.THERMAL]!!, 0.001)
    }
    @Test
    fun pendingEventsAreCappedKeepingTheMostRecent() {
        var state = RackState.new(name = "evt", mode = GameMode.COZY, startWallMs = dayStart)
        for (i in 0 until 20) {
            val event = GameEvent(type = EventType.DUST_BUILDUP, wallMs = dayStart + i * 1000L, magnitude = 1.0)
            state = EventScheduler.applyEvent(state, event)
        }
        assertEquals(12, state.pendingEvents.size)
        assertEquals(dayStart + 19_000L, state.pendingEvents.last().wallMs)
        assertEquals(dayStart + 8_000L, state.pendingEvents.first().wallMs)
    }
}
