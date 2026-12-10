package com.daedalusapps.mylittleserver.notify

import kotlinx.serialization.Serializable

@Serializable
enum class NotificationFrequency(val maxPerDay: Int, val label: String) {
    OFF(0, "Off"),
    GENTLE(1, "Gentle (1/day)"),
    BALANCED(2, "Balanced (2/day)"),
    ACTIVE(3, "Active (3/day)"),
}

enum class NotificationCategory(val channelId: String, val channelName: String) {
    DAILY_QUEST("daily_quests", "Daily Quests & Streaks"),
    CARE_ALERT("care_alerts", "Rack Care Alerts"),
    BUDDY_CHECKIN("buddy_checkins", "Buddy Check-ins"),
}

@Serializable
data class NotificationPrefs(
    val enabled: Boolean = true,
    val frequency: NotificationFrequency = NotificationFrequency.BALANCED,
    val dailyQuests: Boolean = true,
    val careAlerts: Boolean = true,
    val buddyCheckIns: Boolean = true,
    val quietStartHour: Int = 22,
    val quietEndHour: Int = 7,
)
