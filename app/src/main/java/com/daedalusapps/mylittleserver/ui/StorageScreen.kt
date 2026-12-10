package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.audio.Sfx
import com.daedalusapps.mylittleserver.loops.DefragPuzzle
import com.daedalusapps.mylittleserver.loops.LogIncinerator
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun StorageScreen(
    incinerator: LogIncinerator,
    puzzle: DefragPuzzle,
    capacityPercent: Int,
    onFlickLog: (Int) -> Unit,
    onPlaceBlock: (Int, Int) -> Boolean,
    onPlaySfx: (Sfx) -> Unit = {},
    onDone: () -> Unit,
) {
    val palette = LocalRackPalette.current
    val haptics = LocalHapticFeedback.current
    var flickCount by remember { mutableIntStateOf(0) }
    var placedTick by remember { mutableIntStateOf(0) }
    var defragSecondsLeft by remember { mutableIntStateOf(5) }

    LaunchedEffect(Unit) {
        while (defragSecondsLeft > 0 && !puzzle.solved) {
            delay(1000L)
            defragSecondsLeft--
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = palette.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text("Storage & Logs", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Text("Capacity: ${capacityPercent}%", fontFamily = FontFamily.Monospace, color = palette.accent)
            Spacer(Modifier.height(12.dp))

            Text("Drag bloated logs down into /dev/null (or tap):", color = palette.textPrimary)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (logId in 0 until 5) {
                    val burned = remember(flickCount) { incinerator.isBurned(logId) }
                    var dragY by remember(logId) { mutableFloatStateOf(0f) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .offset { IntOffset(0, dragY.roundToInt()) }
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (burned) palette.surfaceElevated else palette.warning)
                            .pointerInput(logId, burned) {
                                if (!burned) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (dragY > 36f) {
                                                onFlickLog(logId)
                                                flickCount++
                                                onPlaySfx(Sfx.LOG_WHOOSH)
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            dragY = 0f
                                        },
                                        onDragCancel = { dragY = 0f },
                                    ) { change, dragAmount ->
                                        change.consume()
                                        dragY = (dragY + dragAmount.y).coerceIn(0f, 90f)
                                    }
                                }
                            }
                            .pointerInput(logId, burned) {
                                if (!burned) {
                                    detectTapGestures {
                                        onFlickLog(logId)
                                        flickCount++
                                        onPlaySfx(Sfx.LOG_WHOOSH)
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (burned) "null" else ".log",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (burned) palette.textSecondary else Color.White,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = palette.surfaceElevated),
                border = BorderStroke(1.dp, palette.border),
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(40.dp), contentAlignment = Alignment.Center) {
                    Text("/dev/null  (burned $flickCount/5)", fontFamily = FontFamily.Monospace, color = palette.textSecondary)
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Defrag blocks into contiguous rows:", color = palette.textPrimary)
                Text("${defragSecondsLeft}s", fontFamily = FontFamily.Monospace, color = palette.warning, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))

            for (r in 0 until puzzle.rowCount) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (c in 0 until puzzle.colCount) {
                        val filled = remember(placedTick) { c < puzzle.filledInRow(r) }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (filled) palette.healthy else palette.surfaceElevated)
                                .pointerInput(r, c) {
                                    detectTapGestures {
                                        if (onPlaceBlock(r, c)) {
                                            placedTick++
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (filled) "BLK" else "[]",
                                fontFamily = FontFamily.Monospace,
                                color = if (filled) Color.White else palette.textSecondary,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text(if (puzzle.solved) "Defrag Complete — Finish" else "Finish Storage", fontWeight = FontWeight.Bold)
            }
        }
    }
}
