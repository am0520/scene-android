package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.feature.discover.impl.MovieCategory.NOW_PLAYING
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DiscoverRefreshTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `refresh failure keeps movies visible and offers Retry`() {
        // Arrange
        val state = mutableStateOf(sampleDiscoverState)
        val actions = mutableListOf<DiscoverAction>()
        composeTestRule.setContent {
            AppTheme {
                DiscoverScreen(
                    state = state.value,
                    onAction = { actions.add(it) },
                )
            }
        }

        // Act
        composeTestRule.runOnIdle {
            state.value = state.value.copy(failedRefreshCategories = setOf(NOW_PLAYING))
        }

        // Assert
        composeTestRule.onNodeWithText("Trending This Week").assertIsDisplayed()
        composeTestRule.onNodeWithText("Couldn’t refresh movies.").assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()

        // Assert
        assertEquals(listOf(DiscoverAction.RetryRefresh), actions)
    }
}
