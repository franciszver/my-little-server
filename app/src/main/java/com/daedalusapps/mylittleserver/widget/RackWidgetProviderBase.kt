package com.daedalusapps.mylittleserver.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.daedalusapps.mylittleserver.MainActivity
import com.daedalusapps.mylittleserver.R
import com.daedalusapps.mylittleserver.graphics.SpriteLookup
import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.save.SaveRepository
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackieDialogue
import com.daedalusapps.mylittleserver.ui.UiStateMapper
import java.io.File

abstract class RackWidgetProviderBase(private val layoutId: Int) : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        val save = loadSave(context) ?: return
        widgetIds.forEach { manager.updateAppWidget(it, render(context, save)) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action != ACTION_PING && action != ACTION_QUICK_DUST && action != ACTION_BOOP) return
        val repository = SaveRepository(File(context.filesDir, SaveRepository.SAVE_FILE_NAME))
        val save = repository.load() ?: return
        val now = System.currentTimeMillis()
        val updated = when (action) {
            ACTION_QUICK_DUST -> WidgetActions.quickDust(save, now)
            ACTION_BOOP -> WidgetActions.boop(save, now)
            else -> WidgetActions.ping(save, now)
        } ?: return
        repository.save(updated)
        val manager = AppWidgetManager.getInstance(context)
        manager.getAppWidgetIds(ComponentName(context, javaClass))
            .forEach { manager.updateAppWidget(it, render(context, updated)) }
    }

    protected open fun render(context: Context, save: SaveData): RemoteViews {
        val views = RemoteViews(context.packageName, layoutId)
        val isHardcore = save.rack.mode == GameMode.HARDCORE
        views.setInt(
            R.id.widget_root,
            "setBackgroundResource",
            if (isHardcore) R.drawable.widget_bg_hardcore else R.drawable.widget_bg_cozy,
        )
        val textColor = if (isHardcore) Color.parseColor("#F8FAFC") else Color.parseColor("#1C1917")
        val subColor = if (isHardcore) Color.parseColor("#94A3B8") else Color.parseColor("#57534E")
        views.setTextColor(R.id.widget_name, textColor)
        views.setTextColor(R.id.widget_thermal, textColor)
        views.setTextColor(R.id.widget_speech, subColor)
        views.setTextColor(R.id.widget_uptime, subColor)

        val mood = UiStateMapper.mood(save.rack)
        val spriteRes = SpriteLookup.drawableId(context, save.rack.stage, mood, save.equippedSkin)
        val composed = WidgetSpriteComposer.compose(
            context = context,
            spriteResId = spriteRes,
            headId = save.equippedHeadAccessory,
            faceId = save.equippedFaceAccessory,
            deskId = save.equippedDeskAccessory,
        )
        if (composed != null) {
            views.setImageViewBitmap(R.id.widget_sprite, composed)
        } else {
            views.setImageViewResource(R.id.widget_sprite, spriteRes)
        }

        views.setTextViewText(R.id.widget_name, save.rack.name)
        views.setTextViewText(R.id.widget_thermal, "${UiStateMapper.temperatureCelsius(save.rack)}°C")
        views.setTextViewText(R.id.widget_speech, RackieDialogue.shortWidgetLine(save.rack, mood))
        val streakText = if (save.dailyStreakDays > 0) " • ${save.dailyStreakDays}d streak" else ""
        views.setTextViewText(R.id.widget_uptime, "Up ${save.rack.uptimeSeconds / 86_400}d$streakText")

        val openApp = PendingIntent.getActivity(
            context,
            10,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_sprite, openApp)
        views.setOnClickPendingIntent(R.id.widget_name, openApp)

        views.setOnClickPendingIntent(R.id.widget_boop, actionIntent(context, ACTION_BOOP))
        views.setOnClickPendingIntent(R.id.widget_ping, actionIntent(context, ACTION_PING))
        views.setOnClickPendingIntent(R.id.widget_quick_dust, actionIntent(context, ACTION_QUICK_DUST))
        return views
    }

    private fun loadSave(context: Context): SaveData? =
        SaveRepository(File(context.filesDir, SaveRepository.SAVE_FILE_NAME)).load()

    private fun actionIntent(context: Context, action: String): PendingIntent {
        val intent = Intent(context, javaClass).setAction(action)
        return PendingIntent.getBroadcast(
            context,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val ACTION_PING = "com.daedalusapps.mylittleserver.widget.PING"
        const val ACTION_QUICK_DUST = "com.daedalusapps.mylittleserver.widget.QUICK_DUST"
        const val ACTION_BOOP = "com.daedalusapps.mylittleserver.widget.BOOP"

        fun requestRefreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            listOf(SmallRackWidgetProvider::class.java, MediumRackWidgetProvider::class.java).forEach { cls ->
                val ids = manager.getAppWidgetIds(ComponentName(context, cls))
                if (ids.isNotEmpty()) {
                    val intent = Intent(context, cls).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    context.sendBroadcast(intent)
                }
            }
        }
    }
}
