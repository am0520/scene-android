package com.amahmouddm.scene.feature.category.impl

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.lifecycle.viewModelScope
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.core.testing.android.REGULAR_PHONE_WINDOW
import com.amahmouddm.scene.feature.category.impl.fake.FakePagedMovieRepository
import com.amahmouddm.scene.feature.category.impl.fake.FakePagedMovieRepository.Request
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = REGULAR_PHONE_WINDOW)
class CategoryFeatureTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val category = MovieCategory.TOP_RATED
    private val repository = FakePagedMovieRepository()
    private val viewModels = mutableListOf<CategoryViewModel>()

    @After
    fun tearDown() {
        viewModels.forEach { it.viewModelScope.cancel() }
    }

    @Test
    fun `Refresh reloads the empty category`() {
        // Arrange
        showCategory()
        awaitRequests(1)
        repository.succeed(0, emptyList())
        waitForText("No movies in this category right now.")

        // Act
        composeTestRule.onNodeWithText("Refresh").performClick()
        awaitRequests(2)
        repository.succeed(1, listOf(Movie(1, title = "Refreshed movie")))
        waitForText("Refreshed movie")

        // Assert
        composeTestRule.onNodeWithText("Refreshed movie").assertIsDisplayed()
        assertEquals(
            listOf(Request(category, 1, false), Request(category, 1, true)),
            repository.requests,
        )
    }

    @Test
    fun `Retry requests the same category`() {
        // Arrange
        showCategory()
        awaitRequests(1)
        repository.fail(0, MovieLoadError.OTHER)
        waitForText("Couldn’t load movies.")

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()
        awaitRequests(2)
        repository.succeed(1, listOf(Movie(1, title = "Recovered movie")))
        waitForText("Recovered movie")

        // Assert
        composeTestRule.onNodeWithText("Recovered movie").assertIsDisplayed()
        assertEquals(List(2) { Request(category, 1, false) }, repository.requests)
    }

    @Test
    fun `reaching the six-movie threshold starts one request`() {
        // Arrange
        showCategory()
        awaitRequests(1)
        repository.succeed(0, movies(20), hasNextPage = true)
        waitForText("Movie 1")
        assertEquals(1, repository.requests.size)

        // Act
        val grid = composeTestRule.onNode(hasScrollToIndexAction())
        grid.performScrollToIndex(14)
        awaitRequests(2)
        grid.performScrollToIndex(0)
        grid.performScrollToIndex(18)
        composeTestRule.waitForIdle()

        // Assert
        assertEquals(
            listOf(Request(category, 1, false), Request(category, 2, false)),
            repository.requests,
        )
        repository.succeed(1, listOf(Movie(21, title = "Movie 21")))
    }

    @Test
    fun `restores the grid position after loading`() {
        // Arrange
        val tester = StateRestorationTester(composeTestRule)
        val viewModel = mutableStateOf(createViewModel())
        tester.setContent {
            AppTheme {
                CategoryRouteContent(
                    category = category,
                    onMovieClick = {},
                    onBack = {},
                    viewModel = viewModel.value,
                )
            }
        }
        awaitRequests(1)
        repository.succeed(0, movies(30))
        waitForText("Movie 1")
        composeTestRule.onNode(hasScrollToIndexAction()).performScrollToIndex(14)
        val original = composeTestRule.onNodeWithText("Movie 15")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot

        // Act
        composeTestRule.runOnIdle { viewModel.value = createViewModel() }
        awaitRequests(2)
        tester.emulateSavedInstanceStateRestore()
        repository.succeed(1, movies(30))
        waitForText("Movie 15")

        // Assert
        val restored = composeTestRule.onNodeWithText("Movie 15")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        assertEquals(original.top, restored.top, 1f)
    }

    private fun showCategory() {
        val viewModel = createViewModel()
        composeTestRule.setContent {
            AppTheme {
                CategoryRouteContent(
                    category = category,
                    onMovieClick = {},
                    onBack = {},
                    viewModel = viewModel,
                )
            }
        }
    }

    private fun createViewModel() = CategoryViewModel(
        category,
        repository,
    ).also { viewModels.add(it) }

    private fun movies(count: Int) = List(count) { index ->
        Movie(id = index + 1, title = "Movie ${index + 1}")
    }

    private fun awaitRequests(count: Int) {
        composeTestRule.waitUntil(timeoutMillis = 5_000) { repository.requests.size >= count }
    }

    private fun waitForText(text: String) {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
