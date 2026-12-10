package com.daedalusapps.mylittleserver.notify

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.DailyQuestEngine
import com.daedalusapps.mylittleserver.sim.RackStatus

data class PlannedNotification(
    val category: NotificationCategory,
    val title: String,
    val body: String,
)

object NotificationPolicy {

    fun isQuietHour(hourOfDay: Int, quietStartHour: Int, quietEndHour: Int): Boolean {
        if (quietStartHour == quietEndHour) return false
        return if (quietStartHour < quietEndHour) {
            hourOfDay in quietStartHour until quietEndHour
        } else {
            hourOfDay >= quietStartHour || hourOfDay < quietEndHour
        }
    }

    fun decideNextNotification(
        save: SaveData,
        nowWallMs: Long,
        hourOfDay: Int,
    ): PlannedNotification? {
        val prefs = save.notificationPrefs
        if (!prefs.enabled || prefs.frequency == NotificationFrequency.OFF) return null
        if (save.rack.vacationModeActive) return null
        if (isQuietHour(hourOfDay, prefs.quietStartHour, prefs.quietEndHour)) return null

        val dayEpoch = DailyQuestEngine.dayEpochFor(nowWallMs)
        val sentToday = if (save.notificationsDayEpoch == dayEpoch) save.notificationsSentToday else 0
        if (sentToday >= prefs.frequency.maxPerDay) return null

        val name = save.rack.name
        val streak = save.dailyStreakDays

        // 1. Critical care alert
        if (prefs.careAlerts && save.rack.status != RackStatus.HEALTHY) {
            return PlannedNotification(
                category = NotificationCategory.CARE_ALERT,
                title = "$name needs a quick hand!",
                body = "$name is ${save.rack.status.name.lowercase()} — tap Quick Dust or Ping to help!",
            )
        }

        // 2. Daily quests / streak continuity
        val hasOpenQuests = save.dailyQuests.quests.any { !it.claimed }
        if (prefs.dailyQuests && hasOpenQuests) {
            val streakMsg = if (streak > 0) "Keep your ${streak}d streak alive! " else ""
            return PlannedNotification(
                category = NotificationCategory.DAILY_QUEST,
                title = "${name}'s Daily Tasks await",
                body = "${streakMsg}Finish today's tasks with $name for bonus Compute Credits.",
            )
        }

        // 3. Playful buddy check-in
        if (prefs.buddyCheckIns) {
            return PlannedNotification(
                category = NotificationCategory.BUDDY_CHECKIN,
                title = "$name says beep boop!",
                body = "Just checking in! Tap Quick Ping to say hi to $name.",
            )
        }

        return null
    }
}
