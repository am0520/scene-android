package com.amahmouddm.scene.core.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationStateTest {
    @Test
    fun `current route returns last destination of selected stack`() {
        // Arrange
        val state = NavigationState(
            startRoute = HomeNavKey,
            topLevelRoute = mutableStateOf<NavKey>(FavouritesNavKey),
            backStacks = mapOf(
                HomeNavKey to NavBackStack<NavKey>(HomeNavKey),
                FavouritesNavKey to NavBackStack<NavKey>(
                    FavouritesNavKey,
                    DetailsNavKey,
                ),
            ),
        )

        // Act
        val currentRoute = state.currentRoute

        // Assert
        assertEquals(DetailsNavKey, currentRoute)
    }
}
