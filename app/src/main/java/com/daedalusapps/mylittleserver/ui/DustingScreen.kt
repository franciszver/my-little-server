package com.daedalusapps.mylittleserver.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.audio.Sfx
import com.daedalusapps.mylittleserver.loops.DustingSession
import kotlinx.coroutines.delay

@Composable
fun DustingScreen(
    session: DustingSession,
    onPlaySfx: (Sfx) -> Unit = {},
    onDone: () -> Unit,
) {
    val palette = LocalRackPalette.current
    val haptics = LocalHapticFeedback.current
    var tapAlternative by remember { mutableStateOf(false) }
    var coverageTick by remember { mutableIntStateOf(0) }
    var airHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var fanReseated by remember { mutableStateOf(false) }
    var fanAngle by remember { mutableFloatStateOf(18f) }

    val coverage = remember(coverageTick) { session.coverage() }

    // Live compressed-air hold ticker
    LaunchedEffect(airHolding) {
        if (!airHolding) {
            holdProgress = 0f
            return@LaunchedEffect
        }
        val start = System.currentTimeMillis()
        while (airHolding) {
            val held = System.currentTimeMillis() - start
            holdProgress = (held / DustingSession.AIR_CAN_FULL_HOLD_MS.toFloat()).coerceIn(0f, 1f)
            if (held >= DustingSession.AIR_CAN_FULL_HOLD_MS) {
                session.airCanHoldMs(DustingSession.AIR_CAN_FULL_HOLD_MS)
                coverageTick++
                onPlaySfx(Sfx.AIR_BLAST)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                airHolding = false
                break
            }
            delay(32L)
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text("Cooling & Dusting", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Text(
                "Coverage: ${(coverage * 100).toInt()}%",
                fontFamily = FontFamily.Monospace,
                color = palette.accent,
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { coverage.toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = palette.accent,
                trackColor = palette.surfaceElevated,
            )
            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { tapAlternative = !tapAlternative },
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text(if (tapAlternative) "Mode: Tap Alternative (Tap bunnies)" else "Mode: Scrubbing (Drag across vents)")
            }

            Spacer(Modifier.height(10.dp))

            // Intake Vent 4x3 Grid
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .padding(10.dp)
                        .pointerInput(tapAlternative) {
                            if (!tapAlternative) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val col = ((change.position.x / size.width) * 4).toInt().coerceIn(0, 3)
                                    val row = ((change.position.y / size.height) * 3).toInt().coerceIn(0, 2)
                                    val idx = row * 4 + col
                                    if (!session.isScrubbed(idx)) {
                                        session.scrubZone(idx)
                                        coverageTick++
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            }
                        },
                ) {
                    val cols = 4
                    val rows = 3
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                for (c in 0 until cols) {
                                    val zone = r * cols + c
                                    val cleared = remember(coverageTick) { session.isScrubbed(zone) }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (cleared) palette.healthy.copy(alpha = 0.25f) else palette.surfaceElevated)
                                            .then(
                                                if (tapAlternative) {
                                                    Modifier.pointerInput(zone) {
                                                        detectTapGestures {
                                                            if (!session.isScrubbed(zone)) {
                                                                session.tapZone(zone)
                                                                coverageTick++
                                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (cleared) {
                                            Text(
                                                text = "✨",
                                                fontWeight = FontWeight.Bold,
                                                color = palette.healthy,
                                            )
                                        } else {
                                            Canvas(modifier = Modifier.size(34.dp)) {
                                                val puff = Color(0xFFB8ADA1)
                                                drawCircle(puff, radius = size.minDimension * 0.34f)
                                                drawCircle(puff, radius = size.minDimension * 0.15f, center = Offset(size.width * 0.30f, size.height * 0.22f))
                                                drawCircle(puff, radius = size.minDimension * 0.15f, center = Offset(size.width * 0.70f, size.height * 0.22f))
                                                drawCircle(Color(0xFF3E342D), radius = 2.dp.toPx(), center = Offset(size.width * 0.40f, size.height * 0.48f))
                                                drawCircle(Color(0xFF3E342D), radius = 2.dp.toPx(), center = Offset(size.width * 0.60f, size.height * 0.48f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Compressed Air Can
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (airHolding) palette.accent else palette.surfaceElevated)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown()
                            airHolding = true
                            val up = waitForUpOrCancellation()
                            if (up != null && airHolding) {
                                val elapsed = (holdProgress * DustingSession.AIR_CAN_FULL_HOLD_MS).toLong()
                                if (elapsed > 150L) {
                                    session.airCanHoldMs(elapsed)
                                    coverageTick++
                                    onPlaySfx(Sfx.AIR_BLAST)
                                }
                            }
                            airHolding = false
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (airHolding) "Blasting air... ${(holdProgress * 100).toInt()}%"
                    else "Hold for Compressed Air (1.5s)",
                    fontWeight = FontWeight.SemiBold,
                    color = if (airHolding) Color.White else palette.textPrimary,
                )
            }
            if (airHolding) {
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { holdProgress },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = palette.accent,
                )
            }

            Spacer(Modifier.height(12.dp))

            // Fan Reseat (Two-finger pinch/rotate or Tap Alternative)
            val animatedAngle by animateFloatAsState(
                targetValue = if (fanReseated) 0f else fanAngle,
                label = "fanAngle",
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                border = BorderStroke(1.dp, palette.border),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(64.dp)
                            .pointerInput(Unit) {
                                detectTransformGestures { _, _, zoom, rotation ->
                                    if (!fanReseated && (kotlin.math.abs(rotation) > 5f || kotlin.math.abs(zoom - 1f) > 0.08f)) {
                                        fanAngle += rotation
                                        session.reseatFan()
                                        fanReseated = true
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                }
                            },
                    ) {
                        rotate(animatedAngle) {
                            drawCircle(
                                color = if (fanReseated) palette.healthy else palette.warning,
                                radius = size.minDimension * 0.42f,
                            )
                            drawLine(
                                color = palette.background,
                                start = Offset(size.width * 0.2f, size.height * 0.5f),
                                end = Offset(size.width * 0.8f, size.height * 0.5f),
                                strokeWidth = 4.dp.toPx(),
                            )
                            drawLine(
                                color = palette.background,
                                start = Offset(size.width * 0.5f, size.height * 0.2f),
                                end = Offset(size.width * 0.5f, size.height * 0.8f),
                                strokeWidth = 4.dp.toPx(),
                            )
                        }
                    }
                    Spacer(Modifier.size(12.dp))
                    Button(
                        onClick = {
                            session.reseatFan()
                            fanReseated = true
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        enabled = !fanReseated,
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text(if (fanReseated) "Fan Reseated" else "Pinch Fan or Tap to Reseat")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Finish Cooling", fontWeight = FontWeight.Bold)
            }
        }
    }
}
