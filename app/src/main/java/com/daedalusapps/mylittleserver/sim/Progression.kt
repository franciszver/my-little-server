package com.daedalusapps.mylittleserver.sim

enum class CareLoop {
    COOLING,
    SECURITY,
    STORAGE,
    POWER,
}

enum class RackBranch {
    AI_GPU_CLUSTER,
    FORTRESS_MAINFRAME,
    RETRO_BLADE,
}

enum class Badge(val id: String, val title: String) {
    FIRST_BOOT("first-boot", "First Boot"),
    UPTIME_24H("uptime-24h", "24h Uptime"),
    FIVE_NINES("five-nines", "Five Nines (7d)"),
    STAGE_4_EVOLVED("stage-4", "42U Evolved"),
    FULL_RIG("full-rig", "Full Hardware Rig"),
    HARDCORE_SURVIVOR("hardcore-survivor", "Prod Survivor"),
}

object Progression {

    const val XP_PER_HOUR = 10.0
    const val CREDITS_PER_HOUR = 2.0

    private const val STAGE_2_XP = 100
    private const val STAGE_3_XP = 400
    private const val STAGE_4_XP = 1200

    fun accrue(state: RackState, elapsedMs: Long, multiplier: Double): RackState {
        if (multiplier <= 0.0 || elapsedMs <= 0L) return state
        val hours = elapsedMs / 3_600_000.0
        val averageHealth = state.meters.values.average() / 100.0
        val exactXp = state.xpRemainder + XP_PER_HOUR * hours * averageHealth * multiplier
        val xpGain = kotlin.math.floor(exactXp).toInt()
        val xpRem = exactXp - xpGain

        val creditMult = multiplier * branchCreditBonus(state.branch)
        val exactCredits = state.creditRemainder + CREDITS_PER_HOUR * hours * averageHealth * creditMult
        val creditGain = kotlin.math.floor(exactCredits).toInt()
        val creditRem = exactCredits - creditGain

        return state.copy(
            xp = state.xp + xpGain,
            credits = state.credits + creditGain,
            xpRemainder = xpRem,
            creditRemainder = creditRem,
        )
    }

    fun stageFor(xp: Int): Int = when {
        xp >= STAGE_4_XP -> 4
        xp >= STAGE_3_XP -> 3
        xp >= STAGE_2_XP -> 2
        else -> 1
    }

    fun nextStageXp(stage: Int): Int? = when (stage) {
        1 -> STAGE_2_XP
        2 -> STAGE_3_XP
        3 -> STAGE_4_XP
        else -> null
    }

    fun branchFor(state: RackState): RackBranch {
        val cooling = state.carePoints[CareLoop.COOLING] ?: 0
        val security = state.carePoints[CareLoop.SECURITY] ?: 0
        return when {
            cooling > security -> RackBranch.AI_GPU_CLUSTER
            security > cooling -> RackBranch.FORTRESS_MAINFRAME
            else -> RackBranch.RETRO_BLADE
        }
    }

    fun branchDecayMultiplier(branch: RackBranch?, meter: MeterType): Double = when (branch) {
        RackBranch.AI_GPU_CLUSTER -> if (meter == MeterType.THERMAL) 0.85 else 1.0
        RackBranch.FORTRESS_MAINFRAME -> if (meter == MeterType.INTEGRITY) 0.80 else 1.0
        RackBranch.RETRO_BLADE -> 0.90
        null -> 1.0
    }

    fun branchXpBonus(branch: RackBranch?): Double = when (branch) {
        RackBranch.AI_GPU_CLUSTER -> 1.15
        RackBranch.RETRO_BLADE -> 1.10
        RackBranch.FORTRESS_MAINFRAME, null -> 1.0
    }

    fun branchCreditBonus(branch: RackBranch?): Double = when (branch) {
        RackBranch.FORTRESS_MAINFRAME -> 1.10
        RackBranch.AI_GPU_CLUSTER, RackBranch.RETRO_BLADE, null -> 1.0
    }

    fun checkEvolution(state: RackState): RackState {
        val newStage = stageFor(state.xp)
        return if (newStage > state.stage) {
            state.copy(
                stage = newStage,
                branch = if (newStage == 4) branchFor(state) else state.branch,
            )
        } else {
            state
        }
    }

    fun evaluateBadges(state: RackState, ownedParts: List<String>): List<String> {
        val badges = state.unlockedBadges.toMutableSet()
        if (state.totalCareSessions >= 1 || state.carePoints.values.sum() >= 1) badges += Badge.FIRST_BOOT.id
        if (state.uptimeSeconds >= 24L * 3600L || state.bestUptimeSeconds >= 24L * 3600L) badges += Badge.UPTIME_24H.id
        if (state.uptimeSeconds >= 7L * 24L * 3600L || state.bestUptimeSeconds >= 7L * 24L * 3600L) badges += Badge.FIVE_NINES.id
        if (state.stage >= 4) badges += Badge.STAGE_4_EVOLVED.id
        if (ownedParts.size >= 5) badges += Badge.FULL_RIG.id
        if (state.mode == GameMode.HARDCORE && state.uptimeSeconds >= 48L * 3600L) badges += Badge.HARDCORE_SURVIVOR.id
        return badges.toList()
    }

    fun recordCare(state: RackState, loop: CareLoop, amount: Int): RackState {
        if (amount <= 0) return state
        val points = state.carePoints.toMutableMap()
        points[loop] = (points[loop] ?: 0) + amount
        return state.copy(carePoints = points)
    }

    fun spendCredits(state: RackState, amount: Int): RackState? {
        if (amount <= 0 || amount > state.credits) return null
        return state.copy(credits = state.credits - amount)
    }
}
