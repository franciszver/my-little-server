package com.daedalusapps.mylittleserver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.daedalusapps.mylittleserver.loops.CablePuzzle
import com.daedalusapps.mylittleserver.loops.CrankSession
import com.daedalusapps.mylittleserver.loops.DefragPuzzle
import com.daedalusapps.mylittleserver.loops.DustingSession
import com.daedalusapps.mylittleserver.loops.LogIncinerator
import com.daedalusapps.mylittleserver.loops.PatchSwipe
import com.daedalusapps.mylittleserver.loops.PacketWave
import com.daedalusapps.mylittleserver.ui.DustingScreen
import com.daedalusapps.mylittleserver.ui.SecurityScreen
import com.daedalusapps.mylittleserver.ui.PowerScreen
import com.daedalusapps.mylittleserver.ui.RackCardScreen
import com.daedalusapps.mylittleserver.ui.ShopScreen
import com.daedalusapps.mylittleserver.ui.StorageScreen
import com.daedalusapps.mylittleserver.ui.MainScreen
import com.daedalusapps.mylittleserver.ui.MyLittleServerTheme
import com.daedalusapps.mylittleserver.ui.OnboardingScreen
import com.daedalusapps.mylittleserver.ui.SimScreenState
import com.daedalusapps.mylittleserver.ui.SimViewModel
import com.daedalusapps.mylittleserver.ui.UiStateMapper

class MainActivity : ComponentActivity() {
    private val model: SimViewModel by viewModels()
    override fun onResume() {
        super.onResume()
        model.refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val exportLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json"),
        ) { uri ->
            val json = model.exportSaveJson()
            if (uri != null && json != null) {
                contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
            }
        }
        val importLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                val raw = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (raw != null) model.importSaveJson(raw)
            }
        }
        val customBgLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.GetContent(),
        ) { uri ->
            if (uri != null) {
                val outFile = java.io.File(filesDir, "custom_background.jpg")
                val decoded = contentResolver.openInputStream(uri)?.use {
                    android.graphics.BitmapFactory.decodeStream(it)
                }
                if (decoded != null) {
                    val maxDim = 1080f
                    val scale = minOf(1f, maxDim / maxOf(decoded.width, decoded.height))
                    val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                    val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                    val scaled = if (scale < 1f) {
                        android.graphics.Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                    } else {
                        decoded
                    }
                    outFile.outputStream().use { out ->
                        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, out)
                    }
                    if (scaled !== decoded) decoded.recycle()
                    decoded.recycle()
                    model.setCustomBackground(outFile.absolutePath)
                }
            }
        }
        setContent {
            val current = model.uiState.collectAsState().value
            val availableUpdate = model.availableUpdate.collectAsState().value
            val updateDownloading = model.updateDownloading.collectAsState().value
            val updateCheckStatus = model.updateCheckStatus.collectAsState().value
            val tutorialState = model.tutorialState.collectAsState().value
            val feedAnimTrigger = model.feedAnimTrigger.collectAsState().value
            val activeMode = (current as? SimScreenState.Main)?.save?.rack?.mode
                ?: com.daedalusapps.mylittleserver.sim.GameMode.COZY
            val activeThemeMode = (current as? SimScreenState.Main)?.save?.themeMode
                ?: com.daedalusapps.mylittleserver.ui.ThemeMode.SYSTEM
            MyLittleServerTheme(mode = activeMode, themeMode = activeThemeMode) {
                var dusting by remember { mutableStateOf(false) }
                var security by remember { mutableStateOf(false) }
                var storage by remember { mutableStateOf(false) }
                var power by remember { mutableStateOf(false) }
                var shop by remember { mutableStateOf(false) }
                var rackCard by remember { mutableStateOf(false) }
                var sanctuary by remember { mutableStateOf(false) }
                val anyCareLoop = power || storage || security || dusting
                val showBottomBar = current is SimScreenState.Main &&
                    !anyCareLoop &&
                    current.save.rack.status != com.daedalusapps.mylittleserver.sim.RackStatus.BRICKED &&
                    current.save.rack.status != com.daedalusapps.mylittleserver.sim.RackStatus.BSOD
                val activeTab = when {
                    shop -> com.daedalusapps.mylittleserver.ui.AppTab.SHOP
                    rackCard -> com.daedalusapps.mylittleserver.ui.AppTab.RACK_CARD
                    else -> com.daedalusapps.mylittleserver.ui.AppTab.DASHBOARD
                }
                androidx.compose.material3.Scaffold(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize().safeDrawingPadding(),
                    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
                    topBar = {
                        if (showBottomBar) {
                            com.daedalusapps.mylittleserver.ui.IosTopTabBar(
                                activeTab = activeTab,
                                onSelectTab = { tab ->
                                    shop = tab == com.daedalusapps.mylittleserver.ui.AppTab.SHOP
                                    rackCard = tab == com.daedalusapps.mylittleserver.ui.AppTab.RACK_CARD
                                },
                            )
                        }
                    },
                ) { innerPadding ->
                Surface(modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(innerPadding)) {
                    val anySubScreen = rackCard || shop || power || storage || security || dusting
                    BackHandler(enabled = anySubScreen) {
                        rackCard = false
                        shop = false
                        power = false
                        storage = false
                        security = false
                        dusting = false
                    }
                    when {
                        sanctuary && current is SimScreenState.Main -> com.daedalusapps.mylittleserver.ui.SanctuaryScreen(
                            legends = current.save.retiredSanctuary,
                            onBack = { sanctuary = false },
                        )
                        rackCard && current is SimScreenState.Main -> RackCardScreen(
                            save = current.save,
                            onCoopBoost = { friend, note -> model.applyFriendClusterBoost(friend, note) },
                            onDone = { rackCard = false },
                        )
                        shop && current is SimScreenState.Main -> ShopScreen(
                            save = current.save,
                            onBuyPart = model::buyPart,
                            onBuySkin = model::buySkin,
                            onEquipSkin = model::equipSkin,
                            onBuyStreakFreeze = model::buyStreakFreeze,
                            onBuyAccessory = model::buyAccessory,
                            onEquipAccessory = model::equipAccessory,
                            onUnequipAccessory = model::unequipAccessory,
                            onBuyBackground = model::buyBackground,
                            onEquipBackground = model::equipBackground,
                            onPickCustomBackground = { customBgLauncher.launch("image/*") },
                            onBuyConsumable = model::buyConsumable,
                            onBuyProceduralItem = model::buyProceduralItem,
                            onEquipProceduralAccent = model::equipProceduralAccent,
                            onDone = { shop = false },
                        )
                        power && current is SimScreenState.Main -> {
                            val puzzle = remember { CablePuzzle() }
                            val crank = remember { CrankSession() }
                            val hasBrownout = current.save.rack.pendingEvents.any {
                                it.type == com.daedalusapps.mylittleserver.sim.EventType.BROWNOUT
                            }
                            PowerScreen(
                                puzzle = puzzle,
                                crank = crank,
                                stabilityPercent = current.save.rack.meters
                                    .getValue(com.daedalusapps.mylittleserver.sim.MeterType.STABILITY).toInt(),
                                hasBrownout = hasBrownout,
                                onSnap = { cable, port -> model.snapCable(puzzle, cable, port) },
                                onCrank = { model.crankTap(crank) },
                                onPlaySfx = model::playSfx,
                                onDone = {
                                    model.completePower(puzzle)
                                    power = false
                                },
                            )
                        }
                        storage && current is SimScreenState.Main -> {
                            val incinerator = remember { LogIncinerator(totalLogs = 5) }
                            val puzzle = remember { DefragPuzzle(rows = 2, cols = 3) }
                            StorageScreen(
                                incinerator = incinerator,
                                puzzle = puzzle,
                                capacityPercent = current.save.rack.meters
                                    .getValue(com.daedalusapps.mylittleserver.sim.MeterType.CAPACITY).toInt(),
                                onFlickLog = { log -> model.flickLog(incinerator, log) },
                                onPlaceBlock = { row, col -> model.placeBlock(puzzle, row, col) },
                                onPlaySfx = model::playSfx,
                                onDone = {
                                    model.completeStorage(puzzle)
                                    storage = false
                                },
                            )
                        }
                        security && current is SimScreenState.Main -> {
                            val wave = remember { PacketWave(seed = current.save.seed xor 0x5EEDL, packetCount = 8) }
                            val swipe = remember { PatchSwipe() }
                            SecurityScreen(
                                wave = wave,
                                swipe = swipe,
                                onPlaySfx = model::playSfx,
                                onDone = { elapsedMs ->
                                    model.completeSecurity(wave, swipe, elapsedMs)
                                    security = false
                                },
                            )
                        }
                        dusting && current is SimScreenState.Main -> {
                            val dustingSession = remember { DustingSession(totalZones = 12) }
                            DustingScreen(
                                session = dustingSession,
                                onPlaySfx = model::playSfx,
                                onDone = {
                                    model.completeDusting(dustingSession)
                                    dusting = false
                                },
                            )
                        }
                        current == null || current is SimScreenState.Onboarding ->
                            OnboardingScreen(model::provision)
                        current is SimScreenState.Main && current.save.rack.status == com.daedalusapps.mylittleserver.sim.RackStatus.BRICKED ->
                            com.daedalusapps.mylittleserver.ui.HallOfFallenScreen(
                                brickedName = current.save.rack.name,
                                retiredRacks = current.save.retiredRacks,
                                onReprovision = model::retireAndReprovision,
                            )
                        current is SimScreenState.Main && current.save.rack.status == com.daedalusapps.mylittleserver.sim.RackStatus.BSOD ->
                            com.daedalusapps.mylittleserver.ui.ColdRebootScreen(
                                rackName = current.save.rack.name,
                                onCompleteReboot = model::coldReboot,
                            )
                        current is SimScreenState.Main -> MainScreen(
                            state = UiStateMapper.toUiState(current.save.rack, current.save.ownedParts.size),
                            onResolveEvent = model::resolvePendingEvent,
                            onOpenCooling = { dusting = true },
                            onOpenSecurity = { security = true },
                            onOpenStorage = { storage = true },
                            onOpenPower = { power = true },
                            onOpenShop = { shop = true },
                            onOpenRackCard = { rackCard = true },
                            skin = current.save.equippedSkin,
                            sfxVolume = current.save.sfxVolume,
                            fanVolume = current.save.fanVolume,
                            onVolumesChanged = model::setVolumes,
                            onBoop = model::playBoop,
                            availableUpdate = availableUpdate,
                            updateDownloading = updateDownloading,
                            updateCheckStatus = updateCheckStatus,
                            onInstallUpdate = model::installUpdate,
                            onDismissUpdate = model::dismissUpdate,
                            onIgnoreUpdate = model::ignoreUpdate,
                            onCheckUpdates = { model.checkForUpdates(manual = true) },
                            updateManifestUrl = current.save.updateManifestUrl,
                            onUpdateManifestUrlChanged = model::setUpdateManifestUrl,
                            vacationModeActive = current.save.rack.vacationModeActive,
                            onToggleVacationMode = model::toggleVacationMode,
                            dailyQuests = current.save.dailyQuests,
                            dailyStreakDays = current.save.dailyStreakDays,
                            streakFreezes = current.save.streakFreezes,
                            onClaimDailyQuest = model::claimDailyQuest,
                            onClaimDailyBonus = model::claimDailyBonus,
                            onReplayTutorial = model::replayTutorial,
                            headAccessory = current.save.equippedHeadAccessory,
                            faceAccessory = current.save.equippedFaceAccessory,
                            deskAccessory = current.save.equippedDeskAccessory,
                            canFeedSnack = com.daedalusapps.mylittleserver.sim.TreatAction.canFeed(
                                current.save,
                                System.currentTimeMillis(),
                            ),
                            onFeedSnack = model::feedRamSnack,
                            notificationPrefs = current.save.notificationPrefs,
                            onNotificationPrefsChanged = model::updateNotificationPrefs,
                            onSendTestNotification = model::sendTestNotification,
                            themeMode = current.save.themeMode,
                            onThemeModeChanged = model::setThemeMode,
                            equippedBackground = current.save.equippedBackground,
                            customBackgroundPath = current.save.customBackgroundPath,
                            feedAnimTrigger = feedAnimTrigger,
                            consumableInventory = current.save.consumableInventory,
                            onFeedConsumable = model::feedConsumable,
                            clusterNodes = com.daedalusapps.mylittleserver.sim.ClusterEngine.allNodes(current.save),
                            onSwitchNode = model::switchClusterNode,
                            onAddNode = model::addClusterNode,
                            onLoadBalance = model::loadBalanceCluster,
                            onRetireMaxedNode = model::retireMaxedClusterNode,
                            onOpenSanctuary = { sanctuary = true },
                            githubUsername = current.save.githubUsername,
                            githubStreakDays = current.save.githubStreakDays,
                            onGithubUsernameChanged = model::setGithubUsername,
                            onSyncGithub = model::syncGithubActivity,
                            onExportBackup = { exportLauncher.launch("my-little-server-backup.json") },
                            onImportBackup = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        )
                    }
                    com.daedalusapps.mylittleserver.ui.TutorialOverlay(
                        state = tutorialState,
                        rackName = (current as? SimScreenState.Main)?.save?.rack?.name ?: "your server",
                        onNext = model::nextTutorialStep,
                        onBack = model::backTutorialStep,
                        onSkip = model::skipTutorial,
                    )
                }
                }
            }
        }
    }
}
