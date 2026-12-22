package com.amahmouddm.scene.core.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigatorTest {

    private data object HomeNavKey : NavKey
    private data object FavouritesNavKey : NavKey
    private data object DetailsNavKey : NavKey

    @Test
    fun `navigate to top level selects it`() {
        // Arrange
        val state = NavigationState(
            startRoute = HomeNavKey,
            topLevelRoute = mutableStateOf<NavKey>(HomeNavKey),
            backStacks = mapOf(
                HomeNavKey to NavBackStack<NavKey>(HomeNavKey),
                FavouritesNavKey to NavBackStack<NavKey>(FavouritesNavKey),
            ),
        )

        val navigator = Navigator(state)

        // Act
        navigator.navigate(FavouritesNavKey)

        // Assert
        assertEquals(FavouritesNavKey, state.topLevelRoute)

        assertEquals(
            listOf(HomeNavKey),
            state.backStacks.getValue(HomeNavKey).toList(),
        )

        assertEquals(
            listOf(FavouritesNavKey),
            state.backStacks.getValue(FavouritesNavKey).toList(),
        )
    }

    @Test
    fun `navigate to non top level adds it to current stack`() {
        // Arrange
        val state = NavigationState(
            startRoute = HomeNavKey,
            topLevelRoute = mutableStateOf<NavKey>(FavouritesNavKey),
            backStacks = mapOf(
                HomeNavKey to NavBackStack<NavKey>(HomeNavKey),
                FavouritesNavKey to NavBackStack<NavKey>(FavouritesNavKey),
            ),
        )

        val navigator = Navigator(state)

        // Act
        navigator.navigate(DetailsNavKey)

        // Assert
        assertEquals(FavouritesNavKey, state.topLevelRoute)

        assertEquals(
            listOf(FavouritesNavKey, DetailsNavKey),
            state.backStacks.getValue(FavouritesNavKey).toList(),
        )

        assertEquals(
            listOf(HomeNavKey),
            state.backStacks.getValue(HomeNavKey).toList(),
        )
    }

    @Test
    fun `go back removes last entry from current stack`() {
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

        val navigator = Navigator(state)

        // Act
        navigator.goBack()

        // Assert
        assertEquals(FavouritesNavKey, state.topLevelRoute)

        assertEquals(
            listOf(FavouritesNavKey),
            state.backStacks.getValue(FavouritesNavKey).toList(),
        )

        assertEquals(
            listOf(HomeNavKey),
            state.backStacks.getValue(HomeNavKey).toList(),
        )
    }

    @Test
    fun `go back from non start root selects start route`() {
        // Arrange
        val state = NavigationState(
            startRoute = HomeNavKey,
            topLevelRoute = mutableStateOf<NavKey>(FavouritesNavKey),
            backStacks = mapOf(
                HomeNavKey to NavBackStack<NavKey>(HomeNavKey),
                FavouritesNavKey to NavBackStack<NavKey>(FavouritesNavKey),
            ),
        )

        val navigator = Navigator(state)

        // Act
        navigator.goBack()

        // Assert
        assertEquals(HomeNavKey, state.topLevelRoute)

        assertEquals(
            listOf(HomeNavKey),
            state.backStacks.getValue(HomeNavKey).toList(),
        )

        assertEquals(
            listOf(FavouritesNavKey),
            state.backStacks.getValue(FavouritesNavKey).toList(),
        )
    }
}
