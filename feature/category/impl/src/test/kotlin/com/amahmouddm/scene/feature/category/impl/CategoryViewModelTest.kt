package com.amahmouddm.scene.feature.category.impl

import androidx.lifecycle.viewModelScope
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieCategory.NOW_PLAYING
import com.amahmouddm.scene.core.model.MovieCategory.TOP_RATED
import com.amahmouddm.scene.core.model.MovieCategory.TRENDING_THIS_WEEK
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.core.testing.coroutines.rule.MainDispatcherRule
import com.amahmouddm.scene.core.ui.MovieGridPagination
import com.amahmouddm.scene.data.movie.MoviePage
import com.amahmouddm.scene.feature.category.impl.fake.FakePagedMovieRepository
import com.amahmouddm.scene.feature.category.impl.fake.FakePagedMovieRepository.Request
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
class CategoryViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModels = mutableListOf<CategoryViewModel>()

    @After
    fun tearDown() {
        viewModels.forEach { it.viewModelScope.cancel() }
    }

    @Test
    fun `uses the full first response in source order`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()

        // Assert
        assertEquals(CategoryContent.Loading, viewModel.uiState.value.content)
        assertEquals(listOf(Request(TOP_RATED, 1, false)), repository.requests)

        // Act
        repository.succeed(0, (1..20).map { Movie(it) }, hasNextPage = true)
        runCurrent()

        // Assert
        assertEquals((1..20).toList(), viewModel.movieIds())
        assertTrue(viewModel.content().canLoadMore)
        assertEquals(1, repository.requests.size)
    }

    @Test
    fun `Trending stops after one weekly response`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TRENDING_THIS_WEEK, repository)
        runCurrent()
        repository.succeed(0, listOf(Movie(1)), hasNextPage = true)
        runCurrent()

        // Act
        viewModel.onAction(CategoryAction.LoadNextPage)
        runCurrent()

        // Assert
        assertFalse(viewModel.content().canLoadMore)
        assertEquals(listOf(Request(TRENDING_THIS_WEEK, 1, false)), repository.requests)
    }

    @Test
    fun `paged categories request the next page`() = runTest {
        // Arrange
        listOf(NOW_PLAYING, TOP_RATED).forEach { category ->
            val repository = FakePagedMovieRepository()
            val viewModel = createViewModel(category, repository)
            runCurrent()
            repository.succeed(0, listOf(Movie(1)), hasNextPage = true)
            runCurrent()

            // Act
            viewModel.onAction(CategoryAction.LoadNextPage)
            viewModel.onAction(CategoryAction.LoadNextPage)
            runCurrent()

            // Assert
            assertEquals(
                listOf(Request(category, 1, false), Request(category, 2, false)),
                repository.requests,
            )
            assertEquals(MovieGridPagination.LOADING, viewModel.content().pagination)

            repository.succeed(1, listOf(Movie(2)))
            runCurrent()
            assertEquals(listOf(1, 2), viewModel.movieIds())
            assertFalse(viewModel.content().canLoadMore)
        }
    }

    @Test
    fun `empty first response stays empty until refreshed`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()
        repository.succeed(0, emptyList(), hasNextPage = true)
        runCurrent()
        assertEquals(CategoryContent.Empty, viewModel.uiState.value.content)

        // Act
        viewModel.onAction(CategoryAction.Refresh)
        runCurrent()
        repository.succeed(1, listOf(Movie(1)))
        runCurrent()

        // Assert
        assertEquals(
            listOf(Request(TOP_RATED, 1, false), Request(TOP_RATED, 1, true)),
            repository.requests,
        )
        assertEquals(listOf(1), viewModel.movieIds())
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `Retry requests the same category after an initial failure`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(NOW_PLAYING, repository)
        runCurrent()
        repository.fail(0, MovieLoadError.OFFLINE)
        runCurrent()
        assertEquals(CategoryContent.Error(isOffline = true), viewModel.uiState.value.content)

        // Act
        viewModel.onAction(CategoryAction.RetryInitialLoad)
        runCurrent()
        assertEquals(CategoryContent.Loading, viewModel.uiState.value.content)
        repository.succeed(1, listOf(Movie(2)))
        runCurrent()

        // Assert
        assertEquals(List(2) { Request(NOW_PLAYING, 1, false) }, repository.requests)
        assertEquals(listOf(2), viewModel.movieIds())
    }

    @Test
    fun `overlapping pages append only new movies in order`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()
        repository.succeed(0, listOf(Movie(1), Movie(2)), hasNextPage = true)
        runCurrent()

        // Act
        viewModel.onAction(CategoryAction.LoadNextPage)
        runCurrent()
        repository.succeed(1, listOf(Movie(2), Movie(4), Movie(3), Movie(4)), hasNextPage = true)
        runCurrent()

        // Assert
        assertEquals(listOf(1, 2, 4, 3), viewModel.movieIds())
        assertTrue(viewModel.content().canLoadMore)
    }

    @Test
    fun `Retry requests only the failed page`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()
        repository.succeed(0, listOf(Movie(1)), hasNextPage = true)
        runCurrent()
        viewModel.onAction(CategoryAction.LoadNextPage)
        runCurrent()
        repository.fail(1, MovieLoadError.OTHER)
        runCurrent()
        assertEquals(MovieGridPagination.ERROR, viewModel.content().pagination)
        assertEquals(listOf(1), viewModel.movieIds())

        // Act
        viewModel.onAction(CategoryAction.LoadNextPage)
        viewModel.onAction(CategoryAction.RetryNextPage)
        runCurrent()
        repository.succeed(2, listOf(Movie(2)))
        runCurrent()

        // Assert
        assertEquals(
            listOf(
                Request(TOP_RATED, 1, false),
                Request(TOP_RATED, 2, false),
                Request(TOP_RATED, 2, false),
            ),
            repository.requests,
        )
        assertEquals(listOf(1, 2), viewModel.movieIds())
    }

    @Test
    fun `refresh discards outdated pages`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()
        repository.succeed(0, listOf(Movie(1)), hasNextPage = true)
        runCurrent()
        viewModel.onAction(CategoryAction.LoadNextPage)
        runCurrent()
        repository.succeed(1, listOf(Movie(2)), hasNextPage = true)
        runCurrent()

        // Act
        viewModel.onAction(CategoryAction.Refresh)
        runCurrent()
        assertEquals(listOf(1, 2), viewModel.movieIds())
        repository.succeed(2, listOf(Movie(3)), hasNextPage = true)
        runCurrent()
        viewModel.onAction(CategoryAction.LoadNextPage)
        runCurrent()

        // Assert
        assertEquals(listOf(3), viewModel.movieIds())
        assertEquals(Request(TOP_RATED, 1, true), repository.requests[2])
        assertEquals(Request(TOP_RATED, 2, false), repository.requests[3])
        repository.succeed(3, listOf(Movie(4)))
        runCurrent()
    }

    @Test
    fun `refresh cancels a pending page request`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()
        repository.succeed(0, listOf(Movie(1)), hasNextPage = true)
        runCurrent()
        viewModel.onAction(CategoryAction.LoadNextPage)
        runCurrent()

        // Act
        viewModel.onAction(CategoryAction.Refresh)
        runCurrent()
        repository.succeed(1, listOf(Movie(2)), hasNextPage = true)
        repository.succeed(2, listOf(Movie(3)))
        runCurrent()

        // Assert
        assertEquals(listOf(3), viewModel.movieIds())
        assertFalse(viewModel.content().canLoadMore)
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    @Test
    fun `failed refresh keeps movies until Retry succeeds`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()
        repository.succeed(0, listOf(Movie(1)), hasNextPage = true)
        runCurrent()
        viewModel.onAction(CategoryAction.Refresh)
        runCurrent()
        repository.fail(1, MovieLoadError.OTHER)
        runCurrent()

        // Assert
        assertEquals(listOf(1), viewModel.movieIds())
        assertTrue(viewModel.uiState.value.hasRefreshFailed)
        assertFalse(viewModel.uiState.value.isRefreshing)

        // Act
        viewModel.onAction(CategoryAction.RetryRefresh)
        runCurrent()
        repository.succeed(2, listOf(Movie(3)))
        runCurrent()

        // Assert
        assertEquals(Request(TOP_RATED, 1, true), repository.requests.last())
        assertEquals(listOf(3), viewModel.movieIds())
        assertFalse(viewModel.uiState.value.hasRefreshFailed)
    }

    @Test
    fun `dismissal clears the refresh failure without removing movies`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()
        repository.succeed(0, listOf(Movie(1)))
        runCurrent()
        viewModel.onAction(CategoryAction.Refresh)
        runCurrent()
        repository.fail(1, MovieLoadError.OTHER)
        runCurrent()

        // Act
        viewModel.onAction(CategoryAction.DismissRefreshError)

        // Assert
        assertFalse(viewModel.uiState.value.hasRefreshFailed)
        assertEquals(listOf(1), viewModel.movieIds())
    }

    @Test
    fun `last empty and repeated pages prevent further requests`() = runTest {
        // Arrange
        listOf(
            MoviePage(listOf(Movie(2)), hasNextPage = false),
            MoviePage(emptyList(), hasNextPage = true),
            MoviePage(listOf(Movie(1)), hasNextPage = true),
        ).forEach { lastPage ->
            val repository = FakePagedMovieRepository()
            val viewModel = createViewModel(TOP_RATED, repository)
            runCurrent()
            repository.succeed(0, listOf(Movie(1)), hasNextPage = true)
            runCurrent()
            viewModel.onAction(CategoryAction.LoadNextPage)
            runCurrent()
            repository.succeed(1, lastPage.movies, lastPage.hasNextPage)
            runCurrent()

            // Act
            viewModel.onAction(CategoryAction.LoadNextPage)
            runCurrent()

            // Assert
            assertEquals(2, repository.requests.size)
            assertFalse(viewModel.content().canLoadMore)
        }
    }

    @Test
    fun `page 500 prevents further requests`() = runTest {
        // Arrange
        val repository = FakePagedMovieRepository()
        val viewModel = createViewModel(TOP_RATED, repository)
        runCurrent()
        repository.succeed(0, listOf(Movie(1)), hasNextPage = true)
        runCurrent()

        // Act
        for (pageNumber in 2..500) {
            viewModel.onAction(CategoryAction.LoadNextPage)
            runCurrent()
            repository.succeed(pageNumber - 1, listOf(Movie(pageNumber)), hasNextPage = true)
            runCurrent()
        }
        viewModel.onAction(CategoryAction.LoadNextPage)
        runCurrent()

        // Assert
        assertEquals((1..500).toList(), repository.requests.map(Request::pageNumber))
        assertFalse(viewModel.content().canLoadMore)
    }

    private fun createViewModel(
        category: MovieCategory,
        repository: FakePagedMovieRepository,
    ) = CategoryViewModel(category, repository).also { viewModels.add(it) }

    private fun CategoryViewModel.content() = uiState.value.content as CategoryContent.Success

    private fun CategoryViewModel.movieIds() = content().movies.map(Movie::id)
}
