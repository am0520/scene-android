package com.amahmouddm.scene.feature.category.impl

import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.ui.MovieGridPagination

internal data class CategoryUiState(
    val content: CategoryContent = CategoryContent.Loading,
    val isRefreshing: Boolean = false,
    val hasRefreshFailed: Boolean = false,
)

internal sealed interface CategoryContent {
    data object Loading : CategoryContent

    data class Success(
        val movies: List<Movie>,
        val pagination: MovieGridPagination = MovieGridPagination.IDLE,
        val canLoadMore: Boolean = false,
    ) : CategoryContent

    data object Empty : CategoryContent

    data class Error(val isOffline: Boolean = false) : CategoryContent
}
