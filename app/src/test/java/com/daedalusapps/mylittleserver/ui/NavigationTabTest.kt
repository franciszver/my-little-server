package com.daedalusapps.mylittleserver.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationTabTest {

    @Test
    fun `AppTab has Dashboard, Shop, and Rack Card`() {
        assertEquals(listOf(AppTab.DASHBOARD, AppTab.SHOP, AppTab.RACK_CARD), AppTab.entries)
        assertEquals("Dashboard", AppTab.DASHBOARD.label)
        assertEquals("Shop", AppTab.SHOP.label)
        assertEquals("Rack Card", AppTab.RACK_CARD.label)
    }
}
