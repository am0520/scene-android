package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieCategory.NOW_PLAYING
import com.amahmouddm.scene.core.model.MovieCategory.TOP_RATED
import com.amahmouddm.scene.core.model.MovieCategory.TRENDING_THIS_WEEK
import com.amahmouddm.scene.core.testing.android.REGULAR_PHONE_WINDOW
import com.amahmouddm.scene.core.testing.android.WIDE_LANDSCAPE_WINDOW
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = REGULAR_PHONE_WINDOW)
class DiscoverScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val state = mutableStateOf(DiscoverUiState())
    private val actions = mutableListOf<DiscoverAction>()

    @Test
    fun `pending categories show placeholders`() {
        // Arrange
        showScreen()

        // Assert
        composeTestRule.onNodeWithContentDescription("Loading Trending This Week")
            .assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Loading Now Playing").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Loading Top Rated").assertIsDisplayed()
        composeTestRule.onNodeWithText("See all").assertDoesNotExist()
    }

    @Test
    fun `See all stays hidden for eight movies`() {
        // Arrange
        showScreen(TRENDING_THIS_WEEK to movies(8))

        // Assert
        composeTestRule.onNodeWithText("Trending This Week").assertIsDisplayed()
        composeTestRule.onNodeWithText("See all").assertDoesNotExist()
    }

    @Test
    fun `eight movies with another page show See all`() {
        // Arrange
        showScreen(
            TRENDING_THIS_WEEK to movies(0),
            NOW_PLAYING to movies(0),
            TOP_RATED to movies(count = 8, hasNextPage = true),
        )

        // Act
        composeTestRule.onNodeWithContentDescription("See all Top Rated").performClick()

        // Assert
        assertEquals(listOf(DiscoverAction.SeeAll(TOP_RATED)), actions)
    }

    @Test
    @Config(qualifiers = WIDE_LANDSCAPE_WINDOW)
    fun `nine movies show eight posters and See all`() {
        // Arrange
        showScreen(NOW_PLAYING to movies(9))

        // Act
        composeTestRule.onNodeWithText("See all").performClick()

        // Assert
        (1..8).forEach { id ->
            composeTestRule.onNodeWithText("Movie $id").assertIsDisplayed()
        }
        composeTestRule.onNodeWithText("Movie 9").assertDoesNotExist()
        assertEquals(listOf(DiscoverAction.SeeAll(NOW_PLAYING)), actions)
    }

    @Test
    fun `Trending stays first even if it loads last`() {
        // Arrange
        showScreen(
            NOW_PLAYING to movies(1),
            TOP_RATED to movies(1),
        )
        composeTestRule.onNodeWithText("Now Playing").assertIsDisplayed()

        // Act
        composeTestRule.runOnIdle {
            val loaded = state.value.categories + (TRENDING_THIS_WEEK to movies(1))
            state.value = DiscoverUiState(loaded)
        }

        // Assert
        val trending = composeTestRule.onNodeWithText("Trending This Week").fetchSemanticsNode()
        val playing = composeTestRule.onNodeWithText("Now Playing").fetchSemanticsNode()
        assertTrue(trending.boundsInRoot.top < playing.boundsInRoot.top)
    }

    @Test
    fun `empty categories hide their heading and row`() {
        // Arrange
        showScreen(
            TRENDING_THIS_WEEK to movies(0),
            NOW_PLAYING to movies(1),
        )

        // Assert
        composeTestRule.onNodeWithText("Trending This Week").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Loading Trending This Week")
            .assertDoesNotExist()
        composeTestRule.onNodeWithText("Movie 1").assertIsDisplayed()
    }

    @Test
    fun `empty Discover offers Refresh`() {
        // Arrange
        showScreen(
            TRENDING_THIS_WEEK to movies(0),
            NOW_PLAYING to movies(0),
            TOP_RATED to movies(0),
        )

        // Act
        composeTestRule.onNodeWithText("Refresh").performClick()

        // Assert
        composeTestRule.onNodeWithText("No movies to show right now.").assertIsDisplayed()
        assertEquals(listOf(DiscoverAction.Refresh), actions)
    }

    @Test
    fun `Retry targets only the failed category`() {
        // Arrange
        showScreen(
            TRENDING_THIS_WEEK to movies(1),
            NOW_PLAYING to CategoryUiState.Error(),
        )

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()

        // Assert
        composeTestRule.onNodeWithText("Couldn’t load Now Playing.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Movie 1").assertIsDisplayed()
        assertEquals(listOf(DiscoverAction.Retry(NOW_PLAYING)), actions)
    }

    @Test
    fun `Retry reloads all categories if all fail`() {
        // Arrange
        showScreen(
            TRENDING_THIS_WEEK to CategoryUiState.Error(),
            NOW_PLAYING to CategoryUiState.Error(),
            TOP_RATED to CategoryUiState.Error(),
        )

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()

        // Assert
        composeTestRule.onNodeWithText("Couldn’t load movies.").assertIsDisplayed()
        assertEquals(listOf(DiscoverAction.RetryAll), actions)
    }

    @Test
    fun `offline errors take priority when all categories fail`() {
        // Arrange
        showScreen(
            TRENDING_THIS_WEEK to CategoryUiState.Error(),
            NOW_PLAYING to CategoryUiState.Error(isOffline = true),
            TOP_RATED to CategoryUiState.Error(),
        )

        // Assert
        composeTestRule.onNodeWithText("You’re offline. Check your connection and try again.")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Couldn’t load movies.").assertDoesNotExist()
    }

    @Test
    fun `the info icon requests About while loading`() {
        // Arrange
        showScreen()

        // Act
        composeTestRule.onNodeWithContentDescription("About Scene").performClick()

        // Assert
        assertEquals(listOf(DiscoverAction.About), actions)
    }

    @Test
    fun `selecting a movie passes its id`() {
        // Arrange
        showScreen(TRENDING_THIS_WEEK to movies(2))

        // Act
        composeTestRule.onNodeWithText("Movie 2").performClick()

        // Assert
        assertEquals(listOf(DiscoverAction.OpenMovie(2)), actions)
    }

    private fun showScreen(vararg categories: Pair<MovieCategory, CategoryUiState>) {
        state.value = DiscoverUiState(categories.toMap())
        composeTestRule.setContent {
            AppTheme {
                DiscoverScreen(
                    state = state.value,
                    onAction = { actions.add(it) },
                )
            }
        }
    }

    private fun movies(count: Int, hasNextPage: Boolean = false) = CategoryUiState.Content(
        movies = (1..count).map { id ->
            Movie(
                id = id,
                title = "Movie $id",
            )
        },
        hasNextPage = hasNextPage,
    )
}
