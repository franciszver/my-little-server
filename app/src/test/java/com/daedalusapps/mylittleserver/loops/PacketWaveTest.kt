package com.daedalusapps.mylittleserver.loops

import com.daedalusapps.mylittleserver.sim.CareLoop
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PacketWaveTest {

    @Test
    fun waveIsDeterministicFromSeed() {
        val a = PacketWave(seed = 7L, packetCount = 8)
        val b = PacketWave(seed = 7L, packetCount = 8)
        assertEquals(a.packets.map { it.arriveMs }, b.packets.map { it.arriveMs })
        assertEquals(8, a.packets.size)
        assertTrue(a.packets.all { it.arriveMs in 0..10_000L })
    }

    @Test
    fun tapBeforeShieldHitRegistersBlock() {
        val wave = PacketWave(seed = 7L, packetCount = 8)
        val packet = wave.packets.first()
        assertTrue(wave.tap(packet.id, atMs = packet.arriveMs))
        assertTrue(wave.blocked.contains(packet.id))
    }

    @Test
    fun tapAfterGraceWindowIsRefused() {
        val wave = PacketWave(seed = 7L, packetCount = 8)
        val packet = wave.packets.first()
        assertFalse(wave.tap(packet.id, atMs = packet.arriveMs + PacketWave.GRACE_MS + 1L))
    }

    @Test
    fun missedPacketsDamageIntegrityOnFinish() {
        val wave = PacketWave(seed = 7L, packetCount = 8)
        wave.tap(wave.packets.first().id, atMs = 0L)
        val state = RackState.new(name = "sec", mode = GameMode.COZY, startWallMs = 0L)
        val after = wave.finish(state, nowMs = 15_000L)
        val damage = 7 * PacketWave.DAMAGE_PER_PACKET
        assertEquals(100.0 - damage, after.meters.getValue(MeterType.INTEGRITY), 0.001)
    }

    @Test
    fun earlyFinishDoesNotPenalizeUnarrivedPackets() {
        val wave = PacketWave(seed = 7L, packetCount = 8)
        val state = RackState.new(name = "sec", mode = GameMode.COZY, startWallMs = 0L)
        val after = wave.finish(state, nowMs = 0L)
        assertEquals(100.0, after.meters.getValue(MeterType.INTEGRITY), 0.001)
    }

    @Test
    fun allTappedWaveDealsNoDamage() {
        val wave = PacketWave(seed = 7L, packetCount = 8)
        for (packet in wave.packets) wave.tap(packet.id, atMs = packet.arriveMs)
        val state = RackState.new(name = "sec", mode = GameMode.COZY, startWallMs = 0L)
        val after = wave.finish(state)
        assertEquals(100.0, after.meters.getValue(MeterType.INTEGRITY), 0.001)
    }

    @Test
    fun patchSwipeCompletesOnlyAtFullProgress() {
        val swipe = PatchSwipe()
        swipe.advance(0.4)
        assertFalse(swipe.complete)
        swipe.reset()
        swipe.advance(0.6)
        swipe.advance(0.5)
        assertTrue(swipe.complete)
    }

    @Test
    fun completedPatchRaisesIntegrityAndRecordsCare() {
        val swipe = PatchSwipe()
        swipe.advance(1.0)
        val state = RackState.new(name = "sec", mode = GameMode.COZY, startWallMs = 0L)
            .copy(meters = RackState.new(name = "s", mode = GameMode.COZY, startWallMs = 0L).meters
                .toMutableMap().apply { put(MeterType.INTEGRITY, 60.0) })
        val after = swipe.applyPatch(state)
        assertEquals(72.0, after.meters.getValue(MeterType.INTEGRITY), 0.001)
        assertEquals(1, after.carePoints.getValue(CareLoop.SECURITY))
    }

    @Test
    fun incompletePatchAppliesNothing() {
        val swipe = PatchSwipe()
        swipe.advance(0.9)
        val state = RackState.new(name = "sec", mode = GameMode.COZY, startWallMs = 0L)
        assertEquals(state, swipe.applyPatch(state))
    }

    @Test
    fun advanceFromDragScalesProportionallyAndGuardsZeroWidth() {
        val swipe = PatchSwipe()
        assertEquals(0.0, swipe.advanceFromDrag(50f, 0f), 0.001)
        assertEquals(0.0, swipe.advanceFromDrag(-40f, 200f), 0.001)
        assertEquals(0.5, swipe.advanceFromDrag(100f, 200f), 0.001)
        assertEquals(1.0, swipe.advanceFromDrag(120f, 200f), 0.001)
        assertTrue(swipe.complete)
    }
}
