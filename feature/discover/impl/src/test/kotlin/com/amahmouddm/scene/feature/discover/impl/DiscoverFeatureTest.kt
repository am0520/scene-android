package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieCategory.NOW_PLAYING
import com.amahmouddm.scene.core.model.MovieCategory.TOP_RATED
import com.amahmouddm.scene.core.model.MovieCategory.TRENDING_THIS_WEEK
import com.amahmouddm.scene.core.network.TestNetworkEngine
import com.amahmouddm.scene.core.testing.android.WIDE_PORTRAIT_WINDOW
import com.amahmouddm.scene.data.movie.MoviePage
import com.amahmouddm.scene.data.movie.MovieRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.net.UnknownHostException
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class, qualifiers = WIDE_PORTRAIT_WINDOW)
class DiscoverFeatureTest {
    @Inject
    lateinit var server: TestNetworkEngine
    @Inject
    lateinit var repository: MovieRepository

    private val jsonHeaders = headersOf(
        HttpHeaders.ContentType,
        ContentType.Application.Json.toString(),
    )

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<DiscoverTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun `categories load independently and selecting a movie reports its id`() {
        // Arrange
        val trendingResponse = CompletableDeferred<Unit>()
        val selected = mutableListOf<Int>()
        enqueueMovie(TRENDING_THIS_WEEK, "Trending movie", gate = trendingResponse)
        enqueueMovie(NOW_PLAYING, "Playing movie")
        enqueueMovie(TOP_RATED, "Top rated movie")

        // Act
        showDiscover { selected.add(it) }

        // Assert
        waitForText("Playing movie", "Top rated movie")
        composeTestRule.onNodeWithContentDescription("Loading Trending This Week")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Trending movie").assertDoesNotExist()

        // Act
        trendingResponse.complete(Unit)
        waitForText("Trending movie")
        composeTestRule.onNodeWithText("Trending movie").performClick()

        // Assert
        assertEquals(listOf(1), selected)
        assertRequests(trending = 1, playing = 1, topRated = 1)
    }

    @Test
    fun `Retry loads only the failed category`() {
        // Arrange
        enqueueMovie(TRENDING_THIS_WEEK, "Trending movie")
        enqueueFailure(NOW_PLAYING)
        enqueueMovie(TOP_RATED, "Top rated movie")
        enqueueMovie(NOW_PLAYING, "Recovered playing movie")

        // Act
        showDiscover()
        waitForText("Couldn’t load Now Playing.", "Trending movie", "Top rated movie")

        // Assert
        composeTestRule.onNodeWithText("Couldn’t load Now Playing.").assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()
        waitForText("Recovered playing movie")

        // Assert
        composeTestRule.onNodeWithText("Couldn’t load Now Playing.").assertDoesNotExist()
        assertRequests(trending = 1, playing = 2, topRated = 1)
    }

    @Test
    fun `offline Discover can retry all categories`() {
        // Arrange
        MovieCategory.entries.forEach { category ->
            server.enqueue(category.path) { throw UnknownHostException("offline") }
        }
        enqueueMovies("recovered")

        // Act
        showDiscover()
        waitForText("You’re offline. Check your connection and try again.")

        // Assert
        composeTestRule.onNodeWithText("You’re offline. Check your connection and try again.")
            .assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()
        waitForText("Trending recovered", "Playing recovered", "Top rated recovered")

        // Assert
        assertRequests(trending = 2, playing = 2, topRated = 2)
    }

    @Test
    fun `empty Discover can refresh to content`() {
        // Arrange
        MovieCategory.entries.forEach { category ->
            server.enqueue(category.path) {
                respond(content = """{"results":[]}""", headers = jsonHeaders)
            }
        }
        enqueueMovies("updated")

        // Act
        showDiscover()
        waitForText("No movies to show right now.")

        // Assert
        composeTestRule.onNodeWithText("No movies to show right now.").assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Refresh").performClick()
        waitForText("Trending updated", "Playing updated", "Top rated updated")

        // Assert
        assertRequests(trending = 2, playing = 2, topRated = 2)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `refresh retains failed category movies until Retry succeeds`() {
        // Arrange
        enqueueMovies("original")
        enqueueMovie(TRENDING_THIS_WEEK, "Trending updated")
        enqueueFailure(NOW_PLAYING)
        enqueueMovie(TOP_RATED, "Top rated updated")
        enqueueMovie(NOW_PLAYING, "Playing recovered")
        showDiscover()
        waitForText("Trending original", "Playing original", "Top rated original")

        // Act
        composeTestRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .performCustomAccessibilityActionWithLabel("Refresh")
        waitForText("Couldn’t refresh movies.", "Trending updated", "Top rated updated")

        // Assert
        composeTestRule.onNodeWithText("Playing original").assertIsDisplayed()
        composeTestRule.onNodeWithText("Couldn’t refresh movies.").assertIsDisplayed()

        // Act
        composeTestRule.onNodeWithText("Retry").performClick()
        waitForText("Playing recovered")

        // Assert
        composeTestRule.onNodeWithText("Playing original").assertDoesNotExist()
        composeTestRule.onNodeWithText("Couldn’t refresh movies.").assertDoesNotExist()
        assertRequests(trending = 2, playing = 3, topRated = 2)
    }

    @Test
    fun `shared first page reuse and refresh update Discover without another initial request`() {
        // Arrange
        enqueueMovies("original")
        enqueueMovie(TOP_RATED, "Top rated updated")
        showDiscover()
        waitForText("Trending original", "Playing original", "Top rated original")

        // Act
        val reused = runBlocking { repository.getMoviePage(TOP_RATED) }

        // Assert
        val page = (reused as Outcome.Success<MoviePage>).data
        assertEquals("Top rated original", page.movies.single().title)
        assertRequests(trending = 1, playing = 1, topRated = 1)

        // Act
        runBlocking { repository.getMoviePage(category = TOP_RATED, isRefresh = true) }
        waitForText("Top rated updated")

        // Assert
        composeTestRule.onNodeWithText("Top rated original").assertDoesNotExist()
        composeTestRule.onNodeWithText("Trending original").assertIsDisplayed()
        composeTestRule.onNodeWithText("Playing original").assertIsDisplayed()
        assertRequests(trending = 1, playing = 1, topRated = 2)
    }

    private fun showDiscover(onMovieClick: (Int) -> Unit = {}) {
        composeTestRule.setContent {
            AppTheme {
                DiscoverRoute(
                    onMovieClick = onMovieClick,
                    onCategoryClick = {},
                )
            }
        }
    }

    private fun enqueueMovie(
        category: MovieCategory,
        title: String,
        gate: CompletableDeferred<Unit>? = null,
    ) {
        val id = category.ordinal + 1
        server.enqueue(category.path) {
            gate?.await()
            respond(
                content = """{"results":[{"id":$id,"title":"$title"}]}""",
                headers = jsonHeaders,
            )
        }
    }

    private fun enqueueMovies(suffix: String) {
        enqueueMovie(TRENDING_THIS_WEEK, "Trending $suffix")
        enqueueMovie(NOW_PLAYING, "Playing $suffix")
        enqueueMovie(TOP_RATED, "Top rated $suffix")
    }

    private fun enqueueFailure(category: MovieCategory) {
        server.enqueue(category.path) {
            respond(content = "{}", status = HttpStatusCode.InternalServerError)
        }
    }

    private fun waitForText(vararg texts: String) {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            texts.all { composeTestRule.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    private fun assertRequests(trending: Int, playing: Int, topRated: Int) {
        assertEquals(trending, server.requestCount(TRENDING_THIS_WEEK.path))
        assertEquals(playing, server.requestCount(NOW_PLAYING.path))
        assertEquals(topRated, server.requestCount(TOP_RATED.path))
    }
}

private val MovieCategory.path: String
    get() = when (this) {
        TRENDING_THIS_WEEK -> "/trending/movie/week"
        NOW_PLAYING -> "/movie/now_playing"
        TOP_RATED -> "/movie/top_rated"
    }
