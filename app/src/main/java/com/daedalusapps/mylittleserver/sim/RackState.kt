package com.daedalusapps.mylittleserver.sim

import java.util.UUID

@kotlinx.serialization.Serializable
data class RackState(
    val rackId: String,
    val name: String,
    val mode: GameMode,
    val meters: Map<MeterType, Double>,
    val xp: Int,
    val credits: Int,
    val stage: Int,
    val uptimeSeconds: Long,
    val lastTickWallMs: Long,
    val status: RackStatus = RackStatus.HEALTHY,
    val bsodSinceWallMs: Long? = null,
    val vacationModeActive: Boolean = false,
    val pendingEvents: List<GameEvent> = emptyList(),
    val carePoints: Map<CareLoop, Int> = emptyMap(),
    val branch: RackBranch? = null,
    val xpRemainder: Double = 0.0,
    val creditRemainder: Double = 0.0,
    val bestUptimeSeconds: Long = 0L,
    val totalCareSessions: Int = 0,
    val unlockedBadges: List<String> = emptyList(),
) {
    companion object {
        fun new(name: String, mode: GameMode, startWallMs: Long): RackState {
            val full = MeterType.entries.associateWith { 100.0 }
            return RackState(
                rackId = UUID.randomUUID().toString(),
                name = name,
                mode = mode,
                meters = full,
                xp = 0,
                credits = 0,
                stage = 1,
                uptimeSeconds = 0L,
                lastTickWallMs = startWallMs,
            )
        }
    }
}
