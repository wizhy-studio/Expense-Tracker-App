package com.wizhy.expensetracker

import com.wizhy.expensetracker.ui.navigation.WizhyDestination
import com.wizhy.expensetracker.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Phase1FoundationTest {

    @Test
    fun themeModeFromStored_defaultsToDarkWhenNullOrInvalid() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromStored(null))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStored("UNKNOWN"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStored("LIGHT"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStored("SYSTEM"))
    }

    @Test
    fun bottomNavigation_hasFivePrimaryDestinations() {
        assertEquals(5, WizhyDestination.bottomNavItems.size)
        assertEquals(
            listOf("home", "transactions", "statistics", "budget", "settings"),
            WizhyDestination.bottomNavItems.map { it.route },
        )
    }

    @Test
    fun appErrorHandler_reportsAndClearsErrors() {
        val handler = AppErrorHandler()
        assertNull(handler.errorMessage.value)

        handler.reportError("Database error")
        assertEquals("Database error", handler.errorMessage.value)

        handler.clearError()
        assertNull(handler.errorMessage.value)
    }
}
