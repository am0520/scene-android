package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError

internal interface MovieDataSource {
    suspend fun getMoviePage(
        category: MovieCategory,
        pageNumber: Int,
    ): Outcome<MoviePage, MovieLoadError>
}
