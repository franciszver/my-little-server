package com.daedalusapps.mylittleserver.sim

enum class EventType {
    DUST_BUILDUP,
    TRAFFIC_SPIKE,
    DDOS_WAVE,
    BROWNOUT,
}

@kotlinx.serialization.Serializable
data class GameEvent(
    val type: EventType,
    val wallMs: Long,
    val magnitude: Double,
)
