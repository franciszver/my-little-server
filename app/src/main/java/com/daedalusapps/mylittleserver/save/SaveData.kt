package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.notify.NotificationPrefs
import com.daedalusapps.mylittleserver.sim.DailyQuestState
import com.daedalusapps.mylittleserver.sim.RetiredLegend
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState

const val SAVE_CURRENT_VERSION = 1

@kotlinx.serialization.Serializable
data class RetiredRack(
    val name: String,
    val mode: GameMode,
    val stage: Int,
    val retiredAtWallMs: Long,
    val uptimeSeconds: Long,
)

@kotlinx.serialization.Serializable
data class StickyNote(
    val fromName: String,
    val message: String,
    val wallMs: Long,
) {
    fun trimmedMessage(): String = message.take(40)
}

@kotlinx.serialization.Serializable
data class SaveData(
    val version: Int = SAVE_CURRENT_VERSION,
    val seed: Long,
    val rack: RackState,
    val lastWallMs: Long,
    val lastMonotonicMs: Long? = null,
    val bootNonce: String,
    val retiredRacks: List<RetiredRack> = emptyList(),
    val ownedSkins: List<String> = listOf(SkinCatalog.DEFAULT_SKIN),
    val equippedSkin: String = SkinCatalog.DEFAULT_SKIN,
    val rootAccessUnlocked: Boolean = false,
    val ownedParts: List<String> = emptyList(),
    val sfxVolume: Float = 0.7f,
    val fanVolume: Float = 0.0f,
    val fanHumEnabled: Boolean = false,
    val lastQuickDustWallMs: Long? = null,
    val lastPingWallMs: Long? = null,
    val stickyNotes: List<StickyNote> = emptyList(),
    val updateManifestUrl: String = com.daedalusapps.mylittleserver.update.UpdateChecker.DEFAULT_MANIFEST_URL,
    val ignoredUpdateVersionCode: Int? = null,
    val dailyQuests: DailyQuestState = DailyQuestState(),
    val dailyStreakDays: Int = 0,
    val lastCheckInDayEpoch: Long? = null,
    val streakFreezes: Int = 0,
    val tutorialCompleted: Boolean = false,
    val ownedAccessories: List<String> = emptyList(),
    val equippedHeadAccessory: String? = null,
    val equippedFaceAccessory: String? = null,
    val equippedDeskAccessory: String? = null,
    val lastTreatWallMs: Long? = null,
    val notificationPrefs: NotificationPrefs = NotificationPrefs(),
    val notificationsSentToday: Int = 0,
    val notificationsDayEpoch: Long? = null,
    val themeMode: com.daedalusapps.mylittleserver.ui.ThemeMode = com.daedalusapps.mylittleserver.ui.ThemeMode.SYSTEM,
    val ownedBackgrounds: List<String> = listOf(BackgroundCatalog.DEFAULT_BACKGROUND),
    val equippedBackground: String = BackgroundCatalog.DEFAULT_BACKGROUND,
    val customBackgroundPath: String? = null,
    val consumableInventory: Map<String, Int> = emptyMap(),
    val extraRacks: List<RackState> = emptyList(),
    val activeRackIndex: Int = 0,
    val retiredSanctuary: List<RetiredLegend> = emptyList(),
    val lastLoadBalanceWallMs: Long? = null,
    val ownedProceduralItems: List<ProceduralItem> = emptyList(),
    val equippedProceduralAccentHex: Long? = null,
    val githubUsername: String = "",
    val githubStreakDays: Int = 0,
    val lastGithubBonusDayEpoch: Long? = null,
) {
    companion object {
        const val CURRENT_VERSION = SAVE_CURRENT_VERSION
    }
}
