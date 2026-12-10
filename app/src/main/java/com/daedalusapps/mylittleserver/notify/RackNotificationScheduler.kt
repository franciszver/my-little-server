package com.daedalusapps.mylittleserver.notify

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object RackNotificationScheduler {

    private const val ALARM_REQUEST_CODE = 4201
    private const val INTERVAL_MS = 6L * 60 * 60 * 1000

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        NotificationCategory.entries.forEach { cat ->
            val importance = if (cat == NotificationCategory.CARE_ALERT) {
                NotificationManager.IMPORTANCE_DEFAULT
            } else {
                NotificationManager.IMPORTANCE_LOW
            }
            val channel = NotificationChannel(cat.channelId, cat.channelName, importance)
            manager.createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, prefs: NotificationPrefs) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, RackNotificationReceiver::class.java).setAction(RackNotificationReceiver.ACTION_CHECK_IN)
        val pending = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (!prefs.enabled || prefs.frequency == NotificationFrequency.OFF) {
            alarmManager.cancel(pending)
            return
        }
        val triggerAt = System.currentTimeMillis() + INTERVAL_MS
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            INTERVAL_MS,
            pending,
        )
    }
}
