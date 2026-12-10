package com.daedalusapps.mylittleserver.game

import com.daedalusapps.mylittleserver.save.SaveRepository
import com.daedalusapps.mylittleserver.sim.GameMode
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GameSessionTest {

    private lateinit var dir: File
    private var wallMs = 0L
    private var monotonicMs = 0L

    private fun session() = GameSession(SaveRepository(File(dir, "rack.json"))) {
        ClockReading(wallMs, monotonicMs)
    }

    @Before
    fun setUp() {
        dir = File.createTempFile("mls-session", "-dir").apply { delete(); mkdirs() }
    }

    @After
    fun tearDown() {
        dir.walkBottomUp().forEach { it.delete() }
    }

    @Test
    fun provisionThenResumeAdvancesSimOncePerInterval() {
        val session = session()
        session.provision("keeper", GameMode.COZY)

        wallMs = 10L * 3600_000L
        monotonicMs = 10L * 3600_000L
        val first = session.resume()
        assertNotNull(first)
        val thermalAfter10h = first!!.rack.meters.getValue(com.daedalusapps.mylittleserver.sim.MeterType.THERMAL)
        assertTrue("thermal should decay: $thermalAfter10h", thermalAfter10h < 100.0)

        val second = session.resume()
        assertEquals(thermalAfter10h, second!!.rack.meters.getValue(com.daedalusapps.mylittleserver.sim.MeterType.THERMAL), 0.001)
    }

    @Test
    fun resumeWithoutSaveReturnsNull() {
        assertNull(session().resume())
    }

    @Test
    fun updateMutatesAndPersists() {
        val session = session()
        session.provision("keeper", GameMode.COZY)
        val updated = session.update { it.copy(rack = it.rack.copy(credits = 77)) }
        assertEquals(77, updated?.rack?.credits)
        assertEquals(77, session.resume()?.rack?.credits)
    }

    @Test
    fun resumePlansAndAppliesEventsOverElapsedTime() {
        val session = session()
        session.provision("keeper", GameMode.HARDCORE)

        // Advance 24 hours so EventScheduler (35%/hr) is virtually guaranteed to fire events
        wallMs = 24L * 3600_000L
        monotonicMs = 24L * 3600_000L
        val resumed = session.resume()!!
        assertTrue("Expected pending events after 24h in Hardcore", resumed.rack.pendingEvents.isNotEmpty())
    }

    @Test
    fun resumeSkipsEventsWhenVacationModeActive() {
        val session = session()
        session.provision("keeper", GameMode.HARDCORE)
        session.update { it.copy(rack = it.rack.copy(vacationModeActive = true)) }

        wallMs = 24L * 3600_000L
        monotonicMs = 24L * 3600_000L
        val resumed = session.resume()!!
        assertTrue("Expected no events in vacation mode", resumed.rack.pendingEvents.isEmpty())
        assertEquals(100.0, resumed.rack.meters.getValue(com.daedalusapps.mylittleserver.sim.MeterType.THERMAL), 0.001)
    }

    @Test
    fun resumeUsesOwnedPartsToSlowDecay() {
        val sessionWithParts = GameSession(SaveRepository(File(dir, "parts.json"))) {
            ClockReading(wallMs, monotonicMs)
        }
        sessionWithParts.provision("parts", GameMode.HARDCORE)
        sessionWithParts.update { it.copy(seed = 1L, ownedParts = listOf("dust-filter", "thermal-paste")) }

        val sessionPlain = GameSession(SaveRepository(File(dir, "plain.json"))) {
            ClockReading(wallMs, monotonicMs)
        }
        sessionPlain.provision("plain", GameMode.HARDCORE)
        sessionPlain.update { it.copy(seed = 1L) }

        wallMs = 4L * 3600_000L
        monotonicMs = 4L * 3600_000L
        val withParts = sessionWithParts.resume()!!
        val plain = sessionPlain.resume()!!

        val thermalWithParts = withParts.rack.meters.getValue(com.daedalusapps.mylittleserver.sim.MeterType.THERMAL)
        val thermalPlain = plain.rack.meters.getValue(com.daedalusapps.mylittleserver.sim.MeterType.THERMAL)
        assertTrue("Owned parts should slow thermal decay: $thermalWithParts vs $thermalPlain", thermalWithParts > thermalPlain)
    }
}
