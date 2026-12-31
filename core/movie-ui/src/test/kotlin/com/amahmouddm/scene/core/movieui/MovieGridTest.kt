package com.amahmouddm.scene.core.movieui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.sample.sampleMovies
import com.amahmouddm.scene.core.testing.android.REGULAR_PHONE_WINDOW
import com.amahmouddm.scene.core.testing.android.WIDE_PORTRAIT_WINDOW
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = REGULAR_PHONE_WINDOW)
class MovieGridTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `compact grid adapts to two columns`() {
        // Arrange
        showGrid()

        // Assert
        val first = boundsOf(sampleMovies[0])
        val second = boundsOf(sampleMovies[1])
        val third = boundsOf(sampleMovies[2])
        assertEquals(first.top, second.top, 1f)
        assertTrue(first.left < second.left)
        assertTrue(third.top > first.top)
    }

    @Test
    @Config(qualifiers = WIDE_PORTRAIT_WINDOW)
    fun `wide grid fits more columns`() {
        // Arrange
        showGrid()

        // Assert
        val first = boundsOf(sampleMovies[0])
        val third = boundsOf(sampleMovies[2])
        assertEquals(first.top, third.top, 1f)
        assertTrue(first.left < third.left)
    }

    @Test
    fun `restores the first visible movie and offset`() {
        // Arrange
        val movies = List(40) { index ->
            Movie(id = index + 1, title = "Movie ${index + 1}")
        }
        lateinit var gridState: LazyGridState
        val restorationTester = StateRestorationTester(composeTestRule)
        restorationTester.setContent {
            AppTheme {
                gridState = rememberLazyGridState()
                MovieGrid(
                    movies = movies,
                    gridState = gridState,
                    onMovieClick = {},
                    onRetryPage = {},
                )
            }
        }
        composeTestRule.runOnIdle {
            gridState.requestScrollToItem(16, 17)
        }
        composeTestRule.waitForIdle()
        val original = composeTestRule.runOnIdle {
            movies[gridState.firstVisibleItemIndex].id to gridState.firstVisibleItemScrollOffset
        }
        assertTrue(original.first > 0)
        assertTrue(original.second > 0)

        // Act
        restorationTester.emulateSavedInstanceStateRestore()

        // Assert
        composeTestRule.runOnIdle {
            assertEquals(original.first, movies[gridState.firstVisibleItemIndex].id)
            assertEquals(original.second, gridState.firstVisibleItemScrollOffset)
        }
    }

    @Test
    @Config(qualifiers = WIDE_PORTRAIT_WINDOW)
    fun `resizing the grid keeps the first visible movie in view`() {
        // Arrange
        val movies = List(60) { index ->
            Movie(id = index + 1, title = "Movie ${index + 1}")
        }
        val width = mutableStateOf(411.dp)
        lateinit var gridState: LazyGridState
        composeTestRule.setContent {
            AppTheme {
                gridState = rememberLazyGridState()
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.width(width.value)) {
                        MovieGrid(
                            movies = movies,
                            gridState = gridState,
                            onMovieClick = {},
                            onRetryPage = {},
                        )
                    }
                }
            }
        }
        composeTestRule.runOnIdle {
            gridState.requestScrollToItem(16, 17)
        }
        composeTestRule.waitForIdle()
        val (movieId, viewportWidth) = composeTestRule.runOnIdle {
            movies[gridState.firstVisibleItemIndex].id to gridState.layoutInfo.viewportSize.width
        }

        // Act
        composeTestRule.runOnIdle { width.value = 840.dp }

        // Assert
        composeTestRule.runOnIdle {
            assertTrue(gridState.layoutInfo.viewportSize.width > viewportWidth)
            assertTrue(gridState.layoutInfo.visibleItemsInfo.any { it.key == movieId })
        }
    }

    private fun showGrid() {
        composeTestRule.setContent {
            AppTheme {
                MovieGrid(
                    movies = sampleMovies,
                    gridState = rememberLazyGridState(),
                    onMovieClick = {},
                    onRetryPage = {},
                )
            }
        }
    }

    private fun boundsOf(movie: Movie) = composeTestRule
        .onNodeWithText(checkNotNull(movie.title))
        .assertIsDisplayed()
        .fetchSemanticsNode()
        .boundsInRoot
}
