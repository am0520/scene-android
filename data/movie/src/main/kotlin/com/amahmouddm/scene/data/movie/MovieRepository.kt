package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import javax.inject.Inject

interface MovieRepository {
    suspend fun getMovies(category: MovieCategory): Outcome<List<Movie>, MovieLoadError>
}

enum class MovieLoadError {
    OFFLINE,
    OTHER,
}

internal class DefaultMovieRepository @Inject constructor(
    private val dataSource: MovieDataSource,
) : MovieRepository {
    override suspend fun getMovies(
        category: MovieCategory,
    ): Outcome<List<Movie>, MovieLoadError> = dataSource.getMovies(category)
}
