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
    fun `initial navigation state contains correct root destinations`() {
        lateinit var state: NavigationState

        // Arrange & Act
        composeTestRule.setContent {
            state = rememberNavigationState(
                startRoute = HomeNavKey,
                topLevelRoutes = setOf(
                    HomeNavKey,
                    FavouritesNavKey,
                ),
            )
        }

        // Assert
        composeTestRule.runOnIdle {
            assertEquals(HomeNavKey, state.topLevelRoute)
            assertEquals(
                setOf(HomeNavKey, FavouritesNavKey),
                state.backStacks.keys,
            )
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
}
