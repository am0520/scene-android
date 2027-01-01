package com.amahmouddm.scene.feature.category.impl

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError

// Temporary data contract until the repository and data-source steps.
internal fun interface CategoryMovieLoader {
    suspend fun load(
        category: MovieCategory,
        pageNumber: Int,
        isRefresh: Boolean,
    ): Outcome<CategoryMoviePage, MovieLoadError>
}

internal data class CategoryMoviePage(
    val movies: List<Movie>,
    val hasNextPage: Boolean = false,
)
