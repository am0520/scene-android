package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.data.movie.Movie
import com.amahmouddm.scene.data.movie.MovieCategory
import com.amahmouddm.scene.data.movie.MovieCategory.NOW_PLAYING
import com.amahmouddm.scene.data.movie.MovieCategory.TOP_RATED
import com.amahmouddm.scene.data.movie.MovieCategory.TRENDING_THIS_WEEK
import com.amahmouddm.scene.data.movie.MovieLoadError
import com.amahmouddm.scene.data.movie.MovieRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `categories load independently`() = runTest {
        // Arrange
        val repository = FakeRepository()
        val viewModel = DiscoverViewModel(repository)
        runCurrent()

        // Assert
        assertEquals(MovieCategory.entries.toSet(), repository.requests.toSet())
        MovieCategory.entries.forEach {
            assertEquals(CategoryUiState.Loading, viewModel.uiState.value[it])
        }

        // Act
        repository.succeed(TOP_RATED, 3)
        runCurrent()

        // Assert
        assertEquals(listOf(3), viewModel.movieIds(TOP_RATED))
        assertEquals(CategoryUiState.Loading, viewModel.uiState.value[TRENDING_THIS_WEEK])
        assertEquals(CategoryUiState.Loading, viewModel.uiState.value[NOW_PLAYING])

        repository.succeed(TRENDING_THIS_WEEK, 1)
        repository.succeed(NOW_PLAYING, 2)
        runCurrent()
        assertEquals(listOf(1), viewModel.movieIds(TRENDING_THIS_WEEK))
        assertEquals(listOf(2), viewModel.movieIds(NOW_PLAYING))
    }

    @Test
    fun `Retry reloads only the failed category`() = runTest {
        // Arrange
        val repository = FakeRepository()
        val viewModel = DiscoverViewModel(repository)
        runCurrent()
        repository.succeed(TRENDING_THIS_WEEK, 1)
        repository.fail(NOW_PLAYING, MovieLoadError.OFFLINE)
        repository.succeed(TOP_RATED, 3)
        runCurrent()

        assertEquals(CategoryUiState.Error(isOffline = true), viewModel.uiState.value[NOW_PLAYING])
        repository.requests.clear()
        repository.prepare(NOW_PLAYING)

        // Act
        viewModel.onAction(DiscoverAction.Retry(NOW_PLAYING))
        runCurrent()

        // Assert
        assertEquals(listOf(NOW_PLAYING), repository.requests)
        assertEquals(CategoryUiState.Loading, viewModel.uiState.value[NOW_PLAYING])
        assertEquals(listOf(1), viewModel.movieIds(TRENDING_THIS_WEEK))
        assertEquals(listOf(3), viewModel.movieIds(TOP_RATED))

        repository.succeed(NOW_PLAYING, 2)
        runCurrent()
        assertEquals(listOf(2), viewModel.movieIds(NOW_PLAYING))
    }

    @Test
    fun `Retry reloads all categories if all fail`() = runTest {
        // Arrange
        val repository = FakeRepository()
        val viewModel = DiscoverViewModel(repository)
        runCurrent()
        MovieCategory.entries.forEach { repository.fail(it, MovieLoadError.OTHER) }
        runCurrent()
        repository.requests.clear()
        MovieCategory.entries.forEach(repository::prepare)

        // Act
        viewModel.onAction(DiscoverAction.RetryAll)
        runCurrent()

        // Assert
        assertEquals(MovieCategory.entries.toSet(), repository.requests.toSet())
        MovieCategory.entries.forEach {
            assertEquals(CategoryUiState.Loading, viewModel.uiState.value[it])
            repository.succeed(it, it.ordinal + 1)
        }
        runCurrent()
        MovieCategory.entries.forEach {
            assertEquals(listOf(it.ordinal + 1), viewModel.movieIds(it))
        }
    }

    @Test
    fun `refresh replaces successes and keeps visible movies when a category fails`() = runTest {
        // Arrange
        val repository = FakeRepository()
        val viewModel = DiscoverViewModel(repository)
        runCurrent()
        MovieCategory.entries.forEach { repository.succeed(it, it.ordinal + 1) }
        runCurrent()
        MovieCategory.entries.forEach(repository::prepare)

        // Act
        viewModel.onAction(DiscoverAction.Refresh)
        runCurrent()

        // Assert
        assertTrue(viewModel.uiState.value.isRefreshing)
        assertEquals(listOf(1), viewModel.movieIds(TRENDING_THIS_WEEK))

        // Act
        repository.succeed(TRENDING_THIS_WEEK, 4)
        repository.fail(NOW_PLAYING, MovieLoadError.OTHER)
        repository.succeed(TOP_RATED, 6)
        runCurrent()

        // Assert
        assertFalse(viewModel.uiState.value.isRefreshing)
        assertEquals(listOf(4), viewModel.movieIds(TRENDING_THIS_WEEK))
        assertEquals(listOf(2), viewModel.movieIds(NOW_PLAYING))
        assertEquals(listOf(6), viewModel.movieIds(TOP_RATED))
        assertEquals(setOf(NOW_PLAYING), viewModel.uiState.value.failedRefreshCategories)

        repository.requests.clear()
        repository.prepare(NOW_PLAYING)

        // Act
        viewModel.onAction(DiscoverAction.RetryRefresh)
        runCurrent()
        repository.succeed(NOW_PLAYING, 5)
        runCurrent()

        // Assert
        assertEquals(listOf(NOW_PLAYING), repository.requests)
        assertEquals(listOf(5), viewModel.movieIds(NOW_PLAYING))
        assertTrue(viewModel.uiState.value.failedRefreshCategories.isEmpty())
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    private fun DiscoverViewModel.movieIds(category: MovieCategory): List<Int> =
        (uiState.value[category] as CategoryUiState.Content).preview.map(DiscoverMovie::id)

    private class FakeRepository : MovieRepository {
        val requests = mutableListOf<MovieCategory>()

        private val responses = MovieCategory.entries.associateWith {
            CompletableDeferred<Outcome<List<Movie>, MovieLoadError>>()
        }.toMutableMap()

        override suspend fun getMovies(
            category: MovieCategory,
        ): Outcome<List<Movie>, MovieLoadError> {
            requests += category
            return responses.getValue(category).await()
        }

        fun prepare(category: MovieCategory) {
            responses[category] = CompletableDeferred()
        }

        fun succeed(category: MovieCategory, id: Int) {
            responses.getValue(category).complete(Outcome.Success(listOf(Movie(id))))
        }

        fun fail(category: MovieCategory, error: MovieLoadError) {
            responses.getValue(category).complete(Outcome.Failure(error))
        }
    }
}
