package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.Movie
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MovieItemTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `a missing poster leaves the movie selectable`() {
        // Arrange
        var selected = false
        val movie = Movie(
            id = 1,
            title = "Night Train",
        )
        composeTestRule.setContent {
            AppTheme {
                MovieItem(
                    movie = movie,
                    onClick = { selected = true },
                    modifier = Modifier
                        .width(dimensionResource(R.dimen.feature_discover_impl_movie_width))
                        .testTag("movie"),
                )
            }
        }

        // Act
        composeTestRule.onNodeWithTag("movie").performClick()

        // Assert
        composeTestRule.onNodeWithText("Night Train").assertIsDisplayed()
        assertTrue(selected)
    }

    @Test
    fun `a missing title falls back to the original`() {
        // Arrange
        val movie = Movie(
            id = 1,
            title = " ",
            originalTitle = "Treno di notte",
        )

        // Act
        showMovie(movie)

        // Assert
        composeTestRule.onNodeWithText("Treno di notte").assertIsDisplayed()
    }

    @Test
    fun `shows Untitled if both titles are missing`() {
        // Arrange
        val movie = Movie(id = 1)

        // Act
        showMovie(movie)

        // Assert
        composeTestRule.onNodeWithText("Untitled").assertIsDisplayed()
    }

    @Test
    fun `a blank poster leaves the movie title visible`() {
        // Arrange
        val movie = Movie(
            id = 1,
            title = "Night Train",
            posterUrl = " ",
        )

        // Act
        showMovie(movie)

        // Assert
        composeTestRule.onNodeWithText("Night Train").assertIsDisplayed()
    }

    private fun showMovie(movie: Movie) {
        composeTestRule.setContent {
            AppTheme {
                MovieItem(
                    movie = movie,
                    onClick = {},
                    modifier = Modifier.width(
                        dimensionResource(R.dimen.feature_discover_impl_movie_width),
                    ),
                )
            }
        }
    }
}
