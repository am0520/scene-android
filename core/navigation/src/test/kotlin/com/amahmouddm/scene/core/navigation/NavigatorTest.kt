package com.amahmouddm.scene.core.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigatorTest {
    private val state = NavigationState(
        startRoute = FirstRoot,
        topLevelRoute = mutableStateOf<NavKey>(FirstRoot),
        backStacks = mapOf(
            FirstRoot to NavBackStack<NavKey>(FirstRoot),
            SecondRoot to NavBackStack<NavKey>(SecondRoot),
        ),
    )
    private val navigator = Navigator(state)

    @Test
    fun `selecting a root switches stacks`() {
        // Act
        navigator.navigate(SecondRoot)

        // Assert
        assertEquals(SecondRoot, state.topLevelRoute)
        assertEquals(SecondRoot, state.currentRoute)
        assertStacks(listOf(FirstRoot), listOf(SecondRoot))
    }

    @Test
    fun `reselecting the active root leaves both stacks unchanged`() {
        // Arrange
        navigator.navigate(SecondRoot)

        // Act
        navigator.navigate(SecondRoot)

        // Assert
        assertEquals(SecondRoot, state.topLevelRoute)
        assertStacks(listOf(FirstRoot), listOf(SecondRoot))
    }

    @Test
    fun `switching back preserves nested entries`() {
        // Arrange
        navigator.navigate(SecondRoot)
        navigator.navigate(Child)
        navigator.navigate(FirstRoot)

        // Act
        navigator.navigate(SecondRoot)

        // Assert
        assertEquals(SecondRoot, state.topLevelRoute)
        assertEquals(Child, state.currentRoute)
        assertStacks(listOf(FirstRoot), listOf(SecondRoot, Child))
    }

    @Test
    fun `nested navigation adds to the active stack`() {
        // Arrange
        navigator.navigate(SecondRoot)

        // Act
        navigator.navigate(Child)

        // Assert
        assertEquals(SecondRoot, state.topLevelRoute)
        assertStacks(listOf(FirstRoot), listOf(SecondRoot, Child))
    }

    @Test
    fun `navigating to the same child twice adds two entries`() {
        // Arrange
        navigator.navigate(Child)

        // Act
        navigator.navigate(Child)

        // Assert
        assertEquals(FirstRoot, state.topLevelRoute)
        assertStacks(listOf(FirstRoot, Child, Child), listOf(SecondRoot))
    }

    @Test
    fun `Back removes only the current entry`() {
        // Arrange
        navigator.navigate(SecondRoot)
        navigator.navigate(Child)
        navigator.navigate(Child)

        // Act
        navigator.goBack()

        // Assert
        assertEquals(SecondRoot, state.topLevelRoute)
        assertStacks(listOf(FirstRoot), listOf(SecondRoot, Child))
    }

    @Test
    fun `Back from another root returns to the start stack`() {
        // Arrange
        navigator.navigate(SecondRoot)

        // Act
        navigator.goBack()

        // Assert
        assertEquals(FirstRoot, state.topLevelRoute)
        assertStacks(listOf(FirstRoot), listOf(SecondRoot))
    }

    private fun assertStacks(
        first: List<NavKey>,
        second: List<NavKey>,
    ) {
        assertEquals(first, state.backStacks.getValue(FirstRoot).toList())
        assertEquals(second, state.backStacks.getValue(SecondRoot).toList())
    }
}
