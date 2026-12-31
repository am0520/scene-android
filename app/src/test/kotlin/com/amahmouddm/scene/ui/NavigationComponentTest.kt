package com.amahmouddm.scene.ui

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import androidx.navigation3.runtime.NavKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.window.layout.FoldingFeature.Orientation
import androidx.window.layout.FoldingFeature.State
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.testing.android.REGULAR_PHONE_WINDOW
import com.amahmouddm.scene.core.testing.android.WIDE_PORTRAIT_WINDOW
import com.amahmouddm.scene.core.testing.screenshot.captureScreenshot
import com.amahmouddm.scene.feature.discover.api.DiscoverNavKey
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = REGULAR_PHONE_WINDOW)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavigationComponentTest {
    // Install the window tracker before the activity starts collecting posture changes.
    @get:Rule(order = 0)
    val windowLayout = WindowLayoutInfoPublisherRule()

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val discover = isSelectable() and hasText("Discover")
    private val favourites = isSelectable() and hasText("Favourites")

    @Before
    fun setUp() {
        composeTestRule.activityRule.scenario.onActivity { it.enableEdgeToEdge() }
    }

    @Test
    fun `compact width shows the compact bar`() {
        // Arrange
        setContent()

        // Assert
        assertBar(compact = true)
    }

    @Test
    @Config(qualifiers = "+land")
    fun `compact height alone shows the medium bar`() {
        // Arrange
        setContent()

        // Assert
        assertBar(compact = false)
    }

    @Test
    @Config(qualifiers = WIDE_PORTRAIT_WINDOW)
    fun `tabletop mode replaces the rail with the medium bar`() {
        // Arrange
        setContent()
        assertRail()

        // Act
        setHorizontalFold(State.HALF_OPENED)

        // Assert
        assertBar(compact = false)
    }

    @Test
    @Config(qualifiers = WIDE_PORTRAIT_WINDOW)
    fun `leaving tabletop mode restores the rail with Favourites still selected`() {
        // Arrange
        setContent()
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
    @Config(qualifiers = WIDE_PORTRAIT_WINDOW)
    fun `navigation rail with Favourites selected screenshot`() {
        captureFavourites("rail")
    }

    private fun setContent(initialRoute: NavKey = DiscoverNavKey) {
        composeTestRule.setContent {
            AppTheme {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    var selectedRoute by remember { mutableStateOf<NavKey>(initialRoute) }
                    SAppScaffold(
                        selectedRoute = selectedRoute,
                        showNavigation = true,
                        onNavigate = { selectedRoute = it },
                    ) {
                        if (selectedRoute == FavouritesNavKey) {
                            PlaceholderScreen(title = "Favourites", onItemClick = {})
                        } else {
                            Text("Discover placeholder")
                        }
                    }
                }
            }
        }
    }

    private fun captureFavourites(layout: String) {
        // Arrange
        setContent(FavouritesNavKey)

        // Assert
        composeTestRule.onNode(favourites).assertIsDisplayed().assertIsSelected()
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
