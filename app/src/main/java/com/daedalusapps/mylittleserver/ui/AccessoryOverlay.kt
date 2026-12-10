package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

@Composable
fun AccessoryOverlay(
    headId: String?,
    faceId: String?,
    deskId: String?,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // DESK accessories sit on the cozy shelf line
        when (deskId) {
            "coffee-mug" -> {
                drawRect(Color(0xFFF5F5F4), Offset(w * 0.76f, h * 0.76f), Size(w * 0.10f, h * 0.12f))
                drawRect(Color(0xFF78350F), Offset(w * 0.77f, h * 0.77f), Size(w * 0.08f, h * 0.03f))
                drawRect(Color(0xFFD6D3D1), Offset(w * 0.86f, h * 0.79f), Size(w * 0.03f, h * 0.06f))
            }
            "potted-succulent" -> {
                drawRect(Color(0xFFB45309), Offset(w * 0.12f, h * 0.79f), Size(w * 0.11f, h * 0.10f))
                drawCircle(Color(0xFF22C55E), radius = w * 0.045f, center = Offset(w * 0.175f, h * 0.76f))
                drawCircle(Color(0xFF16A34A), radius = w * 0.03f, center = Offset(w * 0.15f, h * 0.78f))
            }
        }

        // HEAD accessories sit atop Rackie's chassis
        when (headId) {
            "cozy-beanie" -> {
                drawRect(Color(0xFFEF4444), Offset(w * 0.32f, h * 0.10f), Size(w * 0.36f, h * 0.10f))
                drawRect(Color(0xFFFCA5A5), Offset(w * 0.30f, h * 0.17f), Size(w * 0.40f, h * 0.05f))
                drawCircle(Color(0xFFFFFFFF), radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.08f))
            }
            "cat-ears" -> {
                drawRect(Color(0xFFF472B6), Offset(w * 0.28f, h * 0.11f), Size(w * 0.10f, h * 0.10f))
                drawRect(Color(0xFFF472B6), Offset(w * 0.62f, h * 0.11f), Size(w * 0.10f, h * 0.10f))
                drawRect(Color(0xFFFCE7F3), Offset(w * 0.30f, h * 0.13f), Size(w * 0.05f, h * 0.06f))
                drawRect(Color(0xFFFCE7F3), Offset(w * 0.65f, h * 0.13f), Size(w * 0.05f, h * 0.06f))
            }
            "retro-headphones" -> {
                drawRect(Color(0xFF334155), Offset(w * 0.26f, h * 0.14f), Size(w * 0.48f, h * 0.04f))
                drawRect(Color(0xFF38BDF8), Offset(w * 0.20f, h * 0.30f), Size(w * 0.08f, h * 0.18f))
                drawRect(Color(0xFF38BDF8), Offset(w * 0.72f, h * 0.30f), Size(w * 0.08f, h * 0.18f))
            }
            "tiny-crown" -> {
                drawRect(Color(0xFFFACC15), Offset(w * 0.38f, h * 0.12f), Size(w * 0.24f, h * 0.08f))
                drawRect(Color(0xFFFACC15), Offset(w * 0.38f, h * 0.07f), Size(w * 0.05f, h * 0.06f))
                drawRect(Color(0xFFFACC15), Offset(w * 0.475f, h * 0.06f), Size(w * 0.05f, h * 0.07f))
                drawRect(Color(0xFFFACC15), Offset(w * 0.57f, h * 0.07f), Size(w * 0.05f, h * 0.06f))
            }
        }

        // FACE accessories sit on Rackie's face area
        when (faceId) {
            "pixel-shades" -> {
                drawRect(Color(0xFF0F172A), Offset(w * 0.32f, h * 0.36f), Size(w * 0.15f, h * 0.09f))
                drawRect(Color(0xFF0F172A), Offset(w * 0.53f, h * 0.36f), Size(w * 0.15f, h * 0.09f))
                drawRect(Color(0xFF0F172A), Offset(w * 0.47f, h * 0.38f), Size(w * 0.06f, h * 0.03f))
            }
            "blush-stickers" -> {
                drawCircle(Color(0xFFFB7185).copy(alpha = 0.85f), radius = w * 0.045f, center = Offset(w * 0.31f, h * 0.48f))
                drawCircle(Color(0xFFFB7185).copy(alpha = 0.85f), radius = w * 0.045f, center = Offset(w * 0.69f, h * 0.48f))
            }
        }
    }
}
