package com.amahmouddm.scene.feature.category.impl

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.sample.sampleMoviesFor
import com.amahmouddm.scene.core.testing.android.REGULAR_PHONE_WINDOW
import com.amahmouddm.scene.core.testing.android.WIDE_PORTRAIT_WINDOW
import com.amahmouddm.scene.core.testing.screenshot.captureScreenshot
import com.amahmouddm.scene.core.ui.MovieGridPagination
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val ANIMATION_FRAME_MILLIS = 750L

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = REGULAR_PHONE_WINDOW)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CategoryScreenScreenshotTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val category = MovieCategory.TOP_RATED
    private val movies = sampleMoviesFor(category)

    @Test
    fun `compact Category success screenshot`() {
        // Arrange
        showScreen(CategoryContent.Success(movies))

        // Assert
        assertMovieContent()
        capture(window = "compact", state = "success")
    }

    @Test
    @Config(qualifiers = WIDE_PORTRAIT_WINDOW)
    fun `wide Category success screenshot`() {
        // Arrange
        showScreen(CategoryContent.Success(movies))

        // Assert
        assertMovieContent()
        capture(window = "wide", state = "success")
    }

    @Test
    fun `compact Category loading screenshot`() {
        // Arrange
        composeTestRule.mainClock.autoAdvance = false
        showScreen(CategoryContent.Loading)

        // Act
        settleAnimation()

        // Assert
        composeTestRule.onNodeWithContentDescription("Loading Top Rated").assertIsDisplayed()
        capture(window = "compact", state = "loading")
    }

    @Test
    fun `compact Category empty screenshot`() {
        // Arrange
        showScreen(CategoryContent.Empty)

        // Assert
        composeTestRule.onNodeWithText("No movies in this category right now.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Refresh").assertIsDisplayed()
        capture(window = "compact", state = "empty")
    }

    @Test
    fun `compact Category error screenshot`() {
        // Arrange
        showScreen(CategoryContent.Error())

        // Assert
        composeTestRule.onNodeWithText("Couldn’t load movies.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
        capture(window = "compact", state = "error")
    }

    @Test
    fun `compact Category offline screenshot`() {
        // Arrange
        showScreen(CategoryContent.Error(isOffline = true))

        // Assert
        composeTestRule.onNodeWithText("You’re offline. Check your connection and try again.")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
        capture(window = "compact", state = "offline")
    }

    @Test
    fun `compact Category pagination loading screenshot`() {
        // Arrange
        composeTestRule.mainClock.autoAdvance = false
        showScreen(
            CategoryContent.Success(
                movies = movies.take(2),
                pagination = MovieGridPagination.LOADING,
            ),
        )

        // Act
        settleAnimation()

        // Assert
        assertMovieContent()
        composeTestRule.onNodeWithContentDescription("Loading more movies").assertIsDisplayed()
        capture(window = "compact", state = "pagination-loading")
    }

    @Test
    fun `compact Category pagination error screenshot`() {
        // Arrange
        showScreen(
            CategoryContent.Success(
                movies = movies.take(2),
                pagination = MovieGridPagination.ERROR,
            ),
        )

        // Assert
        assertMovieContent()
        composeTestRule.onNodeWithContentDescription("Retry loading more movies")
            .assertIsDisplayed()
        capture(window = "compact", state = "pagination-error")
    }

    @Test
    fun `compact Category refresh failure screenshot`() {
        // Arrange
        composeTestRule.mainClock.autoAdvance = false
        showScreen(
            content = CategoryContent.Success(movies),
            refreshFailed = true,
        )

        // Act
        settleAnimation()

        // Assert
        assertMovieContent()
        composeTestRule.onNodeWithText("Couldn’t refresh movies.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
        capture(window = "compact", state = "refresh-failure")
    }

    private fun showScreen(
        content: CategoryContent,
        refreshFailed: Boolean = false,
    ) {
        composeTestRule.setContent {
            AppTheme {
                CategoryScreen(
                    category = category,
                    state = CategoryUiState(content = content, refreshFailed = refreshFailed),
                    onAction = {},
                )
            }
        }
    }

    private fun assertMovieContent() {
        composeTestRule.onNodeWithText("Top Rated").assertIsDisplayed()
        composeTestRule.onNodeWithText(checkNotNull(movies.first().title)).assertIsDisplayed()
    }

    private fun settleAnimation() {
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.mainClock.advanceTimeBy(ANIMATION_FRAME_MILLIS)
        composeTestRule.waitForIdle()
    }

    private fun capture(window: String, state: String) {
        composeTestRule.captureScreenshot(
            categories = listOf(javaClass.simpleName.removeSuffix("Test")),
            qualifiers = listOf(window, state),
        )
    }
}
