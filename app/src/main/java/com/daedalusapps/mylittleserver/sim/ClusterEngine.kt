package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.save.SaveData
import kotlinx.serialization.Serializable

@Serializable
data class RetiredLegend(
    val name: String,
    val stage: Int,
    val branch: RackBranch? = null,
    val skin: String,
    val headAccessory: String? = null,
    val faceAccessory: String? = null,
    val deskAccessory: String? = null,
    val uptimeSeconds: Long,
    val retiredAtWallMs: Long,
    val epitaph: String = "Served with honor.",
)

object ClusterEngine {

    const val MAX_CLUSTER_SIZE = 4
    const val ADD_NODE_COST = 120
    const val LOAD_BALANCE_COOLDOWN_MS = 10L * 60 * 1000

    fun allNodes(save: SaveData): List<RackState> = listOf(save.rack) + save.extraRacks

    fun addNode(save: SaveData, name: String, nowWallMs: Long): SaveData? {
        if (allNodes(save).size >= MAX_CLUSTER_SIZE) return null
        val updatedPrimary = Progression.spendCredits(save.rack, ADD_NODE_COST) ?: return null
        val nodeName = name.trim().ifEmpty { "Node-${allNodes(save).size + 1}" }
        val newNode = RackState.new(nodeName, save.rack.mode, nowWallMs)
        return save.copy(
            rack = updatedPrimary,
            extraRacks = save.extraRacks + newNode,
        )
    }

    fun switchActive(save: SaveData, targetIndex: Int): SaveData? {
        val nodes = allNodes(save).toMutableList()
        if (targetIndex !in nodes.indices) return null
        if (targetIndex == 0) return save.copy(activeRackIndex = 0)
        val currentPrimary = nodes[0]
        val chosen = nodes[targetIndex]
        nodes[0] = chosen
        nodes[targetIndex] = currentPrimary
        return save.copy(
            rack = nodes[0],
            extraRacks = nodes.drop(1),
            activeRackIndex = targetIndex,
        )
    }

    fun loadBalance(save: SaveData, nowWallMs: Long): SaveData? {
        val nodes = allNodes(save)
        if (nodes.size < 2) return null
        val last = save.lastLoadBalanceWallMs
        if (last != null && nowWallMs - last < LOAD_BALANCE_COOLDOWN_MS) return null
        val avgMeters = MeterType.entries.associateWith { meter ->
            nodes.map { it.meters.getValue(meter) }.average()
        }
        val balanced = nodes.map { it.copy(meters = avgMeters) }
        return save.copy(
            rack = balanced.first(),
            extraRacks = balanced.drop(1),
            lastLoadBalanceWallMs = nowWallMs,
        )
    }

    fun retireMaxedNode(save: SaveData, nowWallMs: Long): SaveData? {
        if (save.rack.stage < 4 || save.extraRacks.isEmpty()) return null
        val legend = RetiredLegend(
            name = save.rack.name,
            stage = save.rack.stage,
            branch = save.rack.branch,
            skin = save.equippedSkin,
            headAccessory = save.equippedHeadAccessory,
            faceAccessory = save.equippedFaceAccessory,
            deskAccessory = save.equippedDeskAccessory,
            uptimeSeconds = save.rack.uptimeSeconds,
            retiredAtWallMs = nowWallMs,
        )
        return save.copy(
            rack = save.extraRacks.first(),
            extraRacks = save.extraRacks.drop(1),
            activeRackIndex = 0,
            retiredSanctuary = save.retiredSanctuary + legend,
        )
    }
}
