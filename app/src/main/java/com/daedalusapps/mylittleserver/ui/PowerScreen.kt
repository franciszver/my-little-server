package com.daedalusapps.mylittleserver.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.audio.Sfx
import com.daedalusapps.mylittleserver.loops.CablePuzzle
import com.daedalusapps.mylittleserver.loops.CableShape
import com.daedalusapps.mylittleserver.loops.CableType
import com.daedalusapps.mylittleserver.loops.CrankSession

@Composable
fun PowerScreen(
    puzzle: CablePuzzle,
    crank: CrankSession,
    stabilityPercent: Int,
    hasBrownout: Boolean = false,
    onSnap: (CableType, String) -> Boolean,
    onCrank: () -> Unit,
    onPlaySfx: (Sfx) -> Unit = {},
    onDone: () -> Unit,
) {
    val palette = LocalRackPalette.current
    val haptics = LocalHapticFeedback.current
    var snapped by remember { mutableStateOf(puzzle.connected.toSet()) }
    var selectedCable by remember { mutableStateOf<CableType?>(null) }
    var draggingCable by remember { mutableStateOf<CableType?>(null) }
    var dragFingerBoardPos by remember { mutableStateOf<Offset?>(null) }
    var crankTaps by remember { mutableIntStateOf(0) }
    var blackoutActive by remember { mutableStateOf(hasBrownout) }
    val shuffledPorts = remember { CableType.entries.reversed() }

    var boardRootTopLeft by remember { mutableStateOf(Offset.Zero) }
    val cableAnchors = remember { mutableStateMapOf<CableType, Offset>() }
    val portAnchors = remember { mutableStateMapOf<CableType, Offset>() }
    val portBounds = remember { mutableStateMapOf<CableType, Rect>() }

    val pulseTransition = rememberInfiniteTransition(label = "cableEnergy")
    val energyPhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "energyPhase",
    )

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
                Text("Cables & Power", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Text(
                    if (snapped.size == CableType.entries.size) "All 4 Locked! ⚡" else "Connected ${snapped.size}/4",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (snapped.size == CableType.entries.size) palette.healthy else palette.accent,
                )
            }
            Text("Stability: ${stabilityPercent}%", fontFamily = FontFamily.Monospace, color = palette.accent)
            Spacer(Modifier.height(10.dp))

            Text("Drag a cable to its matching port (or tap cable then port):", color = palette.textPrimary)
            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        boardRootTopLeft = coords.boundsInRoot().topLeft
                    },
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (cable in CableType.entries) {
                            val isSnapped = cable in snapped
                            val isSelected = selectedCable == cable || draggingCable == cable
                            CableGlyph(
                                cable = cable,
                                snapped = isSnapped,
                                selected = isSelected,
                                onPositioned = { rect ->
                                    val localRightCenter = Offset(
                                        x = rect.right - boardRootTopLeft.x,
                                        y = rect.center.y - boardRootTopLeft.y,
                                    )
                                    cableAnchors[cable] = localRightCenter
                                },
                                onTap = { if (!isSnapped) selectedCable = cable },
                                onDragStart = {
                                    if (!isSnapped) {
                                        draggingCable = cable
                                        selectedCable = cable
                                        dragFingerBoardPos = cableAnchors[cable]
                                    }
                                },
                                onDragDelta = { delta ->
                                    dragFingerBoardPos = (dragFingerBoardPos ?: cableAnchors[cable] ?: Offset.Zero) + delta
                                },
                                onDragEnd = {
                                    val active = draggingCable
                                    val finger = dragFingerBoardPos
                                    if (active != null && finger != null) {
                                        val rootPos = finger + boardRootTopLeft
                                        val hitPort = portBounds.entries.firstOrNull { (_, r) ->
                                            r.inflate(24f).contains(rootPos)
                                        }?.key
                                        if (hitPort != null) {
                                            if (onSnap(active, hitPort.color)) {
                                                snapped = snapped + active
                                                selectedCable = null
                                                onPlaySfx(Sfx.CABLE_SNAP)
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            } else {
                                                onPlaySfx(Sfx.ERROR_BUZZER)
                                            }
                                        }
                                    }
                                    draggingCable = null
                                    dragFingerBoardPos = null
                                },
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (port in shuffledPorts) {
                            val isMatched = port in snapped
                            PortGlyph(
                                port = port,
                                matched = isMatched,
                                onPositioned = { rect ->
                                    portBounds[port] = rect
                                    portAnchors[port] = Offset(
                                        x = rect.left - boardRootTopLeft.x,
                                        y = rect.center.y - boardRootTopLeft.y,
                                    )
                                },
                                onClick = {
                                    val chosen = selectedCable ?: return@PortGlyph
                                    if (onSnap(chosen, port.color)) {
                                        snapped = snapped + chosen
                                        selectedCable = null
                                        onPlaySfx(Sfx.CABLE_SNAP)
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    } else {
                                        onPlaySfx(Sfx.ERROR_BUZZER)
                                    }
                                },
                            )
                        }
                    }
                }

                // Overlaid Canvas for Bezier cables + flowing energy pulses
                Canvas(modifier = Modifier.matchParentSize()) {
                    for (cable in snapped) {
                        val start = cableAnchors[cable] ?: continue
                        val end = portAnchors[cable] ?: continue
                        drawBezierCable(start = start, end = end, color = cableColor(cable), energyPhase = energyPhase)
                    }
                    val activeDrag = draggingCable
                    val finger = dragFingerBoardPos
                    if (activeDrag != null && finger != null) {
                        val start = cableAnchors[activeDrag]
                        if (start != null) {
                            drawBezierCable(start = start, end = finger, color = cableColor(activeDrag).copy(alpha = 0.85f), energyPhase = null)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (blackoutActive) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = palette.surface),
                    border = BorderStroke(1.dp, palette.warning),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("BROWNOUT! Crank UPS to recharge", color = palette.warning, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (crankTaps / 5f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onCrank()
                                crankTaps++
                                onPlaySfx(Sfx.CRANK_TICK)
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (crankTaps >= 5) blackoutActive = false
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                        ) {
                            Text("Crank UPS ($crankTaps/5)")
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { blackoutActive = true; crankTaps = 0 },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("UPS Nominal (Tap to Test Crank)")
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Finish Power", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBezierCable(
    start: Offset,
    end: Offset,
    color: Color,
    energyPhase: Float?,
) {
    val dx = (end.x - start.x) * 0.5f
    val c1 = Offset(start.x + dx, start.y)
    val c2 = Offset(end.x - dx, end.y)
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y)
    }
    // Outer dark jacket
    drawPath(path, color = Color.Black.copy(alpha = 0.35f), style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round))
    // Inner colored cable
    drawPath(path, color = color, style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
    // Plug-end glow
    drawCircle(color = color.copy(alpha = 0.8f), radius = 5.dp.toPx(), center = start)
    drawCircle(color = color.copy(alpha = 0.8f), radius = 5.dp.toPx(), center = end)

    // Animated flowing energy pulse
    if (energyPhase != null) {
        val t = energyPhase
        val u = 1f - t
        val px = u * u * u * start.x + 3 * u * u * t * c1.x + 3 * u * t * t * c2.x + t * t * t * end.x
        val py = u * u * u * start.y + 3 * u * u * t * c1.y + 3 * u * t * t * c2.y + t * t * t * end.y
        drawCircle(color = Color.White.copy(alpha = 0.95f), radius = 4.5.dp.toPx(), center = Offset(px, py))
    }
}

@Composable
private fun CableGlyph(
    cable: CableType,
    snapped: Boolean,
    selected: Boolean,
    onPositioned: (Rect) -> Unit,
    onTap: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    val color = cableColor(cable)
    Row(
        modifier = Modifier
            .height(52.dp)
            .onGloballyPositioned { onPositioned(it.boundsInRoot()) }
            .clip(RoundedCornerShape(10.dp))
            .background(if (snapped) color.copy(alpha = 0.45f) else color.copy(alpha = 0.9f))
            .then(if (selected) Modifier.border(3.dp, Color.White, RoundedCornerShape(10.dp)) else Modifier)
            .clickable(enabled = !snapped, onClick = onTap)
            .pointerInput(cable, snapped) {
                if (!snapped) {
                    detectDragGestures(
                        onDragStart = { onDragStart() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onDragDelta(dragAmount)
                        },
                        onDragEnd = { onDragEnd() },
                        onDragCancel = { onDragEnd() },
                    )
                }
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShapeIcon(cable, Color.White)
        Spacer(Modifier.width(8.dp))
        Text(
            if (snapped) "OK" else cable.color.uppercase(),
            fontFamily = FontFamily.Monospace,
            color = Color.White,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PortGlyph(
    port: CableType,
    matched: Boolean,
    onPositioned: (Rect) -> Unit,
    onClick: () -> Unit,
) {
    val palette = LocalRackPalette.current
    val color = cableColor(port)
    Row(
        modifier = Modifier
            .height(52.dp)
            .onGloballyPositioned { onPositioned(it.boundsInRoot()) }
            .clip(RoundedCornerShape(10.dp))
            .background(if (matched) color.copy(alpha = 0.35f) else palette.surfaceElevated)
            .border(2.dp, color, RoundedCornerShape(10.dp))
            .pointerInput(port, matched) {
                if (!matched) detectTapGestures { onClick() }
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShapeIcon(port, color)
        Spacer(Modifier.width(8.dp))
        Text(
            if (matched) "LOCKED" else "PORT",
            fontFamily = FontFamily.Monospace,
            color = palette.textPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ShapeIcon(cable: CableType, tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        when (cable.shape) {
            CableShape.CIRCLE -> drawCircle(color = tint)
            CableShape.SQUARE -> drawRect(color = tint)
            CableShape.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path, color = tint)
            }
            CableShape.DIAMOND -> {
                val path = Path().apply {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(0f, size.height / 2f)
                    close()
                }
                drawPath(path, color = tint)
            }
        }
    }
}

private fun cableColor(cable: CableType): Color = when (cable) {
    CableType.RED -> Color(0xFFDC2626)
    CableType.BLUE -> Color(0xFF1D4ED8)
    CableType.GREEN -> Color(0xFF15803D)
    CableType.YELLOW -> Color(0xFFD97706)
}
