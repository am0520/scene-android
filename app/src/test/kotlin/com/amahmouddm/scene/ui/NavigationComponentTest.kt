package com.amahmouddm.scene.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.window.layout.FoldingFeature.Orientation
import androidx.window.layout.FoldingFeature.State
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import com.amahmouddm.scene.MainActivity
import com.amahmouddm.scene.core.screenshottesting.captureScreenshot
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val RAIL_WINDOW = "w840dp-h900dp-port-mdpi"

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavigationComponentTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // Install the window tracker before the activity starts collecting posture changes.
    @get:Rule(order = 1)
    val windowLayout = WindowLayoutInfoPublisherRule()

    @get:Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val discover = isSelectable() and hasText("Discover")
    private val favourites = isSelectable() and hasText("Favourites")

    @Test
    fun `compact width shows the compact bar`() {
        // Assert
        assertBar(compact = true)
    }

    @Test
    @Config(qualifiers = "+land")
    fun `compact height alone shows the medium bar`() {
        // Assert
        assertBar(compact = false)
    }

    @Test
    @Config(qualifiers = RAIL_WINDOW)
    fun `tabletop mode replaces the rail with the medium bar`() {
        // Arrange
        assertRail()

        // Act
        setHorizontalFold(State.HALF_OPENED)

        // Assert
        assertBar(compact = false)
    }

    @Test
    @Config(qualifiers = RAIL_WINDOW)
    fun `leaving tabletop mode restores the rail with Favourites still selected`() {
        // Arrange
        setHorizontalFold(State.HALF_OPENED)
        assertBar(compact = false)
        composeTestRule.onNode(favourites).performClick().assertIsSelected()

        // Act
        setHorizontalFold(State.FLAT)

        // Assert
        assertRail()
        composeTestRule.onNode(favourites).assertIsDisplayed().assertIsSelected()
    }

    @Test
    fun `compact bar with Favourites selected screenshot`() {
        captureFavourites("compact-bar")
    }

    @Test
    @Config(qualifiers = RAIL_WINDOW)
    fun `navigation rail with Favourites selected screenshot`() {
        captureFavourites("rail")
    }

    private fun captureFavourites(layout: String) {
        // Arrange
        val favouritesItem = composeTestRule.onNode(favourites)

        // Act
        favouritesItem.performClick()
        composeTestRule.waitForIdle()

        // Assert
        favouritesItem.assertIsDisplayed().assertIsSelected()
        composeTestRule.captureScreenshot(
            categories = listOf(javaClass.simpleName.removeSuffix("Test")),
            qualifiers = listOf(layout, "favourites"),
        )
    }

    private fun setHorizontalFold(state: State) {
        composeTestRule.runOnIdle {
            val fold = FoldingFeature(
                activity = composeTestRule.activity,
                orientation = Orientation.HORIZONTAL,
                state = state,
            )
            windowLayout.overrideWindowLayoutInfo(TestWindowLayoutInfo(listOf(fold)))
        }
        composeTestRule.waitForIdle()
    }

    private fun itemBounds(matcher: SemanticsMatcher): Rect =
        composeTestRule.onNode(matcher)
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot

    private fun assertBar(compact: Boolean) {
        val first = itemBounds(discover)
        val second = itemBounds(favourites)
        val window = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected a bottom bar", first.top > window.center.y)
        assertTrue("Expected side-by-side items", first.center.x < second.left)

        // Compact items put the label below the icon. Medium items place it beside the icon.
        val label = composeTestRule.onNode(
            hasText("Favourites") and hasAnyAncestor(isSelectable()),
            useUnmergedTree = true,
        ).fetchSemanticsNode().boundsInRoot
        if (compact) {
            assertTrue(
                "Expected the label centred below the icon",
                label.center.y > second.center.y && second.center.x in label.left..label.right,
            )
        } else {
            assertTrue(
                "Expected the label beside the icon",
                second.center.y in label.top..label.bottom,
            )
        }
    }

    private fun assertRail() {
        val first = itemBounds(discover)
        val second = itemBounds(favourites)
        val window = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected a leading rail", first.right < window.center.x)
        assertTrue("Expected vertically stacked items", first.center.y < second.top)
    }
}
