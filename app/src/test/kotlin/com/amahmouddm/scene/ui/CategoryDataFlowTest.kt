package com.amahmouddm.scene.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.MainActivity
import com.amahmouddm.scene.core.network.TestNetworkEngine
import com.amahmouddm.scene.core.network.di.NetworkEngineFactoryModule
import com.amahmouddm.scene.core.network.testServerConfig
import com.amahmouddm.scene.core.testing.android.REGULAR_PHONE_WINDOW
import com.amahmouddm.scene.feature.discover.impl.di.ServerConfigModule
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.android.testing.UninstallModules
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import java.util.concurrent.CopyOnWriteArrayList
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@HiltAndroidTest
@UninstallModules(NetworkEngineFactoryModule::class, ServerConfigModule::class)
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class, qualifiers = REGULAR_PHONE_WINDOW)
class CategoryDataFlowTest {
    private val requestedPageNumbers = CopyOnWriteArrayList<Int>()
    private val jsonHeaders = headersOf(
        HttpHeaders.ContentType,
        ContentType.Application.Json.toString(),
    )

    @BindValue
    @JvmField
    val engineFactory: HttpClientEngineFactory<@JvmSuppressWildcards HttpClientEngineConfig> =
        TestNetworkEngine().apply {
            listOf("/trending/movie/week", "/movie/now_playing").forEach { path ->
                respondTo(path) {
                    respond(content = """{"results":[]}""", headers = jsonHeaders)
                }
            }
            respondTo("/movie/top_rated") { request ->
                val pageNumber = requireNotNull(request.url.parameters["page"]).toInt()
                requestedPageNumbers.add(pageNumber)
                val response = when (pageNumber) {
                    1 -> """{"page":1,"total_pages":2,"results":[{"id":1,"title":"First movie"}]}"""
                    2 -> """{"page":2,"total_pages":2,"results":[{"id":2,"title":"Next movie"}]}"""
                    else -> error("Unexpected page number: $pageNumber")
                }
                respond(content = response, headers = jsonHeaders)
            }
        }

    @BindValue
    @JvmField
    val serverConfig = testServerConfig

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `See all reuses the first page and loads the next page`() {
        // Arrange
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithContentDescription("See all Top Rated")
                .fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(listOf(1), requestedPageNumbers.toList())

        // Act
        composeTestRule.onNodeWithContentDescription("See all Top Rated").performClick()
        waitForText("Next movie")

        // Assert
        composeTestRule.onNodeWithText("First movie").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next movie").assertIsDisplayed()
        assertEquals(listOf(1, 2), requestedPageNumbers.toList())

        // Act
        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()
        waitForText("First movie")

        // Assert
        composeTestRule.onNodeWithText("Next movie").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("See all Top Rated").assertIsDisplayed()
        assertEquals(listOf(1, 2), requestedPageNumbers.toList())
    }

    private fun waitForText(text: String) {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
