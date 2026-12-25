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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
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
