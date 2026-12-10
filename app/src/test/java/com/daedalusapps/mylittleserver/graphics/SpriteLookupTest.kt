package com.daedalusapps.mylittleserver.graphics

import com.daedalusapps.mylittleserver.sim.RackBranch
import com.daedalusapps.mylittleserver.ui.Mood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpriteLookupTest {

    @Test
    fun assetNameCombinesStageMoodAndSkin() {
        assertEquals("rackie_s2_happy_neon_rack", SpriteLookup.assetName(stage = 2, mood = Mood.HAPPY, skin = "neon-rack"))
    }

    @Test
    fun stageIsClampedToOneThroughFour() {
        assertEquals("rackie_s1_chill_beige_box", SpriteLookup.assetName(stage = 0, mood = Mood.CHILL, skin = "classic"))
        assertEquals("rackie_s4_chill_beige_box", SpriteLookup.assetName(stage = 9, mood = Mood.CHILL, skin = "classic"))
    }

    @Test
    fun unknownSkinFallsBackToDefault() {
        assertEquals("rackie_s3_worried_beige_box", SpriteLookup.assetName(stage = 3, mood = Mood.WORRIED, skin = "bogus"))
    }

    @Test
    fun everyStageMoodSkinCombinationHasAnAssetName() {
        for (stage in 1..4) {
            for (mood in Mood.entries) {
                for (skin in listOf("beige-box", "chrome-tower", "crt-terminal", "neon-rack")) {
                    val name = SpriteLookup.assetName(stage, mood, skin)
                    assertEquals(true, name.matches(Regex("rackie_s[1-4]_[a-z]+_[a-z0-9_]+")))
                }
            }
        }
    }

    @Test
    fun stageFourBranchesHaveLabelsAndAccentHex() {
        for (branch in RackBranch.entries) {
            assertTrue(SpriteLookup.branchLabel(branch).isNotBlank())
            assertTrue(SpriteLookup.branchAccentHex(branch) != 0L)
        }
    }
}
