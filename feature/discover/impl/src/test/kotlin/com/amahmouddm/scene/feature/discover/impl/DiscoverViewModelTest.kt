package com.amahmouddm.scene.feature.discover.impl

import androidx.lifecycle.viewModelScope
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieCategory.NOW_PLAYING
import com.amahmouddm.scene.core.model.MovieCategory.TOP_RATED
import com.amahmouddm.scene.core.model.MovieCategory.TRENDING_THIS_WEEK
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.core.testing.coroutines.rule.MainDispatcherRule
import com.amahmouddm.scene.data.movie.fake.FakeMovieRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModels = mutableListOf<DiscoverViewModel>()

    @After
    fun tearDown() {
        viewModels.forEach { it.viewModelScope.cancel() }
    }

    @Test
    fun `categories load independently`() = runTest {
        // Arrange
        val repository = FakeMovieRepository()
        val viewModel = DiscoverViewModel(repository).also { viewModels.add(it) }
        runCurrent()

        // Assert
        assertEquals(MovieCategory.entries.toSet(), repository.requests.toSet())
        MovieCategory.entries.forEach {
            assertEquals(CategoryUiState.Loading, viewModel.uiState.value[it])
        }

        // Act
        repository.succeed(TOP_RATED, listOf(Movie(3)))
        runCurrent()

        // Assert
        assertEquals(listOf(3), viewModel.movieIds(TOP_RATED))
        assertEquals(CategoryUiState.Loading, viewModel.uiState.value[TRENDING_THIS_WEEK])
        assertEquals(CategoryUiState.Loading, viewModel.uiState.value[NOW_PLAYING])

        repository.succeed(TRENDING_THIS_WEEK, listOf(Movie(1)))
        repository.succeed(NOW_PLAYING, listOf(Movie(2)))
        runCurrent()
        assertEquals(listOf(1), viewModel.movieIds(TRENDING_THIS_WEEK))
        assertEquals(listOf(2), viewModel.movieIds(NOW_PLAYING))
    }

    @Test
    fun `Retry reloads only the failed category`() = runTest {
        // Arrange
        val repository = FakeMovieRepository()
        val viewModel = DiscoverViewModel(repository).also { viewModels.add(it) }
        runCurrent()
        repository.succeed(TRENDING_THIS_WEEK, listOf(Movie(1)))
        repository.fail(NOW_PLAYING, MovieLoadError.OFFLINE)
        repository.succeed(TOP_RATED, listOf(Movie(3)))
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

        repository.succeed(NOW_PLAYING, listOf(Movie(2)))
        runCurrent()
        assertEquals(listOf(2), viewModel.movieIds(NOW_PLAYING))
    }

    @Test
    fun `Retry reloads all categories if all fail`() = runTest {
        // Arrange
        val repository = FakeMovieRepository()
        val viewModel = DiscoverViewModel(repository).also { viewModels.add(it) }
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
            repository.succeed(it, listOf(Movie(it.ordinal + 1)))
        }
        runCurrent()
        MovieCategory.entries.forEach {
            assertEquals(listOf(it.ordinal + 1), viewModel.movieIds(it))
        }
    }

    @Test
    fun `refresh replaces successes and keeps visible movies when a category fails`() = runTest {
        // Arrange
        val repository = FakeMovieRepository()
        val viewModel = DiscoverViewModel(repository).also { viewModels.add(it) }
        runCurrent()
        MovieCategory.entries.forEach { repository.succeed(it, listOf(Movie(it.ordinal + 1))) }
        runCurrent()
        MovieCategory.entries.forEach(repository::prepare)

        // Act
        viewModel.onAction(DiscoverAction.Refresh)
        runCurrent()

        // Assert
        assertTrue(viewModel.uiState.value.isRefreshing)
        assertEquals(listOf(1), viewModel.movieIds(TRENDING_THIS_WEEK))

        // Act
        repository.succeed(TRENDING_THIS_WEEK, listOf(Movie(4)))
        repository.fail(NOW_PLAYING, MovieLoadError.OTHER)
        repository.succeed(TOP_RATED, listOf(Movie(6)))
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
        repository.succeed(NOW_PLAYING, listOf(Movie(5)))
        runCurrent()

        // Assert
        assertEquals(listOf(NOW_PLAYING), repository.requests)
        assertEquals(listOf(5), viewModel.movieIds(NOW_PLAYING))
        assertTrue(viewModel.uiState.value.failedRefreshCategories.isEmpty())
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    private fun DiscoverViewModel.movieIds(category: MovieCategory): List<Int> =
        (uiState.value[category] as CategoryUiState.Content).preview.map(Movie::id)
}
