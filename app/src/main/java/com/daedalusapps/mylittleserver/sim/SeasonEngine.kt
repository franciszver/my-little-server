package com.daedalusapps.mylittleserver.sim

import java.util.Calendar

enum class Season(val label: String, val icon: String) {
    SPRING("Spring", "🌸"),
    SUMMER("Summer", "☀️"),
    AUTUMN("Autumn", "🍂"),
    WINTER("Winter", "❄️"),
}

data class MonthlyEvent(
    val month: Int,
    val season: Season,
    val title: String,
    val tagline: String,
)

object SeasonEngine {

    fun seasonForMonth(month: Int): Season = when (month) {
        3, 4, 5 -> Season.SPRING
        6, 7, 8 -> Season.SUMMER
        9, 10, 11 -> Season.AUTUMN
        else -> Season.WINTER
    }

    fun eventForMonth(month: Int): MonthlyEvent {
        val season = seasonForMonth(month)
        val (title, tagline) = when (month) {
            1 -> "New Year Reboot" to "Fresh logs and crisp winter uptime!"
            2 -> "Packet Love Fest" to "Cozy pings and warm server racks~"
            3 -> "Spring Dust-Off" to "Sakura breeze & clean fans!"
            4 -> "Sakura Sync" to "Springtime blossoms across the cluster."
            5 -> "May Uptime Bloom" to "Peak spring stability!"
            6 -> "Solstice Surge" to "Long sunny days & bright LEDs."
            7 -> "Summer Cooling Cup" to "Keep those thermals frosty!"
            8 -> "Starlight Nightwatch" to "Meteor showers over the rack."
            9 -> "Harvest Backup" to "Archive logs for the autumn."
            10 -> "Spooky Packet Hunt" to "Watch out for mischievous probes!"
            11 -> "Cozy Fiber Fest" to "Warm amber glow & steady cables."
            else -> "Solstice Uptime Fest" to "Snowflakes & holiday cheer!"
        }
        return MonthlyEvent(month = month, season = season, title = title, tagline = tagline)
    }

    fun currentEvent(): MonthlyEvent {
        val month = Calendar.getInstance().get(Calendar.MONTH) + 1
        return eventForMonth(month)
    }
}
