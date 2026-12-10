package com.daedalusapps.mylittleserver.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint

data class WidgetAccessoryRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val colorArgb: Int,
)

object WidgetAccessorySpecs {

    fun rectsFor(headId: String?, faceId: String?, deskId: String?, w: Float, h: Float): List<WidgetAccessoryRect> {
        val list = mutableListOf<WidgetAccessoryRect>()
        when (deskId) {
            "coffee-mug" -> list += WidgetAccessoryRect(w * 0.76f, h * 0.76f, w * 0.86f, h * 0.88f, 0xFFF5F5F4.toInt())
            "potted-succulent" -> {
                list += WidgetAccessoryRect(w * 0.12f, h * 0.79f, w * 0.23f, h * 0.89f, 0xFFB45309.toInt())
                list += WidgetAccessoryRect(w * 0.13f, h * 0.72f, w * 0.22f, h * 0.79f, 0xFF22C55E.toInt())
            }
        }
        when (headId) {
            "cozy-beanie" -> {
                list += WidgetAccessoryRect(w * 0.32f, h * 0.10f, w * 0.68f, h * 0.20f, 0xFFEF4444.toInt())
                list += WidgetAccessoryRect(w * 0.30f, h * 0.17f, w * 0.70f, h * 0.22f, 0xFFFCA5A5.toInt())
            }
            "cat-ears" -> {
                list += WidgetAccessoryRect(w * 0.28f, h * 0.11f, w * 0.38f, h * 0.21f, 0xFFF472B6.toInt())
                list += WidgetAccessoryRect(w * 0.62f, h * 0.11f, w * 0.72f, h * 0.21f, 0xFFF472B6.toInt())
            }
            "retro-headphones" -> {
                list += WidgetAccessoryRect(w * 0.26f, h * 0.14f, w * 0.74f, h * 0.18f, 0xFF334155.toInt())
                list += WidgetAccessoryRect(w * 0.20f, h * 0.30f, w * 0.28f, h * 0.48f, 0xFF38BDF8.toInt())
                list += WidgetAccessoryRect(w * 0.72f, h * 0.30f, w * 0.80f, h * 0.48f, 0xFF38BDF8.toInt())
            }
            "tiny-crown" -> {
                list += WidgetAccessoryRect(w * 0.38f, h * 0.12f, w * 0.62f, h * 0.20f, 0xFFFACC15.toInt())
                list += WidgetAccessoryRect(w * 0.475f, h * 0.06f, w * 0.525f, h * 0.13f, 0xFFFACC15.toInt())
            }
        }
        when (faceId) {
            "pixel-shades" -> {
                list += WidgetAccessoryRect(w * 0.32f, h * 0.36f, w * 0.47f, h * 0.45f, 0xFF0F172A.toInt())
                list += WidgetAccessoryRect(w * 0.53f, h * 0.36f, w * 0.68f, h * 0.45f, 0xFF0F172A.toInt())
            }
            "blush-stickers" -> {
                list += WidgetAccessoryRect(w * 0.27f, h * 0.45f, w * 0.35f, h * 0.51f, 0xFFFB7185.toInt())
                list += WidgetAccessoryRect(w * 0.65f, h * 0.45f, w * 0.73f, h * 0.51f, 0xFFFB7185.toInt())
            }
        }
        return list
    }
}

object WidgetSpriteComposer {

    fun compose(context: Context, spriteResId: Int, headId: String?, faceId: String?, deskId: String?): Bitmap? {
        if (headId == null && faceId == null && deskId == null) return null
        val base = BitmapFactory.decodeResource(context.resources, spriteResId) ?: return null
        val mutable = base.copy(Bitmap.Config.ARGB_8888, true) ?: return null
        val canvas = Canvas(mutable)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rects = WidgetAccessorySpecs.rectsFor(headId, faceId, deskId, mutable.width.toFloat(), mutable.height.toFloat())
        rects.forEach { r ->
            paint.color = r.colorArgb
            canvas.drawRect(r.left, r.top, r.right, r.bottom, paint)
        }
        return mutable
    }
}
