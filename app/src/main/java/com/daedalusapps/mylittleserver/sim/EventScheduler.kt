package com.daedalusapps.mylittleserver.sim

import kotlin.random.Random

object EventScheduler {

    private const val HOUR_MS = 3_600_000L
    private const val COZY_HOUR_PROBABILITY = 0.15
    private const val HARDCORE_HOUR_PROBABILITY = 0.35
    private const val COZY_MIN_MAGNITUDE = 5.0
    private const val COZY_MAX_MAGNITUDE = 15.0
    private const val HARDCORE_MIN_MAGNITUDE = 10.0
    private const val HARDCORE_MAX_MAGNITUDE = 25.0
    private const val RESOLVE_BONUS_CREDITS = 2
    private const val MAX_PENDING_EVENTS = 12
    private const val GOLDEN_RATIO_MIX = -0x61c8864680b583ebL

    private val meterFor = mapOf(
        EventType.DUST_BUILDUP to MeterType.THERMAL,
        EventType.TRAFFIC_SPIKE to MeterType.CAPACITY,
        EventType.DDOS_WAVE to MeterType.INTEGRITY,
        EventType.BROWNOUT to MeterType.STABILITY,
    )

    fun plan(seed: Long, startWallMs: Long, endWallMs: Long, mode: GameMode): List<GameEvent> {
        val probability = if (mode == GameMode.COZY) COZY_HOUR_PROBABILITY else HARDCORE_HOUR_PROBABILITY
        val minMagnitude = if (mode == GameMode.COZY) COZY_MIN_MAGNITUDE else HARDCORE_MIN_MAGNITUDE
        val maxMagnitude = if (mode == GameMode.COZY) COZY_MAX_MAGNITUDE else HARDCORE_MAX_MAGNITUDE

        val events = mutableListOf<GameEvent>()
        var absoluteHour = Math.floorDiv(startWallMs, HOUR_MS)
        while (absoluteHour * HOUR_MS < endWallMs) {
            val rng = Random(seed xor (absoluteHour * GOLDEN_RATIO_MIX))
            if (rng.nextDouble() < probability) {
                val type = EventType.entries[rng.nextInt(EventType.entries.size)]
                val magnitude = minMagnitude + rng.nextDouble() * (maxMagnitude - minMagnitude)
                val offsetMs = rng.nextInt((HOUR_MS / 1000L).toInt()) * 1000L
                events += GameEvent(type = type, wallMs = absoluteHour * HOUR_MS + offsetMs, magnitude = magnitude)
            }
            absoluteHour++
        }
        return events
    }

    fun applyEvent(state: RackState, event: GameEvent): RackState {
        val meter = meterFor.getValue(event.type)
        val updated = state.meters.toMutableMap()
        updated[meter] = (updated.getValue(meter) - event.magnitude).coerceAtLeast(0.0)
        val pending = (state.pendingEvents + event).takeLast(MAX_PENDING_EVENTS)
        return state.copy(meters = updated, pendingEvents = pending)
    }

    fun resolveEvent(state: RackState, event: GameEvent): RackState {
        return state.copy(
            pendingEvents = state.pendingEvents.filterNot { it == event },
            credits = state.credits + RESOLVE_BONUS_CREDITS,
        )
    }
}
