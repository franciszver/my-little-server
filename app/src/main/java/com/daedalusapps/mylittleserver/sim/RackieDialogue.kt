package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.ui.Mood
import kotlin.math.abs

enum class DialogueEvent {
    BOOP,
    QUEST_CLAIMED,
    STREAK_MILESTONE,
    ACCESSORY_EQUIPPED,
    WIDGET_PING,
    FEED_SNACK,
}

enum class TimeBucket {
    EARLY_MORNING,
    MORNING,
    MIDDAY,
    AFTERNOON,
    EVENING,
    LATE_NIGHT,
}

object RackieDialogue {

    fun timeBucket(hourOfDay: Int): TimeBucket = when (hourOfDay) {
        in 5..7 -> TimeBucket.EARLY_MORNING
        in 8..11 -> TimeBucket.MORNING
        in 12..13 -> TimeBucket.MIDDAY
        in 14..16 -> TimeBucket.AFTERNOON
        in 17..20 -> TimeBucket.EVENING
        else -> TimeBucket.LATE_NIGHT
    }

    fun formatTime(hourOfDay: Int, minuteOfHour: Int): String {
        val h = ((hourOfDay % 24) + 24) % 24
        val amPm = if (h < 12) "AM" else "PM"
        val hour12 = when (val mod = h % 12) {
            0 -> 12
            else -> mod
        }
        val minStr = minuteOfHour.toString().padStart(2, '0')
        return "$hour12:$minStr $amPm"
    }

    private val idleMusings = listOf(
        "beep boop! feeling cozy~",
        "packets humming along nicely.",
        "uptime is my favorite hobby!",
        "dreaming of clean airflow...",
        "all LEDs blinking in harmony~",
        "i wonder what's on the network today.",
        "fans spinning at a comfy purr.",
        "ready for another great day!",
    )

    fun pickLine(
        rack: RackState,
        mood: Mood,
        hourOfDay: Int,
        minuteOfHour: Int,
        event: DialogueEvent? = null,
        cycleIndex: Int = 0,
    ): String {
        // 1. Critical / throttled / stressed status takes priority
        if (rack.status == RackStatus.BRICKED) return "system offline... goodbye."
        if (rack.status == RackStatus.BSOD) return "kernel panic! cold reboot pls!"
        if (rack.status == RackStatus.THROTTLED) return "throttled! pls dust my vents >_<"

        val lowest = rack.meters.minByOrNull { it.value }
        if (lowest != null && lowest.value < 35.0) {
            return when (lowest.key) {
                MeterType.THERMAL -> "getting toasty! a quick dust pls?"
                MeterType.INTEGRITY -> "seeing strange probes... check security!"
                MeterType.CAPACITY -> "logs piling up! need a cleanup~"
                MeterType.STABILITY -> "power feels wobbly! check cables~"
            }
        }
        if (mood == Mood.SWEATING) return "phew, getting toasty!"
        if (mood == Mood.WORRIED) return "a little checkup pls?"

        // 2. Immediate event reactions
        if (event != null) {
            return when (event) {
                DialogueEvent.BOOP -> "boop received! ♥"
                DialogueEvent.QUEST_CLAIMED -> "woohoo! credits earned! ★"
                DialogueEvent.STREAK_MILESTONE -> "streak power! we're unstoppable!"
                DialogueEvent.ACCESSORY_EQUIPPED -> "ooh, looking sharp! ✨"
                DialogueEvent.WIDGET_PING -> "pong! thanks for checking in~"
                DialogueEvent.FEED_SNACK -> "nom nom! fresh data ingested~"
            }
        }

        // 3. Top-of-hour or half-hour time callouts
        if (minuteOfHour == 0 || minuteOfHour == 30) {
            val timeStr = formatTime(hourOfDay, minuteOfHour)
            val suffix = when (timeBucket(hourOfDay)) {
                TimeBucket.EARLY_MORNING -> "rise and shine, sysadmin!"
                TimeBucket.MORNING -> "morning ping! systems nominal."
                TimeBucket.MIDDAY -> "midday check-in! stay hydrated~"
                TimeBucket.AFTERNOON -> "afternoon cruise! fans steady."
                TimeBucket.EVENING -> "evening chill~ winding down."
                TimeBucket.LATE_NIGHT -> "late night watch... *yawn*"
            }
            return "$timeStr — $suffix"
        }

        // 4. Time-of-day greetings & deterministic musings
        val bucketLine = when (timeBucket(hourOfDay)) {
            TimeBucket.EARLY_MORNING -> "early bird gets the uptime~"
            TimeBucket.MORNING -> "good morning! ready to compute!"
            TimeBucket.MIDDAY -> "lunchtime for humans, snacktime for RAM."
            TimeBucket.AFTERNOON -> "afternoon vibes: cool & steady."
            TimeBucket.EVENING -> "cozy evening glow on the rack~"
            TimeBucket.LATE_NIGHT -> "quiet hours... zzz..."
        }
        val pool = idleMusings + bucketLine
        val idx = abs(cycleIndex) % pool.size
        return pool[idx]
    }

    fun shortWidgetLine(rack: RackState, mood: Mood): String {
        val raw = when {
            rack.status == RackStatus.THROTTLED -> "pls dust my vents >_<"
            rack.status == RackStatus.BSOD -> "need cold reboot!"
            mood == Mood.SWEATING -> "phew, getting toasty!"
            mood == Mood.WORRIED -> "a little checkup pls?"
            mood == Mood.HAPPY -> "*happy fan purr*~"
            else -> "feeling cozy~"
        }
        return raw.take(36)
    }
}
