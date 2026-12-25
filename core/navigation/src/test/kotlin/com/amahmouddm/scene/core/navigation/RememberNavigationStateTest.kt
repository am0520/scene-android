package com.amahmouddm.scene.core.navigation

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RememberNavigationStateTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `starts at the configured root`() {
        // Arrange
        lateinit var state: NavigationState

        // Act
        composeTestRule.setContent {
            state = rememberNavigationState(
                startRoute = SecondRoot,
                topLevelRoutes = linkedSetOf(
                    FirstRoot,
                    SecondRoot,
                ),
            )
        }

        // Assert
        composeTestRule.runOnIdle {
            assertEquals(SecondRoot, state.topLevelRoute)
            assertEquals(SecondRoot, state.currentRoute)
            assertEquals(
                setOf(FirstRoot, SecondRoot),
                state.backStacks.keys,
            )
            assertEquals(
                listOf(FirstRoot),
                state.backStacks.getValue(FirstRoot).toList(),
            )
            assertEquals(
                listOf(SecondRoot),
                state.backStacks.getValue(SecondRoot).toList(),
            )
        }
    }
}
