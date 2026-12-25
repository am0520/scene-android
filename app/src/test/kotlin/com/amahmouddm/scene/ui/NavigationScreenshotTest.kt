package com.amahmouddm.scene.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.MainActivity
import com.amahmouddm.scene.core.screenshottesting.captureScreenshot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavigationScreenshotTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    @Config(qualifiers = "w400dp-h840dp-port-mdpi")
    fun `compact bar with Favourites selected`() {
        captureFavourites("compact-bar")
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp-port-mdpi")
    fun `navigation rail with Favourites selected`() {
        captureFavourites("rail")
    }

    private fun captureFavourites(layout: String) {
        // Arrange
        val favourites = composeTestRule.onNode(isSelectable() and hasText("Favourites"))

        // Act
        favourites.performClick()
        composeTestRule.waitForIdle()

        // Assert
        favourites.assertIsDisplayed().assertIsSelected()
        composeTestRule.captureScreenshot(
            categories = listOf("container", "navigation"),
            qualifiers = listOf(layout, "favourites"),
        )
    }
}
