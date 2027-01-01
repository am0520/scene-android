package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError

internal interface MovieDataSource {
    suspend fun getMovies(category: MovieCategory): Outcome<List<Movie>, MovieLoadError>

    // Temporary bridge until the source supplies pagination metadata and later pages.
    suspend fun getMoviePage(
        category: MovieCategory,
        pageNumber: Int,
    ): Outcome<MoviePage, MovieLoadError> {
        if (pageNumber != 1) return Outcome.Failure(MovieLoadError.OTHER)

        return when (val outcome = getMovies(category)) {
            is Outcome.Success -> Outcome.Success(MoviePage(outcome.data))
            is Outcome.Failure -> outcome
        }
    }
}
