package com.amahmouddm.scene.data.movie.fake

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MoviePage
import com.amahmouddm.scene.data.movie.MovieRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeMovieRepository : MovieRepository {
    val requests = mutableListOf<MovieCategory>()

    private val firstPages = MovieCategory.entries.associateWith {
        MutableStateFlow<MoviePage?>(
            null,
        )
    }

    private val responses = MovieCategory.entries.associateWith {
        CompletableDeferred<Outcome<MoviePage, MovieLoadError>>()
    }.toMutableMap()

    override fun observeFirstPage(category: MovieCategory): StateFlow<MoviePage?> =
        firstPages.getValue(category).asStateFlow()

    override suspend fun getMoviePage(
        category: MovieCategory,
        pageNumber: Int,
        isRefresh: Boolean,
    ): Outcome<MoviePage, MovieLoadError> {
        requests += category
        return responses.getValue(category).await().also { outcome ->
            if (pageNumber == 1 && outcome is Outcome.Success) {
                firstPages.getValue(category).value = outcome.data
            }
        }
    }

    fun prepare(category: MovieCategory) {
        responses[category] = CompletableDeferred()
    }

    fun succeed(category: MovieCategory, movies: List<Movie>) {
        responses.getValue(category).complete(Outcome.Success(MoviePage(movies)))
    }

    fun fail(category: MovieCategory, error: MovieLoadError) {
        responses.getValue(category).complete(Outcome.Failure(error))
    }
}
