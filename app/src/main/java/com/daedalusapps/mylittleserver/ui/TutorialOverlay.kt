package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.save.SaveData

enum class TutorialStep(val title: String, val body: String) {
    MEET_RACKIE(
        "Meet Rackie!",
        "Tap Rackie anytime for a friendly boop, haptic feedback, and a happy chirp.",
    ),
    VITALS_AND_MOOD(
        "Vitals & Mood",
        "Keep Cooling, Security, Storage, and Power healthy so Rackie stays cool, happy, and earning XP.",
    ),
    CARE_LOOPS(
        "Care Mini-Games",
        "Tap any of the 4 meter cards to launch its mini-game: dust vents, zap DDoS packets, clear logs, or snap power cables.",
    ),
    DAILY_TASKS(
        "Daily Tasks & Streaks",
        "Complete 3 daily tasks for bonus Compute Credits, unlock the Bonus Chest, and build your daily check-in streak.",
    ),
    SHOP_AND_UPGRADES(
        "Shop & Upgrades",
        "Spend Compute Credits in the Shop on hardware parts, chassis skins, and Streak Freezes.",
    ),
    SETTINGS_AND_WIDGETS(
        "Settings & Widgets",
        "Open Settings anytime to replay this tutorial, tune audio, or add Rackie's home screen widget.",
    ),
    ;

    fun titleFor(rackName: String): String = title.replace("Rackie", rackName)
    fun bodyFor(rackName: String): String = body.replace("Rackie", rackName)
}

data class TutorialState(
    val active: Boolean = false,
    val stepIndex: Int = 0,
) {
    val currentStep: TutorialStep
        get() = TutorialStep.entries[stepIndex.coerceIn(0, TutorialStep.entries.lastIndex)]
    val isFirst: Boolean get() = stepIndex <= 0
    val isLast: Boolean get() = stepIndex >= TutorialStep.entries.lastIndex
}

object TutorialController {
    fun shouldAutoStart(save: SaveData): Boolean =
        !save.tutorialCompleted && save.rack.totalCareSessions == 0

    fun start(): TutorialState = TutorialState(active = true, stepIndex = 0)

    fun next(state: TutorialState): TutorialState =
        if (state.isLast) TutorialState(active = false, stepIndex = 0)
        else state.copy(stepIndex = state.stepIndex + 1)

    fun back(state: TutorialState): TutorialState =
        state.copy(stepIndex = (state.stepIndex - 1).coerceAtLeast(0))

    fun skip(): TutorialState = TutorialState(active = false, stepIndex = 0)
}

@Composable
fun TutorialOverlay(
    state: TutorialState,
    rackName: String = "your server",
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
) {
    if (!state.active) return
    val palette = LocalRackPalette.current
    val step = state.currentStep

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surfaceElevated),
            border = BorderStroke(1.5.dp, palette.accent),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Step ${state.stepIndex + 1} of ${TutorialStep.entries.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onSkip) {
                        Text("Skip", color = palette.textSecondary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    step.titleFor(rackName),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    step.bodyFor(rackName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TutorialStep.entries.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (idx == state.stepIndex) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (idx == state.stepIndex) palette.accent else palette.border),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!state.isFirst) {
                        OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                            Text("Back")
                        }
                    }
                    Button(onClick = onNext, modifier = Modifier.weight(1f)) {
                        Text(if (state.isLast) "Done" else "Next")
                    }
                }
            }
        }
    }
}
