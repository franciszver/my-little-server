package com.daedalusapps.mylittleserver.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.daedalusapps.mylittleserver.BuildConfig
import com.daedalusapps.mylittleserver.audio.AudioService
import com.daedalusapps.mylittleserver.audio.Sfx
import com.daedalusapps.mylittleserver.game.ClockReading
import com.daedalusapps.mylittleserver.game.GameSession
import com.daedalusapps.mylittleserver.save.RetiredRack
import com.daedalusapps.mylittleserver.sim.SimEngine
import com.daedalusapps.mylittleserver.update.UpdateChecker
import com.daedalusapps.mylittleserver.update.UpdateManifest
import kotlinx.coroutines.launch
import com.daedalusapps.mylittleserver.loops.CablePuzzle
import com.daedalusapps.mylittleserver.loops.CableType
import com.daedalusapps.mylittleserver.loops.CrankSession
import com.daedalusapps.mylittleserver.loops.DefragPuzzle
import com.daedalusapps.mylittleserver.loops.DustingSession
import com.daedalusapps.mylittleserver.loops.LogIncinerator
import com.daedalusapps.mylittleserver.loops.PatchSwipe
import com.daedalusapps.mylittleserver.loops.PacketWave
import com.daedalusapps.mylittleserver.save.Economy
import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.save.SaveRepository
import com.daedalusapps.mylittleserver.save.ShopCatalog
import com.daedalusapps.mylittleserver.save.Shop
import com.daedalusapps.mylittleserver.save.SkinCatalog
import com.daedalusapps.mylittleserver.sim.DailyQuestEngine
import com.daedalusapps.mylittleserver.sim.DailyQuestKind
import com.daedalusapps.mylittleserver.sim.EventScheduler
import com.daedalusapps.mylittleserver.sim.EventType
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.Progression
import com.daedalusapps.mylittleserver.sim.RackState
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SimViewModel(application: Application) : AndroidViewModel(application) {

    private val session = GameSession(
        repository = SaveRepository(File(application.filesDir, SaveRepository.SAVE_FILE_NAME)),
        now = { ClockReading(System.currentTimeMillis(), SystemClock.elapsedRealtime()) },
    )

    private val audio = AudioService(application)

    private val _uiState = MutableStateFlow<SimScreenState?>(null)
    val uiState: StateFlow<SimScreenState?> = _uiState.asStateFlow()

    private val _availableUpdate = MutableStateFlow<UpdateManifest?>(null)
    val availableUpdate: StateFlow<UpdateManifest?> = _availableUpdate.asStateFlow()

    private val _updateDownloading = MutableStateFlow(false)
    val updateDownloading: StateFlow<Boolean> = _updateDownloading.asStateFlow()

    private val _updateCheckStatus = MutableStateFlow<String?>(null)
    val updateCheckStatus: StateFlow<String?> = _updateCheckStatus.asStateFlow()

    private val _tutorialState = MutableStateFlow(TutorialState())
    val tutorialState: StateFlow<TutorialState> = _tutorialState.asStateFlow()

    private val _feedAnimTrigger = MutableStateFlow(0)
    val feedAnimTrigger: StateFlow<Int> = _feedAnimTrigger.asStateFlow()

    private val _githubSyncStatus = MutableStateFlow<String?>(null)
    val githubSyncStatus: StateFlow<String?> = _githubSyncStatus.asStateFlow()

    init {
        refresh()
        checkForUpdates(manual = false)
        syncGithubActivity()
    }

    fun refresh() {
        val before = (uiState.value as? SimScreenState.Main)?.save?.rack?.pendingEvents?.size
        val loaded = if (session.hasSave()) session.resume() else null
        val save = loaded?.let {
            val day = DailyQuestEngine.dayEpochFor(System.currentTimeMillis())
            val quested = DailyQuestEngine.recordCheckIn(DailyQuestEngine.ensureForDay(it, day), day)
            val resolvedUrl = UpdateChecker.resolveManifestUrl(quested.updateManifestUrl)
            val updated = if (resolvedUrl != quested.updateManifestUrl) {
                quested.copy(updateManifestUrl = resolvedUrl)
            } else {
                quested
            }
            if (updated != it) session.update { updated } ?: updated else it
        }
        _uiState.value = save?.let { SimScreenState.Main(it) } ?: SimScreenState.Onboarding
        if (save != null && TutorialController.shouldAutoStart(save) && !_tutorialState.value.active) {
            _tutorialState.value = TutorialController.start()
        }
        if (save != null) {
            com.daedalusapps.mylittleserver.widget.RackWidgetProviderBase.requestRefreshAll(getApplication())
        }
        if (save != null && before != null && save.rack.pendingEvents.size > before) {
            play(Sfx.ERROR_BUZZER, save)
        }
    }

    fun provision(name: String, mode: GameMode) {
        session.provision(name.trim().ifEmpty { "Rackie" }, mode)
        (uiState.value as? SimScreenState.Main)?.let { play(Sfx.POST_BEEP, it.save) }
        refresh()
    }

    fun resolvePendingEvent() {
        val day = DailyQuestEngine.dayEpochFor(System.currentTimeMillis())
        session.update { save ->
            val event = save.rack.pendingEvents.firstOrNull() ?: return@update save
            val resolved = save.copy(rack = EventScheduler.resolveEvent(save.rack, event))
            DailyQuestEngine.recordAction(resolved, DailyQuestKind.RESOLVE_EVENT, day)
        }?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    private fun finishCareLoop(save: SaveData, updatedRack: RackState, eventType: EventType): SaveData {
        var rack = updatedRack.copy(totalCareSessions = updatedRack.totalCareSessions + 1)
        for (event in rack.pendingEvents.filter { it.type == eventType }) {
            rack = EventScheduler.resolveEvent(rack, event)
        }
        rack = Progression.checkEvolution(rack)
        rack = rack.copy(unlockedBadges = Progression.evaluateBadges(rack, save.ownedParts))
        val day = DailyQuestEngine.dayEpochFor(System.currentTimeMillis())
        val loopKind = when (eventType) {
            EventType.DUST_BUILDUP -> DailyQuestKind.COOLING
            EventType.DDOS_WAVE -> DailyQuestKind.SECURITY
            EventType.TRAFFIC_SPIKE -> DailyQuestKind.STORAGE
            EventType.BROWNOUT -> DailyQuestKind.POWER
        }
        val withLoop = DailyQuestEngine.recordAction(save.copy(rack = rack), loopKind, day)
        return DailyQuestEngine.recordAction(withLoop, DailyQuestKind.CARE_LOOP, day)
    }

    fun completeDusting(dusting: DustingSession) {
        session.update { save -> finishCareLoop(save, dusting.finish(save.rack), EventType.DUST_BUILDUP) }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun completeSecurity(wave: PacketWave, swipe: PatchSwipe, waveElapsedMs: Long = Long.MAX_VALUE) {
        session.update { save ->
            val afterWave = wave.finish(save.rack, nowMs = waveElapsedMs)
            finishCareLoop(save, swipe.applyPatch(afterWave), EventType.DDOS_WAVE)
        }?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun flickLog(incinerator: LogIncinerator, logId: Int) {
        session.update { save -> save.copy(rack = incinerator.flick(save.rack, logId)) }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun placeBlock(puzzle: DefragPuzzle, row: Int, col: Int): Boolean = puzzle.place(row, col)

    fun completeStorage(puzzle: DefragPuzzle) {
        session.update { save -> finishCareLoop(save, puzzle.finish(save.rack), EventType.TRAFFIC_SPIKE) }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun snapCable(puzzle: CablePuzzle, cable: CableType, portColor: String): Boolean =
        puzzle.connect(cable, portColor)

    fun crankTap(crank: CrankSession) {
        val atMs = SystemClock.elapsedRealtime()
        session.update { save -> save.copy(rack = crank.tap(save.rack, atMs)) }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun completePower(puzzle: CablePuzzle) {
        session.update { save -> finishCareLoop(save, puzzle.apply(save.rack), EventType.BROWNOUT) }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun buyPart(partId: String) {
        val part = ShopCatalog.byId(partId) ?: return
        session.update { Shop.purchasePart(it, part) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun setVolumes(sfx: Float, @Suppress("UNUSED_PARAMETER") fan: Float) {
        session.update { it.copy(sfxVolume = sfx, fanVolume = 0f, fanHumEnabled = false) }
            ?.let {
                _uiState.value = SimScreenState.Main(it)
                audio.stopFanHum()
            }
    }

    fun playSfx(kind: Sfx) {
        val save = (uiState.value as? SimScreenState.Main)?.save ?: return
        play(kind, save)
    }

    fun startFanHum() {
        audio.stopFanHum()
    }

    fun stopFanHum() = audio.stopFanHum()

    private fun play(kind: Sfx, save: SaveData) {
        audio.playSfx(kind, save.sfxVolume)
    }

    fun playBoop() {
        val day = DailyQuestEngine.dayEpochFor(System.currentTimeMillis())
        session.update { save ->
            DailyQuestEngine.recordAction(save, DailyQuestKind.BOOP, day)
        }?.let {
            _uiState.value = SimScreenState.Main(it)
            play(Sfx.HAPPY_CHIRP, it)
        }
    }

    fun claimDailyQuest(questId: String) {
        session.update { DailyQuestEngine.claimQuest(it, questId) }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun claimDailyBonus() {
        session.update { DailyQuestEngine.claimBonusChest(it) }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.EVOLUTION_FANFARE, it) }
    }

    fun buyStreakFreeze() {
        session.update { Shop.purchaseStreakFreeze(it) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    fun feedRamSnack() {
        val now = System.currentTimeMillis()
        session.update { com.daedalusapps.mylittleserver.sim.TreatAction.feedRamSnack(it, now) ?: it }
            ?.let {
                _uiState.value = SimScreenState.Main(it)
                _feedAnimTrigger.value++
                play(Sfx.HAPPY_CHIRP, it)
            }
    }

    fun buyConsumable(itemId: String) {
        val item = com.daedalusapps.mylittleserver.save.ConsumableCatalog.byId(itemId) ?: return
        session.update { com.daedalusapps.mylittleserver.save.ConsumableEconomy.purchase(it, item) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    fun feedConsumable(itemId: String) {
        val now = System.currentTimeMillis()
        session.update { com.daedalusapps.mylittleserver.save.ConsumableEconomy.feed(it, itemId, now) ?: it }
            ?.let {
                _uiState.value = SimScreenState.Main(it)
                _feedAnimTrigger.value++
                play(Sfx.HAPPY_CHIRP, it)
            }
    }

    fun addClusterNode(name: String) {
        val now = System.currentTimeMillis()
        session.update { com.daedalusapps.mylittleserver.sim.ClusterEngine.addNode(it, name, now) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    fun switchClusterNode(index: Int) {
        session.update { com.daedalusapps.mylittleserver.sim.ClusterEngine.switchActive(it, index) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun loadBalanceCluster() {
        val now = System.currentTimeMillis()
        session.update { com.daedalusapps.mylittleserver.sim.ClusterEngine.loadBalance(it, now) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun retireMaxedClusterNode() {
        val now = System.currentTimeMillis()
        session.update { com.daedalusapps.mylittleserver.sim.ClusterEngine.retireMaxedNode(it, now) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.EVOLUTION_FANFARE, it) }
    }

    fun buyProceduralItem(item: com.daedalusapps.mylittleserver.save.ProceduralItem) {
        session.update { com.daedalusapps.mylittleserver.save.ProceduralShopEngine.purchase(it, item) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    fun equipProceduralAccent(itemId: String) {
        session.update { com.daedalusapps.mylittleserver.save.ProceduralShopEngine.equipAccent(it, itemId) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun setGithubUsername(raw: String) {
        val clean = com.daedalusapps.mylittleserver.social.GitHubActivityEngine.sanitizeUsername(raw)
        session.update { it.copy(githubUsername = clean) }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun syncGithubActivity() {
        val username = (uiState.value as? SimScreenState.Main)?.save?.githubUsername ?: return
        if (username.isBlank()) return
        viewModelScope.launch {
            _githubSyncStatus.value = "Syncing..."
            val days = com.daedalusapps.mylittleserver.social.GitHubActivityEngine.fetchPublicEventDays(username)
            if (days == null) {
                _githubSyncStatus.value = "Sync failed"
                return@launch
            }
            val today = DailyQuestEngine.dayEpochFor(System.currentTimeMillis())
            session.update { com.daedalusapps.mylittleserver.social.GitHubActivityEngine.applySync(it, days, today) }
                ?.let {
                    _uiState.value = SimScreenState.Main(it)
                    _githubSyncStatus.value = "GitHub: ${it.githubStreakDays}d streak"
                }
        }
    }

    fun exportSaveJson(): String? {
        val save = (uiState.value as? SimScreenState.Main)?.save ?: return null
        return com.daedalusapps.mylittleserver.save.SaveBackup.exportJson(save)
    }

    fun importSaveJson(raw: String): Boolean {
        val imported = com.daedalusapps.mylittleserver.save.SaveBackup.importJson(raw) ?: return false
        session.update { imported }?.let {
            _uiState.value = SimScreenState.Main(it)
            play(Sfx.POST_BEEP, it)
            com.daedalusapps.mylittleserver.widget.RackWidgetProviderBase.requestRefreshAll(getApplication())
            return true
        }
        return false
    }

    fun applyFriendClusterBoost(friendName: String, note: String): Boolean {
        val now = System.currentTimeMillis()
        var applied = false
        session.update { save ->
            val boosted = com.daedalusapps.mylittleserver.social.CoopClusterBoost.applyFriendPing(save, friendName, note, now)
            if (boosted != null) {
                applied = true
                boosted
            } else {
                save
            }
        }?.let {
            if (applied) {
                _uiState.value = SimScreenState.Main(it)
                play(Sfx.HAPPY_CHIRP, it)
            }
        }
        return applied
    }

    fun buyAccessory(accessoryId: String) {
        val item = com.daedalusapps.mylittleserver.save.AccessoryCatalog.byId(accessoryId) ?: return
        session.update { com.daedalusapps.mylittleserver.save.AccessoryEconomy.purchase(it, item) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    fun equipAccessory(accessoryId: String) {
        session.update { com.daedalusapps.mylittleserver.save.AccessoryEconomy.equip(it, accessoryId) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun unequipAccessory(slot: com.daedalusapps.mylittleserver.save.AccessorySlot) {
        session.update { com.daedalusapps.mylittleserver.save.AccessoryEconomy.unequip(it, slot) }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun updateNotificationPrefs(prefs: com.daedalusapps.mylittleserver.notify.NotificationPrefs) {
        session.update { it.copy(notificationPrefs = prefs) }
            ?.let {
                _uiState.value = SimScreenState.Main(it)
                com.daedalusapps.mylittleserver.notify.RackNotificationScheduler.schedule(getApplication(), prefs)
            }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        session.update { it.copy(themeMode = themeMode) }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun buyBackground(backgroundId: String) {
        val bg = com.daedalusapps.mylittleserver.save.BackgroundCatalog.byId(backgroundId) ?: return
        session.update { com.daedalusapps.mylittleserver.save.BackgroundEconomy.purchase(it, bg) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    fun equipBackground(backgroundId: String) {
        session.update { com.daedalusapps.mylittleserver.save.BackgroundEconomy.equip(it, backgroundId) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun setCustomBackground(path: String) {
        session.update { com.daedalusapps.mylittleserver.save.BackgroundEconomy.setCustomBackground(it, path) }
            ?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.HAPPY_CHIRP, it) }
    }

    fun sendTestNotification() {
        val save = (uiState.value as? SimScreenState.Main)?.save ?: return
        val planned = com.daedalusapps.mylittleserver.notify.PlannedNotification(
            category = com.daedalusapps.mylittleserver.notify.NotificationCategory.BUDDY_CHECKIN,
            title = "${save.rack.name} says beep boop!",
            body = "Test check-in! Tap Quick Ping or Quick Dust below.",
        )
        com.daedalusapps.mylittleserver.notify.RackNotificationReceiver.postNotification(getApplication(), planned)
    }

    fun nextTutorialStep() {
        val next = TutorialController.next(_tutorialState.value)
        _tutorialState.value = next
        if (!next.active) markTutorialCompleted()
    }

    fun backTutorialStep() {
        _tutorialState.value = TutorialController.back(_tutorialState.value)
    }

    fun skipTutorial() {
        _tutorialState.value = TutorialController.skip()
        markTutorialCompleted()
    }

    fun replayTutorial() {
        _tutorialState.value = TutorialController.start()
    }

    private fun markTutorialCompleted() {
        session.update { it.copy(tutorialCompleted = true) }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun buySkin(skinId: String) {
        val skin = SkinCatalog.byId(skinId) ?: return
        session.update { Economy.purchase(it, skin) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun equipSkin(skinId: String) {
        session.update { Economy.equip(it, skinId) ?: it }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun coldReboot() {
        val now = System.currentTimeMillis()
        session.update { save ->
            save.copy(rack = SimEngine().coldReboot(save.rack, now))
        }?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    fun retireAndReprovision(name: String, mode: GameMode) {
        val now = System.currentTimeMillis()
        session.update { save ->
            val retired = RetiredRack(
                name = save.rack.name,
                mode = save.rack.mode,
                stage = save.rack.stage,
                retiredAtWallMs = now,
                uptimeSeconds = save.rack.uptimeSeconds,
            )
            save.copy(
                rack = RackState.new(name = name.trim().ifEmpty { "Rackie" }, mode = mode, startWallMs = now),
                retiredRacks = save.retiredRacks + retired,
                lastWallMs = now,
            )
        }?.let { _uiState.value = SimScreenState.Main(it); play(Sfx.POST_BEEP, it) }
    }

    fun toggleVacationMode() {
        session.update { save ->
            save.copy(rack = save.rack.copy(vacationModeActive = !save.rack.vacationModeActive))
        }?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun setUpdateManifestUrl(url: String) {
        val resolved = UpdateChecker.resolveManifestUrl(url)
        session.update { it.copy(updateManifestUrl = resolved) }
            ?.let { _uiState.value = SimScreenState.Main(it) }
    }

    fun checkForUpdates(manual: Boolean = true) {
        val save = (uiState.value as? SimScreenState.Main)?.save
        val url = UpdateChecker.resolveManifestUrl(save?.updateManifestUrl)
        val ignoredCode = save?.ignoredUpdateVersionCode
        if (manual) _updateCheckStatus.value = "Checking for updates..."
        viewModelScope.launch {
            when (val result = UpdateChecker.checkForUpdate(url, BuildConfig.VERSION_CODE)) {
                is com.daedalusapps.mylittleserver.update.UpdateCheckResult.Available -> {
                    if (!manual && result.manifest.versionCode == ignoredCode) {
                        _availableUpdate.value = null
                    } else {
                        _availableUpdate.value = result.manifest
                    }
                    if (manual) {
                        _updateCheckStatus.value = "Update v${result.manifest.versionName} available!"
                    }
                }
                com.daedalusapps.mylittleserver.update.UpdateCheckResult.UpToDate -> {
                    _availableUpdate.value = null
                    if (manual) {
                        _updateCheckStatus.value = "You're on the latest version (v${BuildConfig.VERSION_NAME})."
                    }
                }
                is com.daedalusapps.mylittleserver.update.UpdateCheckResult.Error -> {
                    if (manual) {
                        _updateCheckStatus.value = "Update check failed (${result.message})."
                    }
                }
            }
        }
    }

    fun dismissUpdate() {
        _availableUpdate.value = null
    }

    fun ignoreUpdate() {
        val versionCode = _availableUpdate.value?.versionCode ?: return
        session.update { it.copy(ignoredUpdateVersionCode = versionCode) }
            ?.let { _uiState.value = SimScreenState.Main(it) }
        _availableUpdate.value = null
    }

    fun installUpdate() {
        val manifest = _availableUpdate.value ?: return
        if (_updateDownloading.value) return
        viewModelScope.launch {
            _updateDownloading.value = true
            val apk = UpdateChecker.downloadApk(getApplication(), manifest)
            _updateDownloading.value = false
            if (apk != null) {
                UpdateChecker.launchApkInstaller(getApplication(), apk)
            }
        }
    }
}

sealed class SimScreenState {
    data object Onboarding : SimScreenState()
    data class Main(val save: SaveData) : SimScreenState()
}

