package com.daedalusapps.mylittleserver.game

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.save.SaveRepository
import com.daedalusapps.mylittleserver.save.ShopCatalog
import com.daedalusapps.mylittleserver.sim.ClockGuard
import com.daedalusapps.mylittleserver.sim.EventScheduler
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import com.daedalusapps.mylittleserver.sim.RackStatus
import com.daedalusapps.mylittleserver.sim.SimEngine
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import kotlin.random.Random

data class ClockReading(val wallMs: Long, val monotonicMs: Long)

class GameSession(
    private val repository: SaveRepository,
    private val engine: SimEngine = SimEngine(),
    private val zone: ZoneId = ZoneId.systemDefault(),
    private val now: () -> ClockReading,
) {

    fun hasSave(): Boolean = repository.load() != null

    fun provision(name: String, mode: GameMode): SaveData {
        val reading = now()
        val data = SaveData(
            seed = Random.nextLong(),
            rack = RackState.new(name = name, mode = mode, startWallMs = reading.wallMs),
            lastWallMs = reading.wallMs,
            lastMonotonicMs = reading.monotonicMs,
            bootNonce = UUID.randomUUID().toString(),
        )
        repository.save(data)
        return data
    }

    fun resume(): SaveData? {
        val data = repository.load() ?: return null
        val reading = now()
        val guard = ClockGuard(data.lastWallMs, data.lastMonotonicMs)
        val elapsed = guard.elapsedMs(reading.wallMs, reading.monotonicMs)
        var rack = engine.tick(data.rack, elapsed, reading.wallMs, zone, data.ownedParts)
        if (elapsed > 0L && !rack.vacationModeActive && rack.status != RackStatus.BRICKED) {
            val planned = EventScheduler.plan(data.seed, data.lastWallMs, reading.wallMs, rack.mode)
                .filter { it.wallMs > data.lastWallMs && it.wallMs <= reading.wallMs }
                .filter { event ->
                    if (rack.mode != GameMode.COZY) true
                    else {
                        val hour = Instant.ofEpochMilli(event.wallMs).atZone(zone).hour
                        hour in 7 until 23
                    }
                }
            for (event in planned) {
                val mitigated = event.copy(
                    magnitude = event.magnitude * ShopCatalog.eventMitigationFor(data.ownedParts, event.type),
                )
                rack = EventScheduler.applyEvent(rack, mitigated)
            }
        }
        val updated = data.copy(
            rack = rack,
            lastWallMs = reading.wallMs,
            lastMonotonicMs = reading.monotonicMs,
            bootNonce = UUID.randomUUID().toString(),
        )
        repository.save(updated)
        return updated
    }

    fun update(transform: (SaveData) -> SaveData): SaveData? {
        val data = repository.load() ?: return null
        val updated = transform(data)
        repository.save(updated)
        return updated
    }
}
