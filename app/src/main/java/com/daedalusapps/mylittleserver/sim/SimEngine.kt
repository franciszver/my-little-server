package com.daedalusapps.mylittleserver.sim

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.max
import kotlin.math.min

class SimEngine {

    fun tick(state: RackState, elapsedMs: Long): RackState {
        if (elapsedMs <= 0L) return state
        return decay(state, elapsedMs).copy(
            uptimeSeconds = state.uptimeSeconds + elapsedMs / 1000L,
        )
    }

    fun tick(
        state: RackState,
        elapsedMs: Long,
        nowWallMs: Long,
        zone: ZoneId,
        ownedParts: List<String> = emptyList(),
    ): RackState {
        if (elapsedMs <= 0L || state.status == RackStatus.BRICKED) return state

        val startWallMs = nowWallMs - elapsedMs
        val decayableMs = when {
            state.vacationModeActive -> 0L
            state.mode == GameMode.COZY -> decayableMillis(startWallMs, nowWallMs, zone)
            else -> elapsedMs
        }

        var next = if (decayableMs > 0) decay(state, decayableMs, ownedParts) else state

        next = advanceStatus(next, startWallMs, nowWallMs, state.meters.values.min())
        next = next.copy(lastTickWallMs = nowWallMs)

        val countsUptime = next.status == RackStatus.HEALTHY || next.status == RackStatus.THROTTLED
        if (countsUptime) {
            val newUptime = next.uptimeSeconds + elapsedMs / 1000L
            next = next.copy(
                uptimeSeconds = newUptime,
                bestUptimeSeconds = max(next.bestUptimeSeconds, newUptime),
            )
        }

        next = Progression.accrue(next, elapsedMs, xpMultiplier(next))
        next = Progression.checkEvolution(next)
        next = next.copy(unlockedBadges = Progression.evaluateBadges(next, ownedParts))
        return next
    }

    fun coldReboot(state: RackState, nowWallMs: Long): RackState {
        if (state.status != RackStatus.BSOD) return state
        val revived = state.meters.mapValues { (_, value) -> max(REBOOT_RESTORE, value) }
        return state.copy(
            meters = revived,
            status = RackStatus.HEALTHY,
            bsodSinceWallMs = null,
            lastTickWallMs = nowWallMs,
        )
    }

    fun xpMultiplier(state: RackState): Double {
        val base = when (state.status) {
            RackStatus.HEALTHY -> 1.0
            RackStatus.THROTTLED -> 0.25
            RackStatus.BSOD, RackStatus.BRICKED -> 0.0
        }
        return base * Progression.branchXpBonus(state.branch)
    }

    fun temperatureCelsius(state: RackState): Double {
        val health = state.meters[MeterType.THERMAL] ?: 100.0
        return NOMINAL_C + (100.0 - health) * CELSIUS_PER_HEALTH_POINT
    }

    private fun decay(state: RackState, elapsedMs: Long, ownedParts: List<String> = emptyList()): RackState {
        val hours = elapsedMs / 3_600_000.0
        val rate = ModeProfile.profileFor(state.mode).decayPerHour
        val decayed = state.meters.mapValues { (meter, value) ->
            val partMult = com.daedalusapps.mylittleserver.save.ShopCatalog.decayMultiplierFor(ownedParts, meter)
            val branchMult = Progression.branchDecayMultiplier(state.branch, meter)
            max(0.0, value - rate * partMult * branchMult * hours)
        }
        return state.copy(meters = decayed)
    }

    private fun advanceStatus(state: RackState, startWallMs: Long, nowWallMs: Long, lowestBefore: Double): RackState {
        val profile = ModeProfile.profileFor(state.mode)
        val lowest = state.meters.values.min()
        return when (state.mode) {
            GameMode.COZY -> when {
                state.status == RackStatus.THROTTLED && state.meters.values.all { it >= profile.warningThreshold } ->
                    state.copy(status = RackStatus.HEALTHY)
                state.status == RackStatus.HEALTHY && lowest < profile.criticalThreshold ->
                    state.copy(status = RackStatus.THROTTLED)
                else -> state
            }
            GameMode.HARDCORE -> {
                val bsodSince = when (state.status) {
                    RackStatus.BSOD -> state.bsodSinceWallMs
                    else -> estimatedCriticalCrossingMs(profile, lowestBefore, startWallMs, nowWallMs)
                }
                when {
                    state.status == RackStatus.HEALTHY && lowest < profile.criticalThreshold &&
                        nowWallMs - bsodSince!! >= BRICK_TIMEOUT_MS ->
                        state.copy(status = RackStatus.BRICKED, bsodSinceWallMs = bsodSince)
                    state.status == RackStatus.BSOD &&
                        bsodSince != null &&
                        nowWallMs - bsodSince >= BRICK_TIMEOUT_MS ->
                        state.copy(status = RackStatus.BRICKED)
                    state.status == RackStatus.HEALTHY && lowest < profile.criticalThreshold ->
                        state.copy(status = RackStatus.BSOD, bsodSinceWallMs = bsodSince)
                    else -> state
                }
            }
        }
    }

    private fun estimatedCriticalCrossingMs(
        profile: ModeProfile,
        lowestBefore: Double,
        startWallMs: Long,
        nowWallMs: Long,
    ): Long {
        if (lowestBefore <= profile.criticalThreshold) return startWallMs
        val hoursToCritical = (lowestBefore - profile.criticalThreshold) / profile.decayPerHour
        val crossing = startWallMs + (hoursToCritical * 3_600_000.0).toLong()
        return crossing.coerceIn(startWallMs, nowWallMs)
    }

    private fun decayableMillis(startWallMs: Long, endWallMs: Long, zone: ZoneId): Long {
        var total = 0L
        var cursor = startWallMs
        while (cursor < endWallMs) {
            val local = Instant.ofEpochMilli(cursor).atZone(zone)
            val quiet = isQuietHour(local)
            val nextBoundary = nextHourBoundary(local)
            val stepEnd = min(endWallMs, nextBoundary)
            if (!quiet) total += stepEnd - cursor
            cursor = stepEnd
        }
        return total
    }

    private fun isQuietHour(local: ZonedDateTime): Boolean {
        val hour = local.hour
        return hour >= QUIET_START_HOUR || hour < QUIET_END_HOUR
    }

    private fun nextHourBoundary(local: ZonedDateTime): Long {
        return local.truncatedTo(java.time.temporal.ChronoUnit.HOURS)
            .plusHours(1)
            .toInstant()
            .toEpochMilli()
    }

    companion object {
        const val NOMINAL_C = 35.0
        const val THROTTLE_C = 95.0
        private const val CELSIUS_PER_HEALTH_POINT = (THROTTLE_C - NOMINAL_C) / 100.0
        private const val BRICK_TIMEOUT_MS = 24L * 3600_000L
        private const val REBOOT_RESTORE = 50.0
        private const val QUIET_START_HOUR = 23
        private const val QUIET_END_HOUR = 7
    }
}
