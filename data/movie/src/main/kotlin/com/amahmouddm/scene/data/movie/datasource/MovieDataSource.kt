package com.amahmouddm.scene.data.movie.datasource

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError

internal interface MovieDataSource {
    suspend fun getMovies(category: MovieCategory): Outcome<List<Movie>, MovieLoadError>
}
