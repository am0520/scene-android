package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory.NOW_PLAYING
import com.amahmouddm.scene.core.model.MovieCategory.TOP_RATED
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.fake.FakeMovieDataSource
import com.amahmouddm.scene.data.movie.fake.FakeMovieDataSource.Request
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieRepositoryTest {
    @Test
    fun `requested category is forwarded to the data source`() = runTest {
        // Arrange
        val movies = listOf(Movie(id = 1, title = "Night Train"))
        val dataSource = FakeMovieDataSource(Outcome.Success(MoviePage(movies)))
        val repository = DefaultMovieRepository(dataSource)

        // Act
        val outcome = repository.getMoviePage(NOW_PLAYING)

        // Assert
        assertEquals(listOf(Request(NOW_PLAYING, 1)), dataSource.requests)
        assertEquals(Outcome.Success(MoviePage(movies)), outcome)
    }

    @Test
    fun `data source failure is returned`() = runTest {
        // Arrange
        val expected = Outcome.Failure(MovieLoadError.OFFLINE)
        val repository = DefaultMovieRepository(FakeMovieDataSource(expected))

        // Act
        val outcome = repository.getMoviePage(TOP_RATED)

        // Assert
        assertEquals(expected, outcome)
        assertNull(repository.observeFirstPage(TOP_RATED).value)
    }

    @Test
    fun `reuses the full first response without fetching it again`() = runTest {
        // Arrange
        val movies = (1..20).map { Movie(it) }
        val dataSource = FakeMovieDataSource(Outcome.Success(MoviePage(movies)))
        val repository = DefaultMovieRepository(dataSource)
        repository.getMoviePage(TOP_RATED)

        // Act
        val outcome = repository.getMoviePage(TOP_RATED)

        // Assert
        assertEquals(Outcome.Success(MoviePage(movies)), outcome)
        assertEquals(listOf(Request(TOP_RATED, 1)), dataSource.requests)
    }

    @Test
    fun `successful empty first page is reused`() = runTest {
        // Arrange
        val dataSource = FakeMovieDataSource(Outcome.Success(MoviePage(emptyList())))
        val repository = DefaultMovieRepository(dataSource)
        assertNull(repository.observeFirstPage(TOP_RATED).value)
        repository.getMoviePage(TOP_RATED)

        // Act
        val outcome = repository.getMoviePage(TOP_RATED)

        // Assert
        assertEquals(Outcome.Success(MoviePage(emptyList())), outcome)
        assertEquals(MoviePage(emptyList()), repository.observeFirstPage(TOP_RATED).value)
        assertEquals(listOf(Request(TOP_RATED, 1)), dataSource.requests)
    }

    @Test
    fun `refresh replaces only the requested cached first page`() = runTest {
        // Arrange
        val original = listOf(Movie(1))
        val updated = listOf(Movie(2))
        val dataSource = FakeMovieDataSource(Outcome.Success(MoviePage(original)))
        val repository = DefaultMovieRepository(dataSource)
        repository.getMoviePage(TOP_RATED)
        repository.getMoviePage(NOW_PLAYING)
        val observed = repository.observeFirstPage(TOP_RATED)
        dataSource.outcome = Outcome.Success(MoviePage(updated))

        // Act
        repository.getMoviePage(category = TOP_RATED, isRefresh = true)

        // Assert
        assertEquals(MoviePage(updated), observed.value)
        assertEquals(MoviePage(original), repository.observeFirstPage(NOW_PLAYING).value)
        assertEquals(Outcome.Success(MoviePage(updated)), repository.getMoviePage(TOP_RATED))
        assertEquals(
            listOf(Request(TOP_RATED, 1), Request(NOW_PLAYING, 1), Request(TOP_RATED, 1)),
            dataSource.requests,
        )
    }

    @Test
    fun `failed refresh retains the cached first page`() = runTest {
        // Arrange
        val movies = listOf(Movie(1))
        val dataSource = FakeMovieDataSource(Outcome.Success(MoviePage(movies)))
        val repository = DefaultMovieRepository(dataSource)
        repository.getMoviePage(TOP_RATED)
        dataSource.outcome = Outcome.Failure(MovieLoadError.OTHER)

        // Act
        val outcome = repository.getMoviePage(category = TOP_RATED, isRefresh = true)

        // Assert
        assertEquals(Outcome.Failure(MovieLoadError.OTHER), outcome)
        assertEquals(MoviePage(movies), repository.observeFirstPage(TOP_RATED).value)
        assertEquals(Outcome.Success(MoviePage(movies)), repository.getMoviePage(TOP_RATED))
        assertEquals(2, dataSource.requests.size)
    }

    @Test
    fun `simultaneous first page loads share one successful request`() = runTest {
        // Arrange
        val movies = listOf(Movie(1))
        val dataSource = FakeMovieDataSource(Outcome.Success(MoviePage(movies)))
        val gate = CompletableDeferred<Unit>()
        dataSource.gate = gate
        val repository = DefaultMovieRepository(dataSource)

        // Act
        val first = async { repository.getMoviePage(TOP_RATED) }
        val second = async { repository.getMoviePage(TOP_RATED) }
        runCurrent()
        assertEquals(1, dataSource.requests.size)
        gate.complete(Unit)

        // Assert
        assertEquals(Outcome.Success(MoviePage(movies)), first.await())
        assertEquals(first.await(), second.await())
        assertEquals(1, dataSource.requests.size)
    }

    @Test
    fun `cancelled refresh does not replace the cached first page`() = runTest {
        // Arrange
        val movies = listOf(Movie(1))
        val dataSource = FakeMovieDataSource(Outcome.Success(MoviePage(movies)))
        val repository = DefaultMovieRepository(dataSource)
        repository.getMoviePage(TOP_RATED)
        dataSource.outcome = Outcome.Success(MoviePage(listOf(Movie(2))))
        val gate = CompletableDeferred<Unit>()
        dataSource.gate = gate

        // Act
        val refresh = async { repository.getMoviePage(category = TOP_RATED, isRefresh = true) }
        runCurrent()
        refresh.cancelAndJoin()
        gate.complete(Unit)

        // Assert
        assertEquals(MoviePage(movies), repository.observeFirstPage(TOP_RATED).value)
        assertEquals(Outcome.Success(MoviePage(movies)), repository.getMoviePage(TOP_RATED))
        assertEquals(2, dataSource.requests.size)
    }

    @Test
    fun `later pages retain metadata without replacing the first page`() = runTest {
        // Arrange
        val firstPage = MoviePage(listOf(Movie(1)), hasNextPage = true)
        val secondPage = MoviePage(listOf(Movie(2)), hasNextPage = true)
        val dataSource = FakeMovieDataSource(Outcome.Success(MoviePage(emptyList()))).apply {
            pageOutcomes[Request(TOP_RATED, 1)] = Outcome.Success(firstPage)
            pageOutcomes[Request(TOP_RATED, 2)] = Outcome.Success(secondPage)
        }
        val repository = DefaultMovieRepository(dataSource)
        repository.getMoviePage(TOP_RATED)

        // Act
        val outcome = repository.getMoviePage(category = TOP_RATED, pageNumber = 2)

        // Assert
        assertEquals(Outcome.Success(secondPage), outcome)
        assertEquals(firstPage, repository.observeFirstPage(TOP_RATED).value)
        assertEquals(listOf(Request(TOP_RATED, 1), Request(TOP_RATED, 2)), dataSource.requests)
    }
}
