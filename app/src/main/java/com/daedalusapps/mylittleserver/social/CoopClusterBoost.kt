package com.daedalusapps.mylittleserver.social

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.save.StickyNote
import com.daedalusapps.mylittleserver.sim.MeterType

object CoopClusterBoost {

    const val COOLDOWN_MS = 60L * 60 * 1000
    const val BOOST_AMOUNT = 10.0

    fun applyFriendPing(save: SaveData, friendName: String, note: String, nowWallMs: Long): SaveData? {
        val cleanFriend = friendName.trim().ifEmpty { "Friend" }.take(24)
        val recent = save.stickyNotes.any {
            it.fromName == cleanFriend && nowWallMs - it.wallMs < COOLDOWN_MS
        }
        if (recent) return null

        val meters = save.rack.meters.toMutableMap()
        meters[MeterType.THERMAL] = (meters.getValue(MeterType.THERMAL) + BOOST_AMOUNT).coerceAtMost(100.0)
        meters[MeterType.STABILITY] = (meters.getValue(MeterType.STABILITY) + BOOST_AMOUNT).coerceAtMost(100.0)
        val newNote = StickyNote(
            fromName = cleanFriend,
            message = note.trim().ifEmpty { "Co-op cluster boost!" }.take(40),
            wallMs = nowWallMs,
        )
        val updatedNotes = (save.stickyNotes + newNote).takeLast(5)
        return save.copy(
            rack = save.rack.copy(meters = meters),
            stickyNotes = updatedNotes,
        )
    }
}
