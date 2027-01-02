package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import kotlinx.coroutines.flow.StateFlow

interface MovieRepository {
    fun observeFirstPage(category: MovieCategory): StateFlow<MoviePage?>

    suspend fun getMoviePage(
        category: MovieCategory,
        pageNumber: Int = 1,
        isRefresh: Boolean = false,
    ): Outcome<MoviePage, MovieLoadError>
}
