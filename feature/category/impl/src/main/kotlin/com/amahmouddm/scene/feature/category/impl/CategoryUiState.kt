package com.amahmouddm.scene.feature.category.impl

import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.movieui.MovieGridPagination

// Temporary presentation inputs until the UI state step.
internal data class CategoryUiState(
    val content: CategoryContent = CategoryContent.Loading,
    val isRefreshing: Boolean = false,
    val refreshFailed: Boolean = false,
)

internal sealed interface CategoryContent {
    data object Loading : CategoryContent
    data object Empty : CategoryContent
    data class Error(val isOffline: Boolean = false) : CategoryContent

    data class Success(
        val movies: List<Movie>,
        val pagination: MovieGridPagination = MovieGridPagination.IDLE,
    ) : CategoryContent
}
