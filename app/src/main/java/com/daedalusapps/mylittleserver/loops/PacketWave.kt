package com.daedalusapps.mylittleserver.loops

import com.daedalusapps.mylittleserver.sim.CareLoop
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.Progression
import com.daedalusapps.mylittleserver.sim.RackState
import kotlin.random.Random

data class Packet(val id: Int, val arriveMs: Long, val lane: Int)

class PacketWave(private val seed: Long, private val packetCount: Int, private val waveMs: Long = 10_000L) {

    val packets: List<Packet> = Random(seed).let { rng ->
        (0 until packetCount).map { id ->
            Packet(id = id, arriveMs = rng.nextLong(0L, waveMs + 1L), lane = rng.nextInt(4))
        }.sortedBy { it.arriveMs }
    }

    val blocked = mutableSetOf<Int>()
    val missed = mutableSetOf<Int>()

    fun tap(id: Int, atMs: Long): Boolean {
        val packet = packets.firstOrNull { it.id == id } ?: return false
        if (id in blocked || id in missed) return false
        if (atMs > packet.arriveMs + GRACE_MS) {
            missed += id
            return false
        }
        blocked += id
        return true
    }

    fun expireUpTo(nowMs: Long) {
        for (packet in packets) {
            if (packet.id !in blocked && packet.id !in missed && nowMs > packet.arriveMs + GRACE_MS) {
                missed += packet.id
            }
        }
    }

    fun finish(state: RackState, nowMs: Long = Long.MAX_VALUE): RackState {
        val unresolved = packets.count { packet ->
            packet.id !in blocked && (packet.id in missed || packet.arriveMs + GRACE_MS <= nowMs)
        }
        if (unresolved == 0) return state
        val meters = state.meters.toMutableMap()
        meters[MeterType.INTEGRITY] = (meters.getValue(MeterType.INTEGRITY) - unresolved * DAMAGE_PER_PACKET)
            .coerceAtLeast(0.0)
        return state.copy(meters = meters)
    }

    companion object {
        const val GRACE_MS = 2_000L
        const val DAMAGE_PER_PACKET = 4.0
    }
}

class PatchSwipe {

    var progress: Double = 0.0
        private set

    val complete: Boolean get() = progress >= 1.0

    fun advance(amount: Double) {
        progress = (progress + amount).coerceIn(0.0, 1.0)
    }

    fun advanceFromDrag(dragPx: Float, trackWidthPx: Float): Double {
        if (trackWidthPx <= 0f || dragPx <= 0f) return progress
        advance((dragPx / trackWidthPx).toDouble())
        return progress
    }

    fun reset() {
        progress = 0.0
    }

    fun applyPatch(state: RackState): RackState {
        if (!complete) return state
        val meters = state.meters.toMutableMap()
        meters[MeterType.INTEGRITY] = (meters.getValue(MeterType.INTEGRITY) + PATCH_INTEGRITY_GAIN)
            .coerceAtMost(100.0)
        return Progression.recordCare(state.copy(meters = meters), CareLoop.SECURITY, amount = 1)
    }

    companion object {
        const val PATCH_INTEGRITY_GAIN = 12.0
    }
}
