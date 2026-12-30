package com.amahmouddm.scene.data.movie.fake

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MovieDataSource

internal class FakeMovieDataSource(private val outcome: Outcome<List<Movie>, MovieLoadError>) :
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
