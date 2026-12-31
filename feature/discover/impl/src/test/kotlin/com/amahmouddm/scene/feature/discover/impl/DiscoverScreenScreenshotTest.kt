package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieCategory.NOW_PLAYING
import com.amahmouddm.scene.core.model.MovieCategory.TOP_RATED
import com.amahmouddm.scene.core.model.MovieCategory.TRENDING_THIS_WEEK
import com.amahmouddm.scene.core.sample.sampleMovies
import com.amahmouddm.scene.core.testing.android.REGULAR_PHONE_WINDOW
import com.amahmouddm.scene.core.testing.android.WIDE_PORTRAIT_WINDOW
import com.amahmouddm.scene.core.testing.screenshot.captureScreenshot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SHIMMER_FRAME_MILLIS = 750L

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = REGULAR_PHONE_WINDOW)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DiscoverScreenScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `compact Discover success screenshot`() {
        // Arrange
        showScreen(sampleDiscoverState)

        // Assert
        composeTestRule.onNodeWithText("Trending This Week").assertIsDisplayed()
        capture(window = "compact", state = "success")
    }

    @Test
    fun `compact Discover mixed category states screenshot`() {
        // Arrange
        composeTestRule.mainClock.autoAdvance = false
        showScreen(
            DiscoverUiState(
                categories = mapOf(
                    TRENDING_THIS_WEEK to CategoryUiState.Loading,
                    NOW_PLAYING to CategoryUiState.Content(sampleMovies),
                    TOP_RATED to CategoryUiState.Error(),
                ),
            ),
        )

        // Act
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.mainClock.advanceTimeBy(SHIMMER_FRAME_MILLIS)
        composeTestRule.waitForIdle()

        // Assert
        composeTestRule.onNodeWithContentDescription("Loading Trending This Week")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Now Playing").assertIsDisplayed()
        composeTestRule.onNodeWithText("Couldn’t load Top Rated.").assertIsDisplayed()
        capture(window = "compact", state = "mixed")
    }

    @Test
    fun `compact Discover all categories failed screenshot`() {
        // Arrange
        showScreen(
            DiscoverUiState(
                categories = MovieCategory.entries.associateWith { CategoryUiState.Error() },
            ),
        )

        // Assert
        composeTestRule.onNodeWithText("Couldn’t load movies.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
        capture(window = "compact", state = "error")
    }

    @Test
    @Config(qualifiers = WIDE_PORTRAIT_WINDOW)
    fun `wide Discover success screenshot`() {
        // Arrange
        showScreen(sampleDiscoverState)

        // Assert
        composeTestRule.onNodeWithText("Trending This Week").assertIsDisplayed()
        capture(window = "wide", state = "success")
    }

    private fun showScreen(state: DiscoverUiState) {
        composeTestRule.setContent {
            AppTheme {
                DiscoverScreen(
                    state = state,
                    onAction = {},
                )
            }
        }
    }

    private fun capture(window: String, state: String) {
        composeTestRule.captureScreenshot(
            categories = listOf(javaClass.simpleName.removeSuffix("Test")),
            qualifiers = listOf(window, state),
        )
    }
}
