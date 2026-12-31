package com.amahmouddm.scene.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotSelected
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.MainActivity
import com.amahmouddm.scene.core.network.di.NetworkEngineFactoryModule
import com.amahmouddm.scene.core.network.testServerConfig
import com.amahmouddm.scene.feature.discover.impl.di.ServerConfigModule
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.android.testing.UninstallModules
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@HiltAndroidTest
@UninstallModules(NetworkEngineFactoryModule::class, ServerConfigModule::class)
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class)
class SAppNavigationTest {
    @BindValue
    @JvmField
    val engineFactory: HttpClientEngineFactory<@JvmSuppressWildcards HttpClientEngineConfig> =
        testMovieEngine()

    @BindValue
    @JvmField
    val serverConfig = testServerConfig

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `starts on Discover with movie categories`() {
        // Assert
        assertDiscover()
        composeTestRule.onAllNodesWithText("Night Train")[0].assertIsDisplayed()
    }

    @Test
    fun `only top-level screens show the navigation component`() {
        // Arrange
        composeTestRule.onNode(isSelected()).assertIsDisplayed()
        composeTestRule.onNode(isNotSelected()).assertIsDisplayed()

        // Act
        waitForMovies()
        composeTestRule.onNodeWithContentDescription("See all Trending This Week")
            .performClick()

        // Assert
        composeTestRule.onNodeWithContentDescription("Loading Trending This Week")
            .assertIsDisplayed()
        composeTestRule.onNode(isSelected()).assertIsNotDisplayed()
        composeTestRule.onNode(isNotSelected()).assertIsNotDisplayed()

        // Act
        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()

        // Assert
        composeTestRule.onNode(isSelected()).assertIsDisplayed()
        composeTestRule.onNode(isNotSelected()).assertIsDisplayed()
    }

    @Test
    fun `See all opens the selected category and Back restores Discover`() {
        // Arrange
        assertDiscover()

        // Act
        composeTestRule.onNodeWithContentDescription("See all Trending This Week")
            .performClick()

        // Assert
        composeTestRule.onNodeWithText("Trending This Week").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Loading Trending This Week")
            .assertIsDisplayed()
        composeTestRule.onNode(isSelected()).assertIsNotDisplayed()

        // Act
        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()

        // Assert
        assertDiscover()
    }

    @Test
    fun `system Back from Category restores the Discover tab`() {
        // Arrange
        assertDiscover()
        composeTestRule.onNodeWithContentDescription("See all Trending This Week")
            .performClick()
        composeTestRule.onNodeWithContentDescription("Loading Trending This Week")
            .assertIsDisplayed()

        // Act
        pressSystemBack()

        // Assert
        assertDiscover()
    }

    @Test
    fun `system Back from Details restores the Favourites tab`() {
        // Arrange
        composeTestRule.onNode(isSelectable() and hasText("Favourites")).performClick()
        composeTestRule.onNodeWithText("Open item 2").performClick()
        composeTestRule.onNodeWithText("Opened from Favourites").assertIsDisplayed()

        // Act
        pressSystemBack()

        // Assert
        assertSelectedRoot("Favourites")
    }

    @Test
    fun `Back from the second root returns to the start`() {
        // Arrange
        assertDiscover()
        composeTestRule.onNode(isSelectable() and hasText("Favourites")).performClick()
        assertSelectedRoot("Favourites")

        // Act
        pressSystemBack()

        // Assert
        assertDiscover()
    }

    private fun waitForMovies() {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Night Train").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun pressSystemBack() {
        composeTestRule.activityRule.scenario.onActivity {
            it.onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun assertDiscover() {
        waitForMovies()
        assertSelectedRoot("Discover", content = "Trending This Week")
    }

    private fun assertSelectedRoot(label: String, content: String = label) {
        composeTestRule.onNode(hasText(content) and !isSelectable()).assertIsDisplayed()
        composeTestRule.onNode(hasText(label) and isSelectable())
            .assertIsDisplayed()
            .assertIsSelected()
    }
}
