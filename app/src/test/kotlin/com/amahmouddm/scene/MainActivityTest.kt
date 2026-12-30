package com.amahmouddm.scene

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MovieRepository
import com.amahmouddm.scene.data.movie.di.MovieRepositoryModule
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.android.testing.UninstallModules
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@HiltAndroidTest
@UninstallModules(MovieRepositoryModule::class)
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class)
class MainActivityTest {
    @BindValue
    @JvmField
    val movieRepository: MovieRepository = object : MovieRepository {
        override suspend fun getMovies(
            category: MovieCategory,
        ): Outcome<List<Movie>, MovieLoadError> = Outcome.Success(emptyList())
    }

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `recreation restores the active entry`() {
        // Arrange
        val draft = "Unsaved text"
        composeTestRule.onAllNodes(isSelectable())[1].performClick()
        composeTestRule.onNodeWithText("Open item 2").performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextInput(draft)
        composeTestRule.waitForIdle()

        // Act
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.waitForIdle()

        // Assert
        composeTestRule.onNodeWithText("Details 2").assertIsDisplayed()
        composeTestRule.onNode(hasSetTextAction()).assertTextContains(draft)

        // Act
        composeTestRule.onNodeWithText("Go back").performClick()

        // Assert
        composeTestRule.onAllNodes(isSelectable())[1].assertIsDisplayed().assertIsSelected()
    }
}
