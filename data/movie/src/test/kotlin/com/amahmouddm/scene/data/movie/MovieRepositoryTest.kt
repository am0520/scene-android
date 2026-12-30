package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.datasource.MovieDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MovieRepositoryTest {
    @Test
    fun `requested category is forwarded to the data source`() = runTest {
        // Arrange
        val expected = Outcome.Success(listOf(Movie(id = 1, title = "Night Train")))
        val dataSource = FakeMovieDataSource(expected)
        val repository = DefaultMovieRepository(dataSource)

        // Act
        val outcome = repository.getMovies(MovieCategory.NOW_PLAYING)

        // Assert
        assertEquals(MovieCategory.NOW_PLAYING, dataSource.requestedCategory)
        assertEquals(expected, outcome)
    }

    @Test
    fun `data source failure is returned`() = runTest {
        // Arrange
        val expected = Outcome.Failure(MovieLoadError.OFFLINE)
        val repository = DefaultMovieRepository(FakeMovieDataSource(expected))

        // Act
        val outcome = repository.getMovies(MovieCategory.TOP_RATED)

        // Assert
        assertEquals(expected, outcome)
    }

    private class FakeMovieDataSource(private val outcome: Outcome<List<Movie>, MovieLoadError>) :
        MovieDataSource {
        var requestedCategory: MovieCategory? = null
            private set

        override suspend fun getMovies(
            category: MovieCategory,
        ): Outcome<List<Movie>, MovieLoadError> {
            requestedCategory = category
            return outcome
        }
    }
}
