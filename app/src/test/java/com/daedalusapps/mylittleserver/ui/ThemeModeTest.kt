package com.daedalusapps.mylittleserver.ui

import com.daedalusapps.mylittleserver.sim.GameMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `resolveIsDark respects SYSTEM, LIGHT, and DARK across modes`() {
        assertFalse(resolveIsDark(GameMode.COZY, ThemeMode.SYSTEM, systemDark = false))
        assertTrue(resolveIsDark(GameMode.COZY, ThemeMode.SYSTEM, systemDark = true))
        assertFalse(resolveIsDark(GameMode.COZY, ThemeMode.LIGHT, systemDark = true))
        assertTrue(resolveIsDark(GameMode.COZY, ThemeMode.DARK, systemDark = false))

        assertTrue(resolveIsDark(GameMode.HARDCORE, ThemeMode.SYSTEM, systemDark = false))
        assertFalse(resolveIsDark(GameMode.HARDCORE, ThemeMode.LIGHT, systemDark = true))
        assertTrue(resolveIsDark(GameMode.HARDCORE, ThemeMode.DARK, systemDark = false))
    }
}
