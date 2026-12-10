package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.ui.Mood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RackieDialogueTest {

    private fun healthyRack(): RackState = RackState.new("Rackie", GameMode.COZY, 1_000_000L)

    @Test
    fun `time-of-day buckets map hours accurately`() {
        assertEquals(TimeBucket.EARLY_MORNING, RackieDialogue.timeBucket(6))
        assertEquals(TimeBucket.MORNING, RackieDialogue.timeBucket(9))
        assertEquals(TimeBucket.MIDDAY, RackieDialogue.timeBucket(12))
        assertEquals(TimeBucket.AFTERNOON, RackieDialogue.timeBucket(15))
        assertEquals(TimeBucket.EVENING, RackieDialogue.timeBucket(19))
        assertEquals(TimeBucket.LATE_NIGHT, RackieDialogue.timeBucket(23))
        assertEquals(TimeBucket.LATE_NIGHT, RackieDialogue.timeBucket(2))
    }

    @Test
    fun `top-of-hour and half-hour include formatted time callout`() {
        val line = RackieDialogue.pickLine(
            rack = healthyRack(),
            mood = Mood.HAPPY,
            hourOfDay = 15,
            minuteOfHour = 0,
            event = null,
            cycleIndex = 0,
        )
        assertTrue("Expected 3:00 PM in '$line'", line.contains("3:00 PM"))

        val half = RackieDialogue.pickLine(
            rack = healthyRack(),
            mood = Mood.HAPPY,
            hourOfDay = 9,
            minuteOfHour = 30,
            event = null,
            cycleIndex = 0,
        )
        assertTrue("Expected 9:30 AM in '$half'", half.contains("9:30 AM"))
    }

    @Test
    fun `throttled or critical status takes priority over idle musings`() {
        val throttled = healthyRack().copy(
            status = RackStatus.THROTTLED,
            meters = MeterType.entries.associateWith { 15.0 },
        )
        val line = RackieDialogue.pickLine(
            rack = throttled,
            mood = Mood.SWEATING,
            hourOfDay = 15,
            minuteOfHour = 0,
            event = null,
            cycleIndex = 0,
        )
        assertTrue(line.contains("dust", ignoreCase = true) || line.contains("throttle", ignoreCase = true) || line.contains("toasty", ignoreCase = true))
    }

    @Test
    fun `event reactions and deterministic cycling return varied non-empty lines`() {
        val rack = healthyRack()
        val boop = RackieDialogue.pickLine(rack, Mood.HAPPY, 14, 15, DialogueEvent.BOOP, 0)
        val quest = RackieDialogue.pickLine(rack, Mood.HAPPY, 14, 15, DialogueEvent.QUEST_CLAIMED, 0)
        val snack = RackieDialogue.pickLine(rack, Mood.HAPPY, 14, 15, DialogueEvent.FEED_SNACK, 0)
        assertTrue(boop.isNotBlank())
        assertTrue(quest.isNotBlank())
        assertTrue(snack.isNotBlank())
        assertNotEquals(boop, quest)

        val m0 = RackieDialogue.pickLine(rack, Mood.CHILL, 14, 15, null, 0)
        val m1 = RackieDialogue.pickLine(rack, Mood.CHILL, 14, 15, null, 1)
        assertNotEquals(m0, m1)

        val widgetLine = RackieDialogue.shortWidgetLine(rack, Mood.HAPPY)
        assertTrue(widgetLine.length <= 36)
    }
}
