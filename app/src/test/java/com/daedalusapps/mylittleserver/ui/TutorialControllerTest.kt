package com.daedalusapps.mylittleserver.ui

import com.daedalusapps.mylittleserver.save.SaveData
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TutorialControllerTest {

    private fun save(tutorialCompleted: Boolean = false, careSessions: Int = 0): SaveData = SaveData(
        seed = 1L,
        rack = RackState.new("Rackie", GameMode.COZY, 1_000_000L).copy(totalCareSessions = careSessions),
        lastWallMs = 1_000_000L,
        bootNonce = "nonce",
        tutorialCompleted = tutorialCompleted,
    )

    @Test
    fun `shouldAutoStart is true only for fresh uncompleted saves`() {
        assertTrue(TutorialController.shouldAutoStart(save(tutorialCompleted = false, careSessions = 0)))
        assertFalse(TutorialController.shouldAutoStart(save(tutorialCompleted = true, careSessions = 0)))
        assertFalse(TutorialController.shouldAutoStart(save(tutorialCompleted = false, careSessions = 2)))
    }

    @Test
    fun `step navigation clamps cleanly and skip or complete finishes`() {
        var state = TutorialController.start()
        assertTrue(state.active)
        assertEquals(0, state.stepIndex)

        state = TutorialController.back(state)
        assertEquals(0, state.stepIndex)

        repeat(TutorialStep.entries.size + 2) {
            state = TutorialController.next(state)
        }
        assertFalse(state.active)

        val skipped = TutorialController.skip()
        assertFalse(skipped.active)

        val replayed = TutorialController.start()
        assertTrue(replayed.active)
        assertEquals(0, replayed.stepIndex)
    }

    @Test
    fun `tutorial steps substitute user server name instead of Rackie`() {
        listOf(
            TutorialStep.MEET_RACKIE.titleFor("BentoBox"),
            TutorialStep.MEET_RACKIE.bodyFor("BentoBox"),
            TutorialStep.VITALS_AND_MOOD.bodyFor("BentoBox"),
            TutorialStep.SETTINGS_AND_WIDGETS.bodyFor("BentoBox"),
        ).forEach { text ->
            assertTrue("Expected BentoBox in '$text'", text.contains("BentoBox"))
            assertFalse("Unexpected Rackie in '$text'", text.contains("Rackie"))
        }
    }
}
