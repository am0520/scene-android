package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory

internal data class DiscoverUiState(
    val categories: Map<MovieCategory, CategoryUiState> = emptyMap(),
    val isRefreshing: Boolean = false,
    val failedRefreshCategories: Set<MovieCategory> = emptySet(),
) {
    operator fun get(category: MovieCategory): CategoryUiState =
        categories[category] ?: CategoryUiState.Loading
}

internal sealed interface CategoryUiState {
    data object Loading : CategoryUiState

    class Content(
        movies: List<Movie>,
        hasNextPage: Boolean = false,
    ) : CategoryUiState {
        val preview = movies.take(PREVIEW_SIZE)
        val hasMore = movies.size > PREVIEW_SIZE || hasNextPage
    }

    data class Error(val isOffline: Boolean = false) : CategoryUiState
}

internal const val PREVIEW_SIZE = 8
