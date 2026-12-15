package com.daedalusapps.mylittleserver.ui

import org.junit.Assert.assertTrue
import org.junit.Test

class RackieHeroSizeTest {

    @Test
    fun `stageHeroSize grows strictly with stage 1 through 4`() {
        val s1 = stageHeroSize(1)
        val s2 = stageHeroSize(2)
        val s3 = stageHeroSize(3)
        val s4 = stageHeroSize(4)
        assertTrue(s1 < s2)
        assertTrue(s2 < s3)
        assertTrue(s3 < s4)
    }
}
