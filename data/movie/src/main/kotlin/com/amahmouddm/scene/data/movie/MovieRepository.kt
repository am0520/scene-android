package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError

interface MovieRepository {
    suspend fun getMovies(category: MovieCategory): Outcome<List<Movie>, MovieLoadError>
}
