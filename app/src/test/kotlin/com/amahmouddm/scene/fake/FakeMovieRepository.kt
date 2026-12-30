package com.amahmouddm.scene.fake

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MovieRepository

internal class FakeMovieRepository : MovieRepository {
    override suspend fun getMovies(
        category: MovieCategory,
    ): Outcome<List<Movie>, MovieLoadError> = Outcome.Success(emptyList())
}
