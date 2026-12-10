package com.daedalusapps.mylittleserver.sim

enum class GameMode {
    COZY,
    HARDCORE,
}

data class ModeProfile(
    val decayPerHour: Double,
    val warningThreshold: Double,
    val criticalThreshold: Double,
) {
    companion object {
        val COZY = ModeProfile(
            decayPerHour = 60.0 / 18.0,
            warningThreshold = 40.0,
            criticalThreshold = 15.0,
        )
        val HARDCORE = ModeProfile(
            decayPerHour = 60.0 / 6.0,
            warningThreshold = 40.0,
            criticalThreshold = 10.0,
        )

        fun profileFor(mode: GameMode): ModeProfile = when (mode) {
            GameMode.COZY -> COZY
            GameMode.HARDCORE -> HARDCORE
        }
    }
}
