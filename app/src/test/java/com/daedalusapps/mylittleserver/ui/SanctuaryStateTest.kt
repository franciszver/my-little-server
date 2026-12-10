package com.daedalusapps.mylittleserver.ui

import com.daedalusapps.mylittleserver.sim.RetiredLegend
import org.junit.Assert.assertTrue
import org.junit.Test

class SanctuaryStateTest {

    @Test
    fun `quoteFor returns nostalgic quote with legend name and uptime days`() {
        val legend = RetiredLegend(
            name = "BentoBox",
            stage = 4,
            skin = "beige-box",
            uptimeSeconds = 86_400L * 12L,
            retiredAtWallMs = 1_000_000L,
        )
        val q0 = SanctuaryQuotes.quoteFor(legend, 0)
        val q1 = SanctuaryQuotes.quoteFor(legend, 1)
        assertTrue(q0.contains("BentoBox") || q0.contains("12d"))
        assertTrue(q1.isNotBlank())
    }
}
