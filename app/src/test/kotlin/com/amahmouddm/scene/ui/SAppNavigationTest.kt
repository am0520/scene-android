package com.amahmouddm.scene.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotSelected
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SAppNavigationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `only top-level screens show the navigation component`() {
        // Arrange
        composeTestRule.onNode(isSelected()).assertIsDisplayed()
        composeTestRule.onNode(isNotSelected()).assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Open item 1").performClick()

        // Assert
        composeTestRule.onNodeWithText("Details 1").assertIsDisplayed()
        composeTestRule.onNode(isSelected()).assertIsNotDisplayed()
        composeTestRule.onNode(isNotSelected()).assertIsNotDisplayed()

        // Act
        composeTestRule.onNodeWithText("Go back").performClick()

        // Assert
        composeTestRule.onNode(isSelected()).assertIsDisplayed()
        composeTestRule.onNode(isNotSelected()).assertIsDisplayed()
    }

    @Test
    fun `system Back from Details restores the Home tab`() {
        // Arrange
        composeTestRule.onNodeWithText("Open item 1").performClick()
        composeTestRule.onNodeWithText("Opened from Home").assertIsDisplayed()

        // Act
        pressSystemBack()

        // Assert
        assertSelectedRoot("Home")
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
        composeTestRule.onAllNodes(isSelectable())[0].assertIsSelected()
        composeTestRule.onAllNodes(isSelectable())[1].performClick()
        composeTestRule.onAllNodes(isSelectable())[1].assertIsSelected()

        // Act
        pressSystemBack()

        // Assert
        composeTestRule.onAllNodes(isSelectable())[0].assertIsSelected()
        composeTestRule.onNodeWithText("Open item 1").assertIsDisplayed()
    }

    private fun pressSystemBack() {
        composeTestRule.activityRule.scenario.onActivity {
            it.onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun assertSelectedRoot(label: String) {
        composeTestRule.onNode(hasText(label) and !isSelectable()).assertIsDisplayed()
        composeTestRule.onNode(hasText(label) and isSelectable())
            .assertIsDisplayed()
            .assertIsSelected()
    }
}
