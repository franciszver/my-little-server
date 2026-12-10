package com.daedalusapps.mylittleserver.widget

import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetAccessorySpecTest {

    @Test
    fun `rectsFor returns non-empty draw specs for all 8 accessories and empty when none`() {
        assertTrue(WidgetAccessorySpecs.rectsFor(null, null, null, 64f, 64f).isEmpty())

        val heads = listOf("cozy-beanie", "cat-ears", "retro-headphones", "tiny-crown")
        val faces = listOf("pixel-shades", "blush-stickers")
        val desks = listOf("coffee-mug", "potted-succulent")

        heads.forEach { h ->
            assertTrue("Expected specs for $h", WidgetAccessorySpecs.rectsFor(h, null, null, 64f, 64f).isNotEmpty())
        }
        faces.forEach { f ->
            assertTrue("Expected specs for $f", WidgetAccessorySpecs.rectsFor(null, f, null, 64f, 64f).isNotEmpty())
        }
        desks.forEach { d ->
            assertTrue("Expected specs for $d", WidgetAccessorySpecs.rectsFor(null, null, d, 64f, 64f).isNotEmpty())
        }
    }
}
