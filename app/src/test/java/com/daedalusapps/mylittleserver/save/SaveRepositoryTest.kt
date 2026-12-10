package com.daedalusapps.mylittleserver.save

import com.daedalusapps.mylittleserver.sim.ClockGuard
import com.daedalusapps.mylittleserver.sim.GameMode
import com.daedalusapps.mylittleserver.sim.RackState
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SaveRepositoryTest {

    private lateinit var dir: File
    private lateinit var saveFile: File

    @Before
    fun setUp() {
        dir = File.createTempFile("mls-save", "-dir").apply { delete(); mkdirs() }
        saveFile = File(dir, "rack.json")
    }

    @After
    fun tearDown() {
        dir.walkBottomUp().forEach { it.delete() }
    }

    private fun sampleSave() = SaveData(
        seed = 42L,
        rack = RackState.new(name = "keeper", mode = GameMode.HARDCORE, startWallMs = 1_000L),
        lastWallMs = 5_000L,
        lastMonotonicMs = 2_000L,
        bootNonce = "nonce-1",
    )

    @Test
    fun saveLoadRoundTripPreservesEverything() {
        val repo = SaveRepository(saveFile)
        val original = sampleSave()
        repo.save(original)
        val loaded = repo.load()
        assertNotNull(loaded)
        assertEquals(original, loaded)
    }

    @Test
    fun missingFileLoadsAsNull() {
        assertNull(SaveRepository(saveFile).load())
    }

    @Test
    fun corruptFileLoadsAsNull() {
        saveFile.writeText("this is not json {{{")
        assertNull(SaveRepository(saveFile).load())
    }

    @Test
    fun futureVersionLoadsAsNull() {
        val future = sampleSave().copy(version = SaveData.CURRENT_VERSION + 1)
        SaveRepository(saveFile).save(future)
        assertNull(SaveRepository(saveFile).load())
    }

    @Test
    fun saveLeavesNoTempFileBehind() {
        val repo = SaveRepository(saveFile)
        repo.save(sampleSave())
        repo.save(sampleSave().copy(bootNonce = "nonce-2"))
        val leftovers = dir.listFiles()!!.filter { it.name.endsWith(".tmp") }
        assertTrue("temp files left behind: ${leftovers.map { it.name }}", leftovers.isEmpty())
    }

    @Test
    fun rewoundWallClockYieldsZeroElapsedThroughSavedGuard() {
        val saved = sampleSave() // lastWallMs = 5_000
        val guard = ClockGuard(saved.lastWallMs, saved.lastMonotonicMs)
        assertEquals(0L, guard.elapsedMs(nowWallMs = 4_000L, nowMonotonicMs = 2_100L))
    }

    @Test
    fun retiredRacksRoundTrip() {
        val withRetired = sampleSave().copy(
            retiredRacks = listOf(
                RetiredRack(
                    name = "old-rack",
                    mode = GameMode.HARDCORE,
                    stage = 3,
                    retiredAtWallMs = 999L,
                    uptimeSeconds = 12345L,
                ),
            ),
        )
        val repo = SaveRepository(saveFile)
        repo.save(withRetired)
        assertEquals(withRetired, repo.load())
    }
}
