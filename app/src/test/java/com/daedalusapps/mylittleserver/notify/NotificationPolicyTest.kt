package com.daedalusapps.mylittleserver.notify

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.DailyQuest
import com.daedalusapps.mylittleserver.sim.DailyQuestKind
import com.daedalusapps.mylittleserver.sim.DailyQuestState
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import com.daedalusapps.mylittleserver.sim.RackStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPolicyTest {

    private fun save(
        prefs: NotificationPrefs = NotificationPrefs(),
        sentToday: Int = 0,
        dayEpoch: Long = 100L,
        status: RackStatus = RackStatus.HEALTHY,
        vacation: Boolean = false,
        streak: Int = 5,
    ): SaveData = SaveData(
        seed = 1L,
        rack = RackState.new("Rackie", GameMode.COZY, 1_000_000L).copy(
            status = status,
            vacationModeActive = vacation,
        ),
        lastWallMs = 1_000_000L,
        bootNonce = "nonce",
        dailyStreakDays = streak,
        dailyQuests = DailyQuestState(
            dayEpoch = dayEpoch,
            quests = listOf(
                DailyQuest("q1", DailyQuestKind.BOOP, "Boop Rackie", 3, 0, 20, false),
            ),
        ),
        notificationPrefs = prefs,
        notificationsSentToday = sentToday,
        notificationsDayEpoch = dayEpoch,
    )

    @Test
    fun `respects master toggle, frequency caps, quiet hours, and vacation mode`() {
        val dayMs = 100L * 86_400_000L + 12 * 3_600_000L
        assertNull(NotificationPolicy.decideNextNotification(save(prefs = NotificationPrefs(enabled = false)), dayMs, 14))
        assertNull(NotificationPolicy.decideNextNotification(save(prefs = NotificationPrefs(frequency = NotificationFrequency.OFF)), dayMs, 14))
        assertNull(NotificationPolicy.decideNextNotification(save(prefs = NotificationPrefs(frequency = NotificationFrequency.GENTLE), sentToday = 1), dayMs, 14))
        assertNull(NotificationPolicy.decideNextNotification(save(vacation = true), dayMs, 14))
        // Quiet hours wrap-around 22..7
        assertNull(NotificationPolicy.decideNextNotification(save(), dayMs, 23))
        assertNull(NotificationPolicy.decideNextNotification(save(), dayMs, 3))
        assertNotNull(NotificationPolicy.decideNextNotification(save(), dayMs, 14))
    }

    @Test
    fun `prioritizes critical care alert over daily quests and buddy check-ins`() {
        val dayMs = 100L * 86_400_000L + 12 * 3_600_000L
        val critical = NotificationPolicy.decideNextNotification(save(status = RackStatus.THROTTLED), dayMs, 14)
        assertNotNull(critical)
        assertEquals(NotificationCategory.CARE_ALERT, critical!!.category)
        assertTrue(critical.body.contains("Rackie"))

        val quest = NotificationPolicy.decideNextNotification(save(status = RackStatus.HEALTHY), dayMs, 14)
        assertNotNull(quest)
        assertEquals(NotificationCategory.DAILY_QUEST, quest!!.category)
        assertTrue(quest.body.contains("5"))
    }
}
