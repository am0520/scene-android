package com.amahmouddm.scene.data.movie.fake

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MovieRepository
import kotlinx.coroutines.CompletableDeferred

class FakeMovieRepository : MovieRepository {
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

    fun succeed(category: MovieCategory, movies: List<Movie>) {
        responses.getValue(category).complete(Outcome.Success(movies))
    }

    fun fail(category: MovieCategory, error: MovieLoadError) {
        responses.getValue(category).complete(Outcome.Failure(error))
    }
}
