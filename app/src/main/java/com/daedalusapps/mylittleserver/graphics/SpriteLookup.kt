package com.daedalusapps.mylittleserver.graphics

import android.content.Context
import com.daedalusapps.mylittleserver.save.SkinCatalog
import com.daedalusapps.mylittleserver.sim.RackBranch
import com.daedalusapps.mylittleserver.ui.Mood

object SpriteLookup {

    val SKINS = SkinCatalog.BASE.map { it.id }.toSet()

    fun assetName(stage: Int, mood: Mood, skin: String): String {
        val safeSkin = if (skin in SKINS) skin.replace("-", "_") else SkinCatalog.DEFAULT_SKIN.replace("-", "_")
        return "rackie_s${stage.coerceIn(1, 4)}_${mood.name.lowercase()}_$safeSkin"
    }

    fun drawableId(context: Context, stage: Int, mood: Mood, skin: String): Int {
        val name = assetName(stage, mood, skin)
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        if (id != 0) return id
        return context.resources.getIdentifier(
            "rackie_s1_chill_beige_box",
            "drawable",
            context.packageName,
        )
    }

    fun branchLabel(branch: RackBranch): String = when (branch) {
        RackBranch.AI_GPU_CLUSTER -> "AI GPU Cluster"
        RackBranch.FORTRESS_MAINFRAME -> "Fortress Mainframe"
        RackBranch.RETRO_BLADE -> "Retro Blade Server"
    }

    fun branchAccentHex(branch: RackBranch): Long = when (branch) {
        RackBranch.AI_GPU_CLUSTER -> 0xFF06B6D4L
        RackBranch.FORTRESS_MAINFRAME -> 0xFF10B981L
        RackBranch.RETRO_BLADE -> 0xFFF59E0BL
    }
}
