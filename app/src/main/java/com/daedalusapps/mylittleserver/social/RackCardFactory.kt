package com.daedalusapps.mylittleserver.social

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.ui.UiStateMapper

object RackCardFactory {

    fun fromSave(save: SaveData, note: String? = null): RackCard = RackCard(
        name = save.rack.name,
        stage = save.rack.stage,
        skinId = save.equippedSkin,
        streakDays = (save.rack.uptimeSeconds / 86_400).toInt(),
        mood = UiStateMapper.mood(save.rack).name.lowercase(),
        note = note,
    )

    fun pingReply(visitor: RackCard): RackCard = visitor.copy(note = null, isPing = true)
}
