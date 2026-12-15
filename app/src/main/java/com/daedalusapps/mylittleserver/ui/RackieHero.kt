package com.daedalusapps.mylittleserver.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.daedalusapps.mylittleserver.sim.DialogueEvent
import com.daedalusapps.mylittleserver.sim.RackieDialogue
import com.daedalusapps.mylittleserver.sim.RackState
import java.util.Calendar
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.daedalusapps.mylittleserver.graphics.SpriteLookup
import com.daedalusapps.mylittleserver.sim.RackBranch
import com.daedalusapps.mylittleserver.sim.RackStatus

@Composable
fun RackieHero(
    stage: Int,
    mood: Mood,
    skin: String,
    temperatureCelsius: Int = 40,
    thermalPercent: Double = 100.0,
    status: RackStatus = RackStatus.HEALTHY,
    branch: RackBranch? = null,
    size: Dp? = null,
    showBubble: Boolean = false,
    dialogueEvent: DialogueEvent? = null,
    headAccessory: String? = null,
    faceAccessory: String? = null,
    deskAccessory: String? = null,
    rackName: String = "Server",
    feedAnimTrigger: Int = 0,
    onBoop: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val palette = LocalRackPalette.current
    val drawableId = remember(stage, mood, skin) {
        SpriteLookup.drawableId(context = context, stage = stage, mood = mood, skin = skin)
    }
    val bitmap: ImageBitmap = ImageBitmap.imageResource(id = drawableId)

    var booped by remember { mutableStateOf(false) }
    var boopCount by remember { mutableIntStateOf(0) }
    var feedingAnim by remember { mutableStateOf(false) }
    LaunchedEffect(feedAnimTrigger) {
        if (feedAnimTrigger > 0) {
            feedingAnim = true
            delay(550L)
            feedingAnim = false
        }
    }
    val feedOrbProgress by animateFloatAsState(
        targetValue = if (feedingAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "feedOrb",
    )
    val scaleX by animateFloatAsState(
        targetValue = if (booped || feedingAnim) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        finishedListener = { booped = false },
        label = "boopScaleX",
    )
    val scaleY by animateFloatAsState(
        targetValue = if (booped || feedingAnim) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "boopScaleY",
    )
    val heartAlpha by animateFloatAsState(
        targetValue = if (booped) 1f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "heartAlpha",
    )

    val transition = rememberInfiniteTransition(label = "rackieIdle")
    val bobOffset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob",
    )
    val ledPulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (status == RackStatus.HEALTHY) 1100 else 380,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ledPulse",
    )
    val particlePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particles",
    )

    val ledColor = when (status) {
        RackStatus.BRICKED -> palette.critical
        RackStatus.BSOD -> Color(0xFF38BDF8)
        RackStatus.THROTTLED -> palette.warning
        RackStatus.HEALTHY -> when (mood) {
            Mood.HAPPY, Mood.CHILL -> palette.healthy
            Mood.WORRIED, Mood.SWEATING -> palette.warning
            Mood.DEAD -> palette.critical
        }
    }

    val clickableModifier = if (onBoop != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ) {
            booped = true
            boopCount++
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onBoop()
        }
    } else {
        Modifier
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (showBubble) {
            var cycleIndex by remember { mutableIntStateOf(0) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(12_000L)
                    cycleIndex++
                }
            }
            val cal = remember(cycleIndex, booped, dialogueEvent) { Calendar.getInstance() }
            val activeEvent = when {
                booped -> DialogueEvent.BOOP
                dialogueEvent != null -> dialogueEvent
                else -> null
            }
            val quip = RackieDialogue.pickLine(
                rack = RackState.new(rackName, com.daedalusapps.mylittleserver.sim.GameMode.COZY, 0L).copy(
                    status = status,
                    stage = stage,
                ),
                mood = mood,
                hourOfDay = cal.get(Calendar.HOUR_OF_DAY),
                minuteOfHour = cal.get(Calendar.MINUTE),
                event = activeEvent,
                cycleIndex = cycleIndex,
            )
            Surface(
                color = palette.surfaceElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.clickable {
                    cycleIndex++
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
            ) {
                Text(
                    quip,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
        }

        val resolvedSize = size ?: stageHeroSize(stage)
        Box(
            modifier = Modifier
                .size(resolvedSize)
                .then(clickableModifier),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f

                // Cozy desk shelf line under Rackie
                drawLine(
                    color = palette.border,
                    start = Offset(this.size.width * 0.12f, this.size.height * 0.90f),
                    end = Offset(this.size.width * 0.88f, this.size.height * 0.90f),
                    strokeWidth = 3.dp.toPx(),
                )

                if (branch != null) {
                    val accent = Color(SpriteLookup.branchAccentHex(branch))
                    drawCircle(
                        color = accent.copy(alpha = 0.16f + 0.10f * ledPulse),
                        radius = this.size.minDimension * 0.46f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4.dp.toPx()),
                    )
                }

                // Blinking status LEDs
                drawCircle(
                    color = ledColor.copy(alpha = ledPulse),
                    radius = 4.dp.toPx(),
                    center = Offset(this.size.width * 0.16f, this.size.height * 0.14f),
                )

                // Floating blush heart burst on boop
                if (heartAlpha > 0.02f) {
                    val rise = (1f - heartAlpha) * 18.dp.toPx()
                    drawCircle(palette.blush.copy(alpha = heartAlpha), 5.dp.toPx(), Offset(cx - 18.dp.toPx(), this.size.height * 0.16f - rise))
                    drawCircle(palette.blush.copy(alpha = heartAlpha), 4.dp.toPx(), Offset(cx + 20.dp.toPx(), this.size.height * 0.12f - rise))
                }

                // Glowing data-packet orb arcing into buddy when fed
                if (feedingAnim) {
                    val orbX = cx + (1f - feedOrbProgress) * 44.dp.toPx()
                    val orbY = cy - (1f - feedOrbProgress) * 28.dp.toPx()
                    drawCircle(palette.accent, 6.dp.toPx(), Offset(orbX, orbY))
                    drawCircle(Color.White.copy(alpha = 0.85f), 3.dp.toPx(), Offset(orbX, orbY))
                }

                // Dust specks when thermal is low
                if (thermalPercent < 65.0) {
                    val dustAlpha = ((65.0 - thermalPercent) / 65.0).toFloat().coerceIn(0.2f, 0.85f)
                    val dustColor = Color(0xFFA8A29E).copy(alpha = dustAlpha)
                    drawCircle(dustColor, 3.dp.toPx(), Offset(this.size.width * 0.18f, this.size.height * 0.78f))
                    drawCircle(dustColor, 2.5.dp.toPx(), Offset(this.size.width * 0.82f, this.size.height * 0.72f))
                }

                // Heat shimmer / sweat drops when >= 65C
                if (temperatureCelsius >= 65) {
                    val heatColor = palette.warning.copy(alpha = 0.7f * (1f - particlePhase * 0.5f))
                    val rise = particlePhase * 14.dp.toPx()
                    drawCircle(heatColor, 3.dp.toPx(), Offset(this.size.width * 0.84f, this.size.height * 0.28f - rise))
                }

                    // Happy sparkles
                if (mood == Mood.HAPPY && status == RackStatus.HEALTHY) {
                    val sparkleColor = palette.blush.copy(alpha = 0.85f - particlePhase * 0.5f)
                    val floatY = particlePhase * 12.dp.toPx()
                    drawCircle(sparkleColor, 2.5.dp.toPx(), Offset(this.size.width * 0.85f, this.size.height * 0.22f - floatY))
                    drawCircle(sparkleColor, 2.dp.toPx(), Offset(this.size.width * 0.15f, this.size.height * 0.26f - floatY))
                }

                // Sleepy late-night Zzz indicator
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                if ((hour >= 22 || hour < 6) && status == RackStatus.HEALTHY) {
                    val zAlpha = 0.75f * (1f - particlePhase * 0.6f)
                    val zRise = particlePhase * 16.dp.toPx()
                    drawCircle(palette.accent.copy(alpha = zAlpha), 3.dp.toPx(), Offset(this.size.width * 0.78f, this.size.height * 0.18f - zRise))
                }
            }

            val shiverX = if (status == RackStatus.THROTTLED || temperatureCelsius >= 75) {
                if ((particlePhase * 10f).toInt() % 2 == 0) 1.5f else -1.5f
            } else {
                0f
            }

            Image(
                bitmap = bitmap,
                contentDescription = rackName,
                filterQuality = FilterQuality.None,
                modifier = Modifier
                    .size(resolvedSize * 0.84f)
                    .graphicsLayer {
                        translationX = shiverX
                        translationY = if (status == RackStatus.BRICKED) 0f else bobOffset
                        this.scaleX = scaleX
                        this.scaleY = scaleY
                    },
            )

            AccessoryOverlay(
                headId = headAccessory,
                faceId = faceAccessory,
                deskId = deskAccessory,
                modifier = Modifier
                    .size(resolvedSize * 0.84f)
                    .graphicsLayer {
                        translationX = shiverX
                        translationY = if (status == RackStatus.BRICKED) 0f else bobOffset
                        this.scaleX = scaleX
                        this.scaleY = scaleY
                    },
            )
        }
    }
}

fun stageHeroSize(stage: Int): Dp = when (stage.coerceIn(1, 4)) {
    1 -> 116.dp
    2 -> 140.dp
    3 -> 164.dp
    else -> 188.dp
}
