package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.save.SaveData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ClusterEngineTest {

    private fun save(credits: Int = 500): SaveData = SaveData(
        seed = 1L,
        rack = RackState.new("Primary", GameMode.COZY, 1_000_000L).copy(credits = credits),
        lastWallMs = 1_000_000L,
        bootNonce = "nonce",
    )

    @Test
    fun `addNode allows up to 4 concurrent servers and rejects 5th`() {
        var s = save(credits = 1000)
        s = ClusterEngine.addNode(s, "Node-2", 2_000_000L)!!
        s = ClusterEngine.addNode(s, "Node-3", 2_000_000L)!!
        s = ClusterEngine.addNode(s, "Node-4", 2_000_000L)!!
        assertEquals(4, ClusterEngine.allNodes(s).size)
        assertNull(ClusterEngine.addNode(s, "Node-5", 2_000_000L))
    }

    @Test
    fun `switchActive and loadBalance equalize meters across cluster`() {
        var s = save(credits = 500)
        s = s.copy(rack = s.rack.copy(meters = MeterType.entries.associateWith { 40.0 }))
        s = ClusterEngine.addNode(s, "Node-2", 2_000_000L)!!
        // Node-2 starts at 100.0; loadBalance averages (40 + 100)/2 = 70.0
        val balanced = ClusterEngine.loadBalance(s, 3_000_000L)!!
        assertEquals(70.0, balanced.rack.meters.getValue(MeterType.THERMAL), 0.001)
        assertEquals(70.0, balanced.extraRacks[0].meters.getValue(MeterType.THERMAL), 0.001)

        val switched = ClusterEngine.switchActive(balanced, 1)!!
        assertEquals(1, switched.activeRackIndex)
        assertEquals("Node-2", switched.rack.name)
    }

    @Test
    fun `retireMaxedNode moves Stage 4 server to sanctuary and frees slot`() {
        var s = save(credits = 500)
        s = s.copy(rack = s.rack.copy(stage = 4))
        s = ClusterEngine.addNode(s, "Node-2", 2_000_000L)!!
        val retired = ClusterEngine.retireMaxedNode(s, nowWallMs = 4_000_000L)!!
        assertEquals(1, ClusterEngine.allNodes(retired).size)
        assertEquals(1, retired.retiredSanctuary.size)
        assertEquals("Primary", retired.retiredSanctuary[0].name)
        assertEquals("Node-2", retired.rack.name)
    }
}
