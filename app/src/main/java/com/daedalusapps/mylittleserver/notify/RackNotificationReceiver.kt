package com.daedalusapps.mylittleserver.notify

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.daedalusapps.mylittleserver.MainActivity
import com.daedalusapps.mylittleserver.R
import com.daedalusapps.mylittleserver.save.SaveRepository
import com.daedalusapps.mylittleserver.sim.DailyQuestEngine
import com.daedalusapps.mylittleserver.widget.WidgetActions
import java.io.File
import java.util.Calendar

class RackNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val repo = SaveRepository(File(context.filesDir, SaveRepository.SAVE_FILE_NAME))
        val save = repo.load() ?: return
        val now = System.currentTimeMillis()

        when (action) {
            ACTION_QUICK_PING -> {
                val updated = WidgetActions.ping(save, now) ?: return
                repo.save(updated)
                dismiss(context)
            }
            ACTION_QUICK_DUST -> {
                val updated = WidgetActions.quickDust(save, now) ?: return
                repo.save(updated)
                dismiss(context)
            }
            ACTION_CHECK_IN -> {
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val planned = NotificationPolicy.decideNextNotification(save, now, hour) ?: return
                postNotification(context, planned)
                val day = DailyQuestEngine.dayEpochFor(now)
                val count = if (save.notificationsDayEpoch == day) save.notificationsSentToday + 1 else 1
                repo.save(save.copy(notificationsSentToday = count, notificationsDayEpoch = day))
            }
        }
    }

    companion object {
        const val ACTION_CHECK_IN = "com.daedalusapps.mylittleserver.notify.CHECK_IN"
        const val ACTION_QUICK_PING = "com.daedalusapps.mylittleserver.notify.QUICK_PING"
        const val ACTION_QUICK_DUST = "com.daedalusapps.mylittleserver.notify.QUICK_DUST"
        private const val NOTIFICATION_ID = 1001

        fun postNotification(context: Context, planned: PlannedNotification) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            RackNotificationScheduler.ensureChannels(context)
            val openIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val pingIntent = PendingIntent.getBroadcast(
                context,
                1,
                Intent(context, RackNotificationReceiver::class.java).setAction(ACTION_QUICK_PING),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val dustIntent = PendingIntent.getBroadcast(
                context,
                2,
                Intent(context, RackNotificationReceiver::class.java).setAction(ACTION_QUICK_DUST),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notification = NotificationCompat.Builder(context, planned.category.channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(planned.title)
                .setContentText(planned.body)
                .setContentIntent(openIntent)
                .setAutoCancel(true)
                .addAction(0, "Quick Ping", pingIntent)
                .addAction(0, "Quick Dust", dustIntent)
                .build()
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(NOTIFICATION_ID, notification)
        }

        fun dismiss(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(NOTIFICATION_ID)
        }
    }
}
