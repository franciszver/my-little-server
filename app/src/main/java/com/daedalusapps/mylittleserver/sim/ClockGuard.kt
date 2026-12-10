package com.daedalusapps.mylittleserver.sim

data class ClockGuard(
    val lastWallMs: Long,
    val lastMonotonicMs: Long?,
) {
    fun elapsedMs(nowWallMs: Long, nowMonotonicMs: Long?): Long {
        val wallDelta = nowWallMs - lastWallMs
        if (wallDelta < 0L) return 0L
        val monoDelta = nowMonotonicMs?.let { now -> lastMonotonicMs?.let { last -> now - last } }
        return when {
            monoDelta == null -> wallDelta
            monoDelta < 0L -> 0L
            else -> monoDelta
        }
    }
}
