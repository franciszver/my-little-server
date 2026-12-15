package com.daedalusapps.mylittleserver.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.daedalusapps.mylittleserver.save.BackgroundCatalog
import java.io.File

@Composable
fun BackgroundCanvas(
    backgroundId: String,
    modifier: Modifier = Modifier,
    customBackgroundPath: String? = null,
) {
    val customBitmap = remember(backgroundId, customBackgroundPath) {
        if (backgroundId == BackgroundCatalog.CUSTOM_BACKGROUND && !customBackgroundPath.isNullOrBlank()) {
            val f = File(customBackgroundPath)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
        } else {
            null
        }
    }

    Box(modifier = modifier) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = "Custom background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (customBitmap != null) {
                drawRect(Color.Black.copy(alpha = 0.25f))
            } else {
                when (backgroundId) {
                    "neon-datacenter" -> {
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF090D1A), Color(0xFF1E1B4B))))
                        for (i in 1..4) {
                            val x = w * (i / 5f)
                            drawLine(Color(0xFF38BDF8).copy(alpha = 0.28f), Offset(x, 0f), Offset(x, h * 0.85f), strokeWidth = 2f)
                        }
                        drawRect(Color(0xFF0F172A), Offset(0f, h * 0.85f), Size(w, h * 0.15f))
                    }
                    "rainy-window" -> {
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF334155))))
                        drawRect(Color(0xFF475569).copy(alpha = 0.5f), Offset(w * 0.08f, h * 0.08f), Size(w * 0.84f, h * 0.72f))
                        for (i in 0..8) {
                            val rx = w * (0.12f + i * 0.09f)
                            val ry = h * (0.14f + (i % 3) * 0.18f)
                            drawLine(Color(0xFFBAE6FD).copy(alpha = 0.6f), Offset(rx, ry), Offset(rx - 4f, ry + 18f), strokeWidth = 2f)
                        }
                    }
                    "retro-crt-lab" -> {
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF061E14), Color(0xFF0D3B26))))
                        for (y in 0 until h.toInt() step 12) {
                            drawLine(Color(0xFF22C55E).copy(alpha = 0.08f), Offset(0f, y.toFloat()), Offset(w, y.toFloat()), strokeWidth = 1f)
                        }
                    }
                    "starry-rooftop" -> {
                        drawRect(Brush.verticalGradient(listOf(Color(0xFF090A1A), Color(0xFF312E81))))
                        val stars = listOf(
                            0.15f to 0.16f, 0.32f to 0.10f, 0.55f to 0.20f,
                            0.78f to 0.12f, 0.88f to 0.25f, 0.22f to 0.30f,
                        )
                        stars.forEach { (sx, sy) ->
                            drawCircle(Color(0xFFFEF08A), radius = 3f, center = Offset(w * sx, h * sy))
                        }
                        drawCircle(Color(0xFFFDE047).copy(alpha = 0.85f), radius = 14f, center = Offset(w * 0.82f, h * 0.18f))
                    }
                    else -> {
                        // cozy-desk: subtle warm gradient
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xFFF59E0B).copy(alpha = 0.07f)),
                            ),
                        )
                    }
                }
            }

            // Seasonal ambient particles (Animal Crossing style)
            val season = com.daedalusapps.mylittleserver.sim.SeasonEngine.currentEvent().season
            val particleColor = when (season) {
                com.daedalusapps.mylittleserver.sim.Season.SPRING -> Color(0xFFF9A8D4).copy(alpha = 0.55f)
                com.daedalusapps.mylittleserver.sim.Season.SUMMER -> Color(0xFFFDE047).copy(alpha = 0.35f)
                com.daedalusapps.mylittleserver.sim.Season.AUTUMN -> Color(0xFFF59E0B).copy(alpha = 0.50f)
                com.daedalusapps.mylittleserver.sim.Season.WINTER -> Color(0xFFE0F2FE).copy(alpha = 0.65f)
            }
            val pts = listOf(0.14f to 0.18f, 0.36f to 0.12f, 0.68f to 0.22f, 0.84f to 0.16f)
            pts.forEach { (px, py) ->
                drawCircle(particleColor, radius = 3.5f, center = Offset(w * px, h * py))
            }
        }
    }
}
