package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.BuildConfig
import com.daedalusapps.mylittleserver.graphics.SpriteLookup
import com.daedalusapps.mylittleserver.sim.Badge
import com.daedalusapps.mylittleserver.sim.EventType
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.MeterType
import com.daedalusapps.mylittleserver.sim.RackStatus

@Composable
fun OnboardingScreen(onProvision: (String, GameMode) -> Unit) {
    var name by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(GameMode.COZY) }

    MyLittleServerTheme(mode = mode) {
        val palette = LocalRackPalette.current
        Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "My Little Server",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                )
                Text(
                    "Provision your 19-inch companion rack",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(20.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Rack hostname (e.g. home-lab-01)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                Text("Select SLA Mode", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Spacer(Modifier.height(8.dp))
                ModeCard(
                    title = "Cozy Mode (Home Lab)",
                    subtitle = "Gentle 18h decay, overnight quiet hours (23:00–07:00), never bricks.",
                    selected = mode == GameMode.COZY,
                    onClick = { mode = GameMode.COZY },
                )
                Spacer(Modifier.height(8.dp))
                ModeCard(
                    title = "Hardcore Mode (Production Prod)",
                    subtitle = "Fast 6h decay, 24/7 traffic, BSOD & Cold Reboot stakes, Hall of Fallen Hardware.",
                    selected = mode == GameMode.HARDCORE,
                    onClick = { mode = GameMode.HARDCORE },
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { onProvision(name, mode) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text("Boot Rack", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ModeCard(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalRackPalette.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) palette.surfaceElevated else palette.surface,
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) palette.accent else palette.border,
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: UiState,
    onResolveEvent: () -> Unit,
    onOpenCooling: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenPower: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenRackCard: () -> Unit,
    skin: String,
    sfxVolume: Float,
    fanVolume: Float,
    onVolumesChanged: (Float, Float) -> Unit,
    onBoop: () -> Unit = {},
    availableUpdate: com.daedalusapps.mylittleserver.update.UpdateManifest? = null,
    updateDownloading: Boolean = false,
    updateCheckStatus: String? = null,
    onInstallUpdate: () -> Unit = {},
    onDismissUpdate: () -> Unit = {},
    onIgnoreUpdate: () -> Unit = {},
    onCheckUpdates: () -> Unit = {},
    updateManifestUrl: String = com.daedalusapps.mylittleserver.update.UpdateChecker.DEFAULT_MANIFEST_URL,
    onUpdateManifestUrlChanged: (String) -> Unit = {},
    vacationModeActive: Boolean = false,
    onToggleVacationMode: () -> Unit = {},
    dailyQuests: com.daedalusapps.mylittleserver.sim.DailyQuestState = com.daedalusapps.mylittleserver.sim.DailyQuestState(),
    dailyStreakDays: Int = 0,
    streakFreezes: Int = 0,
    onClaimDailyQuest: (String) -> Unit = {},
    onClaimDailyBonus: () -> Unit = {},
    onReplayTutorial: () -> Unit = {},
    headAccessory: String? = null,
    faceAccessory: String? = null,
    deskAccessory: String? = null,
    canFeedSnack: Boolean = true,
    onFeedSnack: () -> Unit = {},
    notificationPrefs: com.daedalusapps.mylittleserver.notify.NotificationPrefs = com.daedalusapps.mylittleserver.notify.NotificationPrefs(),
    onNotificationPrefsChanged: (com.daedalusapps.mylittleserver.notify.NotificationPrefs) -> Unit = {},
    onSendTestNotification: () -> Unit = {},
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChanged: (ThemeMode) -> Unit = {},
    equippedBackground: String = com.daedalusapps.mylittleserver.save.BackgroundCatalog.DEFAULT_BACKGROUND,
    customBackgroundPath: String? = null,
    feedAnimTrigger: Int = 0,
    consumableInventory: Map<String, Int> = emptyMap(),
    onFeedConsumable: (String) -> Unit = {},
    clusterNodes: List<com.daedalusapps.mylittleserver.sim.RackState> = emptyList(),
    onSwitchNode: (Int) -> Unit = {},
    onAddNode: (String) -> Unit = {},
    onLoadBalance: () -> Unit = {},
    onRetireMaxedNode: () -> Unit = {},
    onOpenSanctuary: () -> Unit = {},
    githubUsername: String = "",
    githubStreakDays: Int = 0,
    onGithubUsernameChanged: (String) -> Unit = {},
    onSyncGithub: () -> Unit = {},
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
) {
    val palette = LocalRackPalette.current
    var showSettings by remember { mutableStateOf(false) }
    var lastSeenStage by remember { mutableIntStateOf(state.stage) }
    var showEvolutionDialog by remember { mutableStateOf(false) }
    if (state.stage > lastSeenStage) {
        lastSeenStage = state.stage
        showEvolutionDialog = true
    }

    Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.border),
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                BackgroundCanvas(backgroundId = equippedBackground, customBackgroundPath = customBackgroundPath, modifier = Modifier.matchParentSize())
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                HeroTextPill {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "${state.name} • Stage ${state.stage}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary,
                                        )
                                        Text(
                                            "${state.credits}c • ${state.temperatureCelsius}°C",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textSecondary,
                                        )
                                        val seasonEvent = com.daedalusapps.mylittleserver.sim.SeasonEngine.currentEvent()
                                        Text(
                                            "${seasonEvent.season.icon} ${seasonEvent.season.label} • ${seasonEvent.title}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.accent,
                                        )
                                        if (githubUsername.isNotBlank()) {
                                            Text(
                                                "GitHub @$githubUsername • ${githubStreakDays}d coding streak",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary,
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                RackieHero(
                                    stage = state.stage,
                                    mood = state.mood,
                                    skin = skin,
                                    temperatureCelsius = state.temperatureCelsius,
                                    thermalPercent = state.meters.getValue(MeterType.THERMAL),
                                    status = state.status,
                                    branch = state.branch,
                                    showBubble = true,
                                    headAccessory = headAccessory,
                                    faceAccessory = faceAccessory,
                                    deskAccessory = deskAccessory,
                                    rackName = state.name,
                                    size = 132.dp,
                                    feedAnimTrigger = feedAnimTrigger,
                                    onBoop = onBoop,
                                )
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = onFeedSnack,
                                    enabled = canFeedSnack,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = palette.surface.copy(alpha = 0.86f),
                                        disabledContainerColor = palette.surface.copy(alpha = 0.72f),
                                    ),
                                ) {
                                    Text(if (canFeedSnack) "Data Packets (+5 XP)" else "Data Packets Cooling Down")
                                }
                                val ownedConsumables = com.daedalusapps.mylittleserver.save.ConsumableCatalog.ITEMS.filter {
                                    (consumableInventory[it.id] ?: 0) > 0
                                }
                                if (ownedConsumables.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ownedConsumables.forEach { item ->
                                            val count = consumableInventory[item.id] ?: 0
                                            OutlinedButton(
                                                onClick = { onFeedConsumable(item.id) },
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = palette.surface.copy(alpha = 0.86f),
                                                ),
                                            ) {
                                                Text("${item.shortName} x$count")
                                            }
                                        }
                                    }
                                }
                                ClusterFamilyShelf(nodes = clusterNodes, skin = skin, onSwitchNode = onSwitchNode)
                            }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Controls & Vitals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            IconButton(onClick = { showSettings = true }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = palette.textPrimary)
                            }
                        }
                        if (state.pendingEvents.isNotEmpty()) {
                            val event = state.pendingEvents.first()
                            Button(onClick = onResolveEvent, modifier = Modifier.fillMaxWidth()) {
                                Text("Resolve Alert: ${event.type.name.replace('_', ' ')}")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MeterCard(title = "Cooling", value = state.meters.getValue(MeterType.THERMAL), modifier = Modifier.weight(1f), onClick = onOpenCooling)
                            MeterCard(title = "Security", value = state.meters.getValue(MeterType.INTEGRITY), modifier = Modifier.weight(1f), onClick = onOpenSecurity)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MeterCard(title = "Storage", value = state.meters.getValue(MeterType.CAPACITY), modifier = Modifier.weight(1f), onClick = onOpenStorage)
                            MeterCard(title = "Power", value = state.meters.getValue(MeterType.STABILITY), modifier = Modifier.weight(1f), onClick = onOpenPower)
                        }
                        DailyTasksCard(
                            dailyQuests = dailyQuests,
                            dailyStreakDays = dailyStreakDays,
                            streakFreezes = streakFreezes,
                            rackName = state.name,
                            onClaimQuest = onClaimDailyQuest,
                            onClaimBonus = onClaimDailyBonus,
                            onQuestTap = { kind, setHint ->
                                when (kind) {
                                    com.daedalusapps.mylittleserver.sim.DailyQuestKind.COOLING -> onOpenCooling()
                                    com.daedalusapps.mylittleserver.sim.DailyQuestKind.SECURITY -> onOpenSecurity()
                                    com.daedalusapps.mylittleserver.sim.DailyQuestKind.STORAGE -> onOpenStorage()
                                    com.daedalusapps.mylittleserver.sim.DailyQuestKind.POWER -> onOpenPower()
                                    com.daedalusapps.mylittleserver.sim.DailyQuestKind.CARE_LOOP -> {
                                        when (state.meters.minByOrNull { it.value }?.key) {
                                            MeterType.THERMAL -> onOpenCooling()
                                            MeterType.INTEGRITY -> onOpenSecurity()
                                            MeterType.CAPACITY -> onOpenStorage()
                                            MeterType.STABILITY -> onOpenPower()
                                            null -> onOpenCooling()
                                        }
                                    }
                                    com.daedalusapps.mylittleserver.sim.DailyQuestKind.BOOP ->
                                        setHint("Tip: Tap ${state.name} above (or Data Packets) to boop!")
                                    com.daedalusapps.mylittleserver.sim.DailyQuestKind.RESOLVE_EVENT ->
                                        if (state.pendingEvents.isNotEmpty()) onResolveEvent()
                                        else setHint("No active alerts yet — they appear over time!")
                                    com.daedalusapps.mylittleserver.sim.DailyQuestKind.KEEP_HEALTHY ->
                                        setHint("Keep all 4 vitals healthy to complete this check-in!")
                                }
                            },
                        )
                        ClusterBar(
                            nodes = clusterNodes,
                            credits = state.credits,
                            onSwitchNode = onSwitchNode,
                            onAddNode = onAddNode,
                            onLoadBalance = onLoadBalance,
                            onRetireMaxedNode = onRetireMaxedNode,
                        )
                        Spacer(Modifier.height(32.dp))
                    }
                }
            } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            // Top Status Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            state.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = palette.surfaceElevated,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, palette.border),
                        ) {
                            Text(
                                if (state.mode == GameMode.HARDCORE) "PROD" else "COZY",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = palette.accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        "Stage ${state.stage} • ${state.xp} XP • ${state.credits}c",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = palette.textSecondary,
                    )
                }
                IconButton(onClick = { showSettings = true }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = palette.textPrimary)
                }
            }

            LinearProgressIndicator(
                progress = { state.stageProgress },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                color = palette.accent,
                trackColor = palette.surfaceElevated,
            )

            Spacer(Modifier.height(12.dp))

            if (availableUpdate != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surfaceElevated),
                    border = BorderStroke(1.dp, palette.accent),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Update Available: v${availableUpdate.versionName}",
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                        )
                        if (!availableUpdate.notes.isNullOrBlank()) {
                            Text(availableUpdate.notes, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onInstallUpdate,
                                enabled = !updateDownloading,
                                modifier = Modifier.weight(1f).height(44.dp),
                            ) {
                                Text(if (updateDownloading) "Downloading..." else "Install Update")
                            }
                            OutlinedButton(
                                onClick = onDismissUpdate,
                                enabled = !updateDownloading,
                                modifier = Modifier.height(44.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    BackgroundCanvas(
                        backgroundId = equippedBackground,
                        customBackgroundPath = customBackgroundPath,
                        modifier = Modifier.matchParentSize(),
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                    RackieHero(
                        stage = state.stage,
                        mood = state.mood,
                        skin = skin,
                        temperatureCelsius = state.temperatureCelsius,
                        thermalPercent = state.meters.getValue(MeterType.THERMAL),
                        status = state.status,
                        branch = state.branch,
                        showBubble = true,
                        headAccessory = headAccessory,
                        faceAccessory = faceAccessory,
                        deskAccessory = deskAccessory,
                        rackName = state.name,
                        feedAnimTrigger = feedAnimTrigger,
                        onBoop = onBoop,
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onFeedSnack,
                        enabled = canFeedSnack,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.surface.copy(alpha = 0.86f),
                            disabledContainerColor = palette.surface.copy(alpha = 0.72f),
                        ),
                    ) {
                        Text(if (canFeedSnack) "Data Packets (+5 XP)" else "Data Packets Cooling Down")
                    }
                    Spacer(Modifier.height(6.dp))
                    val tempColor = when (UiStateMapper.temperatureBand(state.temperatureCelsius)) {
                        TemperatureBand.COOL -> palette.healthy
                        TemperatureBand.WARM -> palette.accent
                        TemperatureBand.HOT -> palette.warning
                        TemperatureBand.CRITICAL -> palette.critical
                    }
                    HeroTextPill(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                Text(
                                    "${state.temperatureCelsius}°C",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = tempColor,
                                )
                                Text(
                                    "Mood: ${state.mood.name.lowercase()}",
                                    fontFamily = FontFamily.Monospace,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    "Up ${state.uptime}",
                                    fontFamily = FontFamily.Monospace,
                                    color = palette.textSecondary,
                                )
                            }
                            if (state.branch != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    SpriteLookup.branchLabel(state.branch),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(SpriteLookup.branchAccentHex(state.branch)),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            if (state.status != RackStatus.HEALTHY) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "STATUS: ${state.status.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = palette.critical,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Pending Event Banner
            if (state.pendingEventCount > 0) {
                val firstEvent = state.pendingEvents.firstOrNull()
                val action = when (firstEvent?.type) {
                    EventType.DUST_BUILDUP -> onOpenCooling
                    EventType.DDOS_WAVE -> onOpenSecurity
                    EventType.TRAFFIC_SPIKE -> onOpenStorage
                    EventType.BROWNOUT -> onOpenPower
                    null -> onResolveEvent
                }
                Button(
                    onClick = action,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.warning),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(
                        "Alert: ${firstEvent?.type?.name?.lowercase()?.replace('_', ' ') ?: "action"} (${state.pendingEventCount}) — Tap to Fix",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            DailyTasksCard(
                dailyQuests = dailyQuests,
                dailyStreakDays = dailyStreakDays,
                streakFreezes = streakFreezes,
                rackName = state.name,
                onClaimQuest = onClaimDailyQuest,
                onClaimBonus = onClaimDailyBonus,
                onQuestTap = { kind, setHint ->
                    when (kind) {
                        com.daedalusapps.mylittleserver.sim.DailyQuestKind.COOLING -> onOpenCooling()
                        com.daedalusapps.mylittleserver.sim.DailyQuestKind.SECURITY -> onOpenSecurity()
                        com.daedalusapps.mylittleserver.sim.DailyQuestKind.STORAGE -> onOpenStorage()
                        com.daedalusapps.mylittleserver.sim.DailyQuestKind.POWER -> onOpenPower()
                        com.daedalusapps.mylittleserver.sim.DailyQuestKind.CARE_LOOP -> {
                            when (state.meters.minByOrNull { it.value }?.key) {
                                MeterType.THERMAL -> onOpenCooling()
                                MeterType.INTEGRITY -> onOpenSecurity()
                                MeterType.CAPACITY -> onOpenStorage()
                                MeterType.STABILITY -> onOpenPower()
                                null -> onOpenCooling()
                            }
                        }
                        com.daedalusapps.mylittleserver.sim.DailyQuestKind.BOOP ->
                            setHint("Tip: Tap ${state.name} above (or RAM Snack) to boop!")
                        com.daedalusapps.mylittleserver.sim.DailyQuestKind.RESOLVE_EVENT ->
                            if (state.pendingEvents.isNotEmpty()) onResolveEvent()
                            else setHint("No active alerts yet — they appear over time!")
                        com.daedalusapps.mylittleserver.sim.DailyQuestKind.KEEP_HEALTHY ->
                            setHint("Keep all 4 vitals healthy to complete this check-in!")
                    }
                },
            )
            Spacer(Modifier.height(10.dp))

            // 2x2 Care Loop Meter Grid (Lower 70% one-handed zone)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MeterCard(
                    title = "Cooling",
                    value = state.meters.getValue(MeterType.THERMAL),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenCooling,
                )
                MeterCard(
                    title = "Security",
                    value = state.meters.getValue(MeterType.INTEGRITY),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSecurity,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MeterCard(
                    title = "Storage",
                    value = state.meters.getValue(MeterType.CAPACITY),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenStorage,
                )
                MeterCard(
                    title = "Power",
                    value = state.meters.getValue(MeterType.STABILITY),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenPower,
                )
            }

            Spacer(Modifier.height(12.dp))
            ClusterBar(
                nodes = clusterNodes,
                credits = state.credits,
                onSwitchNode = onSwitchNode,
                onAddNode = onAddNode,
                onLoadBalance = onLoadBalance,
                onRetireMaxedNode = onRetireMaxedNode,
            )
            Spacer(Modifier.height(24.dp))
        }
            }
        }
    }

    if (showSettings) {
        ModalBottomSheet(onDismissRequest = { showSettings = false }) {
            var showSensitive by remember { mutableStateOf(false) }
            val maskTransform = if (showSensitive) {
                androidx.compose.ui.text.input.VisualTransformation.None
            } else {
                androidx.compose.ui.text.input.PasswordVisualTransformation()
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Settings & Rack Info", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("SFX Volume: ${(sfxVolume * 100).toInt()}%", fontFamily = FontFamily.Monospace)
                Slider(value = sfxVolume, onValueChange = { onVolumesChanged(it, 0f) })
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { onVolumesChanged(0f, 0f) }) { Text("Mute") }
                }
                Text("Best Uptime: ${state.bestUptime}  •  Parts Installed: ${state.ownedPartsCount}/5", style = MaterialTheme.typography.bodySmall)
                if (state.badges.isNotEmpty()) {
                    val badgeNames = state.badges.mapNotNull { id -> Badge.entries.firstOrNull { it.id == id }?.title }
                    Text("Badges: ${badgeNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                }
                if (state.mode == GameMode.HARDCORE) {
                    OutlinedButton(onClick = onToggleVacationMode, modifier = Modifier.fillMaxWidth()) {
                        Text(if (vacationModeActive) "Vacation Mode: ON (Tap to Resume)" else "Vacation Mode: OFF (Pause Decay)")
                    }
                }

                Text("Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemeMode.entries.forEach { modeOption ->
                        androidx.compose.material3.FilterChip(
                            selected = themeMode == modeOption,
                            onClick = { onThemeModeChanged(modeOption) },
                            label = { Text(modeOption.label) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Notifications", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    androidx.compose.material3.Switch(
                        checked = notificationPrefs.enabled,
                        onCheckedChange = { onNotificationPrefsChanged(notificationPrefs.copy(enabled = it)) },
                    )
                }
                if (notificationPrefs.enabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        com.daedalusapps.mylittleserver.notify.NotificationFrequency.entries.forEach { freq ->
                            androidx.compose.material3.FilterChip(
                                selected = notificationPrefs.frequency == freq,
                                onClick = { onNotificationPrefsChanged(notificationPrefs.copy(frequency = freq)) },
                                label = { Text(freq.name.lowercase()) },
                            )
                        }
                    }
                    TextButton(onClick = onSendTestNotification) { Text("Send Test Notification") }
                }

                Text("Server Lifecycle Preview", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = palette.surfaceElevated),
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            listOf(1 to "S1 Mini", 2 to "S2 Tower", 3 to "S3 Blade", 4 to "S4 Cluster").forEach { (st, lbl) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    RackieHero(stage = st, mood = Mood.HAPPY, skin = skin, size = 46.dp, rackName = lbl)
                                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                }
                            }
                        }
                        Text(
                            "Grow from Mini-PC to Stage 4, run 4-node Clusters, or retire legends to the Sanctuary.",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            showSettings = false
                            onReplayTutorial()
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Replay Tutorial") }
                    OutlinedButton(
                        onClick = {
                            showSettings = false
                            onOpenSanctuary()
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Sanctuary") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Show Sensitive Fields", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    androidx.compose.material3.Switch(checked = showSensitive, onCheckedChange = { showSensitive = it })
                }
                var urlDraft by remember(updateManifestUrl) { mutableStateOf(updateManifestUrl) }
                OutlinedTextField(
                    value = urlDraft,
                    onValueChange = { urlDraft = it },
                    label = { Text("Update Manifest URL (HTTPS)") },
                    visualTransformation = maskTransform,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onUpdateManifestUrlChanged(urlDraft) }) { Text("Save URL") }
                    TextButton(onClick = {
                        val def = com.daedalusapps.mylittleserver.update.UpdateChecker.DEFAULT_MANIFEST_URL
                        urlDraft = def
                        onUpdateManifestUrlChanged(def)
                    }) { Text("Reset URL") }
                    TextButton(onClick = onCheckUpdates) { Text("Check") }
                }
                if (updateCheckStatus != null) {
                    Text(updateCheckStatus, style = MaterialTheme.typography.labelSmall, color = palette.accent)
                }
                if (availableUpdate != null) {
                    Button(
                        onClick = {
                            showSettings = false
                            onInstallUpdate()
                        },
                        enabled = !updateDownloading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (updateDownloading) "Downloading..."
                            else "Upgrade to v${availableUpdate.versionName}",
                        )
                    }
                }

                var ghDraft by remember(githubUsername) { mutableStateOf(githubUsername) }
                OutlinedTextField(
                    value = ghDraft,
                    onValueChange = { ghDraft = it },
                    label = { Text("GitHub Username (public activity)") },
                    visualTransformation = maskTransform,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(onClick = { onGithubUsernameChanged(ghDraft); onSyncGithub() }) { Text("Save & Sync GitHub") }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExportBackup, modifier = Modifier.weight(1f)) { Text("Export Backup") }
                    OutlinedButton(onClick = onImportBackup, modifier = Modifier.weight(1f)) { Text("Import Backup") }
                }
                Text("My Little Server v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (availableUpdate != null) {
        AlertDialog(
            onDismissRequest = { if (!updateDownloading) onDismissUpdate() },
            title = { Text("Update Available: v${availableUpdate.versionName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("A new version of My Little Server is ready to install (currently v${BuildConfig.VERSION_NAME}).")
                    if (!availableUpdate.notes.isNullOrBlank()) {
                        Text(availableUpdate.notes, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                }
            },
            confirmButton = {
                Button(onClick = onInstallUpdate, enabled = !updateDownloading) {
                    Text(if (updateDownloading) "Downloading..." else "Upgrade")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onIgnoreUpdate, enabled = !updateDownloading) {
                        Text("Ignore Version")
                    }
                    TextButton(onClick = onDismissUpdate, enabled = !updateDownloading) {
                        Text("Later")
                    }
                }
            },
        )
    }

    if (showEvolutionDialog) {
        AlertDialog(
            onDismissRequest = { showEvolutionDialog = false },
            title = { Text("Hardware Evolved!") },
            text = {
                val branchText = state.branch?.let { "\nBranch: ${SpriteLookup.branchLabel(it)}" } ?: ""
                Text("${state.name} reached Stage ${state.stage}!$branchText")
            },
            confirmButton = {
                Button(onClick = { showEvolutionDialog = false }) { Text("Awesome") }
            },
        )
    }
}

@Composable
private fun MeterCard(
    title: String,
    value: Double,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalRackPalette.current
    val color = when {
        value >= 60.0 -> palette.healthy
        value >= 25.0 -> palette.warning
        else -> palette.critical
    }
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Text("${value.toInt()}%", fontFamily = FontFamily.Monospace, color = color, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.surfaceElevated),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((value / 100.0).toFloat().coerceIn(0f, 1f))
                        .height(8.dp)
                        .background(color),
                )
            }
        }
    }
}

@Composable
private fun DailyTasksCard(
    dailyQuests: com.daedalusapps.mylittleserver.sim.DailyQuestState,
    dailyStreakDays: Int,
    streakFreezes: Int,
    rackName: String,
    onClaimQuest: (String) -> Unit,
    onClaimBonus: () -> Unit,
    onQuestTap: (com.daedalusapps.mylittleserver.sim.DailyQuestKind, (String) -> Unit) -> Unit = { _, _ -> },
) {
    val palette = LocalRackPalette.current
    if (dailyQuests.quests.isEmpty()) return
    val allDone = dailyQuests.allClaimed && dailyQuests.bonusClaimed
    var expanded by remember(allDone) { mutableStateOf(!allDone) }
    var selectedHint by remember { mutableStateOf<String?>(null) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (allDone) "Daily Tasks ✓" else "Daily Tasks",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (allDone) palette.healthy else palette.textPrimary,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${dailyStreakDays}d streak" + if (streakFreezes > 0) " • ${streakFreezes}x freeze" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Minimize" else "Expand",
                        tint = palette.textSecondary,
                    )
                }
            }
            if (expanded) {
                if (selectedHint != null) {
                    Text(
                        selectedHint!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        modifier = Modifier.clickable { selectedHint = null },
                    )
                }
                dailyQuests.quests.forEach { quest ->
                    val rowModifier = if (!quest.isComplete && !quest.claimed) {
                        Modifier.fillMaxWidth().clickable { onQuestTap(quest.kind) { selectedHint = it } }
                    } else {
                        Modifier.fillMaxWidth()
                    }
                    Row(
                        modifier = rowModifier,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                com.daedalusapps.mylittleserver.sim.DailyQuestEngine.displayTitle(quest, rackName),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary,
                            )
                            Text(
                                com.daedalusapps.mylittleserver.sim.DailyQuestEngine.howTo(quest.kind, rackName),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                            )
                            Text(
                                "${quest.progress}/${quest.target} • +${quest.rewardCredits}c",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                            )
                        }
                        when {
                            quest.claimed -> Text("Claimed", style = MaterialTheme.typography.labelSmall, color = palette.healthy)
                            quest.isComplete -> Button(onClick = { onClaimQuest(quest.id) }) { Text("Claim") }
                            else -> Text("Go ›", style = MaterialTheme.typography.labelSmall, color = palette.accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (dailyQuests.allClaimed) {
                    Button(
                        onClick = onClaimBonus,
                        enabled = !dailyQuests.bonusClaimed,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (dailyQuests.bonusClaimed) {
                                "Daily Bonus Chest Claimed"
                            } else {
                                "Claim Bonus Chest (+${com.daedalusapps.mylittleserver.sim.DailyQuestEngine.BONUS_CHEST_CREDITS}c)"
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClusterBar(
    nodes: List<com.daedalusapps.mylittleserver.sim.RackState>,
    credits: Int,
    onSwitchNode: (Int) -> Unit,
    onAddNode: (String) -> Unit,
    onLoadBalance: () -> Unit,
    onRetireMaxedNode: () -> Unit,
) {
    val palette = LocalRackPalette.current
    if (nodes.isEmpty()) return
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.border),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Cluster (${nodes.size}/${com.daedalusapps.mylittleserver.sim.ClusterEngine.MAX_CLUSTER_SIZE})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                )
                if (nodes.size < com.daedalusapps.mylittleserver.sim.ClusterEngine.MAX_CLUSTER_SIZE) {
                    TextButton(
                        onClick = { onAddNode("Node-${nodes.size + 1}") },
                        enabled = credits >= com.daedalusapps.mylittleserver.sim.ClusterEngine.ADD_NODE_COST,
                    ) {
                        Text("+ Node (${com.daedalusapps.mylittleserver.sim.ClusterEngine.ADD_NODE_COST}c)")
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                nodes.forEachIndexed { idx, node ->
                    androidx.compose.material3.FilterChip(
                        selected = idx == 0,
                        onClick = { onSwitchNode(idx) },
                        label = { Text("${node.name} S${node.stage}") },
                    )
                }
            }
            if (nodes.size >= 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onLoadBalance, modifier = Modifier.weight(1f)) {
                        Text("⚖ Load Balance")
                    }
                    if (nodes.first().stage >= 4) {
                        OutlinedButton(onClick = onRetireMaxedNode, modifier = Modifier.weight(1f)) {
                            Text("Retire S4")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClusterFamilyShelf(
    nodes: List<com.daedalusapps.mylittleserver.sim.RackState>,
    skin: String,
    onSwitchNode: (Int) -> Unit,
) {
    if (nodes.size <= 1) return
    val palette = LocalRackPalette.current
    Spacer(Modifier.height(8.dp))
    Text(
        "Cluster Family (tap to focus)",
        style = MaterialTheme.typography.labelSmall,
        color = palette.textSecondary,
    )
    Spacer(Modifier.height(4.dp))
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        nodes.drop(1).forEachIndexed { idx, node ->
            val nodeIndex = idx + 1
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSwitchNode(nodeIndex) }.padding(4.dp),
            ) {
                RackieHero(
                    stage = node.stage,
                    mood = UiStateMapper.mood(node),
                    skin = skin,
                    status = node.status,
                    branch = node.branch,
                    size = 52.dp,
                    rackName = node.name,
                    onBoop = { onSwitchNode(nodeIndex) },
                )
                Text(
                    "${node.name} S${node.stage}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun HeroTextPill(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = LocalRackPalette.current
    Surface(
        modifier = modifier,
        color = palette.surface.copy(alpha = 0.86f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, palette.border.copy(alpha = 0.6f)),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}
