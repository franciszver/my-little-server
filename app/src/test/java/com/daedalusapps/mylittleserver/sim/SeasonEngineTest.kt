package com.daedalusapps.mylittleserver.sim

import com.daedalusapps.mylittleserver.save.ProceduralShopEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeasonEngineTest {

    @Test
    fun `all 12 months map to seasons and have non-blank monthly events`() {
        assertEquals(Season.WINTER, SeasonEngine.seasonForMonth(12))
        assertEquals(Season.SPRING, SeasonEngine.seasonForMonth(4))
        assertEquals(Season.SUMMER, SeasonEngine.seasonForMonth(7))
        assertEquals(Season.AUTUMN, SeasonEngine.seasonForMonth(10))

        for (m in 1..12) {
            val ev = SeasonEngine.eventForMonth(m)
            assertTrue(ev.title.isNotBlank())
            assertTrue(ev.tagline.isNotBlank())
        }
    }

    @Test
    fun `procedural shop includes seasonal item when seasonTag is passed`() {
        val items = ProceduralShopEngine.dailyFeatured(seed = 7L, dayEpoch = 200L, seasonTag = Season.WINTER.name)
        assertTrue(items.any { it.seasonTag == "WINTER" })
    }
}
