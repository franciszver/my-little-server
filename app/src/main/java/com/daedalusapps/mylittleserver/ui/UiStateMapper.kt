package com.daedalusapps.mylittleserver.ui

import com.daedalusapps.mylittleserver.sim.GameEvent
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.Progression
import com.daedalusapps.mylittleserver.sim.RackBranch
import com.daedalusapps.mylittleserver.sim.RackState
import com.daedalusapps.mylittleserver.sim.RackStatus
import com.daedalusapps.mylittleserver.sim.SimEngine
import kotlin.math.roundToInt

enum class Mood {
    HAPPY,
    CHILL,
    WORRIED,
    SWEATING,
    DEAD,
}

enum class TemperatureBand {
    COOL,
    WARM,
    HOT,
    CRITICAL,
}

data class UiState(
    val name: String,
    val meters: Map<MeterType, Double>,
    val mood: Mood,
    val temperatureCelsius: Int,
    val uptime: String,
    val xp: Int,
    val credits: Int,
    val stage: Int,
    val pendingEventCount: Int,
    val mode: GameMode = GameMode.COZY,
    val status: RackStatus = RackStatus.HEALTHY,
    val branch: RackBranch? = null,
    val pendingEvents: List<GameEvent> = emptyList(),
    val badges: List<String> = emptyList(),
    val bestUptime: String = "0m",
    val stageProgress: Float = 0f,
    val ownedPartsCount: Int = 0,
)

object UiStateMapper {

    private val simEngine = SimEngine()

    fun mood(state: RackState): Mood = when (state.status) {
        RackStatus.BRICKED -> Mood.DEAD
        RackStatus.THROTTLED -> Mood.SWEATING
        else -> {
            val average = state.meters.values.average()
            when {
                average >= 85.0 -> Mood.HAPPY
                average >= 50.0 -> Mood.CHILL
                else -> Mood.WORRIED
            }
        }
    }

    fun temperatureCelsius(state: RackState): Int =
        simEngine.temperatureCelsius(state).roundToInt()

    fun temperatureBand(celsius: Int): TemperatureBand = when {
        celsius < 50 -> TemperatureBand.COOL
        celsius < 70 -> TemperatureBand.WARM
        celsius < 85 -> TemperatureBand.HOT
        else -> TemperatureBand.CRITICAL
    }

    fun formatUptime(seconds: Long): String {
        if (seconds < 3_600L) return "${seconds / 60}m"
        if (seconds < 86_400L) return "${seconds / 3_600}h ${(seconds % 3_600) / 60}m"
        return "${seconds / 86_400}d ${(seconds % 86_400) / 3_600}h"
    }

    fun stageProgress(state: RackState): Float {
        val nextXp = Progression.nextStageXp(state.stage) ?: return 1f
        val prevXp = when (state.stage) {
            1 -> 0
            2 -> 100
            3 -> 400
            else -> 1200
        }
        return ((state.xp - prevXp).toFloat() / (nextXp - prevXp).toFloat()).coerceIn(0f, 1f)
    }

    fun toUiState(state: RackState, ownedPartsCount: Int = 0): UiState = UiState(
        name = state.name,
        meters = state.meters,
        mood = mood(state),
        temperatureCelsius = temperatureCelsius(state),
        uptime = formatUptime(state.uptimeSeconds),
        xp = state.xp,
        credits = state.credits,
        stage = state.stage,
        pendingEventCount = state.pendingEvents.size,
        mode = state.mode,
        status = state.status,
        branch = state.branch,
        pendingEvents = state.pendingEvents,
        badges = state.unlockedBadges,
        bestUptime = formatUptime(state.bestUptimeSeconds),
        stageProgress = stageProgress(state),
        ownedPartsCount = ownedPartsCount,
    )
}
