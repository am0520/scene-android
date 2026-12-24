package com.amahmouddm.scene.core.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationStateTest {
    @Test
    fun `current route follows the active stack`() {
        // Arrange
        val state = NavigationState(
            startRoute = FirstRoot,
            topLevelRoute = mutableStateOf<NavKey>(SecondRoot),
            backStacks = mapOf(
                FirstRoot to NavBackStack<NavKey>(FirstRoot),
                SecondRoot to NavBackStack<NavKey>(
                    SecondRoot,
                    Child,
                ),
            ),
        )

        assertEquals(Child, state.currentRoute)

        // Act
        state.topLevelRoute = FirstRoot

        // Assert
        assertEquals(FirstRoot, state.currentRoute)
    }
}
