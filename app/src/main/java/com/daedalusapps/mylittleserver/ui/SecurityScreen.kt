package com.daedalusapps.mylittleserver.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.audio.Sfx
import com.daedalusapps.mylittleserver.loops.PacketWave
import com.daedalusapps.mylittleserver.loops.PatchSwipe
import kotlinx.coroutines.delay

@Composable
fun SecurityScreen(
    wave: PacketWave,
    swipe: PatchSwipe,
    onPlaySfx: (Sfx) -> Unit = {},
    onDone: (waveElapsedMs: Long) -> Unit,
) {
    val palette = LocalRackPalette.current
    val haptics = LocalHapticFeedback.current
    var nowMs by remember { mutableLongStateOf(0L) }
    var blockedCount by remember { mutableIntStateOf(0) }
    var swipeProgress by remember { mutableFloatStateOf(swipe.progress.toFloat()) }
    var rebooting by remember { mutableStateOf(false) }
    var rebootProgress by remember { mutableFloatStateOf(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "secPulse")
    val orbPulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orbPulse",
    )

    // 60 FPS wave ticker
    LaunchedEffect(Unit) {
        val start = System.currentTimeMillis()
        while (nowMs < 11_000L) {
            nowMs = System.currentTimeMillis() - start
            wave.expireUpTo(nowMs)
            delay(16L)
        }
    }

    // Service reboot animation after patch swipe completes
    LaunchedEffect(rebooting) {
        if (!rebooting) return@LaunchedEffect
        while (rebootProgress < 1f) {
            rebootProgress = (rebootProgress + 0.08f).coerceAtMost(1f)
            delay(40L)
        }
        onDone(nowMs)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Patching & Security", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Text(
                    "Blocked $blockedCount/${wave.packets.size} • Missed ${wave.missed.size}",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (wave.missed.isEmpty()) palette.healthy else palette.warning,
                )
            }
            Spacer(Modifier.height(10.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(14.dp)),
            ) {
                val laneWidth = maxWidth / 4f
                // Subtle vertical lane grid lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (i in 1..3) {
                        val x = size.width * (i / 4f)
                        drawLine(
                            color = palette.border.copy(alpha = 0.45f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height - 32.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                }

                for (packet in wave.packets) {
                    val isBlocked = packet.id in wave.blocked
                    val isMissed = packet.id in wave.missed
                    val visible = !isBlocked && !isMissed && nowMs >= packet.arriveMs - 2_000L && nowMs <= packet.arriveMs + PacketWave.GRACE_MS
                    if (visible) {
                        val travelFraction = ((nowMs - (packet.arriveMs - 2_000L)) / 2_000f).coerceIn(0f, 1f)
                        val yDp = (10f + travelFraction * 195f).dp
                        val xDp = laneWidth * packet.lane + (laneWidth - 48.dp) / 2f
                        Box(
                            modifier = Modifier
                                .offset(x = xDp, y = yDp)
                                .size((48f * orbPulse).dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFFFCA5A5), palette.critical),
                                    ),
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                .pointerInput(packet.id) {
                                    detectTapGestures {
                                        if (wave.tap(packet.id, nowMs)) {
                                            blockedCount = wave.blocked.size
                                            onPlaySfx(Sfx.PACKET_ZAP)
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("PKT", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.healthy.copy(alpha = 0.85f), palette.healthy, palette.healthy.copy(alpha = 0.85f)),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("FIREWALL SHIELD", fontFamily = FontFamily.Monospace, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("Swipe right to apply security patch:", color = palette.textPrimary, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceElevated)
                    .border(1.dp, if (swipe.complete) palette.healthy else palette.border, RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            swipeProgress = swipe.advanceFromDrag(dragAmount, size.width.toFloat()).toFloat()
                            change.consume()
                            if (swipe.complete && !rebooting) {
                                onPlaySfx(Sfx.POST_BEEP)
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                rebooting = true
                            }
                        }
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                val trackWidth = maxWidth
                val thumbSize = 46.dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth(swipeProgress)
                        .height(54.dp)
                        .background(if (swipe.complete) palette.healthy else palette.accent.copy(alpha = 0.85f)),
                )
                Box(
                    modifier = Modifier
                        .offset(x = ((trackWidth - thumbSize - 8.dp) * swipeProgress) + 4.dp)
                        .size(thumbSize)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (swipe.complete) "✓" else ">>>",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (swipe.complete) palette.healthy else palette.accent,
                    )
                }
                Text(
                    if (swipe.complete) "Patch Confirmed! ✓" else "Swipe right to patch",
                    modifier = Modifier.align(Alignment.Center),
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                )
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    swipe.advance(1.0)
                    swipeProgress = 1f
                    rebooting = true
                },
                enabled = !rebooting,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("Tap Alternative: Apply Patch")
            }

            if (rebooting) {
                Spacer(Modifier.height(10.dp))
                Text("Rebooting services (systemd, sshd, firewalld)...", fontFamily = FontFamily.Monospace, color = palette.accent)
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(progress = { rebootProgress }, modifier = Modifier.fillMaxWidth().height(8.dp))
            }
        }
    }
}
