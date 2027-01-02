package com.amahmouddm.scene.feature.category.impl

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.sample.sampleMoviesFor
import com.amahmouddm.scene.core.testing.android.REGULAR_PHONE_WINDOW
import com.amahmouddm.scene.core.ui.MovieGridPagination
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = REGULAR_PHONE_WINDOW)
class CategoryScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val category = MovieCategory.TOP_RATED
    private val movies = sampleMoviesFor(category)
    private val actions = mutableListOf<CategoryAction>()

    @Test
    fun `shows the selected category name and loading placeholders`() {
        // Arrange
        showScreen(CategoryContent.Loading)

        // Assert
        composeTestRule.onNodeWithText("Top Rated").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Loading Top Rated").assertIsDisplayed()
    }

    @Test
    fun `back icon requests navigation back`() {
        // Arrange
        showScreen(CategoryContent.Loading)

        // Act
        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()

        // Assert
        assertEquals(listOf(CategoryAction.Back), actions)
    }

    @Test
    fun `selecting a movie passes its id`() {
        // Arrange
        val movie = movies.first()
        showScreen(CategoryContent.Success(movies))

        // Act
        composeTestRule.onNodeWithText(checkNotNull(movie.title)).performClick()

        // Assert
        assertEquals(listOf(CategoryAction.OpenMovie(movie.id)), actions)
    }

    @Test
    fun `Refresh in the empty state emits a refresh action`() {
        // Arrange
        showScreen(CategoryContent.Empty)
        composeTestRule.onNodeWithText("No movies in this category right now.").assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Refresh").performClick()

        // Assert
        assertEquals(listOf(CategoryAction.Refresh), actions)
    }

    @Test
    fun `Retry in the error state emits a retry action`() {
        // Arrange
        showScreen(CategoryContent.Error())
        composeTestRule.onNodeWithText("Couldn’t load movies.").assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()

        // Assert
        assertEquals(listOf(CategoryAction.RetryInitialLoad), actions)
    }

    @Test
    fun `offline category shows the offline message`() {
        // Arrange
        showScreen(CategoryContent.Error(isOffline = true))

        // Assert
        composeTestRule.onNodeWithText("You’re offline. Check your connection and try again.")
            .assertIsDisplayed()
    }

    @Test
    fun `refresh is available as an accessibility action`() {
        // Arrange
        showScreen(CategoryContent.Success(movies))
        val node = composeTestRule.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions),
        )
        val refresh = node.fetchSemanticsNode().config[SemanticsActions.CustomActions]
            .single { it.label == "Refresh" }

        // Act
        composeTestRule.runOnIdle { refresh.action() }

        // Assert
        assertEquals(listOf(CategoryAction.Refresh), actions)
    }

    @Test
    fun `page failure leaves movies visible and Retry emits a page retry action`() {
        // Arrange
        val movie = movies.first()
        showScreen(
            CategoryContent.Success(
                movies = listOf(movie),
                pagination = MovieGridPagination.ERROR,
            ),
        )
        composeTestRule.onNodeWithText(checkNotNull(movie.title)).assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()

        // Assert
        assertEquals(listOf(CategoryAction.RetryNextPage), actions)
    }

    @Test
    fun `refresh failure keeps movies visible and Retry emits a refresh retry action`() {
        // Arrange
        val state = mutableStateOf(CategoryUiState(content = CategoryContent.Success(movies)))
        composeTestRule.setContent {
            AppTheme {
                CategoryScreen(
                    category = category,
                    state = state.value,
                    onAction = { actions.add(it) },
                )
            }
        }

        // Act
        composeTestRule.runOnIdle { state.value = state.value.copy(hasRefreshFailed = true) }

        // Assert
        composeTestRule.onNodeWithText(checkNotNull(movies.first().title)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Couldn’t refresh movies.").assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()

        // Assert
        assertEquals(listOf(CategoryAction.RetryRefresh), actions)
    }

    private fun showScreen(content: CategoryContent) {
        composeTestRule.setContent {
            AppTheme {
                CategoryScreen(
                    category = category,
                    state = CategoryUiState(content = content),
                    onAction = { actions.add(it) },
                )
            }
        }
    }
}
